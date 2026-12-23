package com.macatmovie.livingwind.wind;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.compat.IcyHorseGliderWindCompat;
import com.macatmovie.livingwind.config.WindConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class EntityWindMotion {
   private EntityWindMotion() {
   }

   public static void tickServer(Entity entity) {
      if ((Boolean)WindConfig.ENTITY_WIND_ENABLED.get()
         && entity.level() instanceof ServerLevel level
         && entity.isAlive()
         && !entity.isPassenger()
         && !entity.isInLava()) {
         double groundFactor = 0.12;
         if (!(entity instanceof Player)) {
            double airborneMultiplier;
            double baseImpulse;
            double maxDownwind;
            double groundedMultiplier;
            if (entity instanceof Boat boat) {
               if (!(Boolean)WindConfig.ENTITY_WIND_BOATS.get() || boat.getControllingPassenger() instanceof Player) {
                  return;
               }

               if (boat.level().getBlockState(boat.blockPosition()).is(Blocks.BUBBLE_COLUMN) || fullySubmerged(level, boat)) {
                  return;
               }

               groundedMultiplier = airborneMultiplier = (Double)WindConfig.ENTITY_WIND_BOAT_MULTIPLIER.get();
               baseImpulse = 0.007;
               maxDownwind = 0.23;
               groundFactor = 1.0;
            } else if (entity instanceof ItemEntity item) {
               if (!(Boolean)WindConfig.ENTITY_WIND_DROPPED_ITEMS.get() || fullySubmerged(level, item)) {
                  return;
               }

               groundedMultiplier = airborneMultiplier = (Double)WindConfig.ENTITY_WIND_DROPPED_ITEM_MULTIPLIER.get();
               baseImpulse = 0.01;
               maxDownwind = 0.24;
               groundFactor = 0.45;
            } else if (entity instanceof Mob) {
               if (entity instanceof AbstractHorse horse && IcyHorseGliderWindCompat.handlesMobWind(horse)) {
                  return;
               }

               if (!(Boolean)WindConfig.ENTITY_WIND_MOBS.get() || entity.isInWaterOrBubble()) {
                  return;
               }

               groundedMultiplier = (Double)WindConfig.ENTITY_WIND_MOB_GROUNDED_MULTIPLIER.get();
               airborneMultiplier = (Double)WindConfig.ENTITY_WIND_MOB_MULTIPLIER.get();
               baseImpulse = 0.01;
               maxDownwind = 0.24;
            } else {
               if (!(entity instanceof Projectile)) {
                  return;
               }

               if (!(Boolean)WindConfig.ENTITY_WIND_PROJECTILES.get()
                  || entity.isInWaterOrBubble()
                  || (Double)WindConfig.ENTITY_WIND_PROJECTILE_MULTIPLIER.get() <= 0.0
                  || ProjectileWindBlacklist.excludes(entity)) {
                  return;
               }

               groundedMultiplier = airborneMultiplier = (Double)WindConfig.ENTITY_WIND_PROJECTILE_MULTIPLIER.get();
               baseImpulse = 0.008;
               maxDownwind = 0.42;
            }

            if (!(groundedMultiplier <= 0.0) || !(airborneMultiplier <= 0.0)) {
               BlockPos exposurePos = entity.blockPosition().above();
               if (!(Boolean)WindConfig.ENTITY_WIND_CHECK_SHELTER.get() || level.canSeeSky(exposurePos)) {
                  double weatherMultiplier = EntityWindWeather.serverMultiplier(level);
                  if (!(weatherMultiplier <= 0.0)) {
                     WindSnapshot wind = WindApi.getAt(level, exposurePos);
                     apply(
                        entity,
                        wind.windX(),
                        wind.windZ(),
                        groundedMultiplier * weatherMultiplier,
                        airborneMultiplier * weatherMultiplier,
                        baseImpulse,
                        maxDownwind,
                        groundFactor
                     );
                  }
               }
            }
         }
      }
   }

   private static boolean fullySubmerged(ServerLevel level, Entity entity) {
      return level.getFluidState(entity.blockPosition().above()).is(FluidTags.WATER);
   }

   public static void tickClientBoat(Boat boat) {
      if (ClientWindState.entityWindBoats()
         && !(ClientWindState.entityWindBoatMultiplier() <= 0.0F)
         && boat.isAlive()
         && !boat.isInLava()
         && !boat.level().getBlockState(boat.blockPosition()).is(Blocks.BUBBLE_COLUMN)
         && !boat.level().getFluidState(boat.blockPosition().above()).is(FluidTags.WATER)
         && (!ClientWindState.entityWindCheckShelter() || boat.level().canSeeSky(boat.blockPosition().above()))) {
         double multiplier = ClientWindState.entityWindBoatMultiplier() * ClientWindState.entityWindWeatherMultiplier(boat.level());
         if (!(multiplier <= 0.0)) {
            boolean checkShelter = ClientWindState.entityWindCheckShelter();
            apply(
               boat,
               checkShelter ? ClientWindState.localWindX() : ClientWindState.altitudeWindX(),
               checkShelter ? ClientWindState.localWindZ() : ClientWindState.altitudeWindZ(),
               multiplier,
               multiplier,
               0.007,
               0.23,
               1.0
            );
         }
      }
   }

   public static void tickClientPlayer(Player player) {
      if (ClientWindState.entityWindPlayers()
         && !player.isCreative()
         && !player.isSpectator()
         && player.isAlive()
         && !player.isPassenger()
         && !player.isInWaterOrBubble()
         && !player.isInLava()) {
         double groundedMultiplier = ClientWindState.entityWindPlayerGroundedMultiplier();
         double airborneMultiplier = ClientWindState.entityWindPlayerMultiplier();
         if (!(groundedMultiplier <= 0.0) || !(airborneMultiplier <= 0.0)) {
            double weatherMultiplier = ClientWindState.entityWindWeatherMultiplier(player.level());
            if (!(weatherMultiplier <= 0.0)) {
               boolean checkShelter = ClientWindState.entityWindCheckShelter();
               if (!checkShelter || player.level().canSeeSky(player.blockPosition().above())) {
                  apply(
                     player,
                     checkShelter ? ClientWindState.localWindX() : ClientWindState.altitudeWindX(),
                     checkShelter ? ClientWindState.localWindZ() : ClientWindState.altitudeWindZ(),
                     groundedMultiplier * weatherMultiplier,
                     airborneMultiplier * weatherMultiplier,
                     0.012,
                     0.24,
                     0.12
                  );
               }
            }
         }
      }
   }

   private static void apply(
      Entity entity,
      double windX,
      double windZ,
      double groundedMultiplier,
      double airborneMultiplier,
      double baseImpulse,
      double maxDownwind,
      double groundFactor
   ) {
      double strength = Math.hypot(windX, windZ);
      if (!(strength <= 0.015)) {
         double unitX = windX / strength;
         double unitZ = windZ / strength;
         Vec3 motion = entity.getDeltaMovement();
         double alongWind = motion.x * unitX + motion.z * unitZ;
         boolean grounded = entity.onGround();
         if (!(entity instanceof Projectile) || !grounded) {
            double multiplier = grounded ? groundedMultiplier : airborneMultiplier;
            if (!(multiplier <= 0.0)) {
               double airFactor = grounded ? groundFactor : 1.0;
               double desired = Math.min(maxDownwind * 2.0, maxDownwind * strength * multiplier) * airFactor;
               double impulse = baseImpulse * strength * multiplier * airFactor;
               impulse = Math.min(impulse, Math.max(0.0, desired - alongWind));
               if (!(impulse <= 1.0E-5)) {
                  entity.setDeltaMovement(motion.add(unitX * impulse, 0.0, unitZ * impulse));
                  entity.hasImpulse = true;
               }
            }
         }
      }
   }
}

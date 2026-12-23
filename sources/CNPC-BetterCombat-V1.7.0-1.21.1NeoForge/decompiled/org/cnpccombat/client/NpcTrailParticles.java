package org.cnpccombat.client;

import java.util.List;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.api.WeaponAttributes.Attack;
import net.bettercombat.api.fx.ConditionalTrailAppearance;
import net.bettercombat.api.fx.ParticlePlacement;
import net.bettercombat.api.fx.TrailAppearance;
import net.bettercombat.client.particle.TrailParticles;
import net.bettercombat.client.particle.TrailParticles.Entry;
import net.bettercombat.client.particle.TrailParticles.LayeredParticle;
import net.bettercombat.config.TrailConfig;
import net.bettercombat.logic.WeaponRegistry;
import net.bettercombat.particle.SlashParticleEffect;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.cnpccombat.api.NpcAnimationAccess;
import org.cnpccombat.logic.NpcCombatMath;
import org.jetbrains.annotations.Nullable;

public final class NpcTrailParticles {
   private NpcTrailParticles() {
   }

   public static void schedule(Mob npc, boolean offHand, String animationId, float length, float damageUpswing) {
      if (isShowingWeaponTrails()) {
         ItemStack stack = offHand ? npc.getOffhandItem() : npc.getMainHandItem();
         WeaponAttributes attributes = WeaponRegistry.getAttributes(stack);
         Attack match = matchAttack(attributes, animationId);
         if (attributes != null || match != null) {
            List<ParticlePlacement> placements = placements(match, animationId);
            if (!placements.isEmpty()) {
               TrailAppearance appearance = appearance(attributes, stack);
               if (appearance != null) {
                  float weaponRange = match != null ? (float)NpcCombatMath.attackRange(attributes, match) : 2.5F;
                  int delay = Math.max(1, Math.round(length * Math.max(0.01F, damageUpswing)));
                  ((NpcAnimationAccess)npc).cnpc$playAttackParticles(offHand, weaponRange, delay, placements, appearance);
               }
            }
         }
      }
   }

   public static void spawn(Mob entity, boolean isOffhand, float weaponRange, List<ParticlePlacement> settingsList, TrailAppearance appearance) {
      if (settingsList != null && !settingsList.isEmpty() && appearance != null) {
         boolean isLeftHanded = entity.isLeftHanded();
         boolean mirror = isOffhand;
         if (isLeftHanded) {
            mirror = !mirror;
         }

         weaponRange += 0.25F;

         for (ParticlePlacement settings : settingsList) {
            List<Entry> trails = (List<Entry>)TrailParticles.ENTRIES.get(settings.particle_type());
            if (trails != null) {
               float offhandRoll = mirror ? 180.0F : 0.0F;
               float offhandFlip = mirror ? -1.0F : 1.0F;
               float yaw = entity.getYRot();
               float pitch = entity.getXRot();
               Vec3 right = Vec3.directionFromRotation(0.0F, yaw + 90.0F).normalize();
               Vec3 forward = Vec3.directionFromRotation(pitch, yaw).normalize();
               double baseY = entity.getEyeY() - 0.25 + settings.y_addition();
               Vec3 finalPosition = new Vec3(entity.getX(), baseY, entity.getZ())
                  .add(forward.scale(settings.z_addition()))
                  .add(right.scale(settings.x_addition() * offhandFlip));
               Vec3 stabFinalPosition = finalPosition.add(forward.scale(weaponRange - 1.5));

               for (Entry trail : trails) {
                  Vec3 usePosition = trail.stabPosition() ? stabFinalPosition : finalPosition;

                  for (LayeredParticle layeredParticle : trail.particles()) {
                     if (appearance.primary != null) {
                        entity.level()
                           .addParticle(
                              new SlashParticleEffect(
                                 layeredParticle.bottom(),
                                 weaponRange,
                                 pitch + settings.pitch_addition(),
                                 yaw,
                                 settings.local_yaw() * offhandFlip,
                                 (settings.roll_set() + trail.rollOffset() + offhandRoll) * offhandFlip,
                                 appearance.primary.glows(),
                                 appearance.primary.color_rgba()
                              ),
                              usePosition.x,
                              usePosition.y,
                              usePosition.z,
                              0.0,
                              0.0,
                              0.0
                           );
                     }

                     if (appearance.secondary != null) {
                        entity.level()
                           .addParticle(
                              new SlashParticleEffect(
                                 layeredParticle.top(),
                                 weaponRange,
                                 pitch + settings.pitch_addition(),
                                 yaw,
                                 settings.local_yaw() * offhandFlip,
                                 (settings.roll_set() + trail.rollOffset() + offhandRoll) * offhandFlip,
                                 appearance.secondary.glows(),
                                 appearance.secondary.color_rgba()
                              ),
                              usePosition.x,
                              usePosition.y,
                              usePosition.z,
                              0.0,
                              0.0,
                              0.0
                           );
                     }
                  }
               }
            }
         }
      }
   }

   @Nullable
   private static Attack matchAttack(@Nullable WeaponAttributes attributes, String animationId) {
      if (attributes == null) {
         return null;
      }

      for (Attack attack : attributes.attacks()) {
         if (animationId.equals(attack.animation())) {
            return attack;
         }
      }

      return null;
   }

   private static List<ParticlePlacement> placements(@Nullable Attack match, String animationId) {
      if (match != null && !match.trailParticles().isEmpty()) {
         return match.trailParticles();
      }

      TrailConfig config = trailConfig();
      if (config != null && config.animation_based != null) {
         List<ParticlePlacement> specific = (List<ParticlePlacement>)config.animation_based.get(animationId);
         if (specific != null) {
            return specific;
         }
      }

      return List.of();
   }

   @Nullable
   private static TrailAppearance appearance(@Nullable WeaponAttributes attributes, ItemStack stack) {
      TrailConfig config = trailConfig();
      if (config != null && config.trail_appearance != null) {
         ConditionalTrailAppearance defaults = config.trail_appearance;
         return attributes != null && attributes.trailAppearance() != null
            ? defaults.merge(attributes.trailAppearance()).resolve(stack)
            : defaults.resolve(stack);
      } else {
         return TrailAppearance.DEFAULT;
      }
   }

   @Nullable
   private static TrailConfig trailConfig() {
      try {
         Object manager = Class.forName("net.bettercombat.BetterCombatMod").getField("trailConfig").get(null);
         if (manager != null && manager.getClass().getField("value").get(manager) instanceof TrailConfig config) {
            return config;
         }
      } catch (Throwable var3) {
      }

      return null;
   }

   private static boolean isShowingWeaponTrails() {
      try {
         Object config = Class.forName("net.bettercombat.client.BetterCombatClientMod").getField("config").get(null);
         if (config != null && config.getClass().getField("isShowingWeaponTrails").get(config) instanceof Boolean enabled) {
            return enabled;
         }
      } catch (Throwable var3) {
      }

      return true;
   }
}

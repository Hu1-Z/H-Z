package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import com.macatmovie.livingwind.wind.WindMath;
import com.macatmovie.livingwind.wind.WindSnapshot;
import java.lang.reflect.Field;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TreasureBalloonsWindBridge {
   private static final Logger LOG = LoggerFactory.getLogger("LivingWind/TreasureBalloons");
   private static final String BALLOON_CLASS = "net.mcreator.realmrpgballoons.entity.TreasureBalloonEntity";
   private static final double WIND_SPEED_PER_STRENGTH = 0.08;
   private static final double MAX_WIND_SPEED = 0.16;
   private static volatile EntityDataAccessor<?> balloonPopped;
   private static volatile boolean invalidAccessor;

   private TreasureBalloonsWindBridge() {
   }

   public static void afterMovement(Entity entity) {
      if (entity != null
         && "net.mcreator.realmrpgballoons.entity.TreasureBalloonEntity".equals(entity.getClass().getName())
         && !entity.isRemoved()
         && hasBalloon(entity)) {
         float strength;
         float direction;
         double multiplier;
         if (entity.level() instanceof ServerLevel server) {
            if (!(Boolean)WindConfig.TREASURE_BALLOONS_WIND_ENABLED.get() || WindDimensionBlacklist.contains(server)) {
               return;
            }

            multiplier = (Double)WindConfig.TREASURE_BALLOONS_WIND_MULTIPLIER.get();
            if (multiplier <= 0.0) {
               return;
            }

            WindSnapshot wind = WindApi.getAt(server, entity.blockPosition());
            strength = wind.strength();
            direction = wind.directionDegrees();
         } else {
            if (!ClientWindState.treasureBalloonsWindEnabled()) {
               return;
            }

            multiplier = ClientWindState.treasureBalloonsWindMultiplier();
            if (multiplier <= 0.0) {
               return;
            }

            strength = ClientWindState.strengthAtAltitude(entity.blockPosition().getY(), entity.level().dimension() == Level.OVERWORLD);
            direction = ClientWindState.directionDegrees();
         }

         if (Float.isFinite(strength) && Float.isFinite(direction)) {
            double push = Mth.clamp(strength * 0.08 * multiplier, 0.0, 0.16);
            if (push < 1.0E-4) {
               entity.setDeltaMovement(Vec3.ZERO);
               entity.hasImpulse = true;
            } else {
               double x = WindMath.windX((float)push, direction);
               double z = WindMath.windZ((float)push, direction);
               double y = !entity.level().noCollision(entity, entity.getBoundingBox().move(x, 0.0, z)) ? 0.05 : 0.0;
               entity.setDeltaMovement(new Vec3(x, y, z));
               entity.hasImpulse = true;
            }
         }
      }
   }

   private static boolean hasBalloon(Entity entity) {
      if (invalidAccessor) {
         return false;
      }

      EntityDataAccessor<?> accessor = balloonPopped;
      if (accessor == null) {
         synchronized (TreasureBalloonsWindBridge.class) {
            accessor = balloonPopped;
            if (accessor == null) {
               try {
                  Field field = entity.getClass().getField("DATA_BalloonPopped");
                  accessor = (EntityDataAccessor<?>)field.get(null);
                  balloonPopped = accessor;
               } catch (ReflectiveOperationException | ClassCastException error) {
                  invalidAccessor = true;
                  LOG.warn("Treasure Balloons pop-state accessor not found; leaving its flight untouched.", error);
                  return false;
               }
            }
         }
      }

      try {
         return entity.getEntityData().get(accessor) instanceof Integer count && count == 0;
      } catch (RuntimeException error) {
         invalidAccessor = true;
         LOG.warn("Unable to read Treasure Balloons pop-state; leaving its flight untouched.", error);
         return false;
      }
   }
}

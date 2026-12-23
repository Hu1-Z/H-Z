package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.WindSnapshot;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class IcyHorseGliderWindCompat {
   private static final double ACCELERATION_PER_WIND = 0.006;
   private static final double MAX_ACCELERATION = 0.018;
   private static boolean initialized;
   private static Class<?> horseDataClass;
   private static Method stabilizerState;

   private IcyHorseGliderWindCompat() {
   }

   public static boolean isGliding(AbstractHorse horse) {
      if (!initialized) {
         initialize();
      }

      if (horseDataClass != null && horseDataClass.isInstance(horse)) {
         try {
            return stabilizerState.invoke(horse) instanceof Enum<?> active ? "OPEN".equals(active.name()) || "HALF_OPEN".equals(active.name()) : false;
         } catch (ReflectiveOperationException | LinkageError e) {
            stabilizerState = null;
            horseDataClass = null;
            return false;
         }
      } else {
         return false;
      }
   }

   private static void initialize() {
      initialized = true;

      try {
         Class<?> data = Class.forName("icy.betterhorses.net.IHorseData", false, IcyHorseGliderWindCompat.class.getClassLoader());
         Method method = data.getMethod("bh_getStabilizerState");
         horseDataClass = data;
         stabilizerState = method;
      } catch (ReflectiveOperationException | LinkageError var2) {
      }
   }

   public static boolean enabledOnServer() {
      return (Boolean)WindConfig.GLIDER_WIND_ENABLED.get() && (Double)WindConfig.GLIDER_WIND_INFLUENCE.get() > 0.0;
   }

   public static boolean handlesMobWind(AbstractHorse horse) {
      return enabledOnServer() && isGliding(horse);
   }

   public static void tick(AbstractHorse horse) {
      if (horse.isAlive() && !horse.onGround() && !horse.isPassenger() && !horse.isInWaterOrBubble() && !horse.isInLava() && isGliding(horse)) {
         boolean serverSide = horse.level() instanceof ServerLevel;
         boolean riddenByPlayer = horse.getControllingPassenger() instanceof Player;
         if (shouldSimulateHere(serverSide, riddenByPlayer, horse.isControlledByLocalInstance())) {
            double windX;
            double windZ;
            double influence;
            if (horse.level() instanceof ServerLevel level) {
               if (!enabledOnServer() || !level.canSeeSky(horse.blockPosition().above())) {
                  return;
               }

               WindSnapshot wind = WindApi.getAt(level, horse.blockPosition().above());
               windX = wind.windX();
               windZ = wind.windZ();
               influence = (Double)WindConfig.GLIDER_WIND_INFLUENCE.get();
            } else {
               if (!ClientWindState.gliderWindEnabled() || !horse.level().canSeeSky(horse.blockPosition().above())) {
                  return;
               }

               windX = ClientWindState.windXAt(horse.getX(), horse.getY(), horse.getZ());
               windZ = ClientWindState.windZAt(horse.getX(), horse.getY(), horse.getZ());
               influence = ClientWindState.gliderWindInfluence();
            }

            if (!(influence <= 0.0) && Double.isFinite(windX) && Double.isFinite(windZ)) {
               double accelX = windX * influence * 0.006;
               double accelZ = windZ * influence * 0.006;
               double accelLength = Math.hypot(accelX, accelZ);
               if (!(accelLength < 1.0E-5)) {
                  if (accelLength > 0.018) {
                     accelX *= 0.018 / accelLength;
                     accelZ *= 0.018 / accelLength;
                  }

                  Vec3 movement = horse.getDeltaMovement();
                  horse.setDeltaMovement(movement.x + accelX, movement.y, movement.z + accelZ);
               }
            }
         }
      }
   }

   static boolean shouldSimulateHere(boolean serverSide, boolean riddenByPlayer, boolean locallyControlled) {
      return riddenByPlayer ? !serverSide && locallyControlled : serverSide;
   }
}

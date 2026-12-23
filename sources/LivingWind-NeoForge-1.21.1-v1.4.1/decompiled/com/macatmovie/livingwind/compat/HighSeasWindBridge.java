package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import com.macatmovie.livingwind.wind.WindSnapshot;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HighSeasWindBridge {
   private static final Logger LOG = LoggerFactory.getLogger("LivingWind/HighSeas");
   private static volatile MethodHandle constructor;
   private static volatile boolean unavailable;
   private static boolean firstSuccess;
   private static ServerLevel cachedLevel;
   private static long cachedTick = Long.MIN_VALUE;
   private static WindSnapshot cachedWind;

   private HighSeasWindBridge() {
   }

   public static Object override(Level level, double x, double y, double z) {
      if (level != null && !unavailable) {
         float strength;
         float direction;
         double altitude;
         if (level instanceof ServerLevel server) {
            if (!(Boolean)WindConfig.HIGH_SEAS_WIND_ENABLED.get()) {
               return null;
            }

            long tick = server.getGameTime();
            if (cachedLevel != server || cachedTick != tick || cachedWind == null) {
               cachedWind = WindApi.get(server);
               cachedLevel = server;
               cachedTick = tick;
            }

            strength = cachedWind.strength();
            direction = cachedWind.directionDegrees();
            altitude = WindApi.altitudeMultiplier(server, (int)Math.floor(y));
         } else {
            if (!level.isClientSide()) {
               return null;
            }

            if (!ClientWindState.highSeasWindEnabled()) {
               return null;
            }

            strength = ClientWindState.strength();
            direction = ClientWindState.directionDegrees();
            altitude = strength == 0.0F ? 1.0 : ClientWindState.strengthAtAltitude((int)Math.floor(y), level.dimension() == Level.OVERWORLD) / strength;
         }

         if (Float.isFinite(strength) && Float.isFinite(direction) && Double.isFinite(altitude)) {
            double s = Math.max(0.0, strength * altitude);
            Vec3 velocity = new Vec3(WindMath.windX((float)s, direction), 0.0, WindMath.windZ((float)s, direction));

            try {
               MethodHandle factory = getFactory();
               if (factory == null) {
                  return null;
               }

               Object result = (Object)factory.invokeExact((Vec3)velocity, (double)1.0, (double)1.0, (double)altitude, (double)1.0, (double)1.0);
               if (!firstSuccess) {
                  firstSuccess = true;
                  LOG.info("Create: High Seas wind queries now use Living Wind. Ships, sail physics, vane and sail visuals share a single wind source.");
               }

               return result;
            } catch (Throwable error) {
               unavailable = true;
               LOG.warn("Failed to construct the installed High Seas wind result; falling back to High Seas wind.", error);
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static MethodHandle getFactory() {
      MethodHandle result = constructor;
      if (result == null && !unavailable) {
         synchronized (HighSeasWindBridge.class) {
            if (constructor == null && !unavailable) {
               MethodHandle var10000;
               try {
                  Class<?> type = Class.forName("com.maxenonyme.highseas.wind.WindSample");
                  constructor = MethodHandles.publicLookup()
                     .findConstructor(type, MethodType.methodType(void.class, Vec3.class, double.class, double.class, double.class, double.class, double.class))
                     .asType(MethodType.methodType(Object.class, Vec3.class, double.class, double.class, double.class, double.class, double.class));
                  var10000 = constructor;
               } catch (ReflectiveOperationException | LinkageError e) {
                  unavailable = true;
                  LOG.warn("Create: High Seas changed its wind API; leaving its original wind provider active.", e);
                  return null;
               }

               return var10000;
            } else {
               return constructor;
            }
         }
      } else {
         return result;
      }
   }
}

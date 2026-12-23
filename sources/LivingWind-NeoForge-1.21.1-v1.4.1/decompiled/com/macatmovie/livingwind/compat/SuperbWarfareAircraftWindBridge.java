package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import com.macatmovie.livingwind.wind.WindSnapshot;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class SuperbWarfareAircraftWindBridge {
   private static final String VEHICLE_CLASS = "com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity";
   private static final double ACCELERATION_PER_STRENGTH = 0.0045;
   private static final double MAX_ACCELERATION_PER_TICK = 0.025;
   private static volatile Method vehicleTypeGetter;
   private static volatile boolean missingVehicleTypeGetter;

   private SuperbWarfareAircraftWindBridge() {
   }

   public static boolean isAirplane(Entity vehicle) {
      if (vehicle != null && !missingVehicleTypeGetter) {
         try {
            Method getter = vehicleTypeGetter;
            if (getter == null) {
               synchronized (SuperbWarfareAircraftWindBridge.class) {
                  getter = vehicleTypeGetter;
                  if (getter == null) {
                     getter = Class.forName("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity", false, vehicle.getClass().getClassLoader())
                        .getMethod("getVehicleType");
                     vehicleTypeGetter = getter;
                  }
               }
            }

            return getter.invoke(vehicle) instanceof Enum<?> enumType && enumType.name().equals("AIRPLANE");
         } catch (ReflectiveOperationException | LinkageError error) {
            missingVehicleTypeGetter = true;
            return false;
         }
      } else {
         return false;
      }
   }

   public static void afterTravel(Entity vehicle, boolean enabled, double multiplier) {
      if (enabled
         && !(multiplier <= 0.0)
         && vehicle != null
         && !vehicle.isRemoved()
         && !vehicle.onGround()
         && !vehicle.isInWater()
         && !vehicle.isInLava()
         && vehicle.level() instanceof ServerLevel server
         && !WindDimensionBlacklist.contains(server)) {
         WindSnapshot wind = WindApi.getAt(server, vehicle.blockPosition());
         Vec3 drift = acceleration(wind.windX(), wind.windZ(), multiplier);
         if (drift != Vec3.ZERO) {
            vehicle.setDeltaMovement(vehicle.getDeltaMovement().add(drift));
            vehicle.hasImpulse = true;
         }
      }
   }

   static Vec3 acceleration(double windX, double windZ, double multiplier) {
      if (Double.isFinite(windX) && Double.isFinite(windZ) && Double.isFinite(multiplier) && !(multiplier <= 0.0)) {
         double x = windX * 0.0045 * multiplier;
         double z = windZ * 0.0045 * multiplier;
         double magnitude = Math.hypot(x, z);
         if (Double.isFinite(magnitude) && !(magnitude < 1.0E-7)) {
            if (magnitude > 0.025) {
               double factor = 0.025 / magnitude;
               x *= factor;
               z *= factor;
            }

            return new Vec3(x, 0.0, z);
         } else {
            return Vec3.ZERO;
         }
      } else {
         return Vec3.ZERO;
      }
   }
}

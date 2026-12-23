package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import com.macatmovie.livingwind.wind.WindSnapshot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class TumbleweedWindBridge {
   private static final double SPEED_AT_STRENGTH_ONE = 0.088;
   private static final double MAX_SPEED = 0.55;

   private TumbleweedWindBridge() {
   }

   public static boolean allowed(Entity tumbleweed) {
      return tumbleweed != null && tumbleweed.level() instanceof ServerLevel server && !tumbleweed.isRemoved() && !WindDimensionBlacklist.contains(server);
   }

   public static Vec3 velocity(Entity tumbleweed, double originalVariation, double multiplier) {
      if (tumbleweed.level() instanceof ServerLevel level) {
         WindSnapshot wind = WindApi.getAt(level, tumbleweed.blockPosition());
         return fromWind(wind.windX(), wind.windZ(), originalVariation, multiplier);
      } else {
         return Vec3.ZERO;
      }
   }

   public static Vec3 fromWind(double x, double z, double originalVariation, double multiplier) {
      double strength = Math.hypot(x, z);
      if (Double.isFinite(strength) && !(strength < 1.0E-5) && Double.isFinite(multiplier) && !(multiplier <= 0.0)) {
         double variation = Double.isFinite(originalVariation) ? Math.max(0.9, Math.min(1.1, originalVariation)) : 1.0;
         double speed = Math.min(0.55, 0.088 * strength * strength * multiplier * variation);
         return new Vec3(x / strength * speed, 0.0, z / strength * speed);
      } else {
         return Vec3.ZERO;
      }
   }
}

package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import com.macatmovie.livingwind.wind.WindSnapshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public final class DelightOfFlightBalloonWindBridge {
   private static final int RISE_START_TICK = 10;
   private static final double DRIFT_PER_STRENGTH = 0.075;
   private static final double MAX_DRIFT_PER_TICK = 0.18;

   private DelightOfFlightBalloonWindBridge() {
   }

   public static void afterBalloonTick(Entity balloon, boolean enabled, double multiplier) {
      if (enabled
         && !(multiplier <= 0.0)
         && balloon != null
         && !balloon.isRemoved()
         && balloon.tickCount > 10
         && balloon.level() instanceof ServerLevel server
         && !WindDimensionBlacklist.contains(server)) {
         WindSnapshot wind = WindApi.getAt(server, balloon.blockPosition());
         double driftX = wind.windX() * 0.075 * multiplier;
         double driftZ = wind.windZ() * 0.075 * multiplier;
         if (Double.isFinite(driftX) && Double.isFinite(driftZ)) {
            double speed = Math.hypot(driftX, driftZ);
            if (!(speed < 1.0E-4)) {
               if (speed > 0.18) {
                  double factor = 0.18 / speed;
                  driftX *= factor;
                  driftZ *= factor;
               }

               AABB nextBounds = balloon.getBoundingBox().move(driftX, 0.0, driftZ);
               if (server.noCollision(balloon, nextBounds)) {
                  double nextX = balloon.getX() + driftX;
                  double nextZ = balloon.getZ() + driftZ;
                  if (server.getWorldBorder().isWithinBounds(BlockPos.containing(nextX, balloon.getY(), nextZ))) {
                     balloon.setPos(nextX, balloon.getY(), nextZ);
                  }
               }
            }
         }
      }
   }
}

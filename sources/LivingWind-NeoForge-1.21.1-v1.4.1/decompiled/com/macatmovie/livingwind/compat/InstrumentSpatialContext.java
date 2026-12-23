package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class InstrumentSpatialContext {
   private static volatile InstrumentSpatialContext.Resolver client = (level, position, partial) -> InstrumentSpatialContext.Frame.stationary(position);
   private static volatile InstrumentSpatialContext.Resolver server = (level, position, partial) -> InstrumentSpatialContext.Frame.stationary(position);

   private InstrumentSpatialContext() {
   }

   public static void setClientResolver(InstrumentSpatialContext.Resolver resolver) {
      client = resolver;
   }

   public static void setServerResolver(InstrumentSpatialContext.Resolver resolver) {
      server = resolver;
   }

   public static InstrumentSpatialContext.Frame at(Level level, BlockPos position, float partialTick) {
      return (level.isClientSide ? client : server).resolve(level, position, partialTick);
   }

   public record Frame(BlockPos worldPosition, boolean moving, double rightX, double rightZ, double forwardX, double forwardZ) {
      public static InstrumentSpatialContext.Frame stationary(BlockPos position) {
         return new InstrumentSpatialContext.Frame(position, false, 1.0, 0.0, 0.0, 1.0);
      }

      public float localBearing(float worldBearing) {
         if (!this.moving) {
            return WindMath.normalizeDegrees(worldBearing);
         }

         double dx = WindMath.windX(1.0F, worldBearing);
         double dz = WindMath.windZ(1.0F, worldBearing);
         double localX = dx * this.rightX + dz * this.rightZ;
         double localZ = dx * this.forwardX + dz * this.forwardZ;
         return localX * localX + localZ * localZ < 1.0E-7
            ? WindMath.normalizeDegrees(worldBearing)
            : WindMath.normalizeDegrees((float)Math.toDegrees(Math.atan2(-localX, localZ)));
      }
   }

   @FunctionalInterface
   public interface Resolver {
      InstrumentSpatialContext.Frame resolve(Level var1, BlockPos var2, float var3);
   }
}

package com.tacz.guns.util.block;

import com.tacz.guns.compat.sable.BulletRayTraceContext;
import com.tacz.guns.compat.sable.SableCompat;
import com.tacz.guns.config.util.AmmoBlockConfigRead;
import com.tacz.guns.init.ModBlocks;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockRayTrace {
   private static final Predicate<BlockState> IGNORES = input -> input != null && input.is(ModBlocks.BULLET_IGNORE_BLOCKS);

   public static BlockHitResult rayTraceBlocks(Level level, ClipContext context) {
      return SableCompat.isEnabled()
         ? BulletRayTraceContext.trace(BlockRayTrace::canPassThrough, () -> SableCompat.clip(level, context))
         : performRayTrace(context, (rayTraceContext, blockPos) -> {
            BlockState blockState = level.getBlockState(blockPos);
            if (AmmoBlockConfigRead.canPassThrough(blockState)) {
               return null;
            } else {
               return IGNORES.test(blockState) ? null : getBlockHitResult(level, rayTraceContext, blockPos, blockState);
            }
         }, rayTraceContext -> {
            Vec3 vec3 = rayTraceContext.getFrom().subtract(rayTraceContext.getTo());
            return BlockHitResult.miss(rayTraceContext.getTo(), Direction.getNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing(rayTraceContext.getTo()));
         });
   }

   private static boolean canPassThrough(BlockState state) {
      return AmmoBlockConfigRead.canPassThrough(state) || IGNORES.test(state);
   }

   @Nullable
   private static BlockHitResult getBlockHitResult(Level level, ClipContext rayTraceContext, BlockPos blockPos, BlockState blockState) {
      FluidState fluidState = level.getFluidState(blockPos);
      Vec3 startVec = rayTraceContext.getFrom();
      Vec3 endVec = rayTraceContext.getTo();
      VoxelShape blockShape = rayTraceContext.getBlockShape(blockState, level, blockPos);
      BlockHitResult blockResult = level.clipWithInteractionOverride(startVec, endVec, blockPos, blockShape, blockState);
      VoxelShape fluidShape = rayTraceContext.getFluidShape(fluidState, level, blockPos);
      BlockHitResult fluidResult = fluidShape.clip(startVec, endVec, blockPos);
      double blockDistance = blockResult == null ? Double.MAX_VALUE : rayTraceContext.getFrom().distanceToSqr(blockResult.getLocation());
      double fluidDistance = fluidResult == null ? Double.MAX_VALUE : rayTraceContext.getFrom().distanceToSqr(fluidResult.getLocation());
      return blockDistance <= fluidDistance ? blockResult : fluidResult;
   }

   private static <T> T performRayTrace(ClipContext context, BiFunction<ClipContext, BlockPos, T> hitFunction, Function<ClipContext, T> missFactory) {
      Vec3 startVec = context.getFrom();
      Vec3 endVec = context.getTo();
      if (!startVec.equals(endVec)) {
         double startX = Mth.lerp(-1.0E-7, endVec.x, startVec.x);
         double startY = Mth.lerp(-1.0E-7, endVec.y, startVec.y);
         double startZ = Mth.lerp(-1.0E-7, endVec.z, startVec.z);
         double endX = Mth.lerp(-1.0E-7, startVec.x, endVec.x);
         double endY = Mth.lerp(-1.0E-7, startVec.y, endVec.y);
         double endZ = Mth.lerp(-1.0E-7, startVec.z, endVec.z);
         int blockX = Mth.floor(endX);
         int blockY = Mth.floor(endY);
         int blockZ = Mth.floor(endZ);
         MutableBlockPos mutablePos = new MutableBlockPos(blockX, blockY, blockZ);
         T t = hitFunction.apply(context, mutablePos);
         if (t != null) {
            return t;
         }

         double deltaX = startX - endX;
         double deltaY = startY - endY;
         double deltaZ = startZ - endZ;
         int signX = Mth.sign(deltaX);
         int signY = Mth.sign(deltaY);
         int signZ = Mth.sign(deltaZ);
         double d9 = signX == 0 ? Double.MAX_VALUE : signX / deltaX;
         double d10 = signY == 0 ? Double.MAX_VALUE : signY / deltaY;
         double d11 = signZ == 0 ? Double.MAX_VALUE : signZ / deltaZ;
         double d12 = d9 * (signX > 0 ? 1.0 - Mth.frac(endX) : Mth.frac(endX));
         double d13 = d10 * (signY > 0 ? 1.0 - Mth.frac(endY) : Mth.frac(endY));
         double d14 = d11 * (signZ > 0 ? 1.0 - Mth.frac(endZ) : Mth.frac(endZ));

         while (d12 <= 1.0 || d13 <= 1.0 || d14 <= 1.0) {
            if (d12 < d13) {
               if (d12 < d14) {
                  blockX += signX;
                  d12 += d9;
               } else {
                  blockZ += signZ;
                  d14 += d11;
               }
            } else if (d13 < d14) {
               blockY += signY;
               d13 += d10;
            } else {
               blockZ += signZ;
               d14 += d11;
            }

            T t1 = hitFunction.apply(context, mutablePos.set(blockX, blockY, blockZ));
            if (t1 != null) {
               return t1;
            }
         }
      }

      return missFactory.apply(context);
   }
}

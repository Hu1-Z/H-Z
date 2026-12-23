package com.concorddeco.block;

import com.concorddeco.block.entity.PeriscopeBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class Periscope {
   public static final int MAX_SEGMENTS = 6;

   private Periscope() {
   }

   public static boolean isPart(BlockState state, PeriscopePartBlock.Part part) {
      return state.getBlock() instanceof PeriscopePartBlock block && block.part() == part;
   }

   public static boolean isSegment(BlockState state) {
      return isPart(state, PeriscopePartBlock.Part.TUBE) || state.getBlock() instanceof PeriscopeHoleBlock;
   }

   @Nullable
   public static Periscope.Assembly at(BlockGetter level, BlockPos oculus) {
      if (!isPart(level.getBlockState(oculus), PeriscopePartBlock.Part.OCULUS)) {
         return null;
      }

      BlockPos pos = oculus.above();

      for (int segments = 0; segments <= 6; pos = pos.above()) {
         BlockState state = level.getBlockState(pos);
         if (isPart(state, PeriscopePartBlock.Part.VISOR)) {
            return segments > 0 ? new Periscope.Assembly(oculus.immutable(), pos.immutable(), segments) : null;
         }

         if (!isSegment(state)) {
            return null;
         }

         segments++;
      }

      return null;
   }

   @Nullable
   public static BlockPos oculusBelow(BlockGetter level, BlockPos pos) {
      BlockPos at = pos;

      for (int i = 0; i <= 7; at = at.below()) {
         BlockState state = level.getBlockState(at);
         if (isPart(state, PeriscopePartBlock.Part.OCULUS)) {
            return at.immutable();
         }

         if (i > 0 && !isSegment(state) || i == 0 && !isSegment(state) && !isPart(state, PeriscopePartBlock.Part.VISOR)) {
            return null;
         }

         i++;
      }

      return null;
   }

   @Nullable
   public static Periscope.Assembly containing(BlockGetter level, BlockPos pos) {
      BlockPos oculus = oculusBelow(level, pos);
      Periscope.Assembly assembly = oculus == null ? null : at(level, oculus);
      return assembly != null && assembly.contains(pos) ? assembly : null;
   }

   public static void brokenAt(Level level, BlockPos pos) {
      if (!level.isClientSide) {
         BlockState below = level.getBlockState(pos.below());
         BlockPos oculus = !isSegment(below) && !isPart(below, PeriscopePartBlock.Part.OCULUS) ? null : oculusBelow(level, pos.below());
         if (oculus != null && level.getBlockEntity(oculus) instanceof PeriscopeBlockEntity eyepiece) {
            eyepiece.reset();
         }
      }
   }

   public record Assembly(BlockPos oculus, BlockPos visor, int segments) {
      public boolean contains(BlockPos pos) {
         return pos.getX() == this.oculus.getX() && pos.getZ() == this.oculus.getZ() && pos.getY() >= this.oculus.getY() && pos.getY() <= this.visor.getY();
      }
   }
}

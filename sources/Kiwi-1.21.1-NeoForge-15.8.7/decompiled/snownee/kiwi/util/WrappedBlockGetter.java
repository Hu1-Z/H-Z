package snownee.kiwi.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

public abstract class WrappedBlockGetter implements BlockAndTintGetter {
   protected BlockAndTintGetter delegate;

   public void setLevel(BlockAndTintGetter level) {
      this.delegate = level;
   }

   public BlockEntity getBlockEntity(BlockPos pos) {
      return this.delegate.getBlockEntity(pos);
   }

   public BlockState getBlockState(BlockPos p_180495_1_) {
      return this.delegate.getBlockState(p_180495_1_);
   }

   public FluidState getFluidState(BlockPos p_204610_1_) {
      return this.delegate.getFluidState(p_204610_1_);
   }

   public float getShade(Direction p_230487_1_, boolean p_230487_2_) {
      return this.delegate.getShade(p_230487_1_, p_230487_2_);
   }

   public LevelLightEngine getLightEngine() {
      return this.delegate.getLightEngine();
   }

   public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
      return this.delegate.getBlockTint(pos, colorResolver);
   }

   public int getHeight() {
      return this.delegate.getHeight();
   }

   public int getMinBuildHeight() {
      return this.delegate.getMinBuildHeight();
   }
}

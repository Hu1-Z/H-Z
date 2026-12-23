package fr.madu59.fwa.anims;

import fr.madu59.fwa.config.SettingsManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BellAnimation extends Animation {
   private final float hash;
   public final Direction facing;
   public final BellAttachType attachment;

   public BellAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
      this.hash = position.hashCode();
      this.facing = (Direction)this.defaultState.getValue(BlockStateProperties.HORIZONTAL_FACING);
      this.attachment = (BellAttachType)this.defaultState.getValue(BlockStateProperties.BELL_ATTACHMENT);
   }

   @Override
   public double getAnimDuration() {
      return 50.0 / SettingsManager.BELL_SPEED.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.BELL_STATE.getValue();
   }

   @Override
   public boolean hideOriginalBlock() {
      return false;
   }

   @Override
   public boolean hideOriginalBlockEntity() {
      return false;
   }

   @Override
   public boolean hasInfiniteAnimation() {
      return SettingsManager.BELL_INFINITE.getValue();
   }

   @Override
   public double getLifeSpan() {
      return !this.hasInfiniteAnimation() ? this.getAnimDuration() : Double.MAX_VALUE;
   }

   public float animateIdle(float time) {
      float uniqueOffset = this.hash % 100.0F;
      time += uniqueOffset;
      float slowWave = (float)Math.sin(time * 0.1F) * 0.05F;
      float fastWave = (float)Math.sin(time * 0.25F) * 0.02F;
      return (slowWave + fastWave) / 2.0F * Math.clamp(time - (float)this.getAnimDuration(), 0.0F, 5.0F) / 5.0F;
   }

   public float animatePlacement(double nowTick) {
      double progress = this.getProgress(nowTick);
      return (float)Math.sin(progress * this.getAnimDuration() / 3.1415927) / (float)(4.0 + progress * this.getAnimDuration() / 3.0);
   }
}

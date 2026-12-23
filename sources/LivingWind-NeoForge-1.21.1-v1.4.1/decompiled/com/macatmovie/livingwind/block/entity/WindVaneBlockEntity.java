package com.macatmovie.livingwind.block.entity;

import com.macatmovie.livingwind.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class WindVaneBlockEntity extends BlockEntity {
   private float rotationDegrees;
   private float rotationVelocity;
   private double lastRenderTick = Double.NaN;
   private boolean initialized;
   private float lastSubLevelReference;
   private boolean subLevelReferenceValid;

   public WindVaneBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)ModBlockEntities.WIND_VANE.get(), pos, state);
   }

   public float getRotationDegrees() {
      return this.rotationDegrees;
   }

   public float getRotationVelocity() {
      return this.rotationVelocity;
   }

   public void setRotationVelocity(float value) {
      this.rotationVelocity = value;
   }

   public void setRotationDegrees(float angle) {
      this.rotationDegrees = angle;
   }

   public double getLastRenderTick() {
      return this.lastRenderTick;
   }

   public void setLastRenderTick(double tick) {
      this.lastRenderTick = tick;
   }

   public float getLastSubLevelReference() {
      return this.lastSubLevelReference;
   }

   public boolean hasSubLevelReference() {
      return this.subLevelReferenceValid;
   }

   public void recordSubLevelReference(float reference) {
      this.lastSubLevelReference = reference;
      this.subLevelReferenceValid = true;
   }

   public void clearSubLevelReference() {
      this.subLevelReferenceValid = false;
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public void setInitialized(boolean value) {
      this.initialized = value;
   }
}

package com.macatmovie.livingwind.block.entity;

import com.macatmovie.livingwind.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class WindmillBlockEntity extends BlockEntity {
   private float yaw;
   private float yawVelocity;
   private float rotorAngle;
   private float rotorSpeed;
   private double lastRenderTick = Double.NaN;
   private boolean initialized;
   private float lastSubLevelReference;
   private boolean subLevelReferenceValid;

   public WindmillBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)ModBlockEntities.WINDMILL.get(), pos, state);
   }

   public float getYaw() {
      return this.yaw;
   }

   public void setYaw(float v) {
      this.yaw = v;
   }

   public float getYawVelocity() {
      return this.yawVelocity;
   }

   public void setYawVelocity(float v) {
      this.yawVelocity = v;
   }

   public float getRotorAngle() {
      return this.rotorAngle;
   }

   public void setRotorAngle(float v) {
      this.rotorAngle = v;
   }

   public float getRotorSpeed() {
      return this.rotorSpeed;
   }

   public void setRotorSpeed(float v) {
      this.rotorSpeed = v;
   }

   public double getLastRenderTick() {
      return this.lastRenderTick;
   }

   public void setLastRenderTick(double v) {
      this.lastRenderTick = v;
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

   public void setInitialized(boolean v) {
      this.initialized = v;
   }
}

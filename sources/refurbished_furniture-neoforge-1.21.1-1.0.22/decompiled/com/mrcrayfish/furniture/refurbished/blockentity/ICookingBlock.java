package com.mrcrayfish.furniture.refurbished.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ICookingBlock {
   BlockEntity getBlockEntity();

   boolean canCook();

   int getTimeToCook();

   default void onStartCooking() {
   }

   default void onStopCooking() {
   }

   void onCompleteCooking();

   default boolean isCooking() {
      BlockEntity entity = this.getBlockEntity();
      BlockPos belowPos = entity.getBlockPos().below();
      Level level = entity.getLevel();
      return level != null && level.getBlockEntity(belowPos) instanceof IHeatingSource source ? source.isProcessing() : false;
   }
}

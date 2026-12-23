package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

public interface ICarryingMovingPiston {
   void supp$setCarriedBlockEntityNbt(@Nullable CompoundTag var1);

   @Nullable
   CompoundTag supp$getCarriedBlockEntityNbt();

   @Nullable
   BlockEntity supp$getOrCreateCachedCarriedBlockEntity();

   void supp$restoreCarriedBe();

   void supp$setMovedFluid(@Nullable FluidState var1);

   void supp$applyMovedFluid();
}

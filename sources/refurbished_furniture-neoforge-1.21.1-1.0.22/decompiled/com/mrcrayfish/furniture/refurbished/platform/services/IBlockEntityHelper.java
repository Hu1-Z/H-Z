package com.mrcrayfish.furniture.refurbished.platform.services;

import com.mrcrayfish.furniture.refurbished.blockentity.FreezerBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.RecycleBinBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.StoveBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public interface IBlockEntityHelper {
   FreezerBlockEntity createFreezerBlockEntity(BlockPos var1, BlockState var2);

   RecycleBinBlockEntity createRecycleBinBlockEntity(BlockPos var1, BlockState var2);

   StoveBlockEntity createStoveBlockEntity(BlockPos var1, BlockState var2);

   default <T extends BaseContainerBlockEntity & WorldlyContainer> void createForgeSidedWrapper(T container, @Nullable Direction side) {
   }

   default void reviveForgeCapabilities(BlockEntity blockEntity) {
   }
}

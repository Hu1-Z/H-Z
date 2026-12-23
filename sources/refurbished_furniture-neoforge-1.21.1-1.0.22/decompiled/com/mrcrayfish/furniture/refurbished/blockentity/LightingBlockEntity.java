package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class LightingBlockEntity extends ElectricityModuleBlockEntity {
   public LightingBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)ModBlockEntities.LIGHTING.get(), pos, state);
   }

   @Override
   public boolean isNodePowered() {
      BlockState state = this.getBlockState();
      return state.hasProperty(BlockStateProperties.POWERED) && (Boolean)state.getValue(BlockStateProperties.POWERED);
   }

   @Override
   public void setNodePowered(boolean powered) {
      BlockState state = this.getBlockState();
      if (state.hasProperty(BlockStateProperties.POWERED)) {
         this.level.setBlock(this.worldPosition, (BlockState)state.setValue(BlockStateProperties.POWERED, powered), 3);
      }
   }
}

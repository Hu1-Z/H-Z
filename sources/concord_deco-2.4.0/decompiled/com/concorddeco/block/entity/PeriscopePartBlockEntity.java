package com.concorddeco.block.entity;

import com.concorddeco.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PeriscopePartBlockEntity extends BlockEntity {
   public PeriscopePartBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.PERISCOPE_PART.get(), pos, state);
   }
}

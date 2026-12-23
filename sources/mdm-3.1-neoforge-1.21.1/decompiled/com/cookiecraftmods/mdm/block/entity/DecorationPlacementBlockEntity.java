package com.cookiecraftmods.mdm.block.entity;

import com.cookiecraftmods.mdm.init.MdmModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class DecorationPlacementBlockEntity extends BlockEntity {
   public DecorationPlacementBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)MdmModBlockEntities.DECORATION_PLACEMENT.get(), pos, state);
   }
}

package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class BouncingBettyBlockEntity extends MineBlockEntity {
   public BouncingBettyBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.ABSTRACT_BLOCK_ENTITY.get(), pos, state);
   }
}

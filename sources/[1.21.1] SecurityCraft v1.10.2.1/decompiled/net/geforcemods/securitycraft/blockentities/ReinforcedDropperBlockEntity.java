package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedDropperBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ReinforcedDropperBlockEntity extends ReinforcedDispenserBlockEntity {
   public ReinforcedDropperBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.REINFORCED_DROPPER_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable(((ReinforcedDropperBlock)SCContent.REINFORCED_DROPPER.get()).getDescriptionId());
   }
}

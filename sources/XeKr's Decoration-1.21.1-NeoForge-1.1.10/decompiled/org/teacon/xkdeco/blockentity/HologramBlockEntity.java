package org.teacon.xkdeco.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.teacon.xkdeco.init.XKDecoEntityTypes;

public class HologramBlockEntity extends BlockEntity {
   public HologramBlockEntity(BlockPos pos, BlockState blockState) {
      super((BlockEntityType)XKDecoEntityTypes.HOLOGRAM.get(), pos, blockState);
   }
}

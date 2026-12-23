package org.teacon.xkdeco.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.teacon.xkdeco.init.XKDecoEntityTypes;

public class WardrobeBlockEntity extends BlockEntity {
   public WardrobeBlockEntity(BlockPos pWorldPosition, BlockState pBlockState) {
      super((BlockEntityType)XKDecoEntityTypes.WARDROBE.get(), pWorldPosition, pBlockState);
   }
}

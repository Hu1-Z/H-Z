package com.railwayteam.railways.content.palettes.doors;

import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class PalettesSlidingDoorBlockEntity extends SlidingDoorBlockEntity {
   public PalettesSlidingDoorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }
}

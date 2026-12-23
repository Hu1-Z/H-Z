package com.raiiiden.doomsday_decoration.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public interface PartsBlock {
   IntegerProperty PARTS = IntegerProperty.create("parts", 0, 6);

   static void settle(BlockState state, ServerLevel level, BlockPos pos) {
      int parts = (Integer)state.getValue(PARTS);
      if (parts == 2 || parts == 3) {
         level.setBlock(pos, (BlockState)state.setValue(PARTS, parts == 2 ? 1 : 0), 2);
      }
   }
}

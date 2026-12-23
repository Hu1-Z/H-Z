package com.raiiiden.doomsday_decoration.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class DecoTrapDoorBlock extends TrapDoorBlock {
   private final int light;

   public DecoTrapDoorBlock(Properties props, BlockSetType type, int light) {
      super(type, props);
      this.light = light;
   }

   public int getLightBlock(BlockState state, BlockGetter world, BlockPos pos) {
      return this.light >= 0 ? this.light : super.getLightBlock(state, world, pos);
   }
}

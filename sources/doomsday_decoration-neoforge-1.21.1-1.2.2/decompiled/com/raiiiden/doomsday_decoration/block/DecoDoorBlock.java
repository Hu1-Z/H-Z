package com.raiiiden.doomsday_decoration.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class DecoDoorBlock extends DoorBlock {
   private final int light;

   public DecoDoorBlock(Properties props, BlockSetType type, int light) {
      super(type, props);
      this.light = light;
   }

   public int getLightBlock(BlockState state, BlockGetter world, BlockPos pos) {
      return this.light >= 0 ? this.light : super.getLightBlock(state, world, pos);
   }
}

package com.raiiiden.doomsday_decoration.block;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class DecoStairBlock extends StairBlock {
   public DecoStairBlock(Properties props) {
      super(Blocks.AIR.defaultBlockState(), props);
   }

   public float getExplosionResistance() {
      return 10.0F;
   }

   public boolean isRandomlyTicking(BlockState state) {
      return false;
   }
}

package com.raiiiden.doomsday_decoration.block;

import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class DecoButtonBlock extends ButtonBlock {
   public DecoButtonBlock(Properties props) {
      super(BlockSetType.STONE, 20, props);
   }
}

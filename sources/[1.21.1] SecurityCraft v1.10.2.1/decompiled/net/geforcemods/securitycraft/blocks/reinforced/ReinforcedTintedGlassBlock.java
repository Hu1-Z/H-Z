package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ReinforcedTintedGlassBlock extends ReinforcedGlassBlock {
   public ReinforcedTintedGlassBlock(Properties properties, Block vB) {
      super(properties, vB);
   }

   @Override
   public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return false;
   }

   public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
      return level.getMaxLightLevel();
   }
}

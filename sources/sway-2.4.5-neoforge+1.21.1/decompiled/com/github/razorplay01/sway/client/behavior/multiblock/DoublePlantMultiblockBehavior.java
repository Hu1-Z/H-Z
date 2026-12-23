package com.github.razorplay01.sway.client.behavior.multiblock;

import com.github.razorplay01.sway.api.behavior.contributors.MultiBlockContributor;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class DoublePlantMultiblockBehavior implements MultiBlockContributor {
   public static final DoublePlantMultiblockBehavior INSTANCE = new DoublePlantMultiblockBehavior();

   @Override
   public BlockPos getAnchorPosition(BlockPos currentPos, BlockState state) {
      return state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER
         ? currentPos.below()
         : currentPos;
   }

   @Override
   public Collection<BlockPos> getLinkedBlocks(BlockPos anchorPos, BlockState state, ClientLevel level) {
      return !state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) ? List.of() : List.of(anchorPos.above());
   }
}

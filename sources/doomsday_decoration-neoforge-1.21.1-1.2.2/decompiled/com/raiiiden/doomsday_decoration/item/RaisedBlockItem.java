package com.raiiiden.doomsday_decoration.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class RaisedBlockItem extends BlockItem {
   public RaisedBlockItem(Block block, Properties properties) {
      super(block, properties);
   }

   @Nullable
   public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
      BlockPos raised = context.getClickedPos().above();
      return !context.getLevel().getBlockState(raised).canBeReplaced(context) ? null : BlockPlaceContext.at(context, raised, Direction.UP);
   }
}

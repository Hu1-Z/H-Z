package org.teacon.xkdeco.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class NarrowDoorsBlockItem extends BlockItem {
   public NarrowDoorsBlockItem(Block pBlock, Properties pProperties) {
      super(pBlock, pProperties);
   }

   @Nullable
   public BlockPlaceContext updatePlacementContext(BlockPlaceContext pContext) {
      return BlockPlaceContext.at(pContext, pContext.getClickedPos().above(), pContext.getClickedFace());
   }
}

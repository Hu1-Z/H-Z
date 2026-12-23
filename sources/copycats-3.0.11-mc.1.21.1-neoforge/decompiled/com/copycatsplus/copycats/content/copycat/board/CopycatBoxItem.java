package com.copycatsplus.copycats.content.copycat.board;

import com.copycatsplus.copycats.CCBlocks;
import java.util.Map;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class CopycatBoxItem extends BlockItem {
   public CopycatBoxItem(Properties builder) {
      super((Block)CCBlocks.COPYCAT_BOARD.get(), builder);
   }

   @NotNull
   public String getDescriptionId() {
      return "item.copycats.copycat_box";
   }

   public void registerBlocks(@NotNull Map<Block, Item> map, @NotNull Item self) {
   }

   protected boolean updateCustomBlockEntityTag(@NotNull BlockPos pos, @NotNull Level world, Player player, @NotNull ItemStack stack, @NotNull BlockState state) {
      for (Direction direction : Iterate.directions) {
         state = (BlockState)state.setValue(CopycatBoardBlock.byDirection(direction), true);
      }

      world.setBlockAndUpdate(pos, state);
      return super.updateCustomBlockEntityTag(pos, world, player, stack, state);
   }
}

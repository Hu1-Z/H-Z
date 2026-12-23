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

public class CopycatCatwalkItem extends BlockItem {
   public CopycatCatwalkItem(Properties builder) {
      super((Block)CCBlocks.COPYCAT_BOARD.get(), builder);
   }

   @NotNull
   public String getDescriptionId() {
      return "item.copycats.copycat_catwalk";
   }

   public void registerBlocks(@NotNull Map<Block, Item> map, @NotNull Item self) {
   }

   protected boolean updateCustomBlockEntityTag(@NotNull BlockPos pos, @NotNull Level world, Player player, @NotNull ItemStack stack, @NotNull BlockState state) {
      Direction facing = player == null ? Direction.SOUTH : player.getDirection();

      for (Direction direction : Iterate.horizontalDirections) {
         state = (BlockState)state.setValue(CopycatBoardBlock.byDirection(direction), direction.getAxis() != facing.getAxis());
      }

      state = (BlockState)state.setValue(CopycatBoardBlock.DOWN, true);
      state = (BlockState)state.setValue(CopycatBoardBlock.UP, false);
      world.setBlockAndUpdate(pos, state);
      return super.updateCustomBlockEntityTag(pos, world, player, stack, state);
   }
}

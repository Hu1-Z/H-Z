package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.List;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.storage.loot.LootParams.Builder;

public class AshenBasaltBlock extends Block {
   public AshenBasaltBlock(Properties properties) {
      super(properties);
   }

   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      return direction == Direction.UP && !neighborState.is(ModRegistry.ASH_BLOCK.get())
         ? Blocks.BASALT.defaultBlockState()
         : super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
   }

   public List<ItemStack> getDrops(BlockState state, Builder builder) {
      return Blocks.BASALT.defaultBlockState().getDrops(builder);
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return Blocks.BASALT.getCloneItemStack(level, pos, Blocks.BASALT.defaultBlockState());
   }
}

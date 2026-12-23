package net.mehvahdjukaar.supplementaries.integration;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.block.TomatoBlock;

public abstract class TomatoLoggedBlock extends TomatoBlock {
   protected TomatoLoggedBlock(Properties properties) {
      super(properties);
   }

   public abstract BlockState getInnerState(BlockState var1, LevelAccessor var2, BlockPos var3);

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (!state.canSurvive(level, pos)) {
         level.levelEvent(2001, pos, Block.getId(state));
         Block.dropResources(state, level, pos, null, null, ItemStack.EMPTY);
         level.setBlockAndUpdate(pos, this.getInnerState(state, level, pos));
      }
   }

   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
      super.playerDestroy(level, player, pos, state, blockEntity, tool);
      level.setBlockAndUpdate(pos, this.getInnerState(state, level, pos));
   }

   protected List<ItemStack> getDrops(BlockState state, Builder params) {
      BlockState fdTomato = (BlockState)((Block)CompatObjects.TOMATOES.get()).withPropertiesOf(state).setValue(ROPELOGGED, true);
      return fdTomato.getDrops(params);
   }
}

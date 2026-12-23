package dev.arena;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

final class FlagBlock extends ArenaBlock implements EntityBlock {
   static final IntegerProperty TEAM = IntegerProperty.create("team", 0, 2);

   FlagBlock() {
      super(true);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(TEAM, 0));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> var1) {
      var1.add(new Property[]{TEAM});
   }

   public BlockState getStateForPlacement(BlockPlaceContext var1) {
      Level var2 = var1.getLevel();
      BlockPos var3 = var1.getClickedPos();

      for (int var4 = 1; var4 < 4; var4++) {
         if (var2.isOutsideBuildHeight(var3.above(var4)) || !var2.isEmptyBlock(var3.above(var4))) {
            return null;
         }
      }

      return this.defaultBlockState();
   }

   public BlockEntity newBlockEntity(BlockPos var1, BlockState var2) {
      return new FlagEntity(var1, var2);
   }

   static void setOwner(ServerLevel var0, BlockPos var1, int var2) {
      BlockState var3 = var0.getBlockState(var1);
      if (var3.is((Block)FieldArena.FLAG.get())) {
         BlockState var4 = (BlockState)var3.setValue(TEAM, var2);
         if (var0.getBlockEntity(var1) == null) {
            var0.setBlockEntity(new FlagEntity(var1, var3));
            var0.sendBlockUpdated(var1, var3, var3, 2);
         }

         if (var3 != var4) {
            var0.setBlock(var1, var4, 2);
         }
      }
   }
}

package com.ordana.immersive_weathering.blocks.frosted;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class FrostyGlassBlock extends HalfTransparentBlock implements Frosty {
   public static final MapCodec<FrostyGlassBlock> CODEC = simpleCodec(FrostyGlassBlock::new);

   protected MapCodec<? extends HalfTransparentBlock> codec() {
      return CODEC;
   }

   public FrostyGlassBlock(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(NATURAL, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{NATURAL});
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      this.tryUnFrost(state, level, pos);
   }

   public boolean skipRendering(BlockState blockState, BlockState neighborState, Direction direction) {
      return neighborState.is(Blocks.GLASS) ? true : super.skipRendering(blockState, neighborState, direction);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      InteractionResult success = this.interactWithPlayer(state, level, pos, player, player.getUsedItemHand());
      return success != InteractionResult.PASS ? success : super.useWithoutItem(state, level, pos, player, hit);
   }
}

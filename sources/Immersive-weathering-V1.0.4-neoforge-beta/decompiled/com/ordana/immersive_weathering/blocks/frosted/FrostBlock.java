package com.ordana.immersive_weathering.blocks.frosted;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class FrostBlock extends MultifaceBlock implements Frosty {
   public static final MapCodec<FrostBlock> CODEC = simpleCodec(FrostBlock::new);
   private final MultifaceSpreader spreader = new MultifaceSpreader(this);

   protected MapCodec<? extends MultifaceBlock> codec() {
      return CODEC;
   }

   public FrostBlock(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(NATURAL, false));
   }

   public MultifaceSpreader getSpreader() {
      return this.spreader;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{NATURAL});
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return !context.getItemInHand().is(this.asItem()) || super.canBeReplaced(state, context);
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      this.tryUnFrost(state, level, pos);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      InteractionResult success = this.interactWithPlayer(state, level, pos, player, player.getUsedItemHand());
      return success != InteractionResult.PASS ? success : super.useWithoutItem(state, level, pos, player, hit);
   }
}

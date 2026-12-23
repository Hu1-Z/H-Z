package com.ordana.immersive_weathering.blocks.sandy;

import com.ordana.immersive_weathering.blocks.ModBlockProperties;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.block.ModStairBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class SandyStairsBlock extends ModStairBlock implements Sandy {
   public SandyStairsBlock(Supplier<Block> baseBlock, Properties settings) {
      super(baseBlock, settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(ModBlockProperties.SANDINESS, 0)).setValue(ModBlockProperties.SAND_AGE, 0)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
      super.createBlockStateDefinition(stateManager);
      stateManager.add(new Property[]{ModBlockProperties.SANDINESS, SAND_AGE});
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      this.spawnParticles(state, level, pos, random);
   }

   @Override
   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      Sandy.super.randomTick(state, level, pos, random);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return this.interactWithPlayer(state, level, pos, player, player.getUsedItemHand(), hit)
         ? InteractionResult.SUCCESS
         : super.useWithoutItem(state, level, pos, player, hit);
   }

   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighborPos, boolean isMoving) {
      Sandy.super.neighborChanged(state, level, pos, block, neighborPos, isMoving);
   }
}

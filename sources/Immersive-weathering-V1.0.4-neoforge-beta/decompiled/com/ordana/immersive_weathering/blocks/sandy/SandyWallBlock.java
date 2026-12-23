package com.ordana.immersive_weathering.blocks.sandy;

import com.ordana.immersive_weathering.blocks.ModBlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SandyWallBlock extends WallBlock implements Sandy {
   public SandyWallBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(ModBlockProperties.SANDINESS, 0)).setValue(ModBlockProperties.SAND_AGE, 0)
      );
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return super.getShape(
         (BlockState)((BlockState)state.setValue(ModBlockProperties.SANDINESS, 0)).setValue(ModBlockProperties.SAND_AGE, 0), level, pos, context
      );
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return super.getCollisionShape(
         (BlockState)((BlockState)state.setValue(ModBlockProperties.SANDINESS, 0)).setValue(ModBlockProperties.SAND_AGE, 0), level, pos, context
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

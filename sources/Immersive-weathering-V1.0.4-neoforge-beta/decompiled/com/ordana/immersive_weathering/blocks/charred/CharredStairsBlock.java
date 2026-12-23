package com.ordana.immersive_weathering.blocks.charred;

import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.block.ModStairBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.phys.BlockHitResult;

public class CharredStairsBlock extends ModStairBlock implements Charred {
   public CharredStairsBlock(Supplier<Block> baseBlockState, Properties settings) {
      super(baseBlockState, settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(OVERHANG, 0))
                        .setValue(SMOLDERING, false))
                     .setValue(FACING, Direction.NORTH))
                  .setValue(HALF, Half.BOTTOM))
               .setValue(SHAPE, StairsShape.STRAIGHT))
            .setValue(WATERLOGGED, false)
      );
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (!level.isClientSide) {
         level.scheduleTick(pos, this, 1);
      }
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      super.neighborChanged(state, level, pos, block, fromPos, isMoving);
      this.updateOverhang(state, level, pos);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos blockPos = context.getClickedPos();
      Level level = context.getLevel();
      return (BlockState)super.getStateForPlacement(context).setValue(OVERHANG, this.getOverhang(level, blockPos));
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if ((Integer)state.getValue(OVERHANG) == 2) {
         FallingBlockEntity.fall(level, pos, (BlockState)state.setValue(OVERHANG, 0));
      }
   }

   @Override
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      Charred.super.animateTick(state, level, pos, random);
   }

   @Override
   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      Charred.super.randomTick(state, level, pos, random);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
      super.createBlockStateDefinition(stateManager);
      stateManager.add(new Property[]{SMOLDERING, OVERHANG});
   }

   public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
      this.onEntityStepOn(state, entity);
      super.stepOn(level, pos, state, entity);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      return Charred.super.charredUseWithoutItem(state, level, pos, player, hitResult);
   }

   public void onProjectileHit(Level level, BlockState state, BlockHitResult pHit, Projectile projectile) {
      BlockPos pos = pHit.getBlockPos();
      this.interactWithProjectile(level, state, projectile, pos);
   }

   public void entityInside(BlockState state, Level levelIn, BlockPos pos, Entity entityIn) {
      if (entityIn instanceof Projectile projectile) {
         this.interactWithProjectile(levelIn, state, projectile, pos);
      }
   }
}

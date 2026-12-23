package com.ordana.immersive_weathering.blocks.soil_types;

import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.util.WeatheringHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class RootedGrassBlock extends GrassBlock implements BonemealableBlock {
   public RootedGrassBlock(Properties settings) {
      super(settings);
   }

   public boolean isRandomlyTicking(BlockState state) {
      return true;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      ItemStack stack = player.getItemInHand(player.getUsedItemHand());
      Item item = stack.getItem();
      if (item instanceof ShovelItem && !(Boolean)state.getValue(SNOWY)) {
         level.playSound(player, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
         stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
         if (player instanceof ServerPlayer) {
            level.setBlockAndUpdate(pos, Blocks.DIRT_PATH.defaultBlockState());
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      } else if (item instanceof HoeItem) {
         level.playSound(player, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
         stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
         if (player instanceof ServerPlayer) {
            level.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.withPropertiesOf(state));
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            Block.popResourceFromFace(level, pos, hitResult.getDirection(), Items.HANGING_ROOTS.getDefaultInstance());
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return super.useWithoutItem(state, level, pos, player, hitResult);
      }
   }

   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      boolean space = false;

      for (Direction dir : Direction.values()) {
         BlockState targetState = level.getBlockState(pos.relative(dir));
         if (dir == Direction.UP) {
            if (level.getBlockState(pos.above()).isAir()) {
               space = true;
            }
         } else if (targetState.canBeReplaced() && !targetState.is(Blocks.HANGING_ROOTS) && !targetState.is(ModBlocks.HANGING_ROOTS_WALL.get())) {
            space = true;
         }
      }

      return space;
   }

   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
      return true;
   }

   public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
      WeatheringHelper.growHangingRoots(level, random, pos);
      super.performBonemeal(level, random, pos, state);
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (!canBeGrass(state, level, pos)) {
         level.setBlockAndUpdate(pos, Blocks.ROOTED_DIRT.defaultBlockState());
      } else {
         super.randomTick(state, level, pos, random);
      }
   }
}

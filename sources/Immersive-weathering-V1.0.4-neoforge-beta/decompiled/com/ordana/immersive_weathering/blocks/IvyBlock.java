package com.ordana.immersive_weathering.blocks;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class IvyBlock extends MultifaceBlock implements BonemealableBlock {
   public static final MapCodec<IvyBlock> CODEC = simpleCodec(IvyBlock::new);
   public static final IntegerProperty AGE = ModBlockProperties.AGE;
   public static final int MAX_AGE = 10;
   private final MultifaceSpreader spreader = new MultifaceSpreader(this);

   protected MapCodec<? extends MultifaceBlock> codec() {
      return CODEC;
   }

   public IvyBlock(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(AGE, 7));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{AGE});
   }

   protected BlockState age(BlockState state) {
      return state.hasProperty(AGE) ? (BlockState)state.cycle(AGE) : state;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Level level = ctx.getLevel();
      BlockPos blockPos = ctx.getClickedPos();
      BlockState blockState = level.getBlockState(blockPos);
      return Arrays.stream(ctx.getNearestLookingDirections())
         .map(direction -> this.getStateForPlacement(blockState, level, blockPos, direction))
         .filter(Objects::nonNull)
         .findFirst()
         .orElse(null);
   }

   public MultifaceSpreader getSpreader() {
      return this.spreader;
   }

   public boolean isRandomlyTicking(BlockState state) {
      return (Integer)state.getValue(AGE) < 10;
   }

   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      return (Integer)state.getValue(AGE) < 0
         || Stream.of(DIRECTIONS).anyMatch(direction -> this.isValidStateForPlacement(level, state, pos, direction.getOpposite()));
   }

   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
      return true;
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource r) {
      int method = r.nextInt(3);
      Random random = new Random(r.nextLong());
      if (method == 0) {
         if (this.growPseudoAdjacent(level, random, pos, state)) {
            return;
         }
      } else if (method == 1) {
         if (this.growAdjacent(level, random, pos, state)) {
            return;
         }
      } else if (this.growExternal(level, random, pos, state)) {
         return;
      }

      int methodTwo = random.nextInt(3);
      if (methodTwo == method) {
         boolean side = random.nextBoolean();
         methodTwo = method == 0 ? (side ? 1 : 2) : (method == 1 ? (side ? 0 : 2) : (side ? 0 : 1));
      }

      if (methodTwo == 0) {
         if (this.growPseudoAdjacent(level, random, pos, state)) {
            return;
         }
      } else if (methodTwo == 1) {
         if (this.growAdjacent(level, random, pos, state)) {
            return;
         }
      } else if (this.growExternal(level, random, pos, state)) {
         return;
      }

      int methodThree = method == 0 ? (methodTwo == 1 ? 2 : 1) : (method == 1 ? (methodTwo == 0 ? 2 : 0) : (methodTwo == 2 ? 0 : 2));
      if (methodThree == 0) {
         this.growPseudoAdjacent(level, random, pos, state);
      } else if (methodThree == 1) {
         this.growAdjacent(level, random, pos, state);
      } else {
         this.growExternal(level, random, pos, state);
      }
   }

   public static boolean isIvyPos(BlockPos pos) {
      Random posRandom = new Random(Mth.getSeed(pos));
      return posRandom.nextInt(2) == 0;
   }

   public void performBonemeal(ServerLevel level, RandomSource r, BlockPos pos, BlockState state) {
      level.setBlockAndUpdate(pos, (BlockState)state.getBlock().withPropertiesOf(state).setValue(AGE, 0));
      Random random = new Random(r.nextLong());
      int method = r.nextInt(3);
      if (method == 0) {
         if (this.growPseudoAdjacent(level, random, pos, state)) {
            return;
         }
      } else if (method == 1) {
         if (this.growAdjacent(level, random, pos, state)) {
            return;
         }
      } else if (this.growExternal(level, random, pos, state)) {
         return;
      }

      int methodTwo = random.nextInt(3);
      if (methodTwo == method) {
         boolean side = random.nextBoolean();
         methodTwo = method == 0 ? (side ? 1 : 2) : (method == 1 ? (side ? 0 : 2) : (side ? 0 : 1));
      }

      if (methodTwo == 0) {
         if (this.growPseudoAdjacent(level, random, pos, state)) {
            return;
         }
      } else if (methodTwo == 1) {
         if (this.growAdjacent(level, random, pos, state)) {
            return;
         }
      } else if (this.growExternal(level, random, pos, state)) {
         return;
      }

      int methodThree = method == 0 ? (methodTwo == 1 ? 2 : 1) : (method == 1 ? (methodTwo == 0 ? 2 : 0) : (methodTwo == 2 ? 0 : 2));
      if (methodThree == 0) {
         this.growPseudoAdjacent(level, random, pos, state);
      } else if (methodThree == 1) {
         this.growAdjacent(level, random, pos, state);
      } else {
         this.growExternal(level, random, pos, state);
      }
   }

   public List<Direction> getFacingDirections(BlockState state) {
      List<Direction> facing = Lists.newArrayList();

      for (Direction dir : Direction.values()) {
         if ((Boolean)state.getValue(MultifaceBlock.getFaceProperty(dir))) {
            facing.add(dir);
         }
      }

      return facing;
   }

   public boolean growPseudoAdjacent(Level level, Random random, BlockPos pos, BlockState state) {
      BlockState newStateHere = state;
      List<Direction> shuffledDirections = Lists.newArrayList(Direction.values());
      Collections.shuffle(shuffledDirections, random);

      for (Direction dir : shuffledDirections) {
         BlockState attemptedStateHere = (BlockState)newStateHere.setValue(MultifaceBlock.getFaceProperty(dir.getOpposite()), true);
         if (this.canSurvive(attemptedStateHere, level, pos)) {
            newStateHere = attemptedStateHere;
         }

         if (!newStateHere.equals(state)) {
            level.setBlockAndUpdate(pos, newStateHere);
            return true;
         }
      }

      return false;
   }

   public boolean canGrowPseudoAdjacent(Level level, BlockPos pos, BlockState state) {
      BlockState newStateHere = state;

      for (Direction dir : Direction.values()) {
         BlockState attemptedStateHere = (BlockState)newStateHere.setValue(MultifaceBlock.getFaceProperty(dir.getOpposite()), true);
         if (this.canSurvive(attemptedStateHere, level, pos)) {
            newStateHere = attemptedStateHere;
         }

         if (!newStateHere.equals(state)) {
            return true;
         }
      }

      return false;
   }

   public boolean growAdjacent(Level level, Random random, BlockPos pos, BlockState state) {
      List<Direction> facing = this.getFacingDirections(state);
      Collections.shuffle(facing, random);
      List<Direction> shuffledDirections = Lists.newArrayList(Direction.values());
      Collections.shuffle(shuffledDirections, random);

      for (Direction idealFacingDir : facing) {
         for (Direction dir : shuffledDirections) {
            if (idealFacingDir.getAxis().getPlane() == Plane.HORIZONTAL && !dir.equals(Direction.UP)) {
               if (dir.equals(Direction.DOWN) && random.nextDouble() < 0.9) {
                  return false;
               }

               if (dir.getAxis().getPlane() == Plane.HORIZONTAL && random.nextDouble() < 0.25) {
                  return false;
               }
            }

            if (dir.getAxis() != idealFacingDir.getAxis()) {
               BlockPos adjacentPos = pos.relative(dir);
               BlockState adjacentState = level.getBlockState(adjacentPos);
               BlockState newState = (BlockState)this.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(idealFacingDir), true);
               if ((adjacentState.isAir() || adjacentState.is(this)) && this.canSurvive(newState, level, adjacentPos) && isIvyPos(adjacentPos)) {
                  BlockState finalNewState = adjacentState.is(this)
                     ? (BlockState)adjacentState.setValue(MultifaceBlock.getFaceProperty(idealFacingDir), true)
                     : (state.getValue(AGE) < 10 ? (BlockState)newState.setValue(AGE, (Integer)state.getValue(AGE) + 1) : newState);
                  level.setBlockAndUpdate(adjacentPos, finalNewState);
                  if (!finalNewState.equals(adjacentState)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean canGrowAdjacent(Level level, BlockPos pos, BlockState state) {
      for (Direction idealFacingDir : this.getFacingDirections(state)) {
         for (Direction dir : Direction.values()) {
            if (dir.getAxis() != idealFacingDir.getAxis()) {
               BlockPos adjacentPos = pos.relative(dir);
               BlockState adjacentState = level.getBlockState(adjacentPos);
               BlockState newState = (BlockState)this.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(idealFacingDir), true);
               if ((adjacentState.isAir() || adjacentState.is(this)) && this.canSurvive(newState, level, adjacentPos)) {
                  BlockState finalNewState = adjacentState.is(this)
                     ? (BlockState)adjacentState.setValue(MultifaceBlock.getFaceProperty(idealFacingDir), true)
                     : (state.getValue(AGE) < 10 ? (BlockState)newState.setValue(AGE, (Integer)state.getValue(AGE) + 1) : newState);
                  if (!finalNewState.equals(adjacentState)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean growExternal(Level level, Random random, BlockPos pos, BlockState state) {
      List<Direction> facing = this.getFacingDirections(state);
      Collections.shuffle(facing, random);
      List<Direction> shuffledDirections = Lists.newArrayList(Direction.values());
      Collections.shuffle(shuffledDirections, random);

      for (Direction idealFacingDir : facing) {
         for (Direction dir : shuffledDirections) {
            if (dir.getAxis() != idealFacingDir.getAxis()) {
               BlockPos externalPos = pos.relative(idealFacingDir).relative(dir);
               BlockState externalState = level.getBlockState(externalPos);
               BlockState newStateOpposed = (BlockState)this.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(dir.getOpposite()), true);
               if (level.getBlockState(pos.relative(dir)).isAir()
                  && (externalState.isAir() || externalState.is(this))
                  && this.canSurvive(newStateOpposed, level, externalPos)
                  && isIvyPos(externalPos)) {
                  BlockState finalNewState = externalState.is(this)
                     ? (BlockState)externalState.setValue(MultifaceBlock.getFaceProperty(dir.getOpposite()), true)
                     : (state.getValue(AGE) < 10 ? (BlockState)newStateOpposed.setValue(AGE, (Integer)state.getValue(AGE) + 1) : newStateOpposed);
                  level.setBlockAndUpdate(externalPos, finalNewState);
                  if (!finalNewState.equals(externalState)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean canGrowExternal(Level level, BlockPos pos, BlockState state) {
      for (Direction idealFacingDir : this.getFacingDirections(state)) {
         for (Direction dir : Direction.values()) {
            if (dir.getAxis() != idealFacingDir.getAxis()) {
               BlockPos externalPos = pos.relative(idealFacingDir).relative(dir);
               BlockState externalState = level.getBlockState(externalPos);
               BlockState newStateOpposed = (BlockState)this.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(dir.getOpposite()), true);
               if (level.getBlockState(pos.relative(dir)).isAir()
                  && (externalState.isAir() || externalState.is(this))
                  && this.canSurvive(newStateOpposed, level, externalPos)) {
                  BlockState finalNewState = externalState.is(this)
                     ? (BlockState)externalState.setValue(MultifaceBlock.getFaceProperty(dir.getOpposite()), true)
                     : (state.getValue(AGE) < 10 ? (BlockState)newStateOpposed.setValue(AGE, (Integer)state.getValue(AGE) + 1) : newStateOpposed);
                  if (!finalNewState.equals(externalState)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      ItemStack stack = player.getItemInHand(player.getUsedItemHand());
      if (stack.getItem() instanceof ShearsItem && (Integer)state.getValue(AGE) < 10) {
         level.playSound(player, pos, SoundEvents.GROWING_PLANT_CROP, SoundSource.BLOCKS, 1.0F, 1.0F);
         ParticleUtils.spawnParticlesOnBlockFaces(level, pos, new BlockParticleOption(ParticleTypes.BLOCK, state), UniformInt.of(3, 5));
         if (player instanceof ServerPlayer) {
            if (!player.getAbilities().instabuild) {
               stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
            }

            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            level.gameEvent(player, GameEvent.SHEAR, pos);
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(AGE, 10));
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return super.useWithoutItem(state, level, pos, player, hitResult);
      }
   }
}

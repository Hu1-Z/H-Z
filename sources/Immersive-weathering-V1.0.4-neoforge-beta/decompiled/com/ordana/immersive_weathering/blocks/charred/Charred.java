package com.ordana.immersive_weathering.blocks.charred;

import com.ordana.immersive_weathering.blocks.ModBlockProperties;
import com.ordana.immersive_weathering.reg.ModParticles;
import com.ordana.immersive_weathering.reg.ModTags;
import com.ordana.immersive_weathering.util.EnchantmentCompat;
import net.mehvahdjukaar.moonlight.api.block.ILightable;
import net.mehvahdjukaar.moonlight.api.client.util.ParticleUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

public interface Charred extends ILightable, Fallable {
   BooleanProperty SMOLDERING = ModBlockProperties.SMOLDERING;
   IntegerProperty OVERHANG = ModBlockProperties.OVERHANG;

   default void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      int temperature = 0;
      boolean isTouchingWater = false;

      for (Direction direction : Direction.values()) {
         BlockPos targetPos = pos.relative(direction);
         Holder<Biome> biome = level.getBiome(pos);
         BlockState neighborState = level.getBlockState(targetPos);
         if (level.isRainingAt(pos.relative(direction))
            || neighborState.getFluidState().getType() == Fluids.FLOWING_WATER
            || neighborState.getFluidState().getType() == Fluids.WATER) {
            isTouchingWater = true;
         }

         if (level.isRainingAt(pos.relative(direction))
            || biome.is(ModTags.WET)
            || neighborState.getFluidState().getType() == Fluids.FLOWING_WATER
            || neighborState.getFluidState().getType() == Fluids.WATER) {
            temperature--;
         } else if (neighborState.is(ModTags.MAGMA_SOURCE) || neighborState.is(BlockTags.FIRE)) {
            temperature++;
         }
      }

      if (temperature >= 0 && !isTouchingWater) {
         if (temperature > 0 && !(Boolean)state.getValue(SMOLDERING)) {
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(SMOLDERING, true));
         }
      } else if (this.isLitUp(state)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(SMOLDERING, false));
      }
   }

   default void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (random.nextInt(16) == 0 && FallingBlock.isFree(level.getBlockState(pos.below()))) {
         double d = pos.getX() + random.nextDouble();
         double e = pos.getY() - 0.05;
         double f = pos.getZ() + random.nextDouble();
         level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, state), d, e, f, 0.0, 0.0, 0.0);
      }

      if (this.isLitUp(state)) {
         int i = pos.getX();
         int j = pos.getY();
         int k = pos.getZ();
         double d = i + random.nextDouble();
         double e = j + random.nextDouble();
         double f = k + random.nextDouble();
         level.addParticle((ParticleOptions)ModParticles.EMBERSPARK.get(), d, e, f, 0.1, 3.0, 0.1);
      }
   }

   default void onEntityStepOn(BlockState state, Entity entity) {
      if (this.isLitUp(state) && !entity.fireImmune() && entity instanceof LivingEntity && !EnchantmentCompat.hasFrostWalker((LivingEntity)entity)) {
         entity.hurt(entity.damageSources().hotFloor(), 1.0F);
      }
   }

   default boolean isLitUp(BlockState state) {
      return (Boolean)state.getValue(SMOLDERING);
   }

   default boolean isLitUp(BlockState state, BlockGetter level, BlockPos pos) {
      return this.isLitUp(state);
   }

   default BlockState toggleLitState(BlockState state, boolean lit) {
      return (BlockState)state.setValue(SMOLDERING, lit);
   }

   default void setLitUp(BlockState state, LevelAccessor level, BlockPos pos, Entity entity, boolean lit) {
      level.setBlock(pos, this.toggleLitState(state, lit), 3);
   }

   default int getOverhang(Level level, BlockPos pos) {
      int overhang = 2;

      for (Direction dir : Direction.values()) {
         if (dir == Direction.DOWN) {
            boolean free = FallingBlock.isFree(level.getBlockState(pos.below())) && pos.getY() >= level.getMinBuildHeight();
            if (!free) {
               overhang = 0;
               break;
            }
         } else if (dir != Direction.UP) {
            BlockPos neighborPos = pos.relative(dir);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.hasProperty(OVERHANG)) {
               if ((Integer)neighbor.getValue(OVERHANG) == 0) {
                  overhang = 1;
                  break;
               }
            } else if (neighbor.isFaceSturdy(level, neighborPos, dir.getOpposite())) {
               overhang = 1;
               break;
            }
         }
      }

      return overhang;
   }

   default void updateOverhang(BlockState state, Level level, BlockPos pos) {
      int supported = this.getOverhang(level, pos);
      if (supported != (Integer)state.getValue(OVERHANG)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(OVERHANG, supported));
      }

      if (supported == 2) {
         level.scheduleTick(pos, state.getBlock(), 1);
      }
   }

   default void onLand(Level level, BlockPos pos, BlockState blockState, BlockState blockState2, FallingBlockEntity fallingBlock) {
   }

   default void interactWithProjectile(Level level, BlockState state, Projectile projectile, BlockPos pos) {
   }

   default InteractionResult charredUseWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      InteractionHand hand = InteractionHand.MAIN_HAND;
      ItemStack stack = player.getItemInHand(hand);
      Item item = stack.getItem();
      boolean flint = item instanceof FlintAndSteelItem;
      boolean charge = stack.is(Items.FIRE_CHARGE);
      if ((flint || charge) && !(Boolean)state.getValue(SMOLDERING)) {
         level.playSound(player, pos, flint ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
         ParticleUtils.spawnParticlesOnBlockFaces(level, pos, (ParticleOptions)ModParticles.EMBERSPARK.get(), UniformInt.of(3, 5));
         if (!player.getAbilities().instabuild) {
            if (flint) {
               stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }

            if (charge) {
               stack.shrink(1);
            }
         }

         if (player instanceof ServerPlayer) {
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(SMOLDERING, Boolean.TRUE));
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
         }

         return InteractionResult.SUCCESS;
      } else if ((Boolean)state.getValue(SMOLDERING)) {
         level.playSound(player, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
         if (level.isClientSide()) {
            ParticleUtils.spawnParticlesOnBlockFaces(level, pos, (ParticleOptions)ModParticles.EMBERSPARK.get(), UniformInt.of(3, 5));
            ParticleUtil.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.SMOKE, UniformInt.of(3, 5), -0.05F, 0.05F, false);
         }

         if (player instanceof ServerPlayer) {
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(SMOLDERING, Boolean.FALSE));
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }
}

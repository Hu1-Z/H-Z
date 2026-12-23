package com.ordana.immersive_weathering.blocks.soil_types;

import com.ordana.immersive_weathering.blocks.ModBlockProperties;
import com.ordana.immersive_weathering.util.EnchantmentCompat;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class NulchBlock extends Block {
   public static final BooleanProperty MOLTEN = ModBlockProperties.MOLTEN;

   public NulchBlock(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(MOLTEN, false));
   }

   public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
      entity.causeFallDamage(fallDistance, 0.2F, level.damageSources().fall());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> stateBuilder) {
      stateBuilder.add(new Property[]{MOLTEN});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
      boolean bl = fluidState.getType() == Fluids.LAVA;
      return (BlockState)Objects.requireNonNull(super.getStateForPlacement(context)).setValue(MOLTEN, bl);
   }

   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      if ((Boolean)state.getValue(MOLTEN)) {
         level.scheduleTick(currentPos, Fluids.LAVA, Fluids.LAVA.getTickDelay(level));
      }

      return state;
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(MOLTEN) ? Fluids.LAVA.getSource(false) : super.getFluidState(state);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Block.box(0.0, 0.0, 0.0, 16.0, 17.0, 16.0);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.block();
   }

   public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
      if ((Boolean)state.getValue(MOLTEN) && !entity.fireImmune() && entity instanceof LivingEntity && !EnchantmentCompat.hasFrostWalker((LivingEntity)entity)) {
         entity.hurt(level.damageSources().hotFloor(), 1.0F);
      }
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(MOLTEN) && random.nextInt(25) == 1) {
         BlockPos blockpos = pos.below();
         BlockState blockstate = level.getBlockState(blockpos);
         if (!blockstate.canOcclude() || !blockstate.isFaceSturdy(level, blockpos, Direction.UP)) {
            double d0 = pos.getX() + random.nextDouble();
            double d1 = pos.getY() - 0.05;
            double d2 = pos.getZ() + random.nextDouble();
            level.addParticle(ParticleTypes.DRIPPING_LAVA, d0, d1, d2, 0.0, 0.0, 0.0);
         }
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!player.isSecondaryUseActive()) {
         ItemStack stack = player.getItemInHand(player.getUsedItemHand());
         if (stack.is(Items.LAVA_BUCKET) && !(Boolean)state.getValue(MOLTEN)) {
            level.playSound(player, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
            ParticleUtils.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.LAVA, UniformInt.of(3, 5));
            if (player instanceof ServerPlayer) {
               ItemStack itemStack2 = ItemUtils.createFilledResult(stack, player, Items.BUCKET.getDefaultInstance());
               player.setItemInHand(player.getUsedItemHand(), itemStack2);
               level.setBlockAndUpdate(pos, (BlockState)state.setValue(MOLTEN, true));
               player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }

         if (stack.is(Items.BUCKET) && (Boolean)state.getValue(MOLTEN)) {
            level.playSound(player, pos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
            ParticleUtils.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.LAVA, UniformInt.of(3, 5));
            if (player instanceof ServerPlayer) {
               ItemStack itemStack2 = ItemUtils.createFilledResult(stack, player, Items.LAVA_BUCKET.getDefaultInstance());
               player.setItemInHand(player.getUsedItemHand(), itemStack2);
               level.setBlockAndUpdate(pos, (BlockState)state.setValue(MOLTEN, false));
               player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            }

            return InteractionResult.SUCCESS;
         }
      }

      return super.useWithoutItem(state, level, pos, player, hit);
   }
}

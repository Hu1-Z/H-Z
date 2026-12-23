package com.mrh0.createaddition.blocks.liquid_blaze_burner;

import com.mojang.serialization.MapCodec;
import com.mrh0.createaddition.index.CABlockEntities;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.fluids.FluidActionResult;

public class LiquidBlazeBurnerBlock extends HorizontalDirectionalBlock implements IBE<LiquidBlazeBurnerBlockEntity>, IWrenchable {
   public static final MapCodec<BlazeBurnerBlock> CODEC = simpleCodec(BlazeBurnerBlock::new);

   public LiquidBlazeBurnerBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
   }

   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   public static HeatLevel getHeatLevelOf(BlockState blockState) {
      return blockState.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) ? (HeatLevel)blockState.getValue(BlazeBurnerBlock.HEAT_LEVEL) : HeatLevel.NONE;
   }

   public static int getLight(BlockState state) {
      HeatLevel level = (HeatLevel)state.getValue(BlazeBurnerBlock.HEAT_LEVEL);

      return switch (level) {
         case NONE -> 0;
         case SMOULDERING -> 8;
         default -> 15;
      };
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{BlazeBurnerBlock.HEAT_LEVEL, FACING});
   }

   public void onPlace(BlockState state, Level world, BlockPos pos, BlockState p_220082_4_, boolean p_220082_5_) {
      if (!world.isClientSide) {
         if (world.getBlockEntity(pos.above()) instanceof BasinBlockEntity basin) {
            basin.notifyChangeOfContents();
         }
      }
   }

   public Class<LiquidBlazeBurnerBlockEntity> getBlockEntityClass() {
      return LiquidBlazeBurnerBlockEntity.class;
   }

   public BlockEntityType<? extends LiquidBlazeBurnerBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends LiquidBlazeBurnerBlockEntity>)CABlockEntities.LIQUID_BLAZE_BURNER.get();
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return super.newBlockEntity(pos, state);
   }

   public Item asItem() {
      return ((BlazeBurnerBlock)AllBlocks.BLAZE_BURNER.get()).asItem();
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      ItemStack heldItem = player.getItemInHand(hand);
      HeatLevel heat = (HeatLevel)state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
      if (AllItems.GOGGLES.isIn(heldItem) && heat != HeatLevel.NONE) {
         return this.onBlockEntityUseItemOn(level, pos, be -> {
            if (be.goggles) {
               return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            be.goggles = true;
            be.notifyUpdate();
            return ItemInteractionResult.SUCCESS;
         });
      }

      if (heldItem.isEmpty() && heat != HeatLevel.NONE) {
         return this.onBlockEntityUseItemOn(level, pos, be -> {
            if (!be.goggles) {
               return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            be.goggles = false;
            be.notifyUpdate();
            return ItemInteractionResult.SUCCESS;
         });
      }

      boolean doNotConsume = player.isCreative();
      boolean forceOverflow = !(player instanceof FakePlayer);
      InteractionResultHolder<ItemStack> res = tryInsert(state, level, pos, heldItem, doNotConsume, forceOverflow, false);
      ItemStack leftover = (ItemStack)res.getObject();
      if (!level.isClientSide && !doNotConsume && !leftover.isEmpty()) {
         if (heldItem.isEmpty()) {
            player.setItemInHand(hand, leftover);
         } else if (!player.getInventory().add(leftover)) {
            player.drop(leftover, false);
         }
      }

      return res.getResult() == InteractionResult.SUCCESS ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public static InteractionResultHolder<ItemStack> tryInsert(
      BlockState state, Level level, BlockPos pos, ItemStack stack, boolean doNotConsume, boolean forceOverflow, boolean simulate
   ) {
      if (!state.hasBlockEntity()) {
         return InteractionResultHolder.fail(ItemStack.EMPTY);
      }

      if (level.getBlockEntity(pos) instanceof LiquidBlazeBurnerBlockEntity burnerTE) {
         if (burnerTE.isCreativeFuel(stack)) {
            if (!simulate) {
               burnerTE.applyCreativeFuel();
            }

            return InteractionResultHolder.success(ItemStack.EMPTY);
         } else {
            FluidActionResult emptied = burnerTE.tryEmptyFluidContainer(stack, simulate);
            if (emptied.isSuccess()) {
               if (doNotConsume) {
                  return InteractionResultHolder.success(ItemStack.EMPTY);
               }

               if (!level.isClientSide) {
                  stack.shrink(1);
               }

               return InteractionResultHolder.success(emptied.getResult());
            } else {
               if (!burnerTE.tryUpdateFuel(stack, forceOverflow, simulate)) {
                  return InteractionResultHolder.fail(ItemStack.EMPTY);
               }

               if (!doNotConsume) {
                  ItemStack container = stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem() : ItemStack.EMPTY;
                  if (!level.isClientSide) {
                     stack.shrink(1);
                  }

                  return InteractionResultHolder.success(container);
               } else {
                  return InteractionResultHolder.success(ItemStack.EMPTY);
               }
            }
         }
      } else {
         return InteractionResultHolder.fail(ItemStack.EMPTY);
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
      return AllShapes.HEATER_BLOCK_SHAPE;
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
      return context == CollisionContext.empty() ? AllShapes.HEATER_BLOCK_SPECIAL_COLLISION_SHAPE : this.getShape(state, getter, pos, context);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return Math.max(0, ((HeatLevel)state.getValue(BlazeBurnerBlock.HEAT_LEVEL)).ordinal() - 1);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   @OnlyIn(Dist.CLIENT)
   public void animateTick(BlockState state, Level world, BlockPos pos, Random random) {
      if (random.nextInt(10) == 0) {
         if (((HeatLevel)state.getValue(BlazeBurnerBlock.HEAT_LEVEL)).isAtLeast(HeatLevel.SMOULDERING)) {
            world.playLocalSound(
               pos.getX() + 0.5F,
               pos.getY() + 0.5F,
               pos.getZ() + 0.5F,
               SoundEvents.CAMPFIRE_CRACKLE,
               SoundSource.BLOCKS,
               0.5F + random.nextFloat(),
               random.nextFloat() * 0.7F + 0.6F,
               false
            );
         }
      }
   }
}

package com.mrh0.createaddition.blocks.rolling_mill;

import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.shapes.CAShapes;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.item.ItemHelper;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RollingMillBlock extends HorizontalKineticBlock implements IBE<RollingMillBlockEntity> {
   public static final VoxelShape ROLLING_MILL_SHAPE = CAShapes.shape(0.0, 0.0, 0.0, 16.0, 5.0, 16.0).add(2.0, 0.0, 2.0, 14.0, 16.0, 14.0).build();

   public RollingMillBlock(Properties properties) {
      super(properties);
   }

   @NotNull
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return ROLLING_MILL_SHAPE;
   }

   @NotNull
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (level.isClientSide) {
         return ItemInteractionResult.SUCCESS;
      }

      this.withBlockEntityDo(level, pos, rollingMill -> {
         boolean emptyOutput = true;
         ItemStackHandler inv = rollingMill.outputInv;

         for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack stackInSlot = inv.getStackInSlot(slot);
            if (!stackInSlot.isEmpty()) {
               emptyOutput = false;
            }

            player.getInventory().placeItemBackInInventory(stackInSlot);
            inv.setStackInSlot(slot, ItemStack.EMPTY);
         }

         if (emptyOutput) {
            inv = rollingMill.inputInv;

            for (int slot = 0; slot < inv.getSlots(); slot++) {
               player.getInventory().placeItemBackInInventory(inv.getStackInSlot(slot));
               inv.setStackInSlot(slot, ItemStack.EMPTY);
            }
         }

         rollingMill.setChanged();
         rollingMill.sendData();
      });
      return ItemInteractionResult.SUCCESS;
   }

   @NotNull
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.PASS;
   }

   public void updateEntityAfterFallOn(BlockGetter getter, Entity entityIn) {
      super.updateEntityAfterFallOn(getter, entityIn);
      if (!entityIn.level().isClientSide) {
         if (entityIn instanceof ItemEntity itemEntity) {
            if (entityIn.isAlive()) {
               RollingMillBlockEntity rollingMill = null;

               for (BlockPos pos : Iterate.hereAndBelow(entityIn.blockPosition())) {
                  rollingMill = (RollingMillBlockEntity)this.getBlockEntity(getter, pos);
               }

               if (rollingMill != null) {
                  if (rollingMill.getLevel() != null) {
                     IItemHandler capability = (IItemHandler)rollingMill.getLevel().getCapability(ItemHandler.BLOCK, rollingMill.getBlockPos(), null);
                     if (capability != null) {
                        ItemStack remainder = capability.insertItem(0, itemEntity.getItem(), false);
                        if (remainder.isEmpty()) {
                           itemEntity.remove(RemovalReason.KILLED);
                        }

                        if (remainder.getCount() < itemEntity.getItem().getCount()) {
                           itemEntity.setItem(remainder);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (state.hasBlockEntity() && state.getBlock() != newState.getBlock()) {
         this.withBlockEntityDo(level, pos, be -> {
            ItemHelper.dropContents(level, pos, be.inputInv);
            ItemHelper.dropContents(level, pos, be.outputInv);
         });
         level.removeBlockEntity(pos);
      }
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction preferredSide = this.getPreferredHorizontalFacing(context);
      return preferredSide != null ? (BlockState)this.defaultBlockState().setValue(HORIZONTAL_FACING, preferredSide) : super.getStateForPlacement(context);
   }

   public Axis getRotationAxis(BlockState state) {
      return ((Direction)state.getValue(HORIZONTAL_FACING)).getAxis();
   }

   public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
      return face.getAxis() == ((Direction)state.getValue(HORIZONTAL_FACING)).getAxis();
   }

   public BlockEntityType<? extends RollingMillBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends RollingMillBlockEntity>)CABlockEntities.ROLLING_MILL.get();
   }

   public Class<RollingMillBlockEntity> getBlockEntityClass() {
      return RollingMillBlockEntity.class;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return CABlockEntities.ROLLING_MILL.create(pos, state);
   }
}

package org.teacon.xkdeco.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import snownee.kiwi.block.ModBlock;
import snownee.kiwi.customization.block.CheckedWaterloggedBlock;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public abstract class DisplayBlock extends ModBlock implements EntityBlock, CheckedWaterloggedBlock {
   public DisplayBlock(Properties builder) {
      super(builder);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return this.doesHitTop(hitResult)
         ? this.useTop(stack, state, level, pos, player, hand, hitResult)
         : this.useSide(stack, state, level, pos, player, hand, hitResult);
   }

   protected ItemInteractionResult useSide(
      ItemStack held, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   protected ItemInteractionResult useTop(
      ItemStack held, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      if (pLevel.getBlockEntity(pPos) instanceof Container container) {
         if (pLevel.isClientSide) {
            return ItemInteractionResult.SUCCESS;
         } else if (held.isEmpty()) {
            this.grab(pState, pLevel, pPos, pPlayer);
            return ItemInteractionResult.CONSUME;
         } else {
            this.insertItem(container, pPlayer.getAbilities().instabuild ? held.copy() : held);
            return ItemInteractionResult.CONSUME;
         }
      } else {
         return ItemInteractionResult.FAIL;
      }
   }

   public void click(BlockState blockState, Level level, BlockPos pos, ServerPlayer player, BlockHitResult hit) {
      if (this.doesHitTop(hit)) {
         this.clickTop(blockState, level, pos, player, hit);
      } else {
         this.clickSide(blockState, level, pos, player, hit);
      }
   }

   protected void clickSide(BlockState blockState, Level level, BlockPos pos, ServerPlayer player, BlockHitResult hit) {
   }

   protected void clickTop(BlockState blockState, Level level, BlockPos pos, ServerPlayer player, BlockHitResult hit) {
      this.grab(blockState, level, pos, player);
   }

   public boolean insertItem(Container container, ItemStack itemStack) {
      if (!container.canPlaceItem(0, itemStack)) {
         return false;
      }

      ItemStack displayed = container.getItem(0);
      if (displayed.isEmpty() || ItemStack.isSameItemSameComponents(displayed, itemStack)) {
         int maxSize = Math.min(itemStack.getMaxStackSize(), container.getMaxStackSize());
         int transferAmount = Math.min(itemStack.getCount(), maxSize - displayed.getCount());
         if (transferAmount > 0) {
            ItemStack split = itemStack.split(transferAmount);
            split.grow(displayed.getCount());
            container.setItem(0, split);
            return true;
         }
      }

      return false;
   }

   public void stepOn(Level pLevel, BlockPos pPos, BlockState pState, Entity pEntity) {
      super.stepOn(pLevel, pPos, pState, pEntity);
      if (!pLevel.isClientSide
         && pEntity instanceof ItemEntity itemEntity
         && pLevel.getBlockEntity(pPos) instanceof Container container
         && this.insertItem(container, itemEntity.getItem())) {
         itemEntity.setItem(itemEntity.getItem());
      }
   }

   public void grab(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer) {
      if (!pLevel.isClientSide && pLevel.getBlockEntity(pPos) instanceof Container be) {
         ItemStack item = be.getItem(0);
         if (!item.isEmpty()) {
            be.setItem(0, ItemStack.EMPTY);
            double d3 = pPos.getX() + 0.5;
            double d4 = pPos.getY() + 1;
            double d5 = pPos.getZ() + 0.5;
            ItemEntity itementity = new ItemEntity(pLevel, d3, d4, d5, item);
            itementity.setDeltaMovement(0.0, 0.2, 0.0);
            pLevel.addFreshEntity(itementity);
            itementity.playerTouch(pPlayer);
         }
      }
   }

   public boolean doesHitTop(BlockHitResult pHit) {
      return pHit.getDirection() == Direction.UP && pHit.getLocation().y - pHit.getBlockPos().getY() > 0.75;
   }

   public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
      if (!pState.is(pNewState.getBlock()) && pLevel.getBlockEntity(pPos) instanceof Container container) {
         Containers.dropContents(pLevel, pPos, container);
         pLevel.updateNeighbourForOutputSignal(pPos, this);
      }

      super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
   }

   public boolean hasAnalogOutputSignal(BlockState pState) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState pBlockState, Level pLevel, BlockPos pPos) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(pLevel.getBlockEntity(pPos));
   }

   public boolean canBeDestroyed(BlockState blockState, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return !(level.getBlockEntity(pos) instanceof Container container && !container.isEmpty());
   }
}

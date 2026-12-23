package org.teacon.xkdeco.block;

import java.util.Objects;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.teacon.xkdeco.blockentity.BlockDisplayBlockEntity;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public final class BlockDisplayBlock extends DisplayBlock {
   public BlockDisplayBlock(Properties properties) {
      super(properties);
   }

   @NotNull
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new BlockDisplayBlockEntity(pPos, pState);
   }

   @Override
   public boolean canBeDestroyed(BlockState blockState, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return !(level.getBlockEntity(pos) instanceof BlockDisplayBlockEntity be && !be.getStoredBlockState().isAir());
   }

   @Override
   protected ItemInteractionResult useTop(
      ItemStack held, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      if (pLevel.getBlockEntity(pPos) instanceof BlockDisplayBlockEntity be) {
         boolean var13 = be.getStoredBlockState().isAir();
         ItemInteractionResult result = super.useTop(held, pState, pLevel, pPos, pPlayer, pHand, pHit);
         if (!pLevel.isClientSide && var13 && !be.getStoredBlockState().isAir()) {
            Block block = be.getStoredBlockState().getBlock();
            BlockState blockState = block.getStateForPlacement(new BlockPlaceContext(pPlayer, pHand, held, pHit));
            if (blockState != null) {
               be.setStoredBlockState(blockState);
            }
         }

         return result;
      } else {
         return ItemInteractionResult.FAIL;
      }
   }

   @Override
   protected ItemInteractionResult useSide(
      ItemStack held, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      if (pLevel.getBlockEntity(pPos) instanceof BlockDisplayBlockEntity be) {
         if (pLevel.isClientSide) {
            return ItemInteractionResult.SUCCESS;
         }

         if (checkEmptyProperties(pPlayer, be)) {
            return ItemInteractionResult.CONSUME;
         }

         Property<? extends Comparable<?>> property = Objects.requireNonNull((Property<? extends Comparable<?>>)be.getSelectedProperty());
         be.setStoredBlockState(cycleState(be.getStoredBlockState(), property, pPlayer.isSecondaryUseActive()));
         message(
            pPlayer,
            Component.translatable(
               Items.DEBUG_STICK.getDescriptionId() + ".update", new Object[]{property.getName(), getValueName(be.getStoredBlockState(), property)}
            )
         );
         return ItemInteractionResult.CONSUME;
      } else {
         return ItemInteractionResult.FAIL;
      }
   }

   @Override
   protected void clickSide(BlockState blockState, Level level, BlockPos pos, ServerPlayer player, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof BlockDisplayBlockEntity be) {
         if (!checkEmptyProperties(player, be)) {
            Property<? extends Comparable<?>> property = Objects.requireNonNull((Property<? extends Comparable<?>>)be.getSelectedProperty());
            Property<? extends Comparable<?>> newProperty = getRelative(be.getStoredBlockState().getProperties(), property, player.isSecondaryUseActive());
            be.setSelectedProperty(newProperty);
            message(
               player,
               Component.translatable(
                  Items.DEBUG_STICK.getDescriptionId() + ".select", new Object[]{newProperty.getName(), getValueName(be.getStoredBlockState(), newProperty)}
               )
            );
         }
      }
   }

   private static boolean checkEmptyProperties(Player player, BlockDisplayBlockEntity be) {
      if (be.getSelectedProperty() == null) {
         MutableComponent s = be.getStoredBlockState().getBlock().getName();
         message(player, Component.translatable(Items.DEBUG_STICK.getDescriptionId() + ".empty", new Object[]{s}));
         return true;
      } else {
         return false;
      }
   }

   private static <T extends Comparable<T>> BlockState cycleState(BlockState pState, Property<T> pProperty, boolean pBackwards) {
      return (BlockState)pState.setValue(pProperty, getRelative(pProperty.getPossibleValues(), pState.getValue(pProperty), pBackwards));
   }

   private static <T> T getRelative(Iterable<T> pAllowedValues, @Nullable T pCurrentValue, boolean pBackwards) {
      return (T)(pBackwards ? Util.findPreviousInIterable(pAllowedValues, pCurrentValue) : Util.findNextInIterable(pAllowedValues, pCurrentValue));
   }

   private static void message(Player pPlayer, Component pMessageComponent) {
      ((ServerPlayer)pPlayer).sendSystemMessage(pMessageComponent, true);
   }

   private static <T extends Comparable<T>> String getValueName(BlockState pState, Property<T> pProperty) {
      return pProperty.getName(pState.getValue(pProperty));
   }
}

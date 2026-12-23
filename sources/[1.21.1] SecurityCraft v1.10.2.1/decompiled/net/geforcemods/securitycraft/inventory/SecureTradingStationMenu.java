package net.geforcemods.securitycraft.inventory;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.SecureTradingStationBlockEntity;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class SecureTradingStationMenu extends AbstractContainerMenu {
   public final SimpleUpdatingContainer paymentInput = new SimpleUpdatingContainer(5, this);
   public final SecureTradingStationBlockEntity be;
   private final boolean hasSmartModule;
   public final boolean hasStorageModule;
   public final boolean withStorageAccess;
   private final ContainerLevelAccess worldPosCallable;
   public int paymentLimitedTransactions = 0;

   public SecureTradingStationMenu(int windowId, Level level, BlockPos pos, Inventory playerInventory) {
      super((MenuType)SCContent.SECURE_TRADING_STATION_MENU.get(), windowId);
      this.be = (SecureTradingStationBlockEntity)level.getBlockEntity(pos);
      this.worldPosCallable = ContainerLevelAccess.create(level, pos);
      boolean isOwner = this.be.isOwnedBy(playerInventory.player);
      this.hasSmartModule = this.be.isModuleEnabled(ModuleType.SMART);
      this.hasStorageModule = this.be.isModuleEnabled(ModuleType.STORAGE);
      this.withStorageAccess = this.hasStorageModule && isOwner;
      if (!this.be.hasPaymentReferenceStacks()) {
         this.paymentLimitedTransactions = 1;
      }

      for (int i = 0; i < 2; i++) {
         this.addSlot(new OwnerRestrictedSlot(this, this.be, this.be, i, 67 + i * 18, 20, isOwner, true));
      }

      for (int i = 0; i < 5; i++) {
         this.addSlot(new Slot(this.paymentInput, i, 13 + i * 18, 42));
      }

      for (int i = 0; i < 2; i++) {
         this.addSlot(new OwnerRestrictedSlot(this, this.be, this.be, 2 + i, 111 + i * 18, 92, this.withStorageAccess, true));
      }

      if (this.withStorageAccess) {
         for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 4; j++) {
               this.addSlot(new Slot(this.be, 4 + j + i * 4, 13 + j * 18, 115 + i * 18));
            }
         }

         for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 4; j++) {
               this.addSlot(new Slot(this.be, 12 + j + i * 4, 93 + j * 18, 115 + i * 18));
            }
         }
      }

      int inventoryTop = this.withStorageAccess ? 167 : (this.be.hasRewardReferenceStacks() ? 126 : 102);

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlot(new Slot(playerInventory, 9 + j + i * 9, 8 + j * 18, inventoryTop + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlot(new Slot(playerInventory, i, 8 + i * 18, inventoryTop + 58));
      }
   }

   public void slotsChanged(Container container) {
      super.slotsChanged(container);
      this.paymentLimitedTransactions = this.be
         .getReferenceLimitedTransactions(this.paymentInput, 0, 4, this.be.getPaymentPerTransaction(this.hasSmartModule), this.hasSmartModule);
   }

   public void removed(Player player) {
      super.removed(player);
      this.clearContainer(player, this.paymentInput);
      this.be.setChanged();
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack toReturn = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      int playerInvStartIndex = this.withStorageAccess ? 25 : 9;
      if (slot.hasItem()) {
         ItemStack slotStack = slot.getItem();
         toReturn = slotStack.copy();
         if (index >= 2 && index <= 6) {
            if (!this.moveItemStackTo(slotStack, playerInvStartIndex, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (this.withStorageAccess && index < playerInvStartIndex) {
            if (!this.moveItemStackTo(slotStack, playerInvStartIndex, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (index >= playerInvStartIndex && index <= playerInvStartIndex + 27) {
            if ((!this.withStorageAccess || !this.moveItemStackTo(slotStack, 17, 25, false)) && !this.moveItemStackTo(slotStack, 2, 7, false)) {
               return ItemStack.EMPTY;
            }
         } else if ((!this.withStorageAccess || !this.moveItemStackTo(slotStack, 17, 25, false)) && !this.moveItemStackTo(slotStack, 2, 7, false)) {
            return ItemStack.EMPTY;
         }

         if (slotStack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }
      }

      return toReturn;
   }

   public boolean stillValid(Player player) {
      return stillValid(this.worldPosCallable, player, (Block)SCContent.SECURE_TRADING_STATION.get());
   }

   public void clicked(int slotId, int dragType, ClickType clickType, Player player) {
      if (slotId < 0
         || slotId > 8
         || clickType == ClickType.CLONE
         || !(this.getSlot(slotId) instanceof OwnerRestrictedSlot slot && slot.isHighlightable() && slot.isGhostSlot())) {
         super.clicked(slotId, dragType, clickType, player);
      } else if (!player.isSpectator() && this.be.isOwnedBy(player)) {
         ItemStack pickedUpStack = this.getCarried().copy();
         this.be.getContents().set(slotId >= 7 ? slotId - 5 : slotId, pickedUpStack);
         this.be.setChanged();
      }
   }
}

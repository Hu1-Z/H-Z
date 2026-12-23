package net.geforcemods.securitycraft.inventory;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.items.UniversalBlockReinforcerItem;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class BlockReinforcerMenu extends AbstractContainerMenu {
   private final ItemStack blockReinforcer;
   private final SimpleContainer itemInventory = new SimpleContainer(2);
   private final BlockReinforcerMenu.ReinforcerInputSlot inputSlot;
   private final BlockReinforcerMenu.ReinforcerResultSlot resultSlot;
   public final boolean isLvl1;
   public final boolean isReinforcing;

   public BlockReinforcerMenu(int windowId, Inventory inventory, boolean isLvl1) {
      super((MenuType)SCContent.BLOCK_REINFORCER_MENU.get(), windowId);
      this.blockReinforcer = inventory.getSelected().getItem() instanceof UniversalBlockReinforcerItem
         ? inventory.getSelected()
         : (ItemStack)inventory.offhand.get(0);
      this.isLvl1 = isLvl1;
      this.isReinforcing = UniversalBlockReinforcerItem.isReinforcing(this.blockReinforcer);

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlot(new Slot(inventory, 9 + j + i * 9, 8 + j * 18, 104 + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlot(new Slot(inventory, i, 8 + i * 18, 162));
      }

      this.addSlot(this.inputSlot = new BlockReinforcerMenu.ReinforcerInputSlot(this.itemInventory, 0, 26, 20));
      this.addSlot(this.resultSlot = new BlockReinforcerMenu.ReinforcerResultSlot(this.itemInventory, 1, 134, 20));
   }

   public boolean stillValid(Player player) {
      return true;
   }

   public void removed(Player player) {
      super.removed(player);
      this.resultSlot.set(ItemStack.EMPTY);
      this.clearContainer(player, this.itemInventory);
   }

   public ItemStack quickMoveStack(Player player, int id) {
      ItemStack slotStackCopy = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(id);
      if (slot.hasItem()) {
         ItemStack slotStack = slot.getItem();
         slotStackCopy = slotStack.copy();
         if (id >= 36 && !this.moveItemStackTo(slotStack, 0, 36, true)) {
            return ItemStack.EMPTY;
         }

         if (id < 36 && !this.moveItemStackTo(slotStack, 36, 37, false)) {
            return ItemStack.EMPTY;
         }

         if (slotStack.getCount() == 0) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (slotStack.getCount() == slotStackCopy.getCount()) {
            return ItemStack.EMPTY;
         }

         ItemStack itemsTaken = slotStackCopy.copyWithCount(slotStackCopy.getCount() - slotStack.getCount());
         slot.onTake(player, itemsTaken);
      }

      return slotStackCopy;
   }

   public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
      return target != this.resultSlot && super.canTakeItemForPickAll(carried, target);
   }

   public ItemStack getResult() {
      return this.resultSlot.getItem();
   }

   public void clicked(int slot, int dragType, ClickType clickType, Player player) {
      if (slot < 0 || !(this.getSlot(slot).getItem().getItem() instanceof UniversalBlockReinforcerItem)) {
         super.clicked(slot, dragType, clickType, player);
      }
   }

   public class ReinforcerInputSlot extends Slot {
      public ReinforcerInputSlot(Container inventory, int index, int x, int y) {
         super(inventory, index, x, y);
      }

      public boolean mayPlace(ItemStack stack) {
         Block inputBlock = Block.byItem(stack.getItem());
         return IReinforcedBlock.VANILLA_TO_SECURITYCRAFT.containsKey(inputBlock)
            || !BlockReinforcerMenu.this.isLvl1 && IReinforcedBlock.SECURITYCRAFT_TO_VANILLA.containsKey(inputBlock);
      }

      public void setChanged() {
         super.setChanged();
         ItemStack stack = this.getItem();
         if (stack.isEmpty()) {
            BlockReinforcerMenu.this.resultSlot.set(ItemStack.EMPTY);
         } else {
            Block inputBlock = Block.byItem(stack.getItem());
            Block outputBlock = (!BlockReinforcerMenu.this.isLvl1 && IReinforcedBlock.SECURITYCRAFT_TO_VANILLA.containsKey(inputBlock)
                  ? IReinforcedBlock.SECURITYCRAFT_TO_VANILLA
                  : IReinforcedBlock.VANILLA_TO_SECURITYCRAFT)
               .get(inputBlock);
            int resultCount = BlockReinforcerMenu.this.blockReinforcer.isDamageableItem()
               ? Math.min(stack.getCount(), BlockReinforcerMenu.this.blockReinforcer.getMaxDamage() - BlockReinforcerMenu.this.blockReinforcer.getDamageValue())
               : stack.getCount();
            BlockReinforcerMenu.this.resultSlot.set(new ItemStack(outputBlock, resultCount));
         }
      }
   }

   public class ReinforcerResultSlot extends Slot {
      public ReinforcerResultSlot(Container inventory, int index, int x, int y) {
         super(inventory, index, x, y);
      }

      public boolean mayPlace(ItemStack stack) {
         return false;
      }

      public void onTake(Player player, ItemStack itemsTaken) {
         super.onTake(player, itemsTaken);
         BlockReinforcerMenu.this.inputSlot.getItem().shrink(itemsTaken.getCount());
         BlockReinforcerMenu.this.blockReinforcer.hurtAndBreak(itemsTaken.getCount(), player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
         if (BlockReinforcerMenu.this.blockReinforcer.isEmpty()) {
            player.closeContainer();
         }
      }
   }
}

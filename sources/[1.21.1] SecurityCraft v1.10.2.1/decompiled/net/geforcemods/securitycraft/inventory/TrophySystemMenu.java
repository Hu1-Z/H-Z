package net.geforcemods.securitycraft.inventory;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.TrophySystemBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TrophySystemMenu extends AbstractContainerMenu {
   public final TrophySystemBlockEntity be;
   private ContainerLevelAccess containerLevelAccess;

   public TrophySystemMenu(int windowId, Level level, BlockPos pos, Inventory inventory) {
      super((MenuType)SCContent.TROPHY_SYSTEM_MENU.get(), windowId);
      this.containerLevelAccess = ContainerLevelAccess.create(level, pos);
      this.be = (TrophySystemBlockEntity)level.getBlockEntity(pos);
      if (this.be.isOwnedBy(inventory.player)) {
         this.addSlot(new LensSlot(this.be.getLensContainer(), 0, 154, 6));
      }

      for (int y = 0; y < 3; y++) {
         for (int x = 0; x < 9; x++) {
            this.addSlot(new Slot(inventory, x + y * 9 + 9, 8 + x * 18, 167 + y * 18));
         }
      }

      for (int x = 0; x < 9; x++) {
         this.addSlot(new Slot(inventory, x, 8 + x * 18, 225));
      }
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack slotStackCopy = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot.hasItem()) {
         ItemStack slotStack = slot.getItem();
         slotStackCopy = slotStack.copy();
         if (index < 1) {
            if (!this.moveItemStackTo(slotStack, 1, 37, true)) {
               return ItemStack.EMPTY;
            }

            slot.onQuickCraft(slotStack, slotStackCopy);
         } else if (!this.moveItemStackTo(slotStack, 0, 1, false)) {
            return ItemStack.EMPTY;
         }

         if (slotStack.getCount() == 0) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (slotStack.getCount() == slotStackCopy.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(player, slotStack);
         this.broadcastChanges();
      }

      return slotStackCopy;
   }

   public boolean stillValid(Player player) {
      return stillValid(this.containerLevelAccess, player, this.be.getBlockState().getBlock());
   }
}

package dev.fieldmed;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class StoveMenu extends AbstractContainerMenu {
   private final Container stove;
   private final ContainerData flame;

   StoveMenu(int var1, Inventory var2) {
      this(var1, var2, new SimpleContainer(1), new SimpleContainerData(1));
   }

   StoveMenu(int var1, Inventory var2, Container var3, ContainerData var4) {
      super(StoveBlock.MENU.get(), var1);
      this.stove = var3;
      this.flame = var4;
      this.addDataSlots(var4);
      this.addSlot(new Slot(var3, 0, 80, 48) {
         public boolean mayPlace(ItemStack var1) {
            return StoveEntity.fuel(var1);
         }
      });

      for (int var5 = 0; var5 < 3; var5++) {
         for (int var6 = 0; var6 < 9; var6++) {
            this.addSlot(new Slot(var2, var6 + var5 * 9 + 9, 8 + var6 * 18, 84 + var5 * 18));
         }
      }

      for (int var7 = 0; var7 < 9; var7++) {
         this.addSlot(new Slot(var2, var7, 8 + var7 * 18, 142));
      }
   }

   public int flameHeight() {
      return this.flame.get(0);
   }

   public boolean stillValid(Player var1) {
      return this.stove.stillValid(var1);
   }

   public ItemStack quickMoveStack(Player var1, int var2) {
      Slot var3 = (Slot)this.slots.get(var2);
      if (!var3.hasItem()) {
         return ItemStack.EMPTY;
      } else {
         ItemStack var4 = var3.getItem();
         ItemStack var5 = var4.copy();
         boolean var6;
         if (var2 == 0) {
            var6 = this.moveItemStackTo(var4, 1, 37, true);
         } else if (StoveEntity.fuel(var4)) {
            var6 = this.moveItemStackTo(var4, 0, 1, false);
         } else if (var2 <= 27) {
            var6 = this.moveItemStackTo(var4, 28, 37, false);
         } else {
            var6 = this.moveItemStackTo(var4, 1, 28, false);
         }

         if (!var6) {
            return ItemStack.EMPTY;
         } else {
            if (var4.isEmpty()) {
               var3.setByPlayer(ItemStack.EMPTY);
            } else {
               var3.setChanged();
            }

            var3.onTake(var1, var4);
            return var5;
         }
      }
   }
}

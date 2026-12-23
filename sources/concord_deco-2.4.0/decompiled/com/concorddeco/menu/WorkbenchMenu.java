package com.concorddeco.menu;

import com.concorddeco.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class WorkbenchMenu extends AbstractContainerMenu {
   public static final int INVENTORY_X = 163;
   public static final int INVENTORY_Y = 150;
   public static final int HOTBAR_Y = 208;
   private static final int MAIN_SLOTS = 27;
   private static final int ALL_SLOTS = 36;
   private final BlockPos pos;

   public WorkbenchMenu(int containerId, Inventory inventory, BlockPos pos) {
      super(ModMenus.WORKBENCH.get(), containerId);
      this.pos = pos;

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, 9 + column + row * 9, 163 + column * 18, 150 + row * 18));
         }
      }

      for (int column = 0; column < 9; column++) {
         this.addSlot(new Slot(inventory, column, 163 + column * 18, 208));
      }
   }

   public WorkbenchMenu(int containerId, Inventory inventory, FriendlyByteBuf data) {
      this(containerId, inventory, data.readBlockPos());
   }

   public BlockPos pos() {
      return this.pos;
   }

   public ItemStack quickMoveStack(Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (!slot.hasItem()) {
         return ItemStack.EMPTY;
      }

      ItemStack stack = slot.getItem();
      ItemStack original = stack.copy();
      boolean moved = index < 27 ? this.moveItemStackTo(stack, 27, 36, false) : this.moveItemStackTo(stack, 0, 27, false);
      if (!moved) {
         return ItemStack.EMPTY;
      }

      if (stack.isEmpty()) {
         slot.setByPlayer(ItemStack.EMPTY);
      } else {
         slot.setChanged();
      }

      return original;
   }

   public boolean stillValid(Player player) {
      return player.level().getBlockState(this.pos).is(ModBlocks.VRSTK.get())
         && player.distanceToSqr(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
   }
}

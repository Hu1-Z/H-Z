package com.concorddeco.menu;

import com.concorddeco.platform.Recipes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class FieldKitchenMenu extends AbstractContainerMenu {
   public static final int PORTIONS_X = 62;
   public static final int PORTIONS_Y = 17;
   public static final int COLUMNS = 5;
   public static final int FUEL_X = 26;
   public static final int FUEL_Y = 53;
   private static final int CONTAINER_SLOTS = 11;
   private static final int INVENTORY_END = 47;
   private final Container container;
   private final ContainerData data;
   private final Level level;

   public FieldKitchenMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
      super(ModMenus.FIELD_KITCHEN.get(), containerId);
      checkContainerSize(container, 11);
      checkContainerDataCount(data, 4);
      this.container = container;
      this.data = data;
      this.level = inventory.player.level();

      for (int slot = 0; slot < 10; slot++) {
         this.addSlot(new Slot(container, slot, 62 + slot % 5 * 18, 17 + slot / 5 * 18) {
            public boolean mayPlace(ItemStack stack) {
               return FieldKitchenMenu.smokable(FieldKitchenMenu.this.level, stack);
            }

            public int getMaxStackSize() {
               return 1;
            }
         });
      }

      this.addSlot(new Slot(container, 10, 26, 53) {
         public boolean mayPlace(ItemStack stack) {
            return FieldKitchenMenu.isFuel(stack) || stack.is(Items.BUCKET);
         }
      });

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, 9 + column + row * 9, 8 + column * 18, 84 + row * 18));
         }
      }

      for (int column = 0; column < 9; column++) {
         this.addSlot(new Slot(inventory, column, 8 + column * 18, 142));
      }

      this.addDataSlots(data);
   }

   public FieldKitchenMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
      this(containerId, inventory, new SimpleContainer(11), new SimpleContainerData(4));
   }

   public static boolean smokable(Level level, ItemStack stack) {
      return Recipes.find(level, RecipeType.SMOKING, stack).isPresent();
   }

   private static boolean isFuel(ItemStack stack) {
      return stack.getBurnTime(RecipeType.SMOKING) > 0;
   }

   public float fire() {
      int duration = this.data.get(1);
      return duration <= 0 ? 0.0F : Math.min(1.0F, (float)this.data.get(0) / duration);
   }

   public boolean isLit() {
      return this.data.get(0) > 0;
   }

   public float smoking() {
      int total = this.data.get(3);
      return total <= 0 ? 0.0F : Math.min(1.0F, (float)this.data.get(2) / total);
   }

   public ItemStack quickMoveStack(Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (!slot.hasItem()) {
         return ItemStack.EMPTY;
      }

      ItemStack stack = slot.getItem();
      ItemStack original = stack.copy();
      if (index < 11) {
         if (!this.moveItemStackTo(stack, 11, 47, true)) {
            return ItemStack.EMPTY;
         }
      } else if (isFuel(stack) && !smokable(this.level, stack)) {
         if (!this.moveItemStackTo(stack, 10, 11, false)) {
            return ItemStack.EMPTY;
         }
      } else if (smokable(this.level, stack)) {
         if (!this.moveItemStackTo(stack, 0, 10, false)) {
            return ItemStack.EMPTY;
         }
      } else {
         boolean main = index < 38;
         if (!this.moveItemStackTo(stack, main ? 38 : 11, main ? 47 : 38, false)) {
            return ItemStack.EMPTY;
         }
      }

      if (stack.isEmpty()) {
         slot.setByPlayer(ItemStack.EMPTY);
      } else {
         slot.setChanged();
      }

      if (stack.getCount() == original.getCount()) {
         return ItemStack.EMPTY;
      }

      slot.onTake(player, stack);
      return original;
   }

   public boolean stillValid(Player player) {
      return this.container.stillValid(player);
   }
}

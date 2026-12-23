package frontline.combat.fcp.menu;

import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import frontline.combat.fcp.init.ModMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class VehicleInventoryMenu extends AbstractContainerMenu {
   public static final int COLS = 9;
   public static final int MAX_VISIBLE_ROWS = 7;
   public static final int BULK_ROWS_PER_CHANNEL = 2;
   public static final int MAX_CHANNEL_COLS = 3;
   public static final int BUTTON_BULK_DEPOSIT = 1000;
   public static final int BUTTON_BULK_WITHDRAW_BASE = 1100;
   public static final int BUTTON_BULK_QUICK_MOVE_BASE = 1200;
   public static final int BUTTON_SORT = 2000;
   private static final int OFF_SCREEN = -2000;
   private static final double REACH = 8.0;
   private final Container backing;
   @Nullable
   private final VehicleInventoryMenu.ScrollView view;
   @Nullable
   private final VehicleInventory vehicle;
   private final VehicleInventory.InventoryStyle style;
   private final int channels;
   private final int slotsPerChannel;
   private final int totalRows;
   private final int visibleRows;
   private final int cargoSlots;
   private int scrollRow;

   public static VehicleInventoryMenu fromNetwork(int id, Inventory playerInv, FriendlyByteBuf buf) {
      int entityId = buf.readVarInt();
      int totalSize = buf.readVarInt();
      int styleOrdinal = buf.readVarInt();
      int channels = buf.readVarInt();
      VehicleInventory found = playerInv.player.level().getEntity(entityId) instanceof VehicleInventory vi ? vi : null;
      VehicleInventory.InventoryStyle style = VehicleInventory.InventoryStyle.values()[Mth.clamp(
         styleOrdinal, 0, VehicleInventory.InventoryStyle.values().length - 1
      )];
      return new VehicleInventoryMenu(id, playerInv, new SimpleContainer(totalSize), found, style, channels);
   }

   public VehicleInventoryMenu(
      int id, Inventory playerInv, Container backing, @Nullable VehicleInventory vehicle, VehicleInventory.InventoryStyle style, int channels
   ) {
      super((MenuType)ModMenus.VEHICLE_INVENTORY.get(), id);
      this.backing = backing;
      this.vehicle = vehicle;
      this.style = style;
      this.channels = Math.max(1, channels);
      this.slotsPerChannel = Math.max(1, backing.getContainerSize() / this.channels);
      this.totalRows = backing.getContainerSize() / 9;
      backing.startOpen(playerInv.player);
      int layoutRows;
      if (style == VehicleInventory.InventoryStyle.BULK) {
         this.visibleRows = 0;
         this.view = null;
         this.cargoSlots = backing.getContainerSize();
         layoutRows = this.bulkRows() * 2;

         for (int i = 0; i < this.cargoSlots; i++) {
            this.addSlot(new VehicleInventoryMenu.CargoSlot(backing, i, -2000, -2000, i / this.slotsPerChannel));
         }
      } else {
         this.visibleRows = Math.min(this.totalRows, 7);
         this.view = new VehicleInventoryMenu.ScrollView(backing, this.visibleRows * 9);
         this.cargoSlots = this.visibleRows * 9;
         layoutRows = this.visibleRows;

         for (int row = 0; row < this.visibleRows; row++) {
            for (int col = 0; col < 9; col++) {
               this.addSlot(new VehicleInventoryMenu.CargoSlot(this.view, col + row * 9, 8 + col * 18, 18 + row * 18, -1));
            }
         }
      }

      int offset = (layoutRows - 4) * 18;

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 103 + row * 18 + offset));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(playerInv, col, 8 + col * 18, 161 + offset));
      }
   }

   public VehicleInventory.InventoryStyle getStyle() {
      return this.style;
   }

   public int getChannels() {
      return this.channels;
   }

   public int bulkCols() {
      int square = (int)Math.ceil(Math.sqrt(this.channels));
      return Math.max(2, Math.min(3, square));
   }

   public int bulkRows() {
      int cols = this.bulkCols();
      return (this.channels + cols - 1) / cols;
   }

   public int getVisibleRows() {
      return this.style == VehicleInventory.InventoryStyle.BULK ? this.bulkRows() * 2 : this.visibleRows;
   }

   public int getScrollRow() {
      return this.scrollRow;
   }

   public int maxScrollRow() {
      return this.style == VehicleInventory.InventoryStyle.BULK ? 0 : Math.max(0, this.totalRows - this.visibleRows);
   }

   public boolean isScrollable() {
      return this.maxScrollRow() > 0;
   }

   public void setScrollRow(int row) {
      this.scrollRow = Mth.clamp(row, 0, this.maxScrollRow());
   }

   private int channelStart(int channel) {
      return channel * this.slotsPerChannel;
   }

   private int channelEnd(int channel) {
      return Math.min(this.channelStart(channel) + this.slotsPerChannel, this.cargoSlots);
   }

   public ItemStack bulkTypeOf(int channel) {
      for (int i = this.channelStart(channel); i < this.channelEnd(channel); i++) {
         ItemStack stack = ((Slot)this.slots.get(i)).getItem();
         if (!stack.isEmpty()) {
            return stack;
         }
      }

      return ItemStack.EMPTY;
   }

   public int bulkCountOf(int channel) {
      int total = 0;

      for (int i = this.channelStart(channel); i < this.channelEnd(channel); i++) {
         total += ((Slot)this.slots.get(i)).getItem().getCount();
      }

      return total;
   }

   public int bulkCapacityOf(int channel) {
      ItemStack type = this.bulkTypeOf(channel);
      int perSlot = type.isEmpty() ? 64 : type.getMaxStackSize();
      return this.slotsPerChannel * perSlot;
   }

   private int channelOf(ItemStack stack) {
      if (stack.isEmpty()) {
         return -1;
      }

      for (int channel = 0; channel < this.channels; channel++) {
         ItemStack type = this.bulkTypeOf(channel);
         if (!type.isEmpty() && ItemStack.isSameItemSameComponents(type, stack)) {
            return channel;
         }
      }

      return -1;
   }

   private boolean canAccept(ItemStack stack, int channel) {
      if (this.vehicle != null) {
         if (!this.vehicle.canPlaceIntoStorage()) {
            return false;
         }

         if (!this.vehicle.canStoreItem(stack)) {
            return false;
         }
      }

      if (this.style != VehicleInventory.InventoryStyle.BULK) {
         return true;
      }

      ItemStack type = this.bulkTypeOf(channel);
      return !type.isEmpty() ? ItemStack.isSameItemSameComponents(type, stack) : this.channelOf(stack) < 0;
   }

   public boolean clickMenuButton(Player player, int id) {
      if (this.style == VehicleInventory.InventoryStyle.BULK) {
         if (id == 1000) {
            return this.depositCarried();
         }

         int quick = id - 1200;
         if (quick >= 0 && quick < this.channels) {
            return this.quickMoveOut(quick);
         }

         int channel = id - 1100;
         return channel >= 0 && channel < this.channels ? this.withdrawStack(channel) : false;
      } else if (id == 2000) {
         return this.sortGrid();
      } else if (this.isScrollable() && this.view != null) {
         int row = Mth.clamp(id, 0, this.maxScrollRow());
         this.scrollRow = row;
         this.view.setRowOffset(row);
         return true;
      } else {
         return false;
      }
   }

   private boolean sortGrid() {
      int size = this.backing.getContainerSize();
      List<ItemStack> merged = new ArrayList<>();

      for (int i = 0; i < size; i++) {
         ItemStack stack = this.backing.getItem(i);
         if (!stack.isEmpty()) {
            ItemStack copy = stack.copy();

            for (ItemStack m : merged) {
               if (m.getCount() < m.getMaxStackSize() && ItemStack.isSameItemSameComponents(m, copy)) {
                  int move = Math.min(m.getMaxStackSize() - m.getCount(), copy.getCount());
                  m.grow(move);
                  copy.shrink(move);
                  if (copy.isEmpty()) {
                     break;
                  }
               }
            }

            if (!copy.isEmpty()) {
               merged.add(copy);
            }
         }
      }

      merged.sort((a, b) -> {
         int byId = itemKey(a).compareTo(itemKey(b));
         return byId != 0 ? byId : Integer.compare(b.getCount(), a.getCount());
      });

      for (int i = 0; i < size; i++) {
         this.backing.setItem(i, i < merged.size() ? merged.get(i) : ItemStack.EMPTY);
      }

      this.backing.setChanged();
      return true;
   }

   private static String itemKey(ItemStack stack) {
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      return id == null ? "" : id.toString();
   }

   private boolean depositCarried() {
      ItemStack carried = this.getCarried();
      if (carried.isEmpty()) {
         return false;
      }

      this.moveItemStackTo(carried, 0, this.cargoSlots, false);
      this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
      return true;
   }

   private ItemStack takeStack(int channel) {
      ItemStack result = ItemStack.EMPTY;

      for (int i = this.channelStart(channel); i < this.channelEnd(channel) && (result.isEmpty() || result.getCount() < result.getMaxStackSize()); i++) {
         Slot slot = (Slot)this.slots.get(i);
         ItemStack stack = slot.getItem();
         if (!stack.isEmpty()) {
            if (result.isEmpty()) {
               result = stack.copy();
               int take = Math.min(result.getMaxStackSize(), stack.getCount());
               result.setCount(take);
               stack.shrink(take);
            } else {
               if (!ItemStack.isSameItemSameComponents(result, stack)) {
                  continue;
               }

               int take = Math.min(result.getMaxStackSize() - result.getCount(), stack.getCount());
               result.grow(take);
               stack.shrink(take);
            }

            if (stack.isEmpty()) {
               slot.set(ItemStack.EMPTY);
            } else {
               slot.setChanged();
            }
         }
      }

      return result;
   }

   private void returnToChannel(int channel, ItemStack stack) {
      for (int i = this.channelStart(channel); i < this.channelEnd(channel) && !stack.isEmpty(); i++) {
         Slot slot = (Slot)this.slots.get(i);
         ItemStack current = slot.getItem();
         if (current.isEmpty()) {
            slot.set(stack.split(Math.min(stack.getCount(), stack.getMaxStackSize())));
         } else if (ItemStack.isSameItemSameComponents(current, stack)) {
            int space = current.getMaxStackSize() - current.getCount();
            if (space > 0) {
               int moved = Math.min(space, stack.getCount());
               current.grow(moved);
               stack.shrink(moved);
               slot.setChanged();
            }
         }
      }
   }

   private boolean withdrawStack(int channel) {
      if (!this.getCarried().isEmpty()) {
         return false;
      }

      ItemStack result = this.takeStack(channel);
      if (result.isEmpty()) {
         return false;
      }

      this.setCarried(result);
      return true;
   }

   private boolean quickMoveOut(int channel) {
      ItemStack result = this.takeStack(channel);
      if (result.isEmpty()) {
         return false;
      }

      this.moveItemStackTo(result, this.cargoSlots, this.slots.size(), true);
      if (!result.isEmpty()) {
         this.returnToChannel(channel, result);
      }

      return true;
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack result = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot.hasItem()) {
         ItemStack stack = slot.getItem();
         result = stack.copy();
         if (this.cargoSlots == 0) {
            int hotbarStart = this.slots.size() - 9;
            if (index < hotbarStart) {
               if (!this.moveItemStackTo(stack, hotbarStart, this.slots.size(), false)) {
                  return ItemStack.EMPTY;
               }
            } else if (!this.moveItemStackTo(stack, 0, hotbarStart, false)) {
               return ItemStack.EMPTY;
            }
         } else if (index < this.cargoSlots) {
            if (!this.moveItemStackTo(stack, this.cargoSlots, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(stack, 0, this.cargoSlots, false)) {
            return ItemStack.EMPTY;
         }

         if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }
      }

      return result;
   }

   public boolean stillValid(Player player) {
      return !(this.vehicle instanceof Entity entity) ? this.backing.stillValid(player) : entity.isAlive() && entity.distanceTo(player) < 8.0;
   }

   public void removed(Player player) {
      super.removed(player);
      this.backing.stopOpen(player);
   }

   private class CargoSlot extends Slot {
      private final int channel;

      CargoSlot(Container container, int index, int x, int y, int channel) {
         super(container, index, x, y);
         this.channel = channel;
      }

      public boolean mayPlace(ItemStack stack) {
         return VehicleInventoryMenu.this.canAccept(stack, this.channel);
      }
   }

   private static class ScrollView implements Container {
      private final Container backing;
      private final int size;
      private int rowOffset;

      ScrollView(Container backing, int size) {
         this.backing = backing;
         this.size = size;
      }

      void setRowOffset(int rowOffset) {
         this.rowOffset = rowOffset;
      }

      private int map(int index) {
         return index + this.rowOffset * 9;
      }

      public int getContainerSize() {
         return this.size;
      }

      public boolean isEmpty() {
         for (int i = 0; i < this.size; i++) {
            if (!this.getItem(i).isEmpty()) {
               return false;
            }
         }

         return true;
      }

      public ItemStack getItem(int index) {
         return this.backing.getItem(this.map(index));
      }

      public ItemStack removeItem(int index, int count) {
         return this.backing.removeItem(this.map(index), count);
      }

      public ItemStack removeItemNoUpdate(int index) {
         return this.backing.removeItemNoUpdate(this.map(index));
      }

      public void setItem(int index, ItemStack stack) {
         this.backing.setItem(this.map(index), stack);
      }

      public int getMaxStackSize() {
         return this.backing.getMaxStackSize();
      }

      public boolean canPlaceItem(int index, ItemStack stack) {
         return this.backing.canPlaceItem(this.map(index), stack);
      }

      public void setChanged() {
         this.backing.setChanged();
      }

      public boolean stillValid(Player player) {
         return this.backing.stillValid(player);
      }

      public void clearContent() {
         this.backing.clearContent();
      }
   }
}

package com.raiiiden.fracturepoint.workstation;

import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.gear.PatchSlots;
import com.raiiiden.fracturepoint.init.FPMenus;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WorkstationMenu extends AbstractContainerMenu {
   public static final int INVENTORY_X = 8;
   public static final int INVENTORY_Y = 84;
   public static final int BENCH_WIDTH = 256;
   public static final int BENCH_HEIGHT = 222;
   public static final int BENCH_INVENTORY_X = 48;
   public static final int BENCH_INVENTORY_Y = 140;
   public static final int BENCH_GRID_X = 64;
   public static final int BENCH_GRID_Y = 36;
   public static final int BENCH_OUTPUT_X = 172;
   public static final int BENCH_OUTPUT_Y = 54;
   public static final int EDIT_TARGET_X = 142;
   public static final int EDIT_TARGET_Y = 32;
   public static final int EDIT_PARTS_Y = 70;
   public static final int EDIT_PATCHES_Y = 108;
   public static final int EDIT_SLOT_STEP = 22;
   public static final int TAB_CRAFT = 0;
   public static final int TAB_EDIT = 1;
   public static final int BUTTON_TAB = 0;
   public static final int BUTTON_SELECT = 10;
   public static final int BUTTON_MOVE = 40;
   public static final float TILT_STEP = 2.5F;
   public static final int MOVE_LEFT = 0;
   public static final int MOVE_RIGHT = 1;
   public static final int MOVE_UP = 2;
   public static final int MOVE_DOWN = 3;
   public static final int MOVE_IN = 4;
   public static final int MOVE_OUT = 5;
   public static final int MOVE_RESET = 6;
   private final Container container;
   private final WorkstationBlock.WorkstationKind kind;
   private final ContainerData data;
   private final GearEditSlots edit = new GearEditSlots();
   private int tab = 0;
   private int selectedPart = -1;

   public WorkstationMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
      this(id, inventory, WorkstationMenu.OpenData.read(inventory, buf));
   }

   private WorkstationMenu(int id, Inventory inventory, WorkstationMenu.OpenData open) {
      this(id, inventory, open.kind(), open.container(), new SimpleContainerData(4));
   }

   public WorkstationMenu(int id, Inventory inventory, WorkstationBlock.WorkstationKind kind, Container container, ContainerData data) {
      super((MenuType)FPMenus.WORKSTATION.get(), id);
      this.kind = kind;
      this.container = container;
      this.data = data;
      checkContainerSize(container, kind.totalSlots());
      checkContainerDataCount(data, 4);
      container.startOpen(inventory.player);
      this.addStationSlots();
      this.addPlayerInventory(inventory);
      if (kind == WorkstationBlock.WorkstationKind.BALLISTICS_BENCH) {
         this.addEditSlots();
      }

      this.addDataSlots(data);
   }

   private void addStationSlots() {
      switch (this.kind) {
         case INDUSTRIAL_PRESS:
            for (int i = 0; i < 3; i++) {
               this.addSlot(new Slot(this.container, i, 26 + i * 18, 17));
            }

            this.addSlot(new WorkstationMenu.FuelSlot(this.container, this.kind.fuelSlot(), 44, 56));
            this.addSlot(new WorkstationMenu.OutputSlot(this.container, this.kind.outputSlot(), 122, 33));
            break;
         case BALLISTICS_BENCH:
            for (int row = 0; row < 3; row++) {
               for (int col = 0; col < 3; col++) {
                  this.addSlot(new WorkstationMenu.CraftSlot(this.container, col + row * 3, 64 + col * 18, 36 + row * 18));
               }
            }

            this.addSlot(new WorkstationMenu.OutputSlot(this.container, this.kind.outputSlot(), 172, 54) {
               public boolean isActive() {
                  return WorkstationMenu.this.tab == 0;
               }
            });
      }
   }

   private void addEditSlots() {
      this.addSlot(new GearEditSlots.TargetSlot(this.edit.target(), 142, 32, this::editing));
      this.addSlot(this.edit.new PartSlot(0, 142, 70, this::editing));
      this.addSlot(this.edit.new PartSlot(1, 164, 70, this::editing));
      this.addSlot(this.edit.new PartSlot(2, 186, 70, this::editing));

      for (int i = 0; i < 4; i++) {
         this.addSlot(this.edit.new PartSlot(3 + i, 142 + (3 + i) * 22, 70, this::editing));
      }

      for (int i = 0; i < 8; i++) {
         this.addSlot(this.edit.new PartSlot(7 + i, 142 + i * 22, 108, this::editing));
      }
   }

   private boolean editing() {
      return this.tab == 1;
   }

   private void addPlayerInventory(Inventory inventory) {
      boolean bench = this.kind == WorkstationBlock.WorkstationKind.BALLISTICS_BENCH;
      int x = bench ? 48 : 8;
      int y = bench ? 140 : 84;

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col + row * 9 + 9, x + col * 18, y + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inventory, col, x + col * 18, y + 58));
      }
   }

   public int tab() {
      return this.tab;
   }

   public int selectedPart() {
      return this.selectedPart;
   }

   public GearEditSlots edit() {
      return this.edit;
   }

   public boolean clickMenuButton(@NotNull Player player, int id) {
      if (this.kind != WorkstationBlock.WorkstationKind.BALLISTICS_BENCH) {
         return false;
      } else if (id == 0 || id == 1) {
         this.tab = id - 0;
         return true;
      } else if (id >= 10 && id < 25) {
         int part = id - 10;
         this.selectedPart = this.selectedPart == part ? -1 : part;
         return true;
      } else {
         return id >= 40 && id <= 46 ? this.move(id - 40) : false;
      }
   }

   public boolean canMoveSelected() {
      return this.selectedPart >= 0
         && (this.selectedPart == 0 || this.edit.patchSlot(this.selectedPart) != null || this.edit.isTiltable(this.selectedPart))
         && !this.edit.parts().getItem(this.selectedPart).isEmpty();
   }

   public boolean placeSelectedPatch(int face, float x, float y) {
      if (this.canMoveSelected() && this.edit.patchSlot(this.selectedPart) != null && Float.isFinite(x) && Float.isFinite(y)) {
         PatchSlots.setPlace(this.edit.gear(), this.edit.patchSlot(this.selectedPart).id(), face, x, y);
         this.edit.target().setChanged();
         return true;
      } else {
         return false;
      }
   }

   private boolean move(int direction) {
      if (!this.canMoveSelected()) {
         return false;
      }

      ItemStack gear = this.edit.gear();
      if (this.selectedPart == 0) {
         switch (direction) {
            case 0:
               GoggleMount.nudge(gear, 0, 0.25F);
               break;
            case 1:
               GoggleMount.nudge(gear, 0, -0.25F);
               break;
            case 2:
               GoggleMount.nudge(gear, 1, 0.25F);
               break;
            case 3:
               GoggleMount.nudge(gear, 1, -0.25F);
               break;
            case 4:
               GoggleMount.nudge(gear, 2, 0.25F);
               break;
            case 5:
               GoggleMount.nudge(gear, 2, -0.25F);
               break;
            case 6:
               GoggleMount.setOffset(gear, new float[3]);
               break;
            default:
               return false;
         }
      } else if (this.edit.accessorySlot(this.selectedPart) != null) {
         ArmorDefinition.AccessorySlot slot = this.edit.accessorySlot(this.selectedPart);

         float step = switch (direction) {
            case 2 -> 2.5F;
            case 3 -> -2.5F;
            default -> Float.NaN;
            case 6 -> 0.0F;
         };
         if (Float.isNaN(step) || !HelmetAccessories.nudgeTilt(gear, slot, step)) {
            return false;
         }
      } else {
         String slot = this.edit.patchSlot(this.selectedPart).id();
         switch (direction) {
            case 0:
               PatchSlots.nudge(gear, slot, -0.125F, 0.0F);
               break;
            case 1:
               PatchSlots.nudge(gear, slot, 0.125F, 0.0F);
               break;
            case 2:
               PatchSlots.nudge(gear, slot, 0.0F, 0.125F);
               break;
            case 3:
               PatchSlots.nudge(gear, slot, 0.0F, -0.125F);
               break;
            case 4:
            case 5:
            default:
               return false;
            case 6:
               PatchSlots.setPlace(gear, slot, -1, 0.0F, 0.0F);
         }
      }

      this.edit.target().setChanged();
      return true;
   }

   public void fill(Player player, @Nullable WorkstationRecipe recipe) {
      if (this.kind == WorkstationBlock.WorkstationKind.BALLISTICS_BENCH && this.tab == 0) {
         int grid = this.kind.inputSlots();
         if (recipe == null) {
            for (int i = 0; i < grid; i++) {
               ItemStack stack = this.container.getItem(i);
               if (!stack.isEmpty()) {
                  this.container.setItem(i, ItemStack.EMPTY);
                  player.getInventory().placeItemBackInInventory(stack);
               }
            }
         } else {
            int[] used = new int[grid];

            for (SizedIngredient ingredient : recipe.sizedIngredients()) {
               int needed = ingredient.count();

               for (int i = 0; i < grid && needed > 0; i++) {
                  ItemStack stack = this.container.getItem(i);
                  if (!stack.isEmpty() && ingredient.test(stack)) {
                     int take = Math.min(needed, stack.getCount() - used[i]);
                     if (take > 0) {
                        used[i] += take;
                        needed -= take;
                     }
                  }
               }

               Inventory inventory = player.getInventory();

               for (int s = 0; s < inventory.items.size() && needed > 0; s++) {
                  ItemStack from = (ItemStack)inventory.items.get(s);
                  if (!from.isEmpty() && ingredient.test(from)) {
                     while (needed > 0 && !from.isEmpty()) {
                        int slot = this.gridSlotFor(from, grid);
                        if (slot < 0) {
                           break;
                        }

                        ItemStack into = this.container.getItem(slot);
                        int room = into.isEmpty() ? from.getMaxStackSize() : into.getMaxStackSize() - into.getCount();
                        int move = Math.min(Math.min(needed, room), from.getCount());
                        if (move <= 0) {
                           break;
                        }

                        if (into.isEmpty()) {
                           this.container.setItem(slot, from.copyWithCount(move));
                        } else {
                           into.grow(move);
                        }

                        used[slot] += move;
                        from.shrink(move);
                        needed -= move;
                     }
                  }
               }
            }
         }

         this.container.setChanged();
         this.broadcastChanges();
      }
   }

   private int gridSlotFor(ItemStack stack, int grid) {
      for (int i = 0; i < grid; i++) {
         ItemStack into = this.container.getItem(i);
         if (!into.isEmpty() && ItemStack.isSameItemSameComponents(into, stack) && into.getCount() < into.getMaxStackSize()) {
            return i;
         }
      }

      for (int i = 0; i < grid; i++) {
         if (this.container.getItem(i).isEmpty()) {
            return i;
         }
      }

      return -1;
   }

   public WorkstationBlock.WorkstationKind getKind() {
      return this.kind;
   }

   public int getProgressScaled(int width) {
      int progress = this.data.get(0);
      int max = this.data.get(1);
      return max <= 0 ? 0 : Math.min(width, progress * width / max);
   }

   public int getFuelScaled(int height) {
      int burn = this.data.get(2);
      int max = this.data.get(3);
      return max <= 0 ? 0 : Math.min(height, burn * height / max);
   }

   public boolean isBurning() {
      return this.data.get(2) > 0;
   }

   public boolean stillValid(@NotNull Player player) {
      return this.container.stillValid(player);
   }

   public void removed(@NotNull Player player) {
      super.removed(player);
      this.clearContainer(player, this.edit.target());
      this.container.stopOpen(player);
   }

   @NotNull
   public ItemStack quickMoveStack(@NotNull Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (!slot.hasItem()) {
         return ItemStack.EMPTY;
      }

      ItemStack stack = slot.getItem();
      ItemStack original = stack.copy();
      int stationEnd = this.kind.totalSlots();
      int inventoryStart = stationEnd;
      int hotbarStart = inventoryStart + 27;
      int end = inventoryStart + 36;
      if (index >= end) {
         if (!this.moveItemStackTo(stack, inventoryStart, end, true)) {
            return ItemStack.EMPTY;
         }

         slot.set(stack.isEmpty() ? ItemStack.EMPTY : stack);
         return ItemStack.EMPTY;
      } else {
         if (this.editing()
            && index >= inventoryStart
            && GearEditSlots.isEditable(stack)
            && !((Slot)this.slots.get(end)).hasItem()
            && this.moveItemStackTo(stack, end, end + 1, false)) {
            slot.setChanged();
            return ItemStack.EMPTY;
         }

         if (index < stationEnd) {
            if (!this.moveItemStackTo(stack, inventoryStart, end, true)) {
               return ItemStack.EMPTY;
            }

            if (index == this.kind.outputSlot()) {
               slot.onQuickCraft(stack, original);
            }
         } else {
            boolean moved = false;
            if (this.kind.hasFuel() && stack.getBurnTime(null) > 0) {
               moved = this.moveItemStackTo(stack, this.kind.fuelSlot(), this.kind.fuelSlot() + 1, false);
            }

            if (!moved && !this.editing()) {
               moved = this.moveItemStackTo(stack, 0, this.kind.inputSlots(), false);
            }

            if (!moved) {
               if (index < hotbarStart) {
                  moved = this.moveItemStackTo(stack, hotbarStart, end, false);
               } else {
                  moved = this.moveItemStackTo(stack, inventoryStart, hotbarStart, false);
               }
            }

            if (!moved) {
               return ItemStack.EMPTY;
            }
         }

         if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(player, stack);
         return original;
      }
   }

   private class CraftSlot extends Slot {
      CraftSlot(Container container, int slot, int x, int y) {
         super(container, slot, x, y);
      }

      public boolean isActive() {
         return WorkstationMenu.this.tab == 0;
      }
   }

   private static class FuelSlot extends Slot {
      FuelSlot(Container container, int slot, int x, int y) {
         super(container, slot, x, y);
      }

      public boolean mayPlace(@NotNull ItemStack stack) {
         return stack.getBurnTime(null) > 0;
      }
   }

   private record OpenData(WorkstationBlock.WorkstationKind kind, Container container) {
      static WorkstationMenu.OpenData read(Inventory inventory, FriendlyByteBuf buf) {
         BlockPos pos = buf.readBlockPos();
         WorkstationBlock.WorkstationKind kind = WorkstationBlock.WorkstationKind.byOrdinal(buf.readByte());
         Container container = (Container)(inventory.player.level().getBlockEntity(pos) instanceof WorkstationBlockEntity station
            ? station
            : new SimpleContainer(kind.totalSlots()));
         return new WorkstationMenu.OpenData(kind, container);
      }
   }

   private static class OutputSlot extends Slot {
      OutputSlot(Container container, int slot, int x, int y) {
         super(container, slot, x, y);
      }

      public boolean mayPlace(@NotNull ItemStack stack) {
         return false;
      }
   }
}

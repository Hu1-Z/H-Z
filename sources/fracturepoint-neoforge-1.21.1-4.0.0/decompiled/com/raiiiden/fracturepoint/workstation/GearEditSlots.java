package com.raiiiden.fracturepoint.workstation;

import com.raiiiden.fracturepoint.gear.FilterActions;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.gear.PatchSlots;
import com.raiiiden.fracturepoint.gear.Respirator;
import com.raiiiden.fracturepoint.item.BatteryItem;
import com.raiiiden.fracturepoint.item.PatchItem;
import com.raiiiden.fracturepoint.pack.AccessoryDefinition;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class GearEditSlots {
   public static final int GOGGLES = 0;
   public static final int BATTERY = 1;
   public static final int FILTER = 2;
   public static final int FIRST_ACCESSORY = 3;
   public static final int MAX_ACCESSORIES = 4;
   public static final int FIRST_PATCH = 7;
   public static final int MAX_PATCHES = 8;
   public static final int PART_COUNT = 15;
   private final SimpleContainer target = new SimpleContainer(1);
   private final GearEditSlots.Parts parts = new GearEditSlots.Parts();

   public Container target() {
      return this.target;
   }

   public Container parts() {
      return this.parts;
   }

   public ItemStack gear() {
      return this.target.getItem(0);
   }

   public List<ArmorDefinition.PatchSlot> patchSlots() {
      return PatchSlots.slots(this.gear());
   }

   public boolean shows(int part) {
      ItemStack gear = this.gear();
      if (gear.isEmpty()) {
         return false;
      }

      return switch (part) {
         case 0, 1 -> GoggleMount.canMount(gear);
         case 2 -> Respirator.isRespirator(gear);
         default -> part >= 7 ? part - 7 < this.patchSlots().size() : this.accessorySlot(part) != null;
      };
   }

   public boolean accepts(int part, ItemStack stack) {
      ItemStack gear = this.gear();
      if (!this.shows(part)) {
         return false;
      }

      return switch (part) {
         case 0 -> GoggleMount.accepts(gear, stack);
         case 1 -> stack.getItem() instanceof BatteryItem;
         case 2 -> FilterActions.filterOf(stack) != null && Respirator.filterLeft(gear) < Respirator.capacity(gear);
         default -> part >= 7
            ? stack.getItem() instanceof PatchItem
            : HelmetAccessories.accepts(this.accessorySlot(part), stack) && HelmetAccessories.available(gear, this.accessorySlot(part));
      };
   }

   public ArmorDefinition.PatchSlot patchSlot(int part) {
      int index = part - 7;
      List<ArmorDefinition.PatchSlot> slots = this.patchSlots();
      return index >= 0 && index < slots.size() ? slots.get(index) : null;
   }

   public ArmorDefinition.AccessorySlot accessorySlot(int part) {
      int index = part - 3;
      if (index >= 0 && index < 4) {
         List<ArmorDefinition.AccessorySlot> slots = HelmetAccessories.slots(this.gear());
         return index < slots.size() ? slots.get(index) : null;
      } else {
         return null;
      }
   }

   public boolean isTiltable(int part) {
      ArmorDefinition.AccessorySlot slot = this.accessorySlot(part);
      if (slot == null) {
         return false;
      }

      AccessoryDefinition fitted = HelmetAccessories.fitted(this.gear(), slot);
      return fitted != null && fitted.tiltLimit() > 0.0F;
   }

   public boolean isLocked(int part) {
      ArmorDefinition.AccessorySlot slot = this.accessorySlot(part);
      return slot != null && HelmetAccessories.heldBy(this.gear(), slot) != null;
   }

   public static boolean isEditable(ItemStack stack) {
      return GoggleMount.canMount(stack) || Respirator.isRespirator(stack) || !HelmetAccessories.slots(stack).isEmpty() || !PatchSlots.slots(stack).isEmpty();
   }

   public final class PartSlot extends Slot {
      private final BooleanSupplier editing;

      public PartSlot(int part, int x, int y, BooleanSupplier editing) {
         super(GearEditSlots.this.parts, part, x, y);
         this.editing = editing;
      }

      public int part() {
         return this.getContainerSlot();
      }

      public boolean isActive() {
         return this.editing.getAsBoolean() && GearEditSlots.this.shows(this.part());
      }

      public boolean mayPlace(@NotNull ItemStack stack) {
         return this.isActive() && !this.hasItem() && GearEditSlots.this.accepts(this.part(), stack);
      }

      public boolean mayPickup(@NotNull Player player) {
         return this.isActive() && !GearEditSlots.this.isLocked(this.part());
      }

      public int getMaxStackSize() {
         return 1;
      }
   }

   private final class Parts implements Container {
      public int getContainerSize() {
         return 15;
      }

      public boolean isEmpty() {
         return false;
      }

      @NotNull
      public ItemStack getItem(int part) {
         ItemStack gear = GearEditSlots.this.gear();
         if (!GearEditSlots.this.shows(part)) {
            return ItemStack.EMPTY;
         }

         return switch (part) {
            case 0 -> GoggleMount.goggles(gear);
            case 1 -> GoggleMount.battery(gear);
            case 2 -> ItemStack.EMPTY;
            default -> part >= 7
               ? PatchSlots.get(gear, GearEditSlots.this.patchSlot(part).id())
               : HelmetAccessories.get(gear, GearEditSlots.this.accessorySlot(part).id());
         };
      }

      @NotNull
      public ItemStack removeItem(int part, int count) {
         ItemStack stack = this.getItem(part);
         if (!stack.isEmpty() && count > 0) {
            this.setItem(part, ItemStack.EMPTY);
            return stack;
         } else {
            return ItemStack.EMPTY;
         }
      }

      @NotNull
      public ItemStack removeItemNoUpdate(int part) {
         return this.removeItem(part, 1);
      }

      public void setItem(int part, @NotNull ItemStack stack) {
         ItemStack gear = GearEditSlots.this.gear();
         if (GearEditSlots.this.shows(part)) {
            switch (part) {
               case 0:
                  GoggleMount.setGoggles(gear, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
                  break;
               case 1:
                  GoggleMount.setBattery(gear, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
                  break;
               case 2:
                  FilterActions.InstallFilter filter = FilterActions.filterOf(stack);
                  if (filter != null) {
                     Respirator.setFilterLeft(gear, filter.capacity() > 0 ? filter.capacity() : Respirator.capacity(gear));
                  }
                  break;
               default:
                  if (part >= 7) {
                     PatchSlots.set(gear, GearEditSlots.this.patchSlot(part).id(), stack);
                  } else {
                     HelmetAccessories.set(gear, GearEditSlots.this.accessorySlot(part).id(), stack);
                  }
            }

            this.setChanged();
         }
      }

      public int getMaxStackSize() {
         return 1;
      }

      public void setChanged() {
         GearEditSlots.this.target.setChanged();
      }

      public boolean stillValid(@NotNull Player player) {
         return true;
      }

      public void clearContent() {
      }
   }

   public static final class TargetSlot extends Slot {
      private final BooleanSupplier editing;

      public TargetSlot(Container container, int x, int y, BooleanSupplier editing) {
         super(container, 0, x, y);
         this.editing = editing;
      }

      public boolean isActive() {
         return this.editing.getAsBoolean();
      }

      public boolean mayPlace(@NotNull ItemStack stack) {
         return this.isActive() && GearEditSlots.isEditable(stack);
      }

      public int getMaxStackSize() {
         return 1;
      }
   }
}

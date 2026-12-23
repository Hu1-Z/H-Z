package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.init.FPComponents;
import com.raiiiden.fracturepoint.item.BackpackUpgradeItem;
import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class GearStorage extends ItemStackHandler {
   private static final String UPGRADE = "backpack_upgrade";
   private final ItemStack stack;
   private final ArmorDefinition.Storage spec;

   public GearStorage(ItemStack stack, ArmorDefinition.Storage spec) {
      super(spec.capacity());
      this.stack = stack;
      this.spec = spec;
      ItemContainerContents contents = (ItemContainerContents)stack.get((DataComponentType)FPComponents.STORAGE.get());
      if (contents != null) {
         contents.copyInto(this.stacks);
      }
   }

   public static Optional<GearStorage> of(ItemStack stack) {
      ArmorDefinition armor = Gear.of(stack);
      return armor != null && armor.storage() != null ? Optional.of(new GearStorage(stack, armor.storage())) : Optional.empty();
   }

   public static List<GearStorage> ammoSources(Player player) {
      List<GearStorage> sources = new ArrayList<>();

      for (ItemStack worn : GearMenus.worn(player)) {
         of(worn).filter(storage -> storage.spec().ammoSource()).ifPresent(sources::add);
      }

      return sources;
   }

   public ArmorDefinition.Storage spec() {
      return this.spec;
   }

   public ItemStack stack() {
      return this.stack;
   }

   public int unlockedSlots() {
      return Math.min(this.getSlots(), this.spec.slots(tier(this.stack)));
   }

   public static int tier(ItemStack gear) {
      ItemStack upgrade = upgrade(gear);
      return upgrade.getItem() instanceof BackpackUpgradeItem item ? item.tier() : 1;
   }

   public static ItemStack upgrade(ItemStack gear) {
      return StackData.fitted(gear, "backpack_upgrade");
   }

   public static void setUpgrade(ItemStack gear, ItemStack upgrade) {
      StackData.setFitted(gear, "backpack_upgrade", upgrade);
   }

   public boolean hasItemsFrom(int slot) {
      for (int i = slot; i < this.getSlots(); i++) {
         if (!this.getStackInSlot(i).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public int totalCount() {
      int total = 0;

      for (int i = 0; i < this.getSlots(); i++) {
         total += this.getStackInSlot(i).getCount();
      }

      return total;
   }

   public boolean isItemValid(int slot, @NotNull ItemStack candidate) {
      if (slot >= this.unlockedSlots()) {
         return false;
      }

      ArmorDefinition armor = Gear.of(candidate);
      return armor != null && armor.storage() != null ? false : candidate.getItem().canFitInsideContainerItems();
   }

   public int getSlotLimit(int slot) {
      return this.spec.maxStack();
   }

   protected int getStackLimit(int slot, @NotNull ItemStack candidate) {
      return candidate.getMaxStackSize() > 1 ? this.spec.maxStack() : 1;
   }

   protected void onContentsChanged(int slot) {
      if (this.stacks.stream().allMatch(ItemStack::isEmpty)) {
         this.stack.remove((DataComponentType)FPComponents.STORAGE.get());
      } else {
         this.stack.set((DataComponentType)FPComponents.STORAGE.get(), ItemContainerContents.fromItems(this.stacks));
      }
   }

   public ItemStack insert(ItemStack incoming) {
      ItemStack remaining = incoming.copy();

      for (int i = 0; i < this.unlockedSlots() && !remaining.isEmpty(); i++) {
         remaining = this.insertItem(i, remaining, false);
      }

      return remaining;
   }

   public ItemStack extractLast() {
      for (int i = this.getSlots() - 1; i >= 0; i--) {
         ItemStack inSlot = this.getStackInSlot(i);
         if (!inSlot.isEmpty()) {
            return this.extractItem(i, inSlot.getCount(), false);
         }
      }

      return ItemStack.EMPTY;
   }
}

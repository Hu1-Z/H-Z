package top.cnpcplus.transport;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.controllers.data.TransportLocation;

public final class TransportFare {
   public static final String KEY = "CnpcPlusTransportFare";
   public static final int SLOTS = 9;

   private TransportFare() {
   }

   public static CompoundTag of(TransportLocation location) {
      return ((TransportVisualMeta)location).cnpcplus$getFare();
   }

   public static List<ItemStack> items(CompoundTag fare, Provider registries) {
      List<ItemStack> items = new ArrayList<>(9);

      for (int i = 0; i < 9; i++) {
         String slot = Integer.toString(i);
         items.add(fare.contains(slot) ? ItemStack.parse(registries, fare.getCompound(slot)).orElse(ItemStack.EMPTY) : ItemStack.EMPTY);
      }

      return items;
   }

   public static CompoundTag save(boolean enabled, List<ItemStack> items, Provider registries) {
      CompoundTag tag = new CompoundTag();
      if (enabled) {
         tag.putBoolean("Enabled", true);
      }

      for (int i = 0; i < 9; i++) {
         ItemStack stack = items.get(i);
         if (!stack.isEmpty()) {
            tag.put(Integer.toString(i), stack.save(registries));
         }
      }

      return tag;
   }

   public static List<TransportFare.Requirement> requirements(Inventory inventory, List<ItemStack> costs) {
      ArrayList<TransportFare.Requirement> requirements = new ArrayList<>();

      for (int i = 0; i < costs.size(); i++) {
         ItemStack stack = costs.get(i);
         if (!stack.isEmpty() && !costs.subList(0, i).stream().anyMatch(other -> ItemStack.isSameItemSameComponents(stack, other))) {
            int needed = 0;
            int owned = 0;

            for (ItemStack cost : costs) {
               if (ItemStack.isSameItemSameComponents(stack, cost)) {
                  needed += cost.getCount();
               }
            }

            for (ItemStack item : inventory.items) {
               if (ItemStack.isSameItemSameComponents(stack, item)) {
                  owned += item.getCount();
               }
            }

            requirements.add(new TransportFare.Requirement(stack, needed, owned));
         }
      }

      return requirements;
   }

   public static boolean pay(Inventory inventory, List<ItemStack> costs, boolean consume) {
      int[] allocated = new int[inventory.items.size()];
      boolean hasCost = false;

      for (ItemStack cost : costs) {
         if (!cost.isEmpty()) {
            hasCost = true;
            int remaining = cost.getCount();

            for (int i = 0; i < allocated.length && remaining > 0; i++) {
               ItemStack stack = (ItemStack)inventory.items.get(i);
               if (ItemStack.isSameItemSameComponents(cost, stack)) {
                  int count = Math.min(remaining, stack.getCount() - allocated[i]);
                  allocated[i] += count;
                  remaining -= count;
               }
            }

            if (remaining != 0) {
               return false;
            }
         }
      }

      if (hasCost && consume) {
         for (int i = 0; i < allocated.length; i++) {
            if (allocated[i] > 0) {
               ((ItemStack)inventory.items.get(i)).shrink(allocated[i]);
            }
         }

         inventory.setChanged();
      }

      return hasCost;
   }

   public record Requirement(ItemStack sample, int needed, int owned) {
      public boolean affordable() {
         return this.owned >= this.needed;
      }
   }
}

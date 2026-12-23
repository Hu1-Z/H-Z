package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.item.BackpackUpgradeItem;
import com.raiiiden.fracturepoint.item.BatteryItem;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class GearInteractions {
   private GearInteractions() {
   }

   public static boolean gearOntoSlot(ItemStack gear, Slot slot, Player player) {
      ItemStack inSlot = slot.getItem();
      if (inSlot.isEmpty()) {
         if (!player.isShiftKeyDown()) {
            return false;
         }

         ItemStack removed = takeOut(gear, player);
         if (removed.isEmpty()) {
            return false;
         }

         slot.set(removed);
         playRemove(player);
         return true;
      } else {
         Optional<ItemStack> remaining = putIn(gear, inSlot.copy(), player);
         if (remaining.isEmpty()) {
            return false;
         }

         slot.set(remaining.get());
         playInsert(player);
         return true;
      }
   }

   public static boolean cursorOntoGear(ItemStack gear, ItemStack carried, SlotAccess access, Player player) {
      if (carried.isEmpty()) {
         ItemStack removed = takeOut(gear, player);
         if (removed.isEmpty()) {
            return false;
         }

         access.set(removed);
         playRemove(player);
         return true;
      } else {
         Optional<ItemStack> remaining = putIn(gear, carried.copy(), player);
         if (remaining.isEmpty()) {
            return false;
         }

         access.set(remaining.get());
         playInsert(player);
         return true;
      }
   }

   private static Optional<ItemStack> putIn(ItemStack gear, ItemStack offered, Player player) {
      if (GoggleMount.accepts(gear, offered) && !GoggleMount.hasGoggles(gear)) {
         GoggleMount.setGoggles(gear, offered.split(1));
         return Optional.of(offered);
      }

      if (offered.getItem() instanceof BatteryItem && GoggleMount.canMount(gear) && !GoggleMount.hasBattery(gear)) {
         GoggleMount.setBattery(gear, offered.split(1));
         return Optional.of(offered);
      }

      if (HelmetAccessories.fit(gear, offered)) {
         return Optional.of(offered);
      }

      Optional<GearStorage> storage = GearStorage.of(gear);
      if (storage.isEmpty()) {
         return Optional.empty();
      }

      if (offered.getItem() instanceof BackpackUpgradeItem upgrade) {
         int current = GearStorage.tier(gear);
         if (upgrade.tier() > current && upgrade.tier() <= storage.get().spec().maxTier()) {
            ItemStack previous = GearStorage.upgrade(gear);
            GearStorage.setUpgrade(gear, offered.split(1));
            if (!previous.isEmpty()) {
               if (offered.isEmpty()) {
                  return Optional.of(previous);
               }

               player.getInventory().placeItemBackInInventory(previous);
            }

            return Optional.of(offered);
         } else {
            return Optional.empty();
         }
      } else {
         ItemStack leftover = storage.get().insert(offered);
         return leftover.getCount() == offered.getCount() ? Optional.empty() : Optional.of(leftover);
      }
   }

   private static ItemStack takeOut(ItemStack gear, Player player) {
      if (GoggleMount.hasBattery(gear)) {
         ItemStack battery = GoggleMount.battery(gear);
         GoggleMount.setBattery(gear, ItemStack.EMPTY);
         return battery;
      }

      if (GoggleMount.hasGoggles(gear)) {
         ItemStack goggles = GoggleMount.goggles(gear);
         GoggleMount.setGoggles(gear, ItemStack.EMPTY);
         return goggles;
      }

      ItemStack accessory = HelmetAccessories.takeLast(gear);
      if (!accessory.isEmpty()) {
         return accessory;
      }

      Optional<GearStorage> storage = GearStorage.of(gear);
      if (storage.isPresent()) {
         ItemStack stored = storage.get().extractLast();
         if (!stored.isEmpty()) {
            return stored;
         }
      }

      ItemStack patch = PatchSlots.detachLast(gear);
      if (!patch.isEmpty()) {
         return patch;
      }

      if (storage.isPresent() && !GearStorage.upgrade(gear).isEmpty()) {
         ItemStack upgrade = GearStorage.upgrade(gear);
         int lowerTier = Math.max(1, ((BackpackUpgradeItem)upgrade.getItem()).tier() - 1);
         if (storage.get().hasItemsFrom(storage.get().spec().slots(lowerTier))) {
            player.displayClientMessage(Component.translatable("message.fracturepoint.storage.clear_first").withStyle(ChatFormatting.RED), true);
            return ItemStack.EMPTY;
         } else {
            GearStorage.setUpgrade(gear, ItemStack.EMPTY);
            return upgrade;
         }
      } else {
         return ItemStack.EMPTY;
      }
   }

   private static void playInsert(Player player) {
      player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
   }

   private static void playRemove(Player player) {
      player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
   }
}

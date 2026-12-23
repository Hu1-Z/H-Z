package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

public final class GearMenus {
   private GearMenus() {
   }

   public static void open(Player player, ItemStack gear) {
      if (player instanceof ServerPlayer serverPlayer && !GearStorage.of(gear).isEmpty()) {
         serverPlayer.openMenu(
            new SimpleMenuProvider((id, inventory, ignored) -> new GearMenu(id, inventory, gear), gear.getHoverName()),
            buffer -> ItemStack.STREAM_CODEC.encode(buffer, gear)
         );
         player.playSound((SoundEvent)SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.8F, 1.0F);
      }
   }

   public static void openWorn(Player player) {
      ItemStack stack = wornStorage(player);
      if (!stack.isEmpty()) {
         open(player, stack);
      }
   }

   public static ItemStack wornStorage(Player player) {
      List<ItemStack> worn = worn(player);

      for (ItemStack stack : worn) {
         ArmorDefinition armor = Gear.of(stack);
         if (armor != null && armor.storage() != null && armor.storage().style() == ArmorDefinition.StorageStyle.BACKPACK) {
            return stack;
         }
      }

      for (ItemStack stack : worn) {
         if (GearStorage.of(stack).isPresent()) {
            return stack;
         }
      }

      return ItemStack.EMPTY;
   }

   public static List<ItemStack> worn(Player player) {
      List<ItemStack> out = new ArrayList<>();

      for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.CHEST, EquipmentSlot.HEAD, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack stack = player.getItemBySlot(slot);
         if (!stack.isEmpty()) {
            out.add(stack);
         }
      }

      CuriosApi.getCuriosInventory(player).ifPresent(inventory -> inventory.getCurios().values().forEach(handler -> {
         for (int i = 0; i < handler.getStacks().getSlots(); i++) {
            ItemStack stackx = handler.getStacks().getStackInSlot(i);
            if (!stackx.isEmpty()) {
               out.add(stackx);
            }
         }
      }));
      return out;
   }
}

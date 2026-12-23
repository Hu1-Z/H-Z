package ru.liko.warbornrenewed.sound;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;

@EventBusSubscriber(modid = "warbornrenewed")
public final class WarbornSoundHandler {
   private WarbornSoundHandler() {
   }

   @SubscribeEvent
   public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (!player.level().isClientSide()) {
            if (player.tickCount >= 20) {
               EquipmentSlot slot = event.getSlot();
               if (slot.isArmor()) {
                  ItemStack previous = event.getFrom();
                  ItemStack current = event.getTo();
                  boolean previousEmpty = previous.isEmpty();
                  boolean currentEmpty = current.isEmpty();
                  boolean itemChanged = previousEmpty != currentEmpty || !ItemStack.isSameItem(previous, current);
                  if (itemChanged) {
                     if (isWarbornArmor(previous)) {
                        WarbornSoundPlayer.playArmorUnequip(player, slot);
                     }

                     if (isWarbornArmor(current)) {
                        WarbornSoundPlayer.playArmorEquip(player, slot);
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isWarbornArmor(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof WarbornArmorItem;
   }
}

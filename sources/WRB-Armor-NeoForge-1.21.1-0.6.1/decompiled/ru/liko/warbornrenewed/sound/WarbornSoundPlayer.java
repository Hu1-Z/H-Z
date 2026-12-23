package ru.liko.warbornrenewed.sound;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;
import ru.liko.warbornrenewed.registry.ModSoundEvents;

public final class WarbornSoundPlayer {
   private static final float DEFAULT_VOLUME = 1.0F;

   private WarbornSoundPlayer() {
   }

   public static void playArmorEquip(Player player, EquipmentSlot slot) {
      SoundEvent sound = slot == EquipmentSlot.HEAD ? (SoundEvent)ModSoundEvents.ARMOR_HELMET_EQUIP.get() : (SoundEvent)ModSoundEvents.ARMOR_BODY_EQUIP.get();
      play(player, sound, 1.0F);
   }

   public static void playArmorUnequip(Player player, EquipmentSlot slot) {
      SoundEvent sound = slot == EquipmentSlot.HEAD
         ? (SoundEvent)ModSoundEvents.ARMOR_HELMET_UNEQUIP.get()
         : (SoundEvent)ModSoundEvents.ARMOR_BODY_UNEQUIP.get();
      play(player, sound, 1.0F);
   }

   public static void playVisionToggle(Player player, ItemStack helmetStack, boolean activated) {
      if (helmetStack.getItem() instanceof WarbornArmorItem armorItem) {
         boolean thermalOnly = armorItem.hasVisionCapability("thermal") && !armorItem.hasVisionCapability("nvg");
         SoundEvent sound = thermalOnly
            ? (activated ? (SoundEvent)ModSoundEvents.VISION_THERMAL_ENABLE.get() : (SoundEvent)ModSoundEvents.VISION_THERMAL_DISABLE.get())
            : (activated ? (SoundEvent)ModSoundEvents.VISION_NVG_ENABLE.get() : (SoundEvent)ModSoundEvents.VISION_NVG_DISABLE.get());
         play(player, sound, activated ? 0.95F : 1.05F);
      }
   }

   private static void play(Player player, SoundEvent sound, float pitch) {
      if (sound != null) {
         if (player.level().isClientSide()) {
            player.playSound(sound, 1.0F, pitch);
         } else {
            player.level().playSound(null, player.getX(), player.getY() + player.getEyeHeight(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, pitch);
         }
      }
   }
}

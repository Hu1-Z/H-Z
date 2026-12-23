package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class Visor {
   private static final String OPEN = "helmet_top_open";

   private Visor() {
   }

   public static ArmorDefinition.Toggle toggle(ItemStack stack) {
      ArmorDefinition armor = Gear.of(stack);
      return armor != null ? armor.toggle() : null;
   }

   public static boolean isOpen(ItemStack stack) {
      CompoundTag tag = StackData.tag(stack);
      return tag != null && tag.getBoolean("helmet_top_open");
   }

   public static void setOpen(ItemStack stack, boolean open) {
      if (open != isOpen(stack)) {
         StackData.edit(stack, tag -> {
            if (open) {
               tag.putBoolean("helmet_top_open", true);
            } else {
               tag.remove("helmet_top_open");
            }
         });
      }
   }

   public static boolean blocksVision(LivingEntity entity) {
      ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
      ArmorDefinition.Toggle toggle = toggle(helmet);
      return toggle != null && toggle.disablesVisionWhenOpen() && isOpen(helmet);
   }
}

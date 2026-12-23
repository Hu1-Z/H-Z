package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.item.AccessoryItem;
import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.AccessoryDefinition;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import java.util.List;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class HelmetAccessories {
   private static final String PREFIX = "fp_accessory_";
   private static final String TILT = "fp_accessory_tilt_";
   private static final String LIGHT_ON = "fp_accessory_light_on";

   private HelmetAccessories() {
   }

   public static List<ArmorDefinition.AccessorySlot> slots(ItemStack helmet) {
      if (helmet.isEmpty()) {
         return List.of();
      }

      ArmorDefinition gear = Gear.of(helmet);
      return gear == null ? List.of() : gear.accessories();
   }

   @Nullable
   public static AccessoryDefinition definition(ItemStack stack) {
      return stack.getItem() instanceof AccessoryItem item ? item.definition() : null;
   }

   public static boolean accepts(@Nullable ArmorDefinition.AccessorySlot slot, ItemStack offered) {
      AccessoryDefinition accessory = definition(offered);
      return slot != null && accessory != null && slot.accepts().containsKey(accessory.kind());
   }

   @Nullable
   public static AccessoryDefinition fitted(ItemStack helmet, ArmorDefinition.AccessorySlot slot) {
      if (!available(helmet, slot)) {
         return null;
      }

      AccessoryDefinition accessory = definition(get(helmet, slot.id()));
      return accessory != null && slot.accepts().containsKey(accessory.kind()) ? accessory : null;
   }

   public static boolean available(ItemStack helmet, ArmorDefinition.AccessorySlot slot) {
      if (slot.requires().isEmpty()) {
         return true;
      }

      ArmorDefinition.AccessorySlot under = slot(helmet, slot.requires());
      return under != null && fitted(helmet, under) != null;
   }

   @Nullable
   public static ArmorDefinition.AccessorySlot heldBy(ItemStack helmet, ArmorDefinition.AccessorySlot slot) {
      for (ArmorDefinition.AccessorySlot other : slots(helmet)) {
         if (other.requires().equals(slot.id()) && !get(helmet, other.id()).isEmpty()) {
            return other;
         }
      }

      return null;
   }

   @Nullable
   public static ArmorDefinition.AccessorySlot slot(ItemStack helmet, String id) {
      for (ArmorDefinition.AccessorySlot slot : slots(helmet)) {
         if (slot.id().equals(id)) {
            return slot;
         }
      }

      return null;
   }

   public static float tilt(ItemStack helmet, String slot) {
      CompoundTag tag = StackData.tag(helmet);
      return tag == null ? 0.0F : tag.getFloat("fp_accessory_tilt_" + slot);
   }

   public static void setTilt(ItemStack helmet, String slot, float angle) {
      if (angle == 0.0F) {
         if (StackData.tag(helmet) != null) {
            StackData.edit(helmet, tag -> tag.remove("fp_accessory_tilt_" + slot));
         }
      } else {
         StackData.edit(helmet, tag -> tag.putFloat("fp_accessory_tilt_" + slot, angle));
      }
   }

   public static boolean nudgeTilt(ItemStack helmet, ArmorDefinition.AccessorySlot slot, float delta) {
      AccessoryDefinition fitted = fitted(helmet, slot);
      if (fitted != null && !(fitted.tiltLimit() <= 0.0F)) {
         float limit = fitted.tiltLimit();
         float angle = delta == 0.0F ? 0.0F : Math.round((tilt(helmet, slot.id()) + delta) * 2.0F) / 2.0F;
         setTilt(helmet, slot.id(), Math.max(-limit, Math.min(limit, angle)));
         return true;
      } else {
         return false;
      }
   }

   public static ItemStack get(ItemStack helmet, String slot) {
      return StackData.fitted(helmet, "fp_accessory_" + slot);
   }

   public static void set(ItemStack helmet, String slot, ItemStack accessory) {
      if (accessory.isEmpty()) {
         setTilt(helmet, slot, 0.0F);
      }

      ItemStack value = accessory.isEmpty() ? ItemStack.EMPTY : accessory.copyWithCount(1);
      StackData.setFitted(helmet, "fp_accessory_" + slot, value);
   }

   public static boolean fit(ItemStack helmet, ItemStack offered) {
      for (ArmorDefinition.AccessorySlot slot : slots(helmet)) {
         if (accepts(slot, offered) && available(helmet, slot) && get(helmet, slot.id()).isEmpty()) {
            set(helmet, slot.id(), offered.split(1));
            return true;
         }
      }

      return false;
   }

   public static ItemStack takeLast(ItemStack helmet) {
      List<ArmorDefinition.AccessorySlot> slots = slots(helmet);

      for (int i = slots.size() - 1; i >= 0; i--) {
         ItemStack fitted = get(helmet, slots.get(i).id());
         if (!fitted.isEmpty() && heldBy(helmet, slots.get(i)) == null) {
            set(helmet, slots.get(i).id(), ItemStack.EMPTY);
            return fitted;
         }
      }

      return ItemStack.EMPTY;
   }

   @Nullable
   public static ArmorDefinition.AccessorySlot lampSlot(ItemStack helmet) {
      for (ArmorDefinition.AccessorySlot slot : slots(helmet)) {
         AccessoryDefinition fitted = fitted(helmet, slot);
         if (fitted != null && fitted.lamp() != null) {
            return slot;
         }
      }

      return null;
   }

   public static boolean lightOn(ItemStack helmet) {
      CompoundTag tag = StackData.tag(helmet);
      return tag != null && tag.getBoolean("fp_accessory_light_on");
   }

   public static void setLightOn(ItemStack helmet, boolean on) {
      if (on) {
         StackData.edit(helmet, tag -> tag.putBoolean("fp_accessory_light_on", true));
      } else if (StackData.tag(helmet) != null) {
         StackData.edit(helmet, tag -> tag.remove("fp_accessory_light_on"));
      }
   }

   public static boolean toggleLight(ItemStack helmet) {
      if (!helmet.isEmpty() && lampSlot(helmet) != null) {
         setLightOn(helmet, !lightOn(helmet));
         return true;
      } else {
         return false;
      }
   }

   public static void toggleLight(ServerPlayer player) {
      ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
      if (toggleLight(helmet)) {
         player.level()
            .playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.25F, lightOn(helmet) ? 1.8F : 1.5F);
      }
   }

   public static Component kindName(String kind) {
      return Component.translatableWithFallback("tooltip.fracturepoint.accessory.kind." + kind, kind.replace('_', ' '));
   }

   public static Component slotName(String slot) {
      String fallback = slot.replace('_', ' ');
      fallback = fallback.isEmpty() ? fallback : fallback.substring(0, 1).toUpperCase(Locale.ROOT) + fallback.substring(1);
      return Component.translatableWithFallback("gui.fracturepoint.bench.fitting." + slot, fallback);
   }
}

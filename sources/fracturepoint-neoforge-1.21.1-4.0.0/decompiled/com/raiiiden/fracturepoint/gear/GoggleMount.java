package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.item.BatteryItem;
import com.raiiiden.fracturepoint.item.GogglesItem;
import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.fracturepoint.pack.PackContent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class GoggleMount {
   public static final TagKey<Item> CAN_HAVE_GOGGLES = TagKey.create(Registries.ITEM, FracturePoint.id("can_have_goggles"));
   private static final String GOGGLES = "InsertedGoggles";
   private static final String BATTERY = "InsertedNVGBattery";
   private static final String OFFSET = "fp_goggle_offset";
   public static final float MAX_NUDGE = 2.0F;

   private GoggleMount() {
   }

   public static boolean canMount(ItemStack helmet) {
      if (helmet.isEmpty()) {
         return false;
      }

      ArmorDefinition armor = Gear.of(helmet);
      return armor != null ? armor.goggles() != null : helmet.is(CAN_HAVE_GOGGLES) || FPConfig.isConfiguredGoggleHelmet(helmet);
   }

   public static boolean accepts(ItemStack helmet, ItemStack goggles) {
      if (goggles.getItem() instanceof GogglesItem && canMount(helmet)) {
         ArmorDefinition armor = Gear.of(helmet);
         if (armor == null) {
            return true;
         }

         ArmorDefinition.GoggleMount mount = armor.goggles();
         if (mount.accepts().isEmpty()) {
            return true;
         }

         ResourceLocation id = BuiltInRegistries.ITEM.getKey(goggles.getItem());

         for (String entry : mount.accepts()) {
            if (entry.startsWith("#")) {
               if (goggles.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(entry.substring(1))))) {
                  return true;
               }
            } else if (ResourceLocation.parse(entry).equals(id)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static ItemStack goggles(ItemStack helmet) {
      return read(helmet, "InsertedGoggles");
   }

   public static GoggleDefinition gogglesDefinition(ItemStack helmet) {
      return PackContent.goggles(goggles(helmet));
   }

   public static boolean hasGoggles(ItemStack helmet) {
      return has(helmet, "InsertedGoggles");
   }

   public static void setGoggles(ItemStack helmet, ItemStack goggles) {
      write(helmet, "InsertedGoggles", goggles);
   }

   public static ItemStack battery(ItemStack helmet) {
      return read(helmet, "InsertedNVGBattery");
   }

   public static boolean hasBattery(ItemStack helmet) {
      return has(helmet, "InsertedNVGBattery");
   }

   public static void setBattery(ItemStack helmet, ItemStack battery) {
      write(helmet, "InsertedNVGBattery", battery);
   }

   public static boolean isPowered(ItemStack helmet) {
      GoggleDefinition goggles = gogglesDefinition(helmet);
      if (goggles == null) {
         return false;
      }

      if (!goggles.requiresBattery()) {
         return true;
      }

      ItemStack battery = battery(helmet);
      return battery.getItem() instanceof BatteryItem && BatteryItem.energy(battery) > 0;
   }

   public static void setBatteryEnergy(ItemStack helmet, int energy) {
      ItemStack battery = battery(helmet);
      if (battery.getItem() instanceof BatteryItem) {
         BatteryItem.setEnergy(battery, energy);
         setBattery(helmet, battery);
      }
   }

   public static float[] offset(ItemStack helmet) {
      CompoundTag tag = StackData.tag(helmet);
      if (tag != null && tag.contains("fp_goggle_offset")) {
         float[] out = new float[3];
         ListTag list = tag.getList("fp_goggle_offset", 5);

         for (int i = 0; i < 3 && i < list.size(); i++) {
            out[i] = list.getFloat(i);
         }

         return out;
      } else {
         return new float[3];
      }
   }

   public static float[] offset(ItemStack helmet, float[] base) {
      float[] nudge = offset(helmet);
      float[] out = base == null ? new float[3] : (float[])base.clone();

      for (int i = 0; i < 3; i++) {
         out[i] += nudge[i];
      }

      return out;
   }

   public static void nudge(ItemStack helmet, int axis, float delta) {
      float[] now = offset(helmet);
      now[axis] = Math.max(-2.0F, Math.min(2.0F, Math.round((now[axis] + delta) * 4.0F) / 4.0F));
      setOffset(helmet, now);
   }

   public static void setOffset(ItemStack helmet, float[] offset) {
      if (offset[0] == 0.0F && offset[1] == 0.0F && offset[2] == 0.0F) {
         if (StackData.tag(helmet) != null) {
            StackData.edit(helmet, tag -> tag.remove("fp_goggle_offset"));
         }
      } else {
         ListTag list = new ListTag();

         for (float value : offset) {
            list.add(FloatTag.valueOf(value));
         }

         StackData.edit(helmet, tag -> tag.put("fp_goggle_offset", list));
      }
   }

   private static ItemStack read(ItemStack helmet, String key) {
      return StackData.fitted(helmet, key);
   }

   private static boolean has(ItemStack helmet, String key) {
      return StackData.hasFitted(helmet, key);
   }

   private static void write(ItemStack helmet, String key, ItemStack value) {
      StackData.setFitted(helmet, key, value);
   }
}

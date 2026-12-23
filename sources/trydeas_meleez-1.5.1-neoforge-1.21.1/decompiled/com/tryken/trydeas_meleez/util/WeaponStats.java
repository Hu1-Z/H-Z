package com.tryken.trydeas_meleez.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class WeaponStats extends SimpleJsonResourceReloadListener {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Map<ResourceLocation, Double> datapackReachMap = new HashMap<>();
   private static final Map<Item, Double> fallbackReachMap = new HashMap<>();

   public WeaponStats() {
      super(GSON, "weapon_attributes");
   }

   protected void apply(Map<ResourceLocation, JsonElement> jsonMap, ResourceManager resourceManager, ProfilerFiller profiler) {
      datapackReachMap.clear();
      jsonMap.forEach((id, json) -> {
         try {
            JsonObject obj = GsonHelper.convertToJsonObject(json, "weapon_attributes");
            if (obj.has("attributes")) {
               JsonObject attributes = GsonHelper.getAsJsonObject(obj, "attributes");
               if (attributes.has("attack_range")) {
                  double range = GsonHelper.getAsDouble(attributes, "attack_range");
                  datapackReachMap.put(id, range);
               }
            }
         } catch (Exception var6) {
         }
      });
   }

   public static void registerReach(Item item, double reach) {
      fallbackReachMap.put(item, reach);
   }

   public static double getReach(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         try {
            Class<?> registryClass = Class.forName("net.bettercombat.logic.WeaponRegistry");
            Method getAttributesMethod = registryClass.getMethod("getAttributes", ItemStack.class);
            Object attributes = getAttributesMethod.invoke(null, stack);
            if (attributes != null) {
               Method attackRangeMethod = attributes.getClass().getMethod("attackRange");
               if (attackRangeMethod.invoke(attributes) instanceof Number number && number.doubleValue() > 0.0) {
                  return number.doubleValue();
               }
            }
         } catch (Throwable var7) {
         }

         return getReach(stack.getItem());
      } else {
         return 0.0;
      }
   }

   public static double getReach(Item item) {
      if (item == null) {
         return 0.0;
      }

      try {
         Class<?> registryClass = Class.forName("net.bettercombat.logic.WeaponRegistry");
         Method getAttributesMethod = registryClass.getMethod("getAttributes", ItemStack.class);
         Object attributes = getAttributesMethod.invoke(null, new ItemStack(item));
         if (attributes != null) {
            Method attackRangeMethod = attributes.getClass().getMethod("attackRange");
            if (attackRangeMethod.invoke(attributes) instanceof Number number && number.doubleValue() > 0.0) {
               return number.doubleValue();
            }
         }
      } catch (Throwable var7) {
      }

      ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
      return itemId != null && datapackReachMap.containsKey(itemId) ? datapackReachMap.get(itemId) : fallbackReachMap.getOrDefault(item, 0.0);
   }
}

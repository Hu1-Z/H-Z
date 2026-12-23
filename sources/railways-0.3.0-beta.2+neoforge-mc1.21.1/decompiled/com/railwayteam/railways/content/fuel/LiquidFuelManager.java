package com.railwayteam.railways.content.fuel;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LiquidFuelManager {
   private static final Map<ResourceLocation, LiquidFuelType> CUSTOM_TYPE_MAP = new HashMap<>();
   private static final Map<Fluid, LiquidFuelType> FLUID_TO_TYPE_MAP = new IdentityHashMap<>();
   private static final Map<TagKey<Fluid>, LiquidFuelType> TAG_TO_TYPE_MAP = new IdentityHashMap<>();

   public static void clear() {
      CUSTOM_TYPE_MAP.clear();
      FLUID_TO_TYPE_MAP.clear();
      TAG_TO_TYPE_MAP.clear();
   }

   public static LiquidFuelType getTypeForFluid(Fluid fluid) {
      return FLUID_TO_TYPE_MAP.get(fluid);
   }

   @Nullable
   public static LiquidFuelType isInTag(Fluid fluid) {
      for (Entry<TagKey<Fluid>, LiquidFuelType> entry : TAG_TO_TYPE_MAP.entrySet()) {
         if (fluid.defaultFluidState().is(entry.getKey())) {
            return entry.getValue();
         }
      }

      return null;
   }

   public static void fillFluidMap() {
      for (Entry<ResourceLocation, LiquidFuelType> entry : CUSTOM_TYPE_MAP.entrySet()) {
         LiquidFuelType type = entry.getValue();

         for (Supplier<Fluid> delegate : type.getFluids()) {
            FLUID_TO_TYPE_MAP.put(delegate.get(), type);
         }

         for (Supplier<TagKey<Fluid>> delegate : type.getFluidTags()) {
            TAG_TO_TYPE_MAP.put(delegate.get(), type);
         }
      }
   }

   public static class ReloadListener extends SimpleJsonResourceReloadListener {
      private static final Gson GSON = new Gson();
      public static final LiquidFuelManager.ReloadListener INSTANCE = new LiquidFuelManager.ReloadListener();
      public static final String ID = "railways_liquid_fuel";

      protected ReloadListener() {
         super(GSON, "railways_liquid_fuel");
      }

      protected void apply(@NotNull Map<ResourceLocation, JsonElement> map, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profilerFiller) {
         LiquidFuelManager.clear();

         for (Entry<ResourceLocation, JsonElement> entry : map.entrySet()) {
            JsonElement element = entry.getValue();
            if (element.isJsonObject()) {
               ResourceLocation id = entry.getKey();
               JsonObject object = element.getAsJsonObject();
               LiquidFuelType type = LiquidFuelType.fromJson(object);
               if (type != null) {
                  LiquidFuelManager.CUSTOM_TYPE_MAP.put(id, type);
               }
            }
         }

         LiquidFuelManager.fillFluidMap();
      }
   }
}

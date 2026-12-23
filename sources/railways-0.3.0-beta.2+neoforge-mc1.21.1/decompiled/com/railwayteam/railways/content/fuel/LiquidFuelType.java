package com.railwayteam.railways.content.fuel;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public class LiquidFuelType {
   private final List<Supplier<Fluid>> fluids = new ArrayList<>();
   private final List<Supplier<TagKey<Fluid>>> fluidTags = new ArrayList<>();
   private int fuelTicks = 400;
   private boolean invalid = false;

   public List<Supplier<Fluid>> getFluids() {
      return this.fluids;
   }

   public List<Supplier<TagKey<Fluid>>> getFluidTags() {
      return this.fluidTags;
   }

   public int getFuelTicks() {
      return this.fuelTicks;
   }

   public boolean getInvalid() {
      return this.invalid;
   }

   public static LiquidFuelType fromJson(JsonObject object) {
      LiquidFuelType type = new LiquidFuelType();

      try {
         JsonElement fluidsElement = object.get("fluids");
         if (fluidsElement == null || !fluidsElement.isJsonArray()) {
            return null;
         }

         for (JsonElement element : fluidsElement.getAsJsonArray()) {
            if (element.isJsonPrimitive()) {
               JsonPrimitive primitive = element.getAsJsonPrimitive();
               if (primitive.isString()) {
                  try {
                     String string = primitive.getAsString();
                     if (string.startsWith("#")) {
                        TagKey<Fluid> tag = TagKey.create(Registries.FLUID, ResourceLocation.parse(primitive.getAsString().substring(1)));
                        if (tag != null) {
                           type.fluidTags.add(() -> tag);
                        }
                     } else {
                        Fluid fluid = (Fluid)BuiltInRegistries.FLUID.get(ResourceLocation.parse(primitive.getAsString()));
                        if (fluid != null) {
                           type.fluids.add(() -> fluid);
                        }
                     }
                  } catch (IllegalArgumentException var8) {
                  }
               }
            }
         }

         parseJsonPrimitive(object, "fuel_ticks", JsonPrimitive::isNumber, primitivex -> type.fuelTicks = primitivex.getAsInt());
         parseJsonPrimitive(object, "invalid", JsonPrimitive::isBoolean, primitivex -> type.invalid = primitivex.getAsBoolean());
      } catch (Exception var9) {
      }

      return type;
   }

   private static void parseJsonPrimitive(JsonObject object, String key, Predicate<JsonPrimitive> predicate, Consumer<JsonPrimitive> consumer) {
      JsonElement element = object.get(key);
      if (element != null && element.isJsonPrimitive()) {
         JsonPrimitive primitive = element.getAsJsonPrimitive();
         if (predicate.test(primitive)) {
            consumer.accept(primitive);
         }
      }
   }
}

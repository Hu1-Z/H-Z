package com.mrh0.createaddition.index;

import com.mojang.serialization.MapCodec;
import com.mrh0.createaddition.recipe.charging.ChargingRecipe;
import com.mrh0.createaddition.recipe.conditions.HasFluidTagCondition;
import com.mrh0.createaddition.recipe.liquid_burning.LiquidBurningRecipe;
import com.mrh0.createaddition.recipe.rolling.RollingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Serializer;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class CARecipes {
   public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, "createaddition");
   public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, "createaddition");
   public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS = DeferredRegister.create(
      NeoForgeRegistries.CONDITION_SERIALIZERS, "createaddition"
   );
   public static final Supplier<RecipeType<RollingRecipe>> ROLLING_TYPE = registerRecipeType("rolling");
   public static DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RollingRecipe>> ROLLING = SERIALIZERS.register(
      "rolling", () -> new Serializer(RollingRecipe::new)
   );
   public static final Supplier<RecipeType<ChargingRecipe>> CHARGING_TYPE = registerRecipeType("charging");
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ChargingRecipe>> CHARGING = SERIALIZERS.register(
      "charging", () -> new ChargingRecipe.Serializer(ChargingRecipe::new)
   );
   public static final Supplier<RecipeType<LiquidBurningRecipe>> LIQUID_BURNING_TYPE = registerRecipeType("liquid_burning");
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<LiquidBurningRecipe>> LIQUID_BURNING = SERIALIZERS.register(
      "liquid_burning", () -> new LiquidBurningRecipe.Serializer(LiquidBurningRecipe::new)
   );
   public static final Supplier<MapCodec<HasFluidTagCondition>> HAS_FLUID_TAG_CONDITION = CONDITION_CODECS.register(
      "has_fluid_tag", () -> HasFluidTagCondition.CODEC
   );

   private static <T extends Recipe<?>> Supplier<RecipeType<T>> registerRecipeType(String id) {
      return RECIPE_TYPES.register(id, () -> new RecipeType<T>() {
         @Override
         public String toString() {
            return id;
         }
      });
   }

   public static void register(IEventBus event) {
      SERIALIZERS.register(event);
      RECIPE_TYPES.register(event);
      CONDITION_CODECS.register(event);
   }
}

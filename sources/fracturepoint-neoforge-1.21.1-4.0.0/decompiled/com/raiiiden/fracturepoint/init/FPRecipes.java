package com.raiiiden.fracturepoint.init;

import com.raiiiden.fracturepoint.workstation.BatteryChargeRecipe;
import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FPRecipes {
   public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, "fracturepoint");
   public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, "fracturepoint");
   public static final DeferredHolder<RecipeType<?>, RecipeType<WorkstationRecipe>> INDUSTRIAL_PRESS_TYPE = type("industrial_press");
   public static final DeferredHolder<RecipeType<?>, RecipeType<WorkstationRecipe>> BALLISTICS_BENCH_TYPE = type("ballistics_bench");
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WorkstationRecipe>> INDUSTRIAL_PRESS_SERIALIZER = SERIALIZERS.register(
      "industrial_press", () -> new WorkstationRecipe.Serializer(INDUSTRIAL_PRESS_TYPE, WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS.defaultProcessTime())
   );
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WorkstationRecipe>> BALLISTICS_BENCH_SERIALIZER = SERIALIZERS.register(
      "ballistics_bench", () -> new WorkstationRecipe.Serializer(BALLISTICS_BENCH_TYPE, WorkstationBlock.WorkstationKind.BALLISTICS_BENCH.defaultProcessTime())
   );
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BatteryChargeRecipe>> BATTERY_CHARGE_SERIALIZER = SERIALIZERS.register(
      "battery_charge", () -> new BatteryChargeRecipe.Serializer(BALLISTICS_BENCH_TYPE)
   );

   private FPRecipes() {
   }

   private static DeferredHolder<RecipeType<?>, RecipeType<WorkstationRecipe>> type(String name) {
      return TYPES.register(name, () -> new FPRecipes.SimpleType("fracturepoint:" + name));
   }

   public static RecipeType<WorkstationRecipe> typeFor(WorkstationBlock.WorkstationKind kind) {
      return switch (kind) {
         case INDUSTRIAL_PRESS -> (RecipeType)INDUSTRIAL_PRESS_TYPE.get();
         case BALLISTICS_BENCH -> (RecipeType)BALLISTICS_BENCH_TYPE.get();
      };
   }

   private record SimpleType<T extends Recipe<?>>(String name) implements RecipeType<T> {
      @Override
      public String toString() {
         return this.name;
      }
   }
}

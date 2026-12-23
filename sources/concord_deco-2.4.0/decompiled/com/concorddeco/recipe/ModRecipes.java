package com.concorddeco.recipe;

import com.concorddeco.platform.Ids;
import com.concorddeco.platform.Reg;
import com.concorddeco.platform.Registrar;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

public final class ModRecipes {
   public static final Registrar<RecipeType<?>> TYPES = Registrar.of(Registries.RECIPE_TYPE);
   public static final Registrar<RecipeSerializer<?>> SERIALIZERS = Registrar.of(Registries.RECIPE_SERIALIZER);
   public static final Reg<RecipeType<WorkbenchShapedRecipe>> WORKBENCH_TYPE = TYPES.register(
      "workbench", () -> RecipeType.simple(Ids.of("concord_deco", "workbench"))
   );
   public static final Reg<RecipeSerializer<WorkbenchShapedRecipe>> WORKBENCH_SERIALIZER = SERIALIZERS.register(
      "workbench_shaped", WorkbenchShapedRecipeSerializer::new
   );
   public static final Reg<RecipeType<AgingRecipe>> AGING_TYPE = TYPES.register("aging", () -> RecipeType.simple(Ids.of("concord_deco", "aging")));
   public static final Reg<RecipeSerializer<AgingRecipe>> AGING_SERIALIZER = SERIALIZERS.register("aging", AgingRecipeSerializer::new);
   public static final Reg<RecipeType<RepaintRecipe>> REPAINT_TYPE = TYPES.register("repaint", () -> RecipeType.simple(Ids.of("concord_deco", "repaint")));
   public static final Reg<RecipeSerializer<RepaintRecipe>> REPAINT_SERIALIZER = SERIALIZERS.register("repaint", RepaintRecipeSerializer::new);
   public static final Reg<RecipeSerializer<UnwindRecipe>> UNWIND_SERIALIZER = SERIALIZERS.register("unwind", UnwindRecipeSerializer::new);

   private ModRecipes() {
   }

   public static void registerIngredients(RegisterEvent event) {
      event.register(Keys.INGREDIENT_TYPES, Ids.of("concord_deco", "whole"), () -> WholeIngredient.TYPE);
   }
}

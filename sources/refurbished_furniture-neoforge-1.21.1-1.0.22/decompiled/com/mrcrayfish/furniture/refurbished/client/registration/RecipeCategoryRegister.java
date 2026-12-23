package com.mrcrayfish.furniture.refurbished.client.registration;

import java.util.function.Function;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

public interface RecipeCategoryRegister {
   void applyCategory(RecipeBookType var1, RecipeBookCategories... var2);

   void applyAggregate(RecipeBookCategories var1, RecipeBookCategories... var2);

   void applyFinder(RecipeType<?> var1, Function<Recipe<?>, RecipeBookCategories> var2);
}

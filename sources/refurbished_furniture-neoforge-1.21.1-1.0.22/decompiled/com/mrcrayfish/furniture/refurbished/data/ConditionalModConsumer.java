package com.mrcrayfish.furniture.refurbished.data;

import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.resources.ResourceLocation;

@FunctionalInterface
public interface ConditionalModConsumer {
   void apply(String var1, ResourceLocation var2, RecipeBuilder var3);
}

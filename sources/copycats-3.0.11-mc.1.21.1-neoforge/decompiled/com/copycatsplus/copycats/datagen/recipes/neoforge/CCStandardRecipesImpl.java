package com.copycatsplus.copycats.datagen.recipes.neoforge;

import com.copycatsplus.copycats.datagen.recipes.gen.GeneratedRecipeBuilder;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

public class CCStandardRecipesImpl {
   public static GeneratedRecipeBuilder create(Supplier<ItemLike> result) {
      return new GeneratedRecipeBuilderNeoForge("/", result);
   }

   public static GeneratedRecipeBuilder create(ResourceLocation result) {
      return new GeneratedRecipeBuilderNeoForge("/", result);
   }
}

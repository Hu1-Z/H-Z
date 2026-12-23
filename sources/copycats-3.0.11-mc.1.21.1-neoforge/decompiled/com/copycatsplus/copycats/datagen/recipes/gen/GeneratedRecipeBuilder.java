package com.copycatsplus.copycats.datagen.recipes.gen;

import com.tterrag.registrate.util.entry.BlockEntry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public interface GeneratedRecipeBuilder {
   GeneratedRecipeBuilder returns(int var1);

   GeneratedRecipeBuilder unlockedBy(Supplier<? extends ItemLike> var1);

   GeneratedRecipeBuilder unlockedByTag(Supplier<TagKey<Item>> var1);

   GeneratedRecipeBuilder withSuffix(String var1);

   GeneratedRecipeBuilder.GeneratedRecipe viaShaped(UnaryOperator<ShapedRecipeBuilder> var1);

   GeneratedRecipeBuilder.GeneratedRecipe viaShapeless(UnaryOperator<ShapelessRecipeBuilder> var1);

   GeneratedRecipeBuilder requiresResultFeature();

   GeneratedRecipeBuilder requiresFeature(ResourceLocation var1);

   GeneratedRecipeBuilder requiresFeature(BlockEntry<?> var1);

   GeneratedRecipeBuilder requiresFeature(BlockEntry<?> var1, boolean var2);

   GeneratedRecipeBuilder requiresFeature(ResourceLocation var1, boolean var2);

   GeneratedRecipeBuilder.GeneratedRecipe handleConditions(Consumer<RecipeOutput> var1);

   GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder viaCooking(Supplier<? extends ItemLike> var1);

   GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder viaCookingTag(Supplier<TagKey<Item>> var1);

   GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder viaCookingIngredient(Supplier<Ingredient> var1);

   GeneratedRecipeBuilder.GeneratedStoneCuttingRecipeBuilder viaStonecutting(Supplier<? extends ItemLike> var1);

   GeneratedRecipeBuilder.GeneratedStoneCuttingRecipeBuilder viaStonecuttingTag(Supplier<TagKey<Item>> var1);

   GeneratedRecipeBuilder.GeneratedStoneCuttingRecipeBuilder viaStonecuttingIngredient(Supplier<Ingredient> var1);

   interface GeneratedCookingRecipeBuilder {
      GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder forDuration(int var1);

      GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder rewardXP(float var1);

      GeneratedRecipeBuilder.GeneratedRecipe inFurnace();

      GeneratedRecipeBuilder.GeneratedRecipe inFurnace(UnaryOperator<SimpleCookingRecipeBuilder> var1);

      GeneratedRecipeBuilder.GeneratedRecipe inSmoker();

      GeneratedRecipeBuilder.GeneratedRecipe inSmoker(UnaryOperator<SimpleCookingRecipeBuilder> var1);

      GeneratedRecipeBuilder.GeneratedRecipe inBlastFurnace();

      GeneratedRecipeBuilder.GeneratedRecipe inBlastFurnace(UnaryOperator<SimpleCookingRecipeBuilder> var1);
   }

   @FunctionalInterface
   interface GeneratedRecipe {
      void register(RecipeOutput var1);
   }

   interface GeneratedStoneCuttingRecipeBuilder {
      GeneratedRecipeBuilder.GeneratedRecipe create();
   }
}

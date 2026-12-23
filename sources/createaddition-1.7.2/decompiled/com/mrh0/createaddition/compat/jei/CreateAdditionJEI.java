package com.mrh0.createaddition.compat.jei;

import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CAItems;
import com.mrh0.createaddition.index.CARecipes;
import com.mrh0.createaddition.recipe.charging.ChargingRecipe;
import com.mrh0.createaddition.recipe.liquid_burning.LiquidBurningRecipe;
import com.mrh0.createaddition.recipe.rolling.RollingRecipe;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory.Builder;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory.Factory;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

@JeiPlugin
public class CreateAdditionJEI implements IModPlugin {
   private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("createaddition", "jei_plugin");
   public IIngredientManager ingredientManager;
   static final List<CreateRecipeCategory<?>> ALL = new ArrayList<>();

   @Nonnull
   public ResourceLocation getPluginUid() {
      return ID;
   }

   public void registerCategories(IRecipeCategoryRegistration registration) {
      ALL.clear();
      this.builder(ChargingRecipe.class)
         .addTypedRecipes(CARecipes.CHARGING_TYPE)
         .catalyst(CABlocks.TESLA_COIL::get)
         .itemIcon((ItemLike)CABlocks.TESLA_COIL.get())
         .emptyBackground(177, 53)
         .build("charging", ChargingCategory::new);
      this.builder(RollingRecipe.class)
         .addTypedRecipes(CARecipes.ROLLING_TYPE)
         .catalyst(CABlocks.ROLLING_MILL::get)
         .itemIcon((ItemLike)CABlocks.ROLLING_MILL.get())
         .emptyBackground(177, 53)
         .build("rolling", RollingMillCategory::new);
      this.builder(LiquidBurningRecipe.class)
         .addTypedRecipes(CARecipes.LIQUID_BURNING_TYPE)
         .catalyst(AllBlocks.BLAZE_BURNER::get)
         .itemIcon((ItemLike)AllBlocks.BLAZE_BURNER.get())
         .emptyBackground(177, 53)
         .build("liquid_burning", LiquidBurningCategory::new);
      ALL.forEach(xva$0 -> registration.addRecipeCategories(new IRecipeCategory[]{xva$0}));
   }

   public void registerRecipes(IRecipeRegistration registration) {
      this.ingredientManager = registration.getIngredientManager();
      ALL.forEach(c -> c.registerRecipes(registration));
   }

   public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
      ALL.forEach(c -> c.registerCatalysts(registration));
      registration.getJeiHelpers()
         .getRecipeType(ResourceLocation.fromNamespaceAndPath("create", "sandpaper_polishing"))
         .ifPresent(type -> registration.addRecipeCatalyst(new ItemStack((ItemLike)CAItems.DIAMOND_GRIT_SANDPAPER.get()), new RecipeType[]{type}));
   }

   private <T extends Recipe<?>> CreateAdditionJEI.CategoryBuilder<T> builder(Class<? extends T> recipeClass) {
      return new CreateAdditionJEI.CategoryBuilder<>(recipeClass);
   }

   private static class CategoryBuilder<T extends Recipe<?>> extends Builder<T> {
      public CategoryBuilder(Class<? extends T> recipeClass) {
         super(recipeClass);
      }

      public CreateRecipeCategory<T> build(ResourceLocation id, Factory<T> factory) {
         CreateRecipeCategory<T> category = super.build(id, factory);
         CreateAdditionJEI.ALL.add(category);
         return category;
      }

      public CreateRecipeCategory<T> build(String name, Factory<T> factory) {
         return this.build(CreateAddition.asResource(name), factory);
      }
   }
}

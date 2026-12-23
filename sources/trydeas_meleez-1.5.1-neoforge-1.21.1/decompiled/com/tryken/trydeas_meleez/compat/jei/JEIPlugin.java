package com.tryken.trydeas_meleez.compat.jei;

import com.tryken.trydeas_meleez.block.ModBlocks;
import com.tryken.trydeas_meleez.recipe.GuiRecipeLoader;
import javax.annotation.Nonnull;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

@JeiPlugin
public class JEIPlugin implements IModPlugin {
   @Nonnull
   public ResourceLocation getPluginUid() {
      return ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "jei_plugin");
   }

   public void registerCategories(IRecipeCategoryRegistration registration) {
      registration.addRecipeCategories(new IRecipeCategory[]{new InventorTableRecipeCategory(registration.getJeiHelpers().getGuiHelper())});
   }

   public void registerRecipes(IRecipeRegistration registration) {
      registration.addRecipes(InventorTableRecipeCategory.RECIPE_TYPE, GuiRecipeLoader.getAllRecipes().stream().toList());
   }

   public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
      registration.addRecipeCatalyst(new ItemStack((ItemLike)ModBlocks.INVENTOR_TABLE.get()), new RecipeType[]{InventorTableRecipeCategory.RECIPE_TYPE});
   }
}

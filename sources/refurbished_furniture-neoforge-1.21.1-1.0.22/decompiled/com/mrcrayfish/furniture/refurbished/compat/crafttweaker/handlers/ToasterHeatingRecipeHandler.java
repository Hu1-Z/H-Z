package com.mrcrayfish.furniture.refurbished.compat.crafttweaker.handlers;

import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.component.IDecomposedRecipe;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Input;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Output;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Processing;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler.For;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker.api.util.IngredientUtil;
import com.blamejared.crafttweaker.api.util.StringUtil;
import com.mrcrayfish.furniture.refurbished.compat.crafttweaker.CustomRecipeComponents;
import com.mrcrayfish.furniture.refurbished.crafting.ProcessingRecipe;
import com.mrcrayfish.furniture.refurbished.crafting.ToasterHeatingRecipe;
import java.util.Optional;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

@For(ToasterHeatingRecipe.class)
public class ToasterHeatingRecipeHandler implements IRecipeHandler<ToasterHeatingRecipe> {
   public String dumpToCommandString(
      IRecipeManager<? super ToasterHeatingRecipe> manager, RegistryAccess registryAccess, RecipeHolder<ToasterHeatingRecipe> holder
   ) {
      return "%s.addRecipe(%s, %s, %s, %s);"
         .formatted(
            manager.getCommandString(),
            StringUtil.quoteAndEscape(holder.id()),
            IIngredient.fromIngredient(((ToasterHeatingRecipe)holder.value()).getIngredient()).getCommandString(),
            IItemStack.ofMutable(((ToasterHeatingRecipe)holder.value()).getResult()).getCommandString(),
            ((ToasterHeatingRecipe)holder.value()).getTime()
         );
   }

   public <U extends Recipe<?>> boolean doesConflict(IRecipeManager<? super ToasterHeatingRecipe> manager, ToasterHeatingRecipe firstRecipe, U secondRecipe) {
      return secondRecipe instanceof ToasterHeatingRecipe toasterRecipe
         ? IngredientUtil.canConflict(firstRecipe.getIngredient(), toasterRecipe.getIngredient())
         : true;
   }

   public Optional<IDecomposedRecipe> decompose(
      IRecipeManager<? super ToasterHeatingRecipe> manager, RegistryAccess registryAccess, ToasterHeatingRecipe recipe
   ) {
      IDecomposedRecipe decomposedRecipe = IDecomposedRecipe.builder()
         .with(CustomRecipeComponents.Metadata.PROCESSING_CATEGORY, recipe.getCategory())
         .with(Input.INGREDIENTS, IIngredient.fromIngredient(recipe.getIngredient()))
         .with(Output.ITEMS, IItemStack.ofMutable(recipe.getResult()))
         .with(Processing.TIME, recipe.getTime())
         .build();
      return Optional.of(decomposedRecipe);
   }

   public Optional<ToasterHeatingRecipe> recompose(
      IRecipeManager<? super ToasterHeatingRecipe> manager, RegistryAccess registryAccess, IDecomposedRecipe recipe
   ) {
      ProcessingRecipe.Category category = (ProcessingRecipe.Category)recipe.getOrThrowSingle(CustomRecipeComponents.Metadata.PROCESSING_CATEGORY);
      Ingredient ingredient = ((IIngredient)recipe.getOrThrowSingle(Input.INGREDIENTS)).asVanillaIngredient();
      ItemStack result = ((IItemStack)recipe.getOrThrowSingle(Output.ITEMS)).getInternal();
      int time = (Integer)recipe.getOrThrowSingle(Processing.TIME);
      return Optional.of(new ToasterHeatingRecipe(category, ingredient, result, time));
   }
}

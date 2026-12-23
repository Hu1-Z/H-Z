package com.mrcrayfish.furniture.refurbished.compat.crafttweaker.handlers;

import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.component.IDecomposedRecipe;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Input;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Metadata;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Output;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Processing;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler.For;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker.api.util.IngredientUtil;
import com.blamejared.crafttweaker.api.util.StringUtil;
import com.mrcrayfish.furniture.refurbished.compat.crafttweaker.CustomRecipeComponents;
import com.mrcrayfish.furniture.refurbished.crafting.MicrowaveHeatingRecipe;
import com.mrcrayfish.furniture.refurbished.crafting.ProcessingRecipe;
import java.util.Optional;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

@For(MicrowaveHeatingRecipe.class)
public class MicrowaveHeatingRecipeHandler implements IRecipeHandler<MicrowaveHeatingRecipe> {
   public String dumpToCommandString(
      IRecipeManager<? super MicrowaveHeatingRecipe> manager, RegistryAccess registryAccess, RecipeHolder<MicrowaveHeatingRecipe> holder
   ) {
      return "%s.addRecipe(%s, %s, %s, %s);"
         .formatted(
            manager.getCommandString(),
            StringUtil.quoteAndEscape(holder.id()),
            IIngredient.fromIngredient(((MicrowaveHeatingRecipe)holder.value()).getIngredient()).getCommandString(),
            IItemStack.ofMutable(((MicrowaveHeatingRecipe)holder.value()).getResult()).getCommandString(),
            ((MicrowaveHeatingRecipe)holder.value()).getTime()
         );
   }

   public <U extends Recipe<?>> boolean doesConflict(IRecipeManager<? super MicrowaveHeatingRecipe> manager, MicrowaveHeatingRecipe firstRecipe, U secondRecipe) {
      return secondRecipe instanceof MicrowaveHeatingRecipe toasterRecipe
         ? IngredientUtil.canConflict(firstRecipe.getIngredient(), toasterRecipe.getIngredient())
         : true;
   }

   public Optional<IDecomposedRecipe> decompose(
      IRecipeManager<? super MicrowaveHeatingRecipe> manager, RegistryAccess registryAccess, MicrowaveHeatingRecipe recipe
   ) {
      IDecomposedRecipe decomposedRecipe = IDecomposedRecipe.builder()
         .with(CustomRecipeComponents.Metadata.PROCESSING_CATEGORY, recipe.getCategory())
         .with(Input.INGREDIENTS, IIngredient.fromIngredient(recipe.getIngredient()))
         .with(Output.ITEMS, IItemStack.ofMutable(recipe.getResult()))
         .with(Processing.TIME, recipe.getTime())
         .with(Metadata.GROUP, recipe.getGroup())
         .build();
      return Optional.of(decomposedRecipe);
   }

   public Optional<MicrowaveHeatingRecipe> recompose(
      IRecipeManager<? super MicrowaveHeatingRecipe> manager, RegistryAccess registryAccess, IDecomposedRecipe recipe
   ) {
      ProcessingRecipe.Category category = (ProcessingRecipe.Category)recipe.getOrThrowSingle(CustomRecipeComponents.Metadata.PROCESSING_CATEGORY);
      Ingredient ingredient = ((IIngredient)recipe.getOrThrowSingle(Input.INGREDIENTS)).asVanillaIngredient();
      ItemStack result = ((IItemStack)recipe.getOrThrowSingle(Output.ITEMS)).getInternal();
      int time = (Integer)recipe.getOrThrowSingle(Processing.TIME);
      return Optional.of(new MicrowaveHeatingRecipe(category, ingredient, result, time));
   }
}

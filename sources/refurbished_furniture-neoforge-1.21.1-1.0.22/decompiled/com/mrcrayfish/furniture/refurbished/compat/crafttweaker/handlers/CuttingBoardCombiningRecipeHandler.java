package com.mrcrayfish.furniture.refurbished.compat.crafttweaker.handlers;

import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.component.IDecomposedRecipe;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Input;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Output;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler.For;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker.api.util.StringUtil;
import com.mrcrayfish.furniture.refurbished.compat.crafttweaker.Plugin;
import com.mrcrayfish.furniture.refurbished.crafting.CuttingBoardCombiningRecipe;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

@For(CuttingBoardCombiningRecipe.class)
public class CuttingBoardCombiningRecipeHandler implements IRecipeHandler<CuttingBoardCombiningRecipe> {
   public String dumpToCommandString(
      IRecipeManager<? super CuttingBoardCombiningRecipe> manager, RegistryAccess registryAccess, RecipeHolder<CuttingBoardCombiningRecipe> holder
   ) {
      return String.format(
         "%s.addRecipe(%s, %s, %s);",
         manager.getCommandString(),
         StringUtil.quoteAndEscape(holder.id()),
         IItemStack.ofMutable(((CuttingBoardCombiningRecipe)holder.value()).getResult()).getCommandString(),
         "["
            + String.join(
               ", ",
               ((CuttingBoardCombiningRecipe)holder.value())
                  .getIngredients()
                  .stream()
                  .map(ingredient -> IIngredient.fromIngredient(ingredient).getCommandString())
                  .toArray(String[]::new)
            )
            + "]"
      );
   }

   public <U extends Recipe<?>> boolean doesConflict(
      IRecipeManager<? super CuttingBoardCombiningRecipe> manager, CuttingBoardCombiningRecipe firstRecipe, U secondRecipe
   ) {
      if (!(secondRecipe instanceof CuttingBoardCombiningRecipe)) {
         return false;
      }

      NonNullList<Ingredient> firstIngredients = firstRecipe.getIngredients();
      NonNullList<Ingredient> secondIngredients = secondRecipe.getIngredients();
      int minSize = Math.min(firstIngredients.size(), secondIngredients.size());

      for (int i = 0; i < minSize; i++) {
         if (Collections.disjoint(((Ingredient)firstIngredients.get(i)).getStackingIds(), ((Ingredient)secondIngredients.get(i)).getStackingIds())) {
            Plugin.LOGGER.error("Cutting Board combining inputs cannot be empty");
            return false;
         }
      }

      return true;
   }

   public Optional<IDecomposedRecipe> decompose(
      IRecipeManager<? super CuttingBoardCombiningRecipe> manager, RegistryAccess registryAccess, CuttingBoardCombiningRecipe recipe
   ) {
      IDecomposedRecipe decomposedRecipe = IDecomposedRecipe.builder()
         .with(Input.INGREDIENTS, recipe.getIngredients().stream().map(IIngredient::fromIngredient).collect(Collectors.toList()))
         .with(Output.ITEMS, IItemStack.ofMutable(recipe.getResult()))
         .build();
      return Optional.of(decomposedRecipe);
   }

   public Optional<CuttingBoardCombiningRecipe> recompose(
      IRecipeManager<? super CuttingBoardCombiningRecipe> manager, RegistryAccess registryAccess, IDecomposedRecipe recipe
   ) {
      Ingredient[] ingredients = recipe.getOrThrow(Input.INGREDIENTS).stream().map(IIngredient::asVanillaIngredient).toArray(Ingredient[]::new);
      ItemStack result = ((IItemStack)recipe.getOrThrowSingle(Output.ITEMS)).getInternal();
      return Optional.of(new CuttingBoardCombiningRecipe(NonNullList.of(Ingredient.EMPTY, ingredients), result));
   }
}

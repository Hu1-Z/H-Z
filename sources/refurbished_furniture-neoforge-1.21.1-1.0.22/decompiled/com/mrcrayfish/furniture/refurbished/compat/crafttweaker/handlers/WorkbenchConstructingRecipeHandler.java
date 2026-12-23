package com.mrcrayfish.furniture.refurbished.compat.crafttweaker.handlers;

import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.ingredient.IIngredientWithAmount;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.component.IDecomposedRecipe;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Input;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents.Output;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler.For;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker.api.util.StringUtil;
import com.mrcrayfish.furniture.refurbished.crafting.StackedIngredient;
import com.mrcrayfish.furniture.refurbished.crafting.WorkbenchContructingRecipe;
import java.util.AbstractCollection;
import java.util.AbstractList;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

@For(WorkbenchContructingRecipe.class)
public class WorkbenchConstructingRecipeHandler implements IRecipeHandler<WorkbenchContructingRecipe> {
   public String dumpToCommandString(
      IRecipeManager<? super WorkbenchContructingRecipe> manager, RegistryAccess registryAccess, RecipeHolder<WorkbenchContructingRecipe> holder
   ) {
      return String.format(
         "%s.addRecipe(%s, %s, %s);",
         manager.getCommandString(),
         StringUtil.quoteAndEscape(holder.id()),
         IItemStack.ofMutable(((WorkbenchContructingRecipe)holder.value()).getResult()).getCommandString(),
         "["
            + String.join(
               ", ",
               ((WorkbenchContructingRecipe)holder.value())
                  .getMaterials()
                  .stream()
                  .map(v -> IIngredient.fromIngredient(v.ingredient()).mul(v.count()).getCommandString())
                  .toArray(String[]::new)
            )
            + "]"
      );
   }

   public <U extends Recipe<?>> boolean doesConflict(
      IRecipeManager<? super WorkbenchContructingRecipe> manager, WorkbenchContructingRecipe firstRecipe, U secondRecipe
   ) {
      return false;
   }

   public Optional<IDecomposedRecipe> decompose(
      IRecipeManager<? super WorkbenchContructingRecipe> manager, RegistryAccess registryAccess, WorkbenchContructingRecipe recipe
   ) {
      IDecomposedRecipe decomposedRecipe = IDecomposedRecipe.builder()
         .with(
            Input.INGREDIENTS,
            recipe.getMaterials()
               .stream()
               .map(stack -> IIngredient.fromIngredient(stack.ingredient()).mul(stack.count()))
               .map(v -> (IIngredient)v)
               .collect(Collectors.toList())
         )
         .with(Output.ITEMS, IItemStack.ofMutable(recipe.getResult()))
         .build();
      return Optional.of(decomposedRecipe);
   }

   public Optional<WorkbenchContructingRecipe> recompose(
      IRecipeManager<? super WorkbenchContructingRecipe> manager, RegistryAccess registryAccess, IDecomposedRecipe recipe
   ) {
      NonNullList<StackedIngredient> materials = recipe.getOrThrow(Input.INGREDIENTS)
         .stream()
         .<IIngredientWithAmount>map(IIngredient::asIIngredientWithAmount)
         .map(v -> StackedIngredient.of(v.ingredient().asVanillaIngredient(), v.amount()))
         .collect(NonNullList::create, AbstractList::add, AbstractCollection::addAll);
      ItemStack result = ((IItemStack)recipe.getOrThrowSingle(Output.ITEMS)).getInternal();
      return Optional.of(new WorkbenchContructingRecipe(materials, result, false));
   }
}

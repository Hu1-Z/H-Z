package com.mrcrayfish.furniture.refurbished.compat.crafttweaker.managers;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.action.recipe.ActionAddRecipe;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.ingredient.IIngredientWithAmount;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.crafting.StackedIngredient;
import com.mrcrayfish.furniture.refurbished.crafting.WorkbenchContructingRecipe;
import java.util.AbstractCollection;
import java.util.AbstractList;
import java.util.Arrays;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.openzen.zencode.java.ZenCodeType.Method;
import org.openzen.zencode.java.ZenCodeType.Name;
import org.openzen.zencode.java.ZenCodeType.OptionalBoolean;

@ZenRegister
@Document("mods/RefurbishedFurniture/Workbench/Constructing")
@Name("mods.refurbished_furniture.WorkbenchConstructing")
public class WorkbenchConstructingRecipeManager implements IRecipeManager<WorkbenchContructingRecipe> {
   @Method
   public void addRecipe(String name, IItemStack result, IIngredient[] materials, @OptionalBoolean boolean notification) {
      NonNullList<StackedIngredient> ingredients = Arrays.stream(materials)
         .<IIngredientWithAmount>map(IIngredient::asIIngredientWithAmount)
         .map(v -> StackedIngredient.of(v.ingredient().asVanillaIngredient(), v.amount()))
         .collect(NonNullList::create, AbstractList::add, AbstractCollection::addAll);
      CraftTweakerAPI.apply(
         new ActionAddRecipe(
            this, new RecipeHolder(CraftTweakerConstants.rl(name), new WorkbenchContructingRecipe(ingredients, result.getInternal(), notification))
         )
      );
   }

   public RecipeType<WorkbenchContructingRecipe> getRecipeType() {
      return (RecipeType<WorkbenchContructingRecipe>)ModRecipeTypes.WORKBENCH_CONSTRUCTING.get();
   }
}

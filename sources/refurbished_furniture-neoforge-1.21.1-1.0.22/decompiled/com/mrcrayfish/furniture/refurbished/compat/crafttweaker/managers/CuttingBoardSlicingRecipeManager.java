package com.mrcrayfish.furniture.refurbished.compat.crafttweaker.managers;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.action.recipe.ActionAddRecipe;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.crafting.CuttingBoardSlicingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.openzen.zencode.java.ZenCodeType.Method;
import org.openzen.zencode.java.ZenCodeType.Name;

@ZenRegister
@Document("mods/RefurbishedFurniture/CuttingBoard/Slicing")
@Name("mods.refurbished_furniture.CuttingBoardSlicing")
public class CuttingBoardSlicingRecipeManager implements IRecipeManager<CuttingBoardSlicingRecipe> {
   @Method
   public void addRecipe(String name, IIngredient ingredient, IItemStack result) {
      CraftTweakerAPI.apply(
         new ActionAddRecipe(
            this, new RecipeHolder(CraftTweakerConstants.rl(name), new CuttingBoardSlicingRecipe(ingredient.asVanillaIngredient(), result.getInternal()))
         )
      );
   }

   public RecipeType<CuttingBoardSlicingRecipe> getRecipeType() {
      return (RecipeType<CuttingBoardSlicingRecipe>)ModRecipeTypes.CUTTING_BOARD_SLICING.get();
   }
}

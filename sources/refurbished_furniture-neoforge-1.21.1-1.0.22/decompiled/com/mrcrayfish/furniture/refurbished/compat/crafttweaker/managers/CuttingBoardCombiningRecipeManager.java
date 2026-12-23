package com.mrcrayfish.furniture.refurbished.compat.crafttweaker.managers;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.action.recipe.ActionAddRecipe;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.mrcrayfish.furniture.refurbished.compat.crafttweaker.Plugin;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.crafting.CuttingBoardCombiningRecipe;
import java.util.Arrays;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.openzen.zencode.java.ZenCodeType.Method;
import org.openzen.zencode.java.ZenCodeType.Name;

@ZenRegister
@Document("mods/RefurbishedFurniture/CuttingBoard/Combining")
@Name("mods.refurbished_furniture.CuttingBoardCombining")
public class CuttingBoardCombiningRecipeManager implements IRecipeManager<CuttingBoardCombiningRecipe> {
   @Method
   public void addRecipe(String name, IItemStack result, IIngredient[] ingredients) {
      if (this.validate(ingredients)) {
         NonNullList<Ingredient> ingredientList = NonNullList.create();
         Arrays.stream(ingredients).map(IIngredient::asVanillaIngredient).forEach(ingredientList::add);
         CraftTweakerAPI.apply(
            new ActionAddRecipe(this, new RecipeHolder(CraftTweakerConstants.rl(name), new CuttingBoardCombiningRecipe(ingredientList, result.getInternal())))
         );
      }
   }

   public RecipeType<CuttingBoardCombiningRecipe> getRecipeType() {
      return (RecipeType<CuttingBoardCombiningRecipe>)ModRecipeTypes.CUTTING_BOARD_COMBINING.get();
   }

   private boolean validate(IIngredient[] inputs) {
      if (inputs.length == 0) {
         Plugin.LOGGER.error("Cutting Board combining inputs cannot be empty");
         return false;
      } else if (inputs.length > 5) {
         Plugin.LOGGER.error("Cutting Board combining inputs can only have between 2 and 5 ingredients");
         return false;
      } else {
         return true;
      }
   }
}

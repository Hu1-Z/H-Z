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
import com.mrcrayfish.furniture.refurbished.crafting.OvenBakingRecipe;
import com.mrcrayfish.furniture.refurbished.crafting.ProcessingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.openzen.zencode.java.ZenCodeType.Method;
import org.openzen.zencode.java.ZenCodeType.Name;
import org.openzen.zencode.java.ZenCodeType.OptionalInt;

@ZenRegister
@Document("mods/RefurbishedFurniture/Oven/Baking")
@Name("mods.refurbished_furniture.OvenBaking")
public class OvenBakingRecipeManager implements IRecipeManager<OvenBakingRecipe> {
   @Method
   public void addRecipe(String name, String category, IIngredient ingredient, IItemStack result, @OptionalInt(300) int processTime) {
      CraftTweakerAPI.apply(
         new ActionAddRecipe(
            this,
            new RecipeHolder(
               CraftTweakerConstants.rl(name),
               new OvenBakingRecipe(ProcessingRecipe.Category.byName(category), ingredient.asVanillaIngredient(), result.getInternal(), processTime)
            )
         )
      );
   }

   public RecipeType<OvenBakingRecipe> getRecipeType() {
      return (RecipeType<OvenBakingRecipe>)ModRecipeTypes.OVEN_BAKING.get();
   }
}

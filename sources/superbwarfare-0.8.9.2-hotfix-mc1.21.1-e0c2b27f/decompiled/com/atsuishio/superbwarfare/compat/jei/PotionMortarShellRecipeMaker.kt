package com.atsuishio.superbwarfare.compat.jei

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.crafting.CraftingRecipe
import net.minecraft.world.item.crafting.RecipeHolder

public object PotionMortarShellRecipeMaker {
   public fun createRecipes(): MutableList<RecipeHolder<CraftingRecipe>> {
      val var4: java.util.List = BuiltInRegistries.POTION.stream().map({ p0: Any ->
         `$tmp0`(p0) as RecipeHolder
      }).toList()
      return var4
   }
}

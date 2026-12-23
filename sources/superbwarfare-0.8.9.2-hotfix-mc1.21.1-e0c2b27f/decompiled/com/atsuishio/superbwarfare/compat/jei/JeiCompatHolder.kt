package com.atsuishio.superbwarfare.compat.jei

import net.minecraft.world.item.ItemStack
import net.neoforged.fml.ModList

public object JeiCompatHolder {
   public const val JEI: String = "jei"

   @JvmStatic
   public fun hasJEI(): Boolean {
      return ModList.get().isLoaded("jei")
   }

   @JvmStatic
   public fun showRecipes(stack: ItemStack): Boolean {
      return SbwJEIPlugin.Companion.showRecipes(stack)
   }
}

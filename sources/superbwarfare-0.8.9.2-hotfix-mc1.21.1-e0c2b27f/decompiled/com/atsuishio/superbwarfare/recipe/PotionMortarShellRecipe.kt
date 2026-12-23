package com.atsuishio.superbwarfare.recipe

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModRecipes
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level

public class PotionMortarShellRecipe(pCategory: CraftingBookCategory) : CustomRecipe(pCategory) {
   public open fun matches(input: CraftingInput, pLevel: Level): Boolean {
      if (input.width() == 3 && input.height() == 3) {
         var i: Int = 0

         for (var4 in input.width()..i) {
            var j: Int = 0

            for (var6 in input.height()..j) {
               val index: Int = i + j * input.width()
               val stack: ItemStack = input.getItem(index)
               if (index % 2 == 0) {
                  if (i == 1 && j == 1) {
                     if (!stack.is(Items.LINGERING_POTION)) {
                        return false
                     }
                  } else if (!stack.isEmpty()) {
                     return false
                  }
               } else if (!stack.is(ModItems.MORTAR_SHELL.get() as Item)) {
                  return false
               }
            }
         }

         return true
      } else {
         return false
      }
   }

   @ParametersAreNonnullByDefault
   public open fun assemble(input: CraftingInput, registries: Provider): ItemStack {
      val stack: ItemStack = input.getItem(1 + input.width())
      if (!stack.is(Items.LINGERING_POTION)) {
         val var10000: ItemStack = ItemStack.EMPTY
         return var10000
      } else {
         val res: ItemStack = ItemStack(ModItems.POTION_MORTAR_SHELL.get() as ItemLike, 4)
         res.set(DataComponents.POTION_CONTENTS, stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY))
         return res
      }
   }

   public open fun canCraftInDimensions(pWidth: Int, pHeight: Int): Boolean {
      return pWidth >= 2 && pHeight >= 2
   }

   public open fun getSerializer(): RecipeSerializer<*> {
      val var10000: Any = ModRecipes.POTION_MORTAR_SHELL_SERIALIZER.get()
      return var10000 as RecipeSerializer<*>
   }
}

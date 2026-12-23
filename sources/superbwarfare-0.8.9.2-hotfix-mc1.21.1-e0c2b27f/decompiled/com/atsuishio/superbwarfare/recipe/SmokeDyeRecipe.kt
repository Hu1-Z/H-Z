package com.atsuishio.superbwarfare.recipe

import com.atsuishio.superbwarfare.init.ModRecipes
import com.atsuishio.superbwarfare.item.IDyeableSmokeItem
import java.util.ArrayList
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.util.FastColor.ARGB32
import net.minecraft.world.item.DyeItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.level.Level

public class SmokeDyeRecipe(pCategory: CraftingBookCategory) : CustomRecipe(pCategory) {
   public open fun matches(input: CraftingInput, pLevel: Level): Boolean {
      var itemStack: ItemStack = ItemStack.EMPTY
      val list: java.util.List = ArrayList()

      for (stack in input.items()) {
         if (!stack.isEmpty()) {
            if (stack.getItem() is IDyeableSmokeItem) {
               if (!itemStack.isEmpty()) {
                  return false
               }

               itemStack = stack
            } else {
               if (stack.getItem() !is DyeItem) {
                  return false
               }

               list.add(stack)
            }
         }
      }

      return !itemStack.isEmpty() && !list.isEmpty()
   }

   @ParametersAreNonnullByDefault
   public open fun assemble(input: CraftingInput, registries: Provider): ItemStack {
      val list: java.util.List = ArrayList()
      var itemStack: ItemStack = ItemStack.EMPTY

      for (stack in input.items()) {
         if (!stack.isEmpty()) {
            val item: Item = stack.getItem()
            if (stack.getItem() is IDyeableSmokeItem) {
               if (!stack.isEmpty()) {
                  val var10000: ItemStack = ItemStack.EMPTY
                  return var10000
               }

               itemStack = stack.copy()
            } else {
               if (item !is DyeItem) {
                  val var9: ItemStack = ItemStack.EMPTY
                  return var9
               }

               list.add(item)
            }
         }
      }

      val var10: ItemStack
      if (!itemStack.isEmpty() && !list.isEmpty()) {
         val var11: SmokeDyeRecipe.Companion = Companion
         var10 = var11.dyeItem(itemStack, list)
      } else {
         var10 = ItemStack.EMPTY
      }

      return var10
   }

   public open fun canCraftInDimensions(pWidth: Int, pHeight: Int): Boolean {
      return pWidth * pHeight >= 2
   }

   public open fun getSerializer(): RecipeSerializer<*> {
      val var10000: Any = ModRecipes.SMOKE_DYE_SERIALIZER.get()
      return var10000 as RecipeSerializer<*>
   }

   public companion object {
      public fun dyeItem(pStack: ItemStack, pDyes: MutableList<DyeItem>): ItemStack {
         val colors: IntArray = IntArray(3)
         var i: Int = 0
         var j: Int = 0
         val item: Item = pStack.getItem()
         if (item !is IDyeableSmokeItem) {
            val var29: ItemStack = ItemStack.EMPTY
            return var29
         } else {
            val var10000: ItemStack = pStack.copyWithCount(1)
            var red: Int = (item as IDyeableSmokeItem).getColor(pStack)
            if (red != 16777215) {
               val green: Float = (red shr 16 and 255) / 255.0F
               val blue: Float = (red shr 8 and 255) / 255.0F
               val rate: Float = (red and 255) / 255.0F
               i += (int)(Math.max(green, Math.max(blue, (float)(red and 255) / 255.0F)) * 255.0F)
               colors[0] += (int)(green * 255.0F)
               colors[1] += (int)(blue * 255.0F)
               colors[2] += (int)(rate * 255.0F)
               j++
            }

            for (var21 in pDyes) {
               val var24: Int = var21.getDyeColor().getTextureDiffuseColor()
               val max: Int = ARGB32.red(var24)
               val color: Int = ARGB32.green(var24)
               val b: Int = ARGB32.blue(var24)
               i += Math.max(max, Math.max(color, b))
               colors[0] += max
               colors[1] += color
               colors[2] += b
               j++
            }

            red = colors[0] / j
            val var19: Int = colors[1] / j
            val var22: Int = colors[2] / j
            val var25: Float = (float)i / j
            val var26: Float = Math.max(red, Math.max(var19, var22))
            (item as IDyeableSmokeItem)
               .setColor(
                  var10000, (((int)((float)red * var25 / var26) shl 8) + (int)((float)var19 * var25 / var26) shl 8) + (int)((float)var22 * var25 / var26)
               )
               return var10000
         }
      }
   }
}

package com.atsuishio.superbwarfare.recipe

import com.atsuishio.superbwarfare.init.ModPotions
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.alchemy.PotionBrewing.Builder
import net.minecraft.world.item.crafting.Ingredient
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.brewing.BrewingRecipe
import net.neoforged.neoforge.common.brewing.IBrewingRecipe
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent

@EventBusSubscriber
public object ModPotionRecipes {
   @SubscribeEvent
   public fun register(event: RegisterBrewingRecipesEvent) {
      val var10001: Holder = Potions.WATER
      val water: ItemStack = this.potion(var10001)
      val shock: ItemStack = this.potion(ModPotions.SHOCK as Holder<Potion>)
      val strongShock: ItemStack = this.potion(ModPotions.STRONG_SHOCK as Holder<Potion>)
      val longShock: ItemStack = this.potion(ModPotions.LONG_SHOCK as Holder<Potion>)
      var var10000: Builder = event.getBuilder()
      var var10002: Ingredient = Ingredient.of(arrayOf(water))
      var var10003: Ingredient = Ingredient.of(arrayOf(Items.LIGHTNING_ROD))
      var10000.addRecipe(this.createRecipe(var10002, var10003, shock))
      var10000 = event.getBuilder()
      var10002 = Ingredient.of(arrayOf(shock))
      var10003 = Ingredient.of(arrayOf(Items.GLOWSTONE_DUST))
      var10000.addRecipe(this.createRecipe(var10002, var10003, strongShock))
      var10000 = event.getBuilder()
      var10002 = Ingredient.of(arrayOf(shock))
      var10003 = Ingredient.of(arrayOf(Items.REDSTONE))
      var10000.addRecipe(this.createRecipe(var10002, var10003, longShock))
   }

   public fun potion(potion: Holder<Potion>): ItemStack {
      val stack: ItemStack = Items.POTION.getDefaultInstance()
      val contents: PotionContents = stack.get(DataComponents.POTION_CONTENTS) as PotionContents
      if (contents != null) {
         stack.set(DataComponents.POTION_CONTENTS, contents.withPotion(potion))
      }

      return stack
   }

   private fun createRecipe(input: Ingredient, ingredient: Ingredient, output: ItemStack): IBrewingRecipe {
      return object : BrewingRecipe {
         public open fun isInput(stack: ItemStack): Boolean {
            val matchingStacks: Array<ItemStack> = input.getItems()
            var var10000: Boolean
            if (matchingStacks.length == 0) {
               var10000 = stack.isEmpty()
            } else {
               val `$this$any$iv`: Array<ItemStack> = matchingStacks
               var var5: Int = 0
               val var6: Int = matchingStacks.length

               while (true) {
                  if (var5 >= var6) {
                     var10000 = false
                     break
                  }

                  val s: ItemStack = `$this$any$iv`[var5]
                  if (MinecraftUtil.isSameItemStack(s, stack)) {
                     var10000 = true
                     break
                  }

                  var5++
               }
            }

            return var10000
         }

         public open fun isIngredient(stack: ItemStack): Boolean {
            val matchingStacks: Array<ItemStack> = ingredient.getItems()
            var var10000: Boolean
            if (matchingStacks.length == 0) {
               var10000 = stack.isEmpty()
            } else {
               val `$this$any$iv`: Array<ItemStack> = matchingStacks
               var var5: Int = 0
               val var6: Int = matchingStacks.length

               while (true) {
                  if (var5 >= var6) {
                     var10000 = false
                     break
                  }

                  val s: ItemStack = `$this$any$iv`[var5]
                  if (MinecraftUtil.isSameItemStack(s, stack)) {
                     var10000 = true
                     break
                  }

                  var5++
               }
            }

            return var10000
         }
      } as IBrewingRecipe
   }
}

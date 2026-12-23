package com.atsuishio.superbwarfare.recipe.vehicle

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModRecipes
import java.util.ArrayList
import kotlin.enums.EnumEntries
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.Level
import net.neoforged.neoforge.items.wrapper.RecipeWrapper
import org.jetbrains.annotations.NotNull

public class VehicleAssemblingRecipe : Recipe<RecipeWrapper> {
   @JvmField
   @NotNull
   public final val category: com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe.Category

   @JvmField
   @NotNull
   public final val result: VehicleAssemblingResult

   @JvmField
   @NotNull
   public final val inputs: MutableList<VehicleAssemblingIngredient>

   public constructor(inputs: MutableList<VehicleAssemblingIngredient>, recipeCategory: String, result: VehicleAssemblingResult)  {
      this.category = VehicleAssemblingRecipe.Category.valueOf(recipeCategory)
      this.result = result
      this.inputs = inputs
   }

   public constructor(inputs: MutableList<VehicleAssemblingIngredient>,
      recipeCategory: com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe.Category,
      result: VehicleAssemblingResult
   )  {
      this.category = recipeCategory
      this.result = result
      this.inputs = inputs
   }

   public open fun matches(pContainer: RecipeWrapper, pLevel: Level): Boolean {
      return false
   }

   public open fun assemble(recipeWrapper: RecipeWrapper, provider: Provider): ItemStack {
      val var10000: ItemStack = ItemStack.EMPTY
      return var10000
   }

   public open fun canCraftInDimensions(pWidth: Int, pHeight: Int): Boolean {
      return true
   }

   public open fun getResultItem(provider: Provider): ItemStack {
      val var10000: ItemStack = this.result.getResult().copy()
      return var10000
   }

   public open fun getSerializer(): RecipeSerializer<*> {
      val var10000: Any = ModRecipes.VEHICLE_ASSEMBLING_SERIALIZER.get()
      return var10000 as RecipeSerializer<*>
   }

   public open fun getType(): RecipeType<*> {
      val var10000: Any = ModRecipes.VEHICLE_ASSEMBLING_TYPE.get()
      return var10000 as RecipeType<*>
   }

   public enum class Category(typeName: String) {
      LAND("land"),
      DEFENSE("defense"),
      AIRCRAFT("aircraft"),
      CIVILIAN("civilian"),
      WATER("water"),
      MISC("misc");

      @JvmField
      @NotNull
      public final val typeName: String

      init {
         this.typeName = typeName
      }

      @JvmStatic
      fun getEntries(): EnumEntries<VehicleAssemblingRecipe.Category> {
         $ENTRIES
      }

      public companion object {
         public fun getCategory(name: String?): com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe.Category {
            for (category in VehicleAssemblingRecipe.Category.getEntries()) {
               if (category.typeName == name) {
                  return category
               }
            }

            return VehicleAssemblingRecipe.Category.MISC
         }
      }
   }

   public companion object {
      public fun create(
         ingredients: MutableMap<String, Int>,
         recipeCategory: com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe.Category,
         type: EntityType<*>
      ): VehicleAssemblingRecipe {
         val inputs: ArrayList = ArrayList()

         for (entry in ingredients.entrySet()) {
            inputs.add(VehicleAssemblingIngredient(entry.getKey() as java.lang.String, (entry.getValue() as java.lang.Number).intValue()))
         }

         val var10002: java.lang.String = ModItems.CONTAINER.getId().toString()
         val var10003: java.lang.String = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()
         return VehicleAssemblingRecipe(inputs, recipeCategory, VehicleAssemblingResult(var10002, var10003, 1))
      }

      public fun create(
         ingredients: MutableMap<String, Int>,
         recipeCategory: com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe.Category,
         result: Item,
         count: Int
      ): VehicleAssemblingRecipe {
         val inputs: ArrayList = ArrayList()

         for (entry in ingredients.entrySet()) {
            inputs.add(VehicleAssemblingIngredient(entry.getKey() as java.lang.String, (entry.getValue() as java.lang.Number).intValue()))
         }

         val var10002: java.util.List = inputs
         val var10006: java.lang.String = BuiltInRegistries.ITEM.getKey(result).toString()
         return VehicleAssemblingRecipe(var10002, recipeCategory, VehicleAssemblingResult(var10006, "", count))
      }
   }
}

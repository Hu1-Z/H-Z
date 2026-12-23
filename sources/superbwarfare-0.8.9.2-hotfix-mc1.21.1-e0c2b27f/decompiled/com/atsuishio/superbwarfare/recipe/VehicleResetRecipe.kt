package com.atsuishio.superbwarfare.recipe

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModRecipes
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.level.Level

public class VehicleResetRecipe(pCategory: CraftingBookCategory) : CustomRecipe(pCategory) {
   public open fun matches(input: CraftingInput, pLevel: Level): Boolean {
      var kit: ItemStack = ItemStack.EMPTY
      var container: ItemStack = ItemStack.EMPTY
      var i: Int = 0

      for (var6 in input.size()..i) {
         val stack: ItemStack = input.getItem(i)
         if (!stack.isEmpty()) {
            if (stack.is(ModItems.VEHICLE_RESET_KIT.get() as Item)) {
               if (!kit.isEmpty()) {
                  return false
               }

               kit = stack
            } else if (stack.is(ModItems.CONTAINER.get() as Item)) {
               if (!container.isEmpty()) {
                  return false
               }

               container = stack
            }
         }
      }

      return !kit.isEmpty() && !container.isEmpty()
   }

   @ParametersAreNonnullByDefault
   public open fun assemble(input: CraftingInput, registries: Provider): ItemStack {
      var kit: ItemStack = ItemStack.EMPTY
      var container: ItemStack = ItemStack.EMPTY
      var data: Int = 0

      for (tag in input.size()..data) {
         val type: ItemStack = input.getItem(data)
         if (!type.isEmpty()) {
            if (type.is(ModItems.VEHICLE_RESET_KIT.get() as Item)) {
               if (!kit.isEmpty()) {
                  val var10000: ItemStack = ItemStack.EMPTY
                  return var10000
               }

               kit = type.copy()
            } else if (type.is(ModItems.CONTAINER.get() as Item)) {
               if (!container.isEmpty()) {
                  val var12: ItemStack = ItemStack.EMPTY
                  return var12
               }

               container = type.copy()
            }
         }
      }

      if (!kit.isEmpty() && !container.isEmpty()) {
         val var9: CustomData = container.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
         val var10: CompoundTag = if (var9 != null) var9.copyTag() else CompoundTag()
         if (var10.contains("EntityType")) {
            val entityType: EntityType = EntityType.byString(var10.getString("EntityType")).orElse(null) as EntityType
            if (entityType != null) {
               return ContainerBlockItem.Companion.createInstance(entityType)
            }
         }
      }

      val var13: ItemStack = ItemStack.EMPTY
      return var13
   }

   public open fun canCraftInDimensions(pWidth: Int, pHeight: Int): Boolean {
      return pWidth * pHeight >= 2
   }

   public open fun getSerializer(): RecipeSerializer<*> {
      val var10000: Any = ModRecipes.VEHICLE_RESET_SERIALIZER.get()
      return var10000 as RecipeSerializer<*>
   }
}

package com.atsuishio.superbwarfare.compat.jei

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.screens.BlueprintResearchTableScreen
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModRecipes
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe
import com.atsuishio.superbwarfare.tools.NBTTool
import java.util.ArrayList
import java.util.Optional
import javax.annotation.ParametersAreNonnullByDefault
import kotlin.jvm.internal.SourceDebugExtension
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.constants.RecipeTypes
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter
import mezz.jei.api.ingredients.subtypes.UidContext
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import mezz.jei.api.registration.IGuiHandlerRegistration
import mezz.jei.api.registration.IRecipeCatalystRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration
import mezz.jei.api.registration.ISubtypeRegistration
import mezz.jei.api.runtime.IJeiRuntime
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeManager
import net.minecraft.world.level.ItemLike

@JeiPlugin
@SourceDebugExtension(["SMAP\nSbwJEIPlugin.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SbwJEIPlugin.kt\ncom/atsuishio/superbwarfare/compat/jei/SbwJEIPlugin\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,185:1\n1563#2:186\n1634#2,3:187\n1563#2:190\n1634#2,3:191\n*S KotlinDebug\n*F\n+ 1 SbwJEIPlugin.kt\ncom/atsuishio/superbwarfare/compat/jei/SbwJEIPlugin\n*L\n72#1:186\n72#1:187,3\n78#1:190\n78#1:191,3\n*E\n"])
public class SbwJEIPlugin : IModPlugin {
   public open fun getPluginUid(): ResourceLocation {
      return Mod.Companion.loc("jei_plugin")
   }

   public open fun onRuntimeAvailable(jeiRuntime: IJeiRuntime) {
      jeiRuntime = jeiRuntime
   }

   public open fun registerCategories(registration: IRecipeCategoryRegistration) {
      var var2: Array<IRecipeCategory> = arrayOfNulls(1)
      var var10005: IGuiHelper = registration.getJeiHelpers().getGuiHelper()
      var2[0] = GunPerksCategory(var10005)
      registration.addRecipeCategories(var2)
      var2 = arrayOfNulls(1)
      var10005 = registration.getJeiHelpers().getGuiHelper()
      var2[0] = VehicleAssemblingCategory(var10005)
      registration.addRecipeCategories(var2)
      var2 = arrayOfNulls(1)
      var10005 = registration.getJeiHelpers().getGuiHelper()
      var2[0] = ResearchingCategory(var10005)
      registration.addRecipeCategories(var2)
   }

   public open fun registerRecipeCatalysts(registration: IRecipeCatalystRegistration) {
      registration.addRecipeCatalyst(ItemStack(ModItems.REFORGING_TABLE.get() as ItemLike), arrayOf(GunPerksCategory.Companion.TYPE))
      registration.addRecipeCatalyst(ItemStack(ModItems.VEHICLE_ASSEMBLING_TABLE.get() as ItemLike), arrayOf(VehicleAssemblingCategory.Companion.TYPE))
      registration.addRecipeCatalyst(ItemStack(ModItems.BLUEPRINT_RESEARCH_TABLE.get() as ItemLike), arrayOf(ResearchingCategory.Companion.TYPE))
   }

   public open fun registerRecipes(registration: IRecipeRegistration) {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 != null) {
         val recipeManager: RecipeManager = var10000.getRecipeManager()
         registration.addRecipes(GunPerksCategory.Companion.TYPE, BuiltInRegistries.ITEM.stream().filter({ p0: Any ->
            `$tmp0`(p0)
         }).map({ p0: Any ->
            `$tmp0`(p0) as ItemStack
         }).toList())
         var var10001: RecipeType = VehicleAssemblingCategory.Companion.TYPE
         var var10002: java.util.List = recipeManager.getAllRecipesFor(ModRecipes.VEHICLE_ASSEMBLING_TYPE.get() as net.minecraft.world.item.crafting.RecipeType)
         var specialCraftingRecipes: java.lang.Iterable = var10002
         var `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var10002, 10))

         for (`item$iv$iv` in specialCraftingRecipes) {
            `destination$iv$iv`.add((`item$iv$iv` as RecipeHolder).value() as VehicleAssemblingRecipe)
         }

         registration.addRecipes(var10001, `destination$iv$iv` as java.util.List)
         var10001 = ResearchingCategory.Companion.TYPE
         var10002 = recipeManager.getAllRecipesFor(ModRecipes.RESEARCHING_TYPE.get() as net.minecraft.world.item.crafting.RecipeType)
         specialCraftingRecipes = var10002
         `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(var10002, 10))

         for (var26 in specialCraftingRecipes) {
            `destination$iv$iv`.add((var26 as RecipeHolder).value() as ResearchingRecipe)
         }

         registration.addRecipes(var10001, `destination$iv$iv` as java.util.List)
         registration.addItemStackInfo(ItemStack(ModItems.ANCIENT_CPU.get() as ItemLike), arrayOf(Component.translatable("jei.superbwarfare.ancient_cpu")))
         registration.addItemStackInfo(
            ItemStack(ModItems.CHARGING_STATION.get() as ItemLike), arrayOf(Component.translatable("jei.superbwarfare.charging_station"))
         )
         registration.addRecipes(RecipeTypes.CRAFTING, PotionMortarShellRecipeMaker.INSTANCE.createRecipes())
      }
   }

   public open fun registerItemSubtypes(registration: ISubtypeRegistration) {
      registration.registerSubtypeInterpreter(ModItems.CONTAINER.get() as Item, object : ISubtypeInterpreter<ItemStack> {
         public open fun getSubtypeData(ingredient: ItemStack, context: UidContext): Any {
            val data: CustomData = ingredient.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
            val tag: CompoundTag = if (data != null) data.copyTag() else CompoundTag()
            if (tag.contains("EntityType")) {
               val var10000: java.lang.String = tag.getString("EntityType")
               return var10000
            } else {
               return ""
            }
         }

         @Deprecated(message = "Deprecated in Java")
         @ParametersAreNonnullByDefault
         public open fun getLegacyStringSubtypeInfo(ingredient: ItemStack, context: UidContext): String {
            return this.getSubtypeData(ingredient, context).toString()
         }
      })
      registration.registerSubtypeInterpreter(
         ModItems.POTION_MORTAR_SHELL.get() as Item,
         object : ISubtypeInterpreter<ItemStack> {
            @ParametersAreNonnullByDefault
            public open fun getSubtypeData(ingredient: ItemStack, context: UidContext): Any? {
               val var10000: PotionContents = ingredient.get(DataComponents.POTION_CONTENTS) as PotionContents
               return if (var10000 == null) null else var10000.potion().orElse(null)
            }

            @Deprecated(message = "Deprecated in Java")
            @ParametersAreNonnullByDefault
            public open fun getLegacyStringSubtypeInfo(ingredient: ItemStack, context: UidContext): String {
               return if (ingredient.getComponentsPatch().isEmpty())
                  ""
                  else
                  "${ingredient.getItem().getDescriptionId()}.effect_id.${(ingredient.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY) as PotionContents)
                     .potion()
                     .map({ obj: Holder ->
                        obj.getRegisteredName()
                     })
                     .orElse("none")}"
               }
         }
      )
      registration.registerSubtypeInterpreter(ModItems.C4_BOMB.get() as Item, object : ISubtypeInterpreter<ItemStack> {
         @ParametersAreNonnullByDefault
         public open fun getSubtypeData(ingredient: ItemStack, context: UidContext): Any {
            return NBTTool.getTag(ingredient).getBoolean("Control")
         }

         @Deprecated(message = "Deprecated in Java")
         @ParametersAreNonnullByDefault
         public open fun getLegacyStringSubtypeInfo(ingredient: ItemStack, context: UidContext): String {
            return this.getSubtypeData(ingredient, context).toString()
         }
      })
   }

   public open fun registerGuiHandlers(registration: IGuiHandlerRegistration) {
      registration.addRecipeClickArea(BlueprintResearchTableScreen::class.java, 64, 23, 48, 12, arrayOf(ResearchingCategory.Companion.TYPE))
   }

   public companion object {
      private final var jeiRuntime: IJeiRuntime?

      public fun getJeiRuntime(): Optional<IJeiRuntime> {
         val var10000: Optional = Optional.ofNullable(SbwJEIPlugin.jeiRuntime)
         return var10000
      }

      public fun showRecipes(itemStack: ItemStack): Boolean {
         val result: BooleanArray = booleanArrayOf(false)
         this.getJeiRuntime().ifPresent({ p0: Any ->
            `$tmp0`(p0)
         })
         return result[0]
      }
   }
}

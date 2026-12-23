package com.atsuishio.superbwarfare.compat.jei

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingIngredient
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingResult
import java.util.Arrays
import kotlin.jvm.internal.SourceDebugExtension
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.drawable.IDrawableStatic
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.ingredients.IIngredientType
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeIngredientRole
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike

@SourceDebugExtension(["SMAP\nVehicleAssemblingCategory.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleAssemblingCategory.kt\ncom/atsuishio/superbwarfare/compat/jei/VehicleAssemblingCategory\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,72:1\n13805#2,2:73\n*S KotlinDebug\n*F\n+ 1 VehicleAssemblingCategory.kt\ncom/atsuishio/superbwarfare/compat/jei/VehicleAssemblingCategory\n*L\n60#1:73,2\n*E\n"])
public class VehicleAssemblingCategory(helper: IGuiHelper) : IRecipeCategory<VehicleAssemblingRecipe> {
   private final val background: IDrawable
   private final val icon: IDrawable

   init {
      val var10001: IDrawableStatic = helper.drawableBuilder(TEXTURE, 0, 0, 144, 36).setTextureSize(144, 36).build()
      this.background = var10001 as IDrawable
      val var2: IDrawable = helper.createDrawableIngredient(
         VanillaTypes.ITEM_STACK as IIngredientType, ItemStack(ModItems.VEHICLE_ASSEMBLING_TABLE.get() as ItemLike)
      )
      this.icon = var2
   }

   @Deprecated(message = "Deprecated in Java")
   public open fun getBackground(): IDrawable {
      return this.background
   }

   public open fun getRecipeType(): RecipeType<VehicleAssemblingRecipe> {
      return TYPE
   }

   public open fun getTitle(): Component {
      val var10000: MutableComponent = Component.translatable("jei.superbwarfare.vehicle_assembling")
      return var10000 as Component
   }

   public open fun getIcon(): IDrawable {
      return this.icon
   }

   public open fun getWidth(): Int {
      return 144
   }

   public open fun getHeight(): Int {
      return 36
   }

   public open fun setRecipe(builder: IRecipeLayoutBuilder, recipe: VehicleAssemblingRecipe, focuses: IFocusGroup) {
      val res: VehicleAssemblingResult = recipe.result
      builder.addSlot(RecipeIngredientRole.OUTPUT, 1, 1).addItemStack(res.getResult().copyWithCount(res.count))
      var i: Int = 0

      for (var6 in recipe.inputs.size()..i) {
         if (i >= 12) {
            return
         }

         val ingredient: Array<ItemStack> = (recipe.inputs.get(i) as VehicleAssemblingIngredient).ingredient.getItems()

         for (`element$iv` in ingredient) {
            `element$iv`.setCount(recipe.inputs.get(i).count)
         }

         builder.addSlot(RecipeIngredientRole.INPUT, 37 + i % 6 * 18, 1 + i / 6 * 18)
            .addItemStacks(CollectionsKt.listOf(Arrays.copyOf(ingredient, ingredient.length)))
         }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val TYPE: RecipeType<VehicleAssemblingRecipe>
   }
}

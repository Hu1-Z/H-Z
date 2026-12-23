package com.atsuishio.superbwarfare.compat.jei

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.perk.Perk
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.drawable.IDrawableStatic
import mezz.jei.api.gui.ingredient.IRecipeSlotsView
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.ingredients.IIngredientType
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeIngredientRole
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.registries.DeferredHolder

public class GunPerksCategory(helper: IGuiHelper) : IRecipeCategory<ItemStack> {
   private final val background: IDrawable
   private final val icon: IDrawable

   init {
      val var10001: IDrawableStatic = helper.drawableBuilder(TEXTURE, 0, 0, 144, 128).setTextureSize(144, 128).build()
      this.background = var10001 as IDrawable
      val var10002: IIngredientType = VanillaTypes.ITEM_STACK as IIngredientType
      val var10005: DeferredHolder = ModItems.AP_BULLET
      val var2: IDrawable = helper.createDrawableIngredient(var10002, ItemStack(var10005.get() as ItemLike))
      this.icon = var2
   }

   public open fun draw(recipe: ItemStack, recipeSlotsView: IRecipeSlotsView, guiGraphics: GuiGraphics, mouseX: Double, mouseY: Double) {
      val name: Component = recipe.getHoverName()
      guiGraphics.drawString(mc.font, name, 80 - mc.font.width(name as FormattedText) / 2, 5, 5592405, false)
   }

   @Deprecated(message = "Deprecated in Java")
   public open fun getBackground(): IDrawable {
      return this.background
   }

   public open fun getRecipeType(): RecipeType<ItemStack> {
      return TYPE
   }

   public open fun getTitle(): Component {
      val var10000: MutableComponent = Component.translatable("jei.superbwarfare.gun_perks")
      return var10000 as Component
   }

   public open fun getIcon(): IDrawable {
      return this.icon
   }

   public open fun getWidth(): Int {
      return 144
   }

   public open fun getHeight(): Int {
      return 128
   }

   public open fun setRecipe(builder: IRecipeLayoutBuilder, stack: ItemStack, focuses: IFocusGroup) {
      if (stack.getItem() is GunItem) {
         val sortedPerks: java.util.List = CollectionsKt.toMutableList(GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).availablePerks())
         CollectionsKt.sortWith(sortedPerks, { p0: Any, p1: Any ->
            (`$tmp0`(p0, p1) as java.lang.Number).intValue()
         })
         builder.addSlot(RecipeIngredientRole.INPUT, 1, 1).addItemStack(stack)
         var i: Int = 0

         for (var8 in sortedPerks.size()..i) {
            builder.addSlot(RecipeIngredientRole.INPUT, 1 + i % 8 * 18, 21 + i / 8 * 18)
               .addItemStack(((sortedPerks.get(i) as Perk).getItem().get() as Item).getDefaultInstance())
            }
      }
   }

   @JvmStatic
   fun {
      val var10000: RecipeType = RecipeType.create("superbwarfare", "gun_perks", ItemStack.class)
      TYPE = var10000
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val TYPE: RecipeType<ItemStack>

      private fun getIndex(perk: Perk): Int {
         var var10000: Byte
         when (GunPerksCategory.Companion.WhenMappings.$EnumSwitchMapping$0[perk.type.ordinal()]) {
            1 -> var10000 = 0
            2 -> var10000 = 1
            3 -> var10000 = 2
            else -> throw NoWhenBranchMatchedException()
         }

         return var10000
      }
   }
}

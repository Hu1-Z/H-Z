package com.atsuishio.superbwarfare.compat.jei

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe
import java.util.ArrayList
import java.util.Arrays
import kotlin.jvm.internal.SourceDebugExtension
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.builder.IRecipeSlotBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.drawable.IDrawableAnimated
import mezz.jei.api.gui.drawable.IDrawableStatic
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection
import mezz.jei.api.gui.ingredient.IRecipeSlotsView
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.ingredients.IIngredientType
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeIngredientRole
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike

@SourceDebugExtension(["SMAP\nResearchingCategory.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ResearchingCategory.kt\ncom/atsuishio/superbwarfare/compat/jei/ResearchingCategory\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,122:1\n1563#2:123\n1634#2,3:124\n*S KotlinDebug\n*F\n+ 1 ResearchingCategory.kt\ncom/atsuishio/superbwarfare/compat/jei/ResearchingCategory\n*L\n109#1:123\n109#1:124,3\n*E\n"])
public class ResearchingCategory(helper: IGuiHelper) : IRecipeCategory<ResearchingRecipe> {
   private final val background: IDrawable
   private final val icon: IDrawable
   private final val progress: IDrawableAnimated

   init {
      val var10001: IDrawableStatic = helper.drawableBuilder(TEXTURE, 0, 0, 138, 58).setTextureSize(256, 128).build()
      this.background = var10001 as IDrawable
      val var2: IDrawable = helper.createDrawableIngredient(
         VanillaTypes.ITEM_STACK as IIngredientType, ItemStack(ModItems.BLUEPRINT_RESEARCH_TABLE.get() as ItemLike)
      )
      this.icon = var2
      val var3: IDrawableAnimated = helper.drawableBuilder(TEXTURE, 0, 59, 128, 32).setTextureSize(256, 128).buildAnimated(100, StartDirection.LEFT, false)
      this.progress = var3
   }

   @Deprecated(message = "Deprecated in Java")
   public open fun getBackground(): IDrawable {
      return this.background
   }

   public open fun getWidth(): Int {
      return 138
   }

   public open fun getHeight(): Int {
      return 58
   }

   public open fun getRecipeType(): RecipeType<ResearchingRecipe> {
      return TYPE
   }

   public open fun getTitle(): Component {
      val var10000: MutableComponent = Component.translatable("jei.superbwarfare.researching")
      return var10000 as Component
   }

   public open fun getIcon(): IDrawable {
      return this.icon
   }

   public open fun draw(recipe: ResearchingRecipe, recipeSlotsView: IRecipeSlotsView, guiGraphics: GuiGraphics, mouseX: Double, mouseY: Double) {
      this.progress.draw(guiGraphics, 5, 24)
      val var10001: Font = mc.font
      val color: Array<Any> = arrayOfNulls(1)
      val colorU: java.lang.String = java.lang.String.valueOf((float)recipe.time / 20.0F)
      val var13: Array<Any> = arrayOf("##.#")
      val var10005: java.lang.String = java.lang.String.format(colorU, Arrays.copyOf(var13, var13.length))
      color[0] = var10005
      guiGraphics.drawString(var10001, Component.translatable("gui.jei.category.smelting.time.seconds", color) as Component, 36, 3, 14606046, false)
      if (recipe.selectable) {
         guiGraphics.drawString(mc.font, Component.translatable("jei.superbwarfare.researching.selectable") as Component, 36, 13, 16745510, false)
      }

      val var11: Int = recipe.color
var var10000: Int
      when (var11) {
         1, 3 -> var10000 = 139
         2 -> var10000 = 176
         else -> var10000 = 176
      }

      when (var11) {
         1, 2 -> var10000 = 0
         else -> var10000 = 25
      }

      if (var11 != 0) {
         guiGraphics.blit(TEXTURE, 50, 28, (float)var10000, (float)var10000, 36, 24, 256, 128)
      }
   }

   public open fun setRecipe(builder: IRecipeLayoutBuilder, recipe: ResearchingRecipe, focuses: IFocusGroup) {
      builder.addSlot(RecipeIngredientRole.INPUT, 11, 32).addIngredients(recipe.input)
      builder.addSlot(RecipeIngredientRole.INPUT, 99, 3).addIngredients(recipe.base)
      builder.addSlot(RecipeIngredientRole.INPUT, 119, 3).addIngredients(recipe.addition)
      builder.addSlot(RecipeIngredientRole.CATALYST, 60, 32).addIngredients(recipe.special)
      val result: ResearchingRecipe.Result = recipe.result
      if (!result.isRandom()) {
         val var10000: IRecipeSlotBuilder = builder.addSlot(RecipeIngredientRole.OUTPUT, 109, 32).addItemStack(result.getResult()) as IRecipeSlotBuilder
      } else {
         val var18: java.util.List = result.getResultList()
         val count: Int = result.count
         val `$this$mapTo$iv$iv`: java.lang.Iterable = var18
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var18, 10))

         for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
            `destination$iv$iv`.add(ItemStack((`item$iv$iv` as Item) as ItemLike, count))
         }

         val var19: IRecipeSlotBuilder = builder.addSlot(RecipeIngredientRole.OUTPUT, 109, 32)
            .addItemStacks(CollectionsKt.toMutableList(`destination$iv$iv` as java.util.List)) as IRecipeSlotBuilder
      }

      builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 11, 3).addIngredients(Ingredient.of(ModTags.Items.RESEARCH_FUEL))
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val TYPE: RecipeType<ResearchingRecipe>
   }
}

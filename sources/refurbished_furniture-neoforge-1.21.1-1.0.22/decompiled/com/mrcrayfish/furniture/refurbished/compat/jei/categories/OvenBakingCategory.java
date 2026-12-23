package com.mrcrayfish.furniture.refurbished.compat.jei.categories;

import com.mrcrayfish.furniture.refurbished.compat.jei.Plugin;
import com.mrcrayfish.furniture.refurbished.core.ModBlocks;
import com.mrcrayfish.furniture.refurbished.crafting.OvenBakingRecipe;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class OvenBakingCategory implements IRecipeCategory<OvenBakingRecipe> {
   public static final RecipeType<OvenBakingRecipe> TYPE = RecipeType.create("refurbished_furniture", "oven_baking", OvenBakingRecipe.class);
   private final IGuiHelper helper;
   private final IDrawable background;
   private final IDrawable icon;
   private IDrawable arrow;

   public OvenBakingCategory(IGuiHelper helper) {
      this.helper = helper;
      this.background = helper.createDrawable(Plugin.TEXTURES_2, 177, 0, 79, 62);
      this.icon = helper.createDrawableItemStack(new ItemStack((ItemLike)ModBlocks.STOVE_LIGHT.get()));
   }

   public RecipeType<OvenBakingRecipe> getRecipeType() {
      return TYPE;
   }

   public Component getTitle() {
      return Utils.translation("jei_category", "oven_baking");
   }

   public IDrawable getBackground() {
      return this.background;
   }

   public IDrawable getIcon() {
      return this.icon;
   }

   public void setRecipe(IRecipeLayoutBuilder builder, OvenBakingRecipe recipe, IFocusGroup focuses) {
      builder.addSlot(RecipeIngredientRole.INPUT, 58, 5).addIngredients(recipe.getIngredient());
      builder.addSlot(RecipeIngredientRole.OUTPUT, 58, 41).addItemStack(Plugin.getResult(recipe));
      this.arrow = this.helper
         .createAnimatedDrawable(this.helper.createDrawable(Plugin.TEXTURES_2, 160, 0, 17, 16), recipe.getTime(), StartDirection.TOP, false);
   }

   public void draw(OvenBakingRecipe recipe, IRecipeSlotsView view, GuiGraphics graphics, double mouseX, double mouseY) {
      int offset = (int)(Util.getMillis() / 100L) % 3;
      graphics.blit(Plugin.TEXTURES_2, 5, 10, 120, offset * 40, 40, 40);
      this.arrow.draw(graphics, 57, 23);
   }
}

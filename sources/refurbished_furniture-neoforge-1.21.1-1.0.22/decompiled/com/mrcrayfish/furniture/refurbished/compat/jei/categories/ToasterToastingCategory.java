package com.mrcrayfish.furniture.refurbished.compat.jei.categories;

import com.mrcrayfish.furniture.refurbished.compat.jei.Plugin;
import com.mrcrayfish.furniture.refurbished.core.ModBlocks;
import com.mrcrayfish.furniture.refurbished.crafting.ToasterHeatingRecipe;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class ToasterToastingCategory extends FurnitureRecipeCategory<ToasterHeatingRecipe> {
   public static final RecipeType<ToasterHeatingRecipe> TYPE = RecipeType.create("refurbished_furniture", "toaster_heating", ToasterHeatingRecipe.class);
   private final IGuiHelper helper;
   private final IDrawable background;
   private final IDrawable icon;
   private IDrawable arrow;

   public ToasterToastingCategory(IGuiHelper helper) {
      this.helper = helper;
      this.background = helper.createDrawable(Plugin.TEXTURES, 151, 0, 105, 57);
      this.icon = helper.createDrawableItemStack(new ItemStack((ItemLike)ModBlocks.TOASTER_LIGHT.get()));
   }

   public RecipeType<ToasterHeatingRecipe> getRecipeType() {
      return TYPE;
   }

   public Component getTitle() {
      return Utils.translation("jei_category", "toaster_heating");
   }

   public IDrawable getBackground() {
      return this.background;
   }

   public IDrawable getIcon() {
      return this.icon;
   }

   public void setRecipe(IRecipeLayoutBuilder builder, ToasterHeatingRecipe recipe, IFocusGroup focuses) {
      builder.addSlot(RecipeIngredientRole.INPUT, 18, 4).addIngredients((Ingredient)recipe.getIngredients().get(0));
      builder.addSlot(RecipeIngredientRole.OUTPUT, 83, 19).addItemStack(Plugin.getResult(recipe));
      this.arrow = this.helper.createAnimatedDrawable(this.helper.createDrawable(Plugin.TEXTURES, 93, 0, 24, 17), recipe.getTime(), StartDirection.LEFT, false);
   }

   public void draw(ToasterHeatingRecipe recipe, IRecipeSlotsView view, GuiGraphics graphics, double mouseX, double mouseY) {
      this.arrow.draw(graphics, 52, 19);
      this.drawSeconds(graphics, 64, 38, recipe.getTime());
   }
}

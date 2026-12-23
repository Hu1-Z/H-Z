package com.mrcrayfish.furniture.refurbished.compat.jei.categories;

import com.mrcrayfish.furniture.refurbished.compat.jei.Plugin;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.crafting.FreezerSolidifyingRecipe;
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

public class FreezerSolidifyingCategory extends FurnitureRecipeCategory<FreezerSolidifyingRecipe> {
   public static final RecipeType<FreezerSolidifyingRecipe> TYPE = RecipeType.create(
      "refurbished_furniture", "freezer_solidifying", FreezerSolidifyingRecipe.class
   );
   private final IGuiHelper helper;
   private final IDrawable background;
   private final IDrawable icon;
   private IDrawable arrow;

   public FreezerSolidifyingCategory(IGuiHelper helper) {
      this.helper = helper;
      this.background = helper.createDrawable(Plugin.TEXTURES, 0, 0, 93, 36);
      this.icon = helper.createDrawableItemStack(new ItemStack((ItemLike)ModItems.FRIDGE_LIGHT.get()));
   }

   public RecipeType<FreezerSolidifyingRecipe> getRecipeType() {
      return TYPE;
   }

   public Component getTitle() {
      return Utils.translation("jei_category", "freezer_solidifying");
   }

   public IDrawable getBackground() {
      return this.background;
   }

   public IDrawable getIcon() {
      return this.icon;
   }

   public void setRecipe(IRecipeLayoutBuilder builder, FreezerSolidifyingRecipe recipe, IFocusGroup focuses) {
      builder.addSlot(RecipeIngredientRole.INPUT, 7, 10).addIngredients((Ingredient)recipe.getIngredients().get(0));
      builder.addSlot(RecipeIngredientRole.OUTPUT, 67, 10).addItemStack(Plugin.getResult(recipe));
      this.arrow = this.helper.createAnimatedDrawable(this.helper.createDrawable(Plugin.TEXTURES, 93, 0, 24, 17), recipe.getTime(), StartDirection.LEFT, false);
   }

   public void draw(FreezerSolidifyingRecipe recipe, IRecipeSlotsView view, GuiGraphics graphics, double mouseX, double mouseY) {
      this.arrow.draw(graphics, 30, 9);
      this.drawSeconds(graphics, 42, 28, recipe.getTime());
   }
}

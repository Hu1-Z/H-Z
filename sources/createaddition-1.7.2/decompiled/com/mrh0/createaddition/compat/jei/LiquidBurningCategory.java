package com.mrh0.createaddition.compat.jei;

import com.mrh0.createaddition.index.CAItems;
import com.mrh0.createaddition.recipe.liquid_burning.LiquidBurningRecipe;
import com.mrh0.createaddition.util.ClientMinecraftWrapper;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory.Info;
import com.simibubi.create.compat.jei.category.animations.AnimatedBlazeBurner;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class LiquidBurningCategory extends CARecipeCategory<LiquidBurningRecipe> {
   private final AnimatedBlazeBurner heater = new AnimatedBlazeBurner();

   public LiquidBurningCategory(Info<LiquidBurningRecipe> info) {
      super(info);
   }

   public void setRecipe(IRecipeLayoutBuilder builder, LiquidBurningRecipe recipe, IFocusGroup focuses) {
      List<ItemStack> buckets = Arrays.stream(recipe.getFluidInput().getFluids())
         .filter(Objects::nonNull)
         .map(e -> new ItemStack(e.getFluid().getBucket()))
         .toList();
      builder.addSlot(RecipeIngredientRole.INPUT, this.getBackground().getWidth() / 2 - 56, 3)
         .setBackground(getRenderedSlot(), -1, -1)
         .addItemStack(new ItemStack((ItemLike)CAItems.STRAW.get()));
      builder.addSlot(RecipeIngredientRole.INPUT, this.getBackground().getWidth() / 2 - 36, 3).setBackground(getRenderedSlot(), -1, -1).addItemStacks(buckets);
      addFluidSlot(builder, this.getBackground().getWidth() / 2 - 16, 3, recipe.getFluidInput());
   }

   public void draw(LiquidBurningRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics gg, double mouseX, double mouseY) {
      gg.drawString(ClientMinecraftWrapper.getFont(), Util.formatTime(recipe.getBurnTime()), this.getBackground().getWidth() / 2 + 48, 36, 16777215);
      HeatCondition requiredHeat = recipe.isSuperheated() ? HeatCondition.SUPERHEATED : HeatCondition.HEATED;
      AllGuiTextures.JEI_LIGHT.render(gg, 81, 38);
      AllGuiTextures.JEI_HEAT_BAR.render(gg, 4, 30);
      gg.drawString(
         ClientMinecraftWrapper.getFont(), CreateLang.translateDirect(requiredHeat.getTranslationKey(), new Object[0]), 9, 36, requiredHeat.getColor()
      );
      this.heater.withHeat(requiredHeat.visualizeAsBlazeBurner()).draw(gg, this.getBackground().getWidth() / 2 + 3, 5);
      AllGuiTextures.JEI_DOWN_ARROW.render(gg, this.getBackground().getWidth() / 2 + 3, 8);
   }
}

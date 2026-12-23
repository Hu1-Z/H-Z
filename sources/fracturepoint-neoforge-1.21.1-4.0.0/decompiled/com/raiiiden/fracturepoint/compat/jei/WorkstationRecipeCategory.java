package com.raiiiden.fracturepoint.compat.jei;

import com.raiiiden.fracturepoint.workstation.BatteryChargeRecipe;
import com.raiiiden.fracturepoint.workstation.SizedIngredient;
import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import java.util.Arrays;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WorkstationRecipeCategory implements IRecipeCategory<WorkstationRecipe> {
   private static final int COLUMNS = 3;
   private static final int SLOT = 18;
   private static final int GRID_X = 1;
   private static final int GRID_Y = 3;
   private static final int ARROW_X = 62;
   private static final int OUTPUT_X = 96;
   private static final int WIDTH = 124;
   private final WorkstationBlock.WorkstationKind kind;
   private final RecipeType<WorkstationRecipe> recipeType;
   private final Component title;
   private final IDrawable icon;
   private final IDrawableAnimated arrow;
   @Nullable
   private final IDrawableAnimated flame;
   private final int rows;

   public WorkstationRecipeCategory(WorkstationBlock.WorkstationKind kind, RecipeType<WorkstationRecipe> recipeType, IGuiHelper guiHelper, ItemLike block) {
      this.kind = kind;
      this.recipeType = recipeType;
      this.title = kind.title();
      this.icon = guiHelper.createDrawableItemLike(block);
      this.arrow = guiHelper.createAnimatedRecipeArrow(kind.defaultProcessTime());
      this.flame = kind.hasFuel() ? guiHelper.createAnimatedRecipeFlame(300) : null;
      this.rows = kind == WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS ? 1 : 3;
   }

   @NotNull
   public RecipeType<WorkstationRecipe> getRecipeType() {
      return this.recipeType;
   }

   @NotNull
   public Component getTitle() {
      return this.title;
   }

   @NotNull
   public IDrawable getIcon() {
      return this.icon;
   }

   public int getWidth() {
      return 124;
   }

   public int getHeight() {
      return 3 + this.rows * 18 + (this.kind.hasFuel() ? 18 : 3);
   }

   public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull WorkstationRecipe recipe, @NotNull IFocusGroup focuses) {
      List<SizedIngredient> ingredients = recipe.sizedIngredients();

      for (int i = 0; i < ingredients.size(); i++) {
         int x = 1 + i % 3 * 18;
         int y = 3 + i / 3 * 18;
         builder.addInputSlot(x, y).setStandardSlotBackground().addItemStacks(Arrays.asList(ingredients.get(i).displayStacks()));
      }

      builder.addOutputSlot(96, this.centreY()).setOutputSlotBackground().addItemStack(outputStack(recipe));
      builder.setShapeless();
   }

   public void draw(@NotNull WorkstationRecipe recipe, @NotNull IRecipeSlotsView slots, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
      this.arrow.draw(graphics, 62, this.centreY());
      if (this.flame != null) {
         this.flame.draw(graphics, 67, this.centreY() + 18 + 4);
      }
   }

   public void getTooltip(@NotNull ITooltipBuilder tooltip, @NotNull WorkstationRecipe recipe, @NotNull IRecipeSlotsView slots, double mouseX, double mouseY) {
      boolean overArrow = mouseX >= 62.0 && mouseX < 86.0 && mouseY >= this.centreY() && mouseY < this.centreY() + 17;
      if (overArrow) {
         tooltip.add(Component.translatable("gui.fracturepoint.jei.time", new Object[]{recipe.processTime() / 20.0F}));
         if (recipe instanceof BatteryChargeRecipe charge) {
            tooltip.add(Component.translatable("gui.fracturepoint.jei.charge", new Object[]{charge.energyPerCatalyst()}));
         }
      }
   }

   private static ItemStack outputStack(WorkstationRecipe recipe) {
      return recipe.getResultItem(null);
   }

   private int centreY() {
      return 3 + this.rows * 18 / 2 - 8;
   }
}

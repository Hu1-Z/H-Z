package com.raiiiden.fracturepoint.compat.emi;

import com.raiiiden.fracturepoint.workstation.BatteryChargeRecipe;
import com.raiiiden.fracturepoint.workstation.SizedIngredient;
import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

public class WorkstationEmiRecipe extends BasicEmiRecipe {
   private static final int COLUMNS = 3;
   private static final int SLOT = 18;
   private static final int GRID_X = 1;
   private static final int GRID_Y = 3;
   private static final int ARROW_X = 62;
   private static final int OUTPUT_X = 96;
   private static final int WIDTH = 124;
   private final WorkstationBlock.WorkstationKind kind;
   private final RecipeHolder<WorkstationRecipe> holder;
   private final WorkstationRecipe recipe;
   private final int rows;

   public WorkstationEmiRecipe(WorkstationBlock.WorkstationKind kind, EmiRecipeCategory category, RecipeHolder<WorkstationRecipe> holder) {
      super(category, holder.id(), 124, height(kind));
      this.kind = kind;
      this.holder = holder;
      this.recipe = (WorkstationRecipe)holder.value();
      this.rows = rows(kind);

      for (SizedIngredient ingredient : this.recipe.sizedIngredients()) {
         this.inputs.add(EmiIngredient.of(ingredient.ingredient(), ingredient.count()));
      }

      this.outputs.add(EmiStack.of(this.recipe.getResultItem(null)));
   }

   public void addWidgets(WidgetHolder widgets) {
      for (int i = 0; i < this.inputs.size(); i++) {
         int x = 1 + i % 3 * 18;
         int y = 3 + i / 3 * 18;
         widgets.addSlot((EmiIngredient)this.inputs.get(i), x, y);
      }

      widgets.addSlot((EmiIngredient)this.outputs.get(0), 96, this.centreY()).large(true).recipeContext(this);
      widgets.addFillingArrow(62, this.centreY(), this.recipe.processTime() * 50);
      List<Component> tooltip = new ArrayList<>();
      tooltip.add(Component.translatable("gui.fracturepoint.jei.time", new Object[]{this.recipe.processTime() / 20.0F}));
      if (this.recipe instanceof BatteryChargeRecipe charge) {
         tooltip.add(Component.translatable("gui.fracturepoint.jei.charge", new Object[]{charge.energyPerCatalyst()}));
      }

      widgets.addTooltipText(tooltip, 62, this.centreY(), 24, 17);
      if (this.kind.hasFuel()) {
         widgets.addAnimatedTexture(EmiTexture.EMPTY_FLAME, 67, this.centreY() + 18 + 4, 15000, false, false, false);
      }
   }

   public RecipeHolder<?> getBackingRecipe() {
      return this.holder;
   }

   public WorkstationBlock.WorkstationKind kind() {
      return this.kind;
   }

   private int centreY() {
      return 3 + this.rows * 18 / 2 - 8;
   }

   private static int rows(WorkstationBlock.WorkstationKind kind) {
      return kind == WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS ? 1 : 3;
   }

   private static int height(WorkstationBlock.WorkstationKind kind) {
      return 3 + rows(kind) * 18 + (kind.hasFuel() ? 18 : 3);
   }
}

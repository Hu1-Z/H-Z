package com.raiiiden.fracturepoint.compat.rei;

import com.raiiiden.fracturepoint.workstation.SizedIngredient;
import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.world.item.crafting.RecipeHolder;

public class WorkstationReiDisplay extends BasicDisplay {
   private final WorkstationBlock.WorkstationKind kind;
   private final CategoryIdentifier<WorkstationReiDisplay> category;
   private final WorkstationRecipe recipe;

   public WorkstationReiDisplay(
      WorkstationBlock.WorkstationKind kind, CategoryIdentifier<WorkstationReiDisplay> category, RecipeHolder<WorkstationRecipe> holder
   ) {
      super(
         inputs((WorkstationRecipe)holder.value()),
         List.of(EntryIngredients.of(((WorkstationRecipe)holder.value()).getResultItem(null))),
         Optional.of(holder.id())
      );
      this.kind = kind;
      this.category = category;
      this.recipe = (WorkstationRecipe)holder.value();
   }

   public CategoryIdentifier<?> getCategoryIdentifier() {
      return this.category;
   }

   public WorkstationBlock.WorkstationKind kind() {
      return this.kind;
   }

   public WorkstationRecipe recipe() {
      return this.recipe;
   }

   private static List<EntryIngredient> inputs(WorkstationRecipe recipe) {
      List<EntryIngredient> inputs = new ArrayList<>();

      for (SizedIngredient ingredient : recipe.sizedIngredients()) {
         inputs.add(EntryIngredients.ofItemStacks(Arrays.asList(ingredient.displayStacks())));
      }

      return inputs;
   }
}

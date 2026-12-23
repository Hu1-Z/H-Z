package dev.lopyluna.dndesires.content.recipes;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import dev.lopyluna.dndesires.register.DesiresRecipeTypes;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

@ParametersAreNonnullByDefault
public class FanRecipe extends StandardProcessingRecipe<SingleRecipeInput> {
   public FanRecipe(DesiresRecipeTypes recipeType, ProcessingRecipeParams params) {
      super(recipeType, params);
   }

   public boolean matches(SingleRecipeInput inv, Level level) {
      return inv.isEmpty() ? false : ((Ingredient)this.ingredients.getFirst()).test(inv.getItem(0));
   }

   protected int getMaxInputCount() {
      return 1;
   }

   protected int getMaxOutputCount() {
      return 12;
   }
}

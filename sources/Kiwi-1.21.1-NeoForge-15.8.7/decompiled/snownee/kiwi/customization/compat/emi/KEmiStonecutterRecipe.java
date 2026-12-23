package snownee.kiwi.customization.compat.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.StonecutterRecipe;

public class KEmiStonecutterRecipe implements EmiRecipe {
   private final ResourceLocation id;
   private final EmiIngredient input;
   private final EmiStack output;

   public KEmiStonecutterRecipe(RecipeHolder<StonecutterRecipe> recipeHolder) {
      this.id = recipeHolder.id();
      this.input = EmiIngredient.of((Ingredient)((StonecutterRecipe)recipeHolder.value()).getIngredients().getFirst());
      this.output = EmiStack.of(((StonecutterRecipe)recipeHolder.value()).getResultItem(Objects.requireNonNull(Minecraft.getInstance().level).registryAccess()));
   }

   public EmiRecipeCategory getCategory() {
      return VanillaEmiRecipeCategories.STONECUTTING;
   }

   public ResourceLocation getId() {
      return this.id;
   }

   public List<EmiIngredient> getInputs() {
      return List.of(this.input);
   }

   public List<EmiStack> getOutputs() {
      return List.of(this.output);
   }

   public int getDisplayWidth() {
      return 76;
   }

   public int getDisplayHeight() {
      return 18;
   }

   public void addWidgets(WidgetHolder widgets) {
      widgets.addTexture(EmiTexture.EMPTY_ARROW, 26, 1);
      widgets.addSlot(this.input, 0, 0);
      widgets.addSlot(this.output, 58, 0).recipeContext(this);
   }
}

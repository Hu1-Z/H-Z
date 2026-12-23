package snownee.kiwi.customization.compat.emi;

import dev.emi.emi.api.recipe.EmiIngredientRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.EmiResolutionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import snownee.kiwi.customization.block.family.BlockFamily;
import snownee.kiwi.util.KHolder;

public class KSwitchGroupRecipe extends EmiIngredientRecipe {
   private final EmiIngredient ingredient;
   private final List<EmiStack> stacks;
   private final ResourceLocation id;

   public KSwitchGroupRecipe(KHolder<BlockFamily> family) {
      this.ingredient = EmiIngredient.of(family.value().ingredientInViewer());
      this.stacks = family.value().items().<EmiStack>map(EmiStack::of).toList();
      this.id = family.key().withPrefix("/");
   }

   protected EmiIngredient getIngredient() {
      return this.ingredient;
   }

   protected List<EmiStack> getStacks() {
      return this.stacks;
   }

   protected EmiRecipe getRecipeContext(EmiStack stack, int offset) {
      return new EmiResolutionRecipe(this.ingredient, stack);
   }

   public EmiRecipeCategory getCategory() {
      return EMICompat.KSWITCH;
   }

   public ResourceLocation getId() {
      return this.id;
   }
}

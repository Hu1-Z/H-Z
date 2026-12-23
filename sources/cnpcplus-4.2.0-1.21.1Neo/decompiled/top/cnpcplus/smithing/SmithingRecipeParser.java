package top.cnpcplus.smithing;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import top.cnpcplus.craftingview.RecipeAvailability;

public final class SmithingRecipeParser {
   private SmithingRecipeParser() {
   }

   public static RecipeHolder<CustomSmithingRecipe> parse(SmithingRecipeData data) {
      if (data == null) {
         return null;
      }

      if (data.result != null && !data.result.isEmpty()) {
         boolean anyInput = data.template != null && !data.template.isEmpty()
            || data.base != null && !data.base.isEmpty()
            || data.addition != null && !data.addition.isEmpty();
         if (!anyInput) {
            return null;
         }

         CustomSmithingRecipe recipe = new CustomSmithingRecipe(
            data.template == null ? ItemStack.EMPTY : data.template.copy(),
            data.base == null ? ItemStack.EMPTY : data.base.copy(),
            data.addition == null ? ItemStack.EMPTY : data.addition.copy(),
            data.result.copy(),
            data.nameOnly
         );
         recipe.availability = RecipeAvailability.copy(data.availability);
         recipe.shapeless = data.shapeless;
         return new RecipeHolder(ResourceLocation.fromNamespaceAndPath("cnpcplus", "smithing/" + data.id), recipe);
      } else {
         return null;
      }
   }
}

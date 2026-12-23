package bin.cnpcplus.smelting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import noppes.npcs.controllers.data.Availability;
import top.cnpcplus.craftingview.RecipeAvailability;

public final class SmeltingRecipeParser {
   private SmeltingRecipeParser() {
   }

   public static List<AbstractCookingRecipe> parse(SmeltingRecipeData data) {
      List<AbstractCookingRecipe> result = new ArrayList<>();
      if (data != null && !data.input.isEmpty() && !data.output.isEmpty()) {
         int time = Math.max(1, Math.round(data.cookTime));
         add(result, RecipeType.SMELTING, RecipeSerializer.SMELTING_RECIPE, data, time, CookingBookCategory.MISC);
         if (data.blastAllowed) {
            add(result, RecipeType.BLASTING, RecipeSerializer.BLASTING_RECIPE, data, Math.max(1, time / 2), CookingBookCategory.BLOCKS);
         }

         if (data.smokerAllowed) {
            add(result, RecipeType.SMOKING, RecipeSerializer.SMOKING_RECIPE, data, Math.max(1, time / 2), CookingBookCategory.FOOD);
         }

         return result;
      } else {
         return result;
      }
   }

   private static void add(
      List<AbstractCookingRecipe> result, RecipeType<?> type, RecipeSerializer<?> serializer, SmeltingRecipeData data, int time, CookingBookCategory category
   ) {
      result.add(new SmeltingRecipeParser.CustomRecipe(type, serializer, data, time, category));
   }

   public static final class CustomRecipe extends AbstractCookingRecipe {
      public final Availability availability;
      private final RecipeSerializer<?> serializer;
      private final boolean nameOnly;
      private final String requiredName;

      private CustomRecipe(RecipeType<?> type, RecipeSerializer<?> serializer, SmeltingRecipeData data, int time, CookingBookCategory category) {
         super(type, "cnpcplus_smelting", category, Ingredient.of(new ItemStack[]{data.input}), data.output.copy(), data.xp, time);
         this.serializer = serializer;
         this.availability = RecipeAvailability.copy(data.availability);
         this.nameOnly = data.nameOnly;
         this.requiredName = data.input.getHoverName().getString();
      }

      public RecipeSerializer<?> getSerializer() {
         return this.serializer;
      }

      public boolean matches(SingleRecipeInput input, Level level) {
         return super.matches(input, level) && (!this.nameOnly || this.requiredName.equals(input.getItem(0).getHoverName().getString()));
      }
   }
}

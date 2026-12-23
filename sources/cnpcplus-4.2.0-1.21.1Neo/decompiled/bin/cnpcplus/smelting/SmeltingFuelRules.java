package bin.cnpcplus.smelting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public final class SmeltingFuelRules {
   private SmeltingFuelRules() {
   }

   public static Integer customBurnTime(AbstractFurnaceBlockEntity furnace, ItemStack fuel, boolean finalValue) {
      if (furnace != null && fuel != null && !fuel.isEmpty() && furnace.getLevel() != null && !furnace.getLevel().isClientSide()) {
         RecipeType<?> type = recipeType(furnace);
         ItemStack input = furnace.getItem(0);
         boolean matchedAnyInput = false;
         boolean allowedHere = false;
         Integer resolved = null;

         for (SmeltingRecipeData data : SmeltingRecipeRegistry.list(furnace.getLevel().registryAccess())) {
            if (matchesInput(input, data.input)) {
               matchedAnyInput = true;
               if ((type != RecipeType.BLASTING || data.blastAllowed) && (type != RecipeType.SMOKING || data.smokerAllowed)) {
                  allowedHere = true;
                  if (!data.fuel.isEmpty() && ItemStack.isSameItemSameComponents(data.fuel, fuel)) {
                     return Math.max(1, Math.round(data.cookTime));
                  }

                  int vanillaBurn = fuel.getBurnTime(type);
                  if (data.genericFuelAllowed && vanillaBurn > 0) {
                     return finalValue ? Math.max(1, vanillaBurn / 2) : vanillaBurn;
                  }

                  resolved = 0;
               }
            }
         }

         if (!matchedAnyInput) {
            return null;
         } else {
            return !allowedHere ? null : resolved;
         }
      } else {
         return null;
      }
   }

   private static boolean matchesInput(ItemStack actual, ItemStack expected) {
      return actual != null && expected != null && !actual.isEmpty() && !expected.isEmpty() && ItemStack.isSameItemSameComponents(actual, expected);
   }

   private static RecipeType<?> recipeType(AbstractFurnaceBlockEntity furnace) {
      return furnace instanceof SmeltingFuelRules.FurnaceTypeAccess access ? access.cnpcplus$getRecipeType() : RecipeType.SMELTING;
   }

   public interface FurnaceTypeAccess {
      RecipeType<?> cnpcplus$getRecipeType();
   }
}

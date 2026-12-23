package top.cnpcplus.drop;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class CraftPlan {
   public final DropRecipeData recipe;
   public final Map<ItemEntity, Integer> deduct;
   public final ItemStack output;

   public CraftPlan(DropRecipeData recipe, Map<ItemEntity, Integer> deduct, ItemStack output) {
      this.recipe = recipe;
      this.deduct = deduct;
      this.output = output;
   }

   public static Map<ItemEntity, Integer> newDeductMap() {
      return new IdentityHashMap<>();
   }

   public static CraftPlan plan(List<ItemEntity> candidates, DropRecipeData recipe) {
      Map<ItemEntity, Integer> planned = newDeductMap();

      for (ItemStack need : recipe.inputs) {
         if (!need.isEmpty()) {
            int left = need.getCount();

            for (ItemEntity e : candidates) {
               if (left <= 0) {
                  break;
               }

               ItemStack have = e.getItem();
               if (!have.isEmpty() && matches(have, need, recipe.nameOnly)) {
                  int already = planned.getOrDefault(e, 0);
                  int avail = have.getCount() - already;
                  if (avail > 0) {
                     int take = Math.min(left, avail);
                     planned.put(e, already + take);
                     left -= take;
                  }
               }
            }

            if (left > 0) {
               return null;
            }
         }
      }

      return planned.isEmpty() ? null : new CraftPlan(recipe, planned, recipe.result.copy());
   }

   private static boolean matches(ItemStack have, ItemStack need, boolean nameOnly) {
      return !nameOnly
         ? ItemStack.isSameItemSameComponents(have, need)
         : have.getItem() == need.getItem() && have.getHoverName().getString().equals(need.getHoverName().getString());
   }
}

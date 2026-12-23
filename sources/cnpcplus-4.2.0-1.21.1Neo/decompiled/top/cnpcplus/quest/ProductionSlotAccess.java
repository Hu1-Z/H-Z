package top.cnpcplus.quest;

import net.minecraft.world.item.ItemStack;

public interface ProductionSlotAccess {
   ItemStack cnpcplus$takeProduction(ItemStack var1);

   void cnpcplus$rememberRecipe(String var1, String var2);

   String cnpcplus$recipeStation();

   String cnpcplus$recipeId();

   void cnpcplus$clearRecipe();
}

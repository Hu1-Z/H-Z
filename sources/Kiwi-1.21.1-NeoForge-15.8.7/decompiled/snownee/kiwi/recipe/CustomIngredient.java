package snownee.kiwi.recipe;

import java.util.List;
import net.minecraft.world.item.ItemStack;

public interface CustomIngredient {
   boolean test(ItemStack var1);

   List<ItemStack> getMatchingStacks();

   boolean requiresTesting();

   CustomIngredientSerializer<?> getSerializer();
}

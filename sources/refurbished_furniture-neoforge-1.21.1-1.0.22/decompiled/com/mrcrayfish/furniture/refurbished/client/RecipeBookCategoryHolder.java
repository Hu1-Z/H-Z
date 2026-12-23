package com.mrcrayfish.furniture.refurbished.client;

import com.mrcrayfish.furniture.refurbished.platform.Services;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.ItemStack;

public record RecipeBookCategoryHolder(String constantName, Supplier<List<ItemStack>> icons) {
   public ItemStack[] getIconsArray() {
      return this.icons.get().toArray(ItemStack[]::new);
   }

   public RecipeBookCategories get() {
      if (Services.PLATFORM.getPlatform().isFabric()) {
         throw new UnsupportedOperationException("Cannot get custom RecipeBookCategories on Fabric");
      } else {
         return RecipeBookCategories.valueOf(this.constantName);
      }
   }
}

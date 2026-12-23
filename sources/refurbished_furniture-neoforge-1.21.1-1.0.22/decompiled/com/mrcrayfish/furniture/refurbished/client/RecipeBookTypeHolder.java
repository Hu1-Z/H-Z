package com.mrcrayfish.furniture.refurbished.client;

import com.mrcrayfish.furniture.refurbished.platform.Services;
import net.minecraft.world.inventory.RecipeBookType;

public record RecipeBookTypeHolder(String constantName) {
   public RecipeBookType get() {
      if (Services.PLATFORM.getPlatform().isFabric()) {
         throw new UnsupportedOperationException("Cannot get custom RecipeBookCategories on Fabric");
      } else {
         return RecipeBookType.valueOf(this.constantName);
      }
   }
}

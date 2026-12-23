package com.raiiiden.fracturepoint.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Collection;
import java.util.Comparator;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.library.config.RecipeCategorySortingConfig;
import mezz.jei.library.recipes.RecipeManagerInternal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RecipeManagerInternal.class, remap = false)
public class RecipeCategoryOrderMixin {
   @WrapOperation(
      method = "<init>",
      at = @At(value = "INVOKE", target = "Lmezz/jei/library/config/RecipeCategorySortingConfig;getComparator(Ljava/util/Collection;)Ljava/util/Comparator;"),
      require = 0,
      remap = false
   )
   private Comparator<RecipeType<?>> fracturepoint$sortOurCategoriesFirst(
      RecipeCategorySortingConfig config, Collection<RecipeType<?>> recipeTypes, Operation<Comparator<RecipeType<?>>> original
   ) {
      Comparator<RecipeType<?>> jeiOrder = (Comparator<RecipeType<?>>)original.call(new Object[]{config, recipeTypes});
      return Comparator.<RecipeType<?>>comparingInt(type -> fracturepoint$isOurs((RecipeType<?>)type) ? 0 : 1).thenComparing(jeiOrder);
   }

   private static boolean fracturepoint$isOurs(RecipeType<?> type) {
      return "fracturepoint".equals(type.getUid().getNamespace());
   }
}

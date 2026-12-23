package com.raiiiden.fracturepoint.mixin.compat;

import java.util.Comparator;
import mezz.jei.api.recipe.RecipeType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "mezz.jei.library.config.RecipeCategorySortingConfig$Snapshot", remap = false)
public class RecipeCategorySnapshotOrderMixin {
   @Shadow
   @Final
   @Mutable
   private Comparator<RecipeType<?>> comparator;

   @Inject(method = "<init>", at = @At("RETURN"), require = 0, remap = false)
   private void fracturepoint$sortOurCategoriesFirst(CallbackInfo ci) {
      Comparator<RecipeType<?>> jeiOrder = this.comparator;
      this.comparator = Comparator.<RecipeType<?>>comparingInt(type -> fracturepoint$isOurs((RecipeType<?>)type) ? 0 : 1).thenComparing(jeiOrder);
   }

   @Unique
   private static boolean fracturepoint$isOurs(RecipeType<?> type) {
      return "fracturepoint".equals(type.getUid().getNamespace());
   }
}

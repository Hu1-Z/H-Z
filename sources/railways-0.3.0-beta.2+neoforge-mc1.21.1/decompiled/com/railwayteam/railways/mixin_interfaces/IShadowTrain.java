package com.railwayteam.railways.mixin_interfaces;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IShadowTrain {
   void railways$setShadow(@NotNull ResourceLocation var1);

   void railways$clearShadow();

   @Nullable
   ResourceLocation railways$getShadowKey();

   default boolean railways$isShadow() {
      return this.railways$getShadowKey() != null;
   }
}

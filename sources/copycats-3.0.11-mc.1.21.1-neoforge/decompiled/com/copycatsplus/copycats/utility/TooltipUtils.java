package com.copycatsplus.copycats.utility;

import com.copycatsplus.copycats.utility.neoforge.TooltipUtilsImpl;
import com.simibubi.create.foundation.item.TooltipModifier;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import org.jetbrains.annotations.NotNull;

public class TooltipUtils {
   @ExpectPlatform
   @NotNull
   @Transformed
   public static TooltipModifier sequential(TooltipModifier... modifiers) {
      return TooltipUtilsImpl.sequential(modifiers);
   }
}

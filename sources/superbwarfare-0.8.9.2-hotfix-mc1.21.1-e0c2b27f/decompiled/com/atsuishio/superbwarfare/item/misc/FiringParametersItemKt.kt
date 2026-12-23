package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.init.ModDataComponents
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem.Parameters
import java.util.function.Supplier

public final var firingParameters: Parameters
   public final get() {
      val var10000: Any = `$this$firingParameters`.getOrDefault(ModDataComponents.FIRING_PARAMETERS as Supplier, FiringParametersItem.Parameters(null, 1, null))
      return var10000 as FiringParametersItem.Parameters
   }

   public final set(value) {
      `$this$firingParameters`.set(ModDataComponents.FIRING_PARAMETERS as Supplier, value)
   }


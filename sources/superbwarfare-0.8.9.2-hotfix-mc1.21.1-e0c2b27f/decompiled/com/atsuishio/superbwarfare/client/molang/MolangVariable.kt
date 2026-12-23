package com.atsuishio.superbwarfare.client.molang

import java.util.function.DoubleSupplier
import software.bernie.geckolib.loading.math.MathParser
import software.bernie.geckolib.loading.math.value.Variable

public object MolangVariable {
   public const val SBW_SYSTEM_TIME: String = "query.sbw_system_time"
   public const val SBW_IS_EMPTY: String = "query.sbw_is_empty"

   public fun register() {
      this.register("query.sbw_system_time", { 
         0.0
      })
      this.register("query.sbw_is_empty", { 
         0.0
      })
   }

   private fun register(name: String, supplier: DoubleSupplier) {
      MathParser.registerVariable(Variable(name, supplier))
   }
}

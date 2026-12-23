package com.atsuishio.superbwarfare.data

public fun interface PropertyModifier<DATA extends DefaultDataSupplier<DEFAULT_DATA>, DEFAULT_DATA> {
   public abstract fun modifyProperty(modifier: PMC<Any, Any>) {
   }
}

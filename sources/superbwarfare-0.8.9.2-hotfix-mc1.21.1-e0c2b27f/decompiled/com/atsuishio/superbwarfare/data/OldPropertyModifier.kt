package com.atsuishio.superbwarfare.data

public interface OldPropertyModifier<DATA extends DefaultDataSupplier<DEFAULT_DATA>, DEFAULT_DATA> {
   public open fun computeProperties(data: Any, rawData: Any): Any {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @JvmStatic
      fun <DATA extends DefaultDataSupplier<DEFAULT_DATA>, DEFAULT_DATA> computeProperties(
         `$this`: OldPropertyModifier<DATA, DEFAULT_DATA>, data: DATA, rawData: DEFAULT_DATA
      ): DEFAULT_DATA {
         rawData
      }
   }
}

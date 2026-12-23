package com.atsuishio.superbwarfare.data.gun.value.base

public interface TagValue<T> {
   public val defaultValue: Any

   public abstract fun get(): Any {
   }

   public abstract fun set(value: Any) {
   }

   public open fun reset() {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @JvmStatic
      fun <T> reset(`$this`: TagValue<T>) {
         `$this`.set(`$this`.defaultValue)
      }
   }
}

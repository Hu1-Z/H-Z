package com.atsuishio.superbwarfare.data

public interface StringInstanceBuilder<T> {
   public abstract fun fromString(value: String): Any {
   }
}

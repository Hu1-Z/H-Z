package com.alcatrazescapee.primalwinter.platform;

import java.util.function.Supplier;

public interface RegistryInterface<T> {
   default void earlySetup() {
   }

   default void lateSetup() {
   }

   <V extends T> RegistryHolder<V> register(String var1, Supplier<? extends V> var2);
}

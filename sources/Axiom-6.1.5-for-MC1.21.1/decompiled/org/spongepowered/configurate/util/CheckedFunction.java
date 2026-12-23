package org.spongepowered.configurate.util;

import java.util.Objects;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.NonNull;

@FunctionalInterface
public interface CheckedFunction<I, O, E extends Exception> {
   O apply(I one) throws E;

   static <I, O> CheckedFunction<I, O, RuntimeException> from(Function<I, @NonNull O> func) {
      return Objects.requireNonNull(func, "func")::apply;
   }
}

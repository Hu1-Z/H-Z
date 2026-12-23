package com.atsuishio.superbwarfare.tools

import java.util.function.BiFunction
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier

public operator fun <P, R> Function<P, R>.invoke(p: P): R {
   return (R)`$this$invoke`.apply(p)
}

public operator fun <P1, P2, R> BiFunction<P1, P2, R>.invoke(p1: P1, p2: P2): R {
   return (R)`$this$invoke`.apply(p1, p2)
}

public operator fun <C> Consumer<C>.invoke(c: C) {
   `$this$invoke`.accept(c)
}

public operator fun Runnable.invoke() {
   `$this$invoke`.run()
}

public operator fun <T> Supplier<T>.invoke(): T {
   return (T)`$this$invoke`.get()
}

package com.atsuishio.superbwarfare.client.animation

import java.util.function.Function
import org.jetbrains.annotations.NotNull

public object AnimationCurves {
   @JvmField
   @NotNull
   public final val LINEAR: Function<Double, Double> = { x: Double ->
      x
   }

   @JvmField
   @NotNull
   public final val EASE_OUT_CIRC: Function<Double, Double> = { x: Double ->
      Math.sqrt((double)1 - Math.pow(x - (double)1, 2.0))
   }

   @JvmField
   @NotNull
   public final val EASE_IN_EXPO: Function<Double, Double> = { x: Double ->
      if (x == 0.0) 0.0 else Math.pow(2.0, (double)10 * x - (double)10)
   }

   @JvmField
   @NotNull
   public final val EASE_OUT_EXPO: Function<Double, Double> = { x: Double ->
      if (x == 1.0) 1.0 else (double)1 - Math.pow(2.0, (double)-10 * x)
   }

   @JvmField
   @NotNull
   public final val EASE_IN_OUT_QUINT: Function<Double, Double> = { x: Double ->
      if (x < 0.5) (double)4 * x * x * x else (double)1 - Math.pow((double)-2 * x + (double)2, 3.0) / (double)2
   }

   @JvmField
   @NotNull
   public final val EASE_IN_QUART: Function<Double, Double> = { x: Double ->
      Math.pow(x, 4.0)
   }

   @JvmField
   @NotNull
   public final val PARABOLA: Function<Double, Double> = { x: Double ->
      -Math.pow((double)2 * x - (double)1, 2.0) + (double)1
   }
}

package de.articdive.jnoise.core.util.vectors;

import org.jetbrains.annotations.NotNull;

public record Vector1D(double x) implements Vector {
   public double dot(@NotNull Vector1D vector1D) {
      return this.x * vector1D.x;
   }
}

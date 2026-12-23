package de.articdive.jnoise.core.util.vectors;

import org.jetbrains.annotations.NotNull;

public record Vector2D(double x, double y) implements Vector {
   public double dot(@NotNull Vector2D vector2D) {
      return this.x * vector2D.x + this.y * vector2D.y;
   }
}

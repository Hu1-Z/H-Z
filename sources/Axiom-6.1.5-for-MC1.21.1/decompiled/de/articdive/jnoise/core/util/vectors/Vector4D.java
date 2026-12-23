package de.articdive.jnoise.core.util.vectors;

import org.jetbrains.annotations.NotNull;

public record Vector4D(double x, double y, double z, double w) implements Vector {
   public double dot(@NotNull Vector4D vector4D) {
      return this.x * vector4D.x + this.y * vector4D.y + this.z * vector4D.z + this.w * vector4D.w;
   }
}

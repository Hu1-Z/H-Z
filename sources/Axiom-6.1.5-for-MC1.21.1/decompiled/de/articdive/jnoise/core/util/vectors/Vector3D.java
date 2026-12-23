package de.articdive.jnoise.core.util.vectors;

import org.jetbrains.annotations.NotNull;

public record Vector3D(double x, double y, double z) implements Vector {
   public double dot(@NotNull Vector3D vector3D) {
      return this.x * vector3D.x + this.y * vector3D.y + this.z * vector3D.z;
   }
}

package de.articdive.jnoise.core.util.vectors;

public sealed interface Vector permits Vector1D, Vector2D, Vector3D, Vector4D {
   double x();

   default double y() {
      throw new UnsupportedOperationException("This vector does not have a Y component.");
   }

   default double z() {
      throw new UnsupportedOperationException("This vector does not have a Z component.");
   }

   default double w() {
      throw new UnsupportedOperationException("This vector does not have a W component.");
   }
}

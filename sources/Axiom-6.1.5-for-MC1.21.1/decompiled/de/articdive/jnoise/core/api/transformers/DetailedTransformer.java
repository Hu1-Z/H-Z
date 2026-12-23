package de.articdive.jnoise.core.api.transformers;

import de.articdive.jnoise.core.util.vectors.Vector2D;
import de.articdive.jnoise.core.util.vectors.Vector3D;
import de.articdive.jnoise.core.util.vectors.Vector4D;
import org.jetbrains.annotations.NotNull;

public interface DetailedTransformer {
   double transform(double var1);

   @NotNull
   Vector2D transform(double var1, double var3);

   @NotNull
   Vector3D transform(double var1, double var3, double var5);

   @NotNull
   Vector4D transform(double var1, double var3, double var5, double var7);
}

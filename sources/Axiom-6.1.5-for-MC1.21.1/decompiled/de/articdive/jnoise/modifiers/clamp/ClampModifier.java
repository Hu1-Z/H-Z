package de.articdive.jnoise.modifiers.clamp;

import de.articdive.jnoise.core.api.modifiers.NoiseModifier;

public final class ClampModifier implements NoiseModifier {
   private final double lower;
   private final double upper;

   public ClampModifier(double lower, double upper) {
      this.lower = lower;
      this.upper = upper;
   }

   @Override
   public double apply(double result) {
      return Math.max(this.lower, Math.min(this.upper, result));
   }
}

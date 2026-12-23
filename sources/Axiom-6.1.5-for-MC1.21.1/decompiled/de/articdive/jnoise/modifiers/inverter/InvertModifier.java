package de.articdive.jnoise.modifiers.inverter;

import de.articdive.jnoise.core.api.modifiers.NoiseModifier;

public final class InvertModifier implements NoiseModifier {
   @Override
   public double apply(double result) {
      return -result;
   }
}

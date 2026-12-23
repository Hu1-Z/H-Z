package de.articdive.jnoise.core.api.noisegen;

import org.jetbrains.annotations.NotNull;

public interface SeededExplicitNoiseGenerator<NR extends NoiseResult> extends ExplicitNoiseGenerator<NR>, SeededNoiseGenerator {
   @NotNull
   NR evaluateNoiseResult(double var1, long var3);

   @NotNull
   NR evaluateNoiseResult(double var1, double var3, long var5);

   @NotNull
   NR evaluateNoiseResult(double var1, double var3, double var5, long var7);

   @NotNull
   NR evaluateNoiseResult(double var1, double var3, double var5, double var7, long var9);
}

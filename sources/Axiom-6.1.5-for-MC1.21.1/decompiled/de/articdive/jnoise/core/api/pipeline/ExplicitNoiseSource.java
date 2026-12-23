package de.articdive.jnoise.core.api.pipeline;

import de.articdive.jnoise.core.api.noisegen.NoiseResult;
import org.jetbrains.annotations.NotNull;

public interface ExplicitNoiseSource<NR extends NoiseResult> extends NoiseSource {
   @NotNull
   NR evaluateNoiseResult(double var1);

   @NotNull
   NR evaluateNoiseResult(double var1, double var3);

   @NotNull
   NR evaluateNoiseResult(double var1, double var3, double var5);

   @NotNull
   NR evaluateNoiseResult(double var1, double var3, double var5, double var7);
}

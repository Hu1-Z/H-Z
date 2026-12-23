package de.articdive.jnoise.core.api.pipeline;

public interface NoiseSource {
   double evaluateNoise(double var1);

   double evaluateNoise(double var1, double var3);

   double evaluateNoise(double var1, double var3, double var5);

   double evaluateNoise(double var1, double var3, double var5, double var7);
}

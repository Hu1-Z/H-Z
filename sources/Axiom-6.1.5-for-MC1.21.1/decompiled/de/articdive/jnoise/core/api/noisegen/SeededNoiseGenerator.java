package de.articdive.jnoise.core.api.noisegen;

public interface SeededNoiseGenerator extends NoiseGenerator {
   double evaluateNoise(double var1, long var3);

   double evaluateNoise(double var1, double var3, long var5);

   double evaluateNoise(double var1, double var3, double var5, long var7);

   double evaluateNoise(double var1, double var3, double var5, double var7, long var9);

   long getSeed();
}

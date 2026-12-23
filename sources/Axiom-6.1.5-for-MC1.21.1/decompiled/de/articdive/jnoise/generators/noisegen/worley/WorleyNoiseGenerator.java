package de.articdive.jnoise.generators.noisegen.worley;

import de.articdive.jnoise.core.api.noisegen.SeededExplicitNoiseGenerator;
import de.articdive.jnoise.core.api.pipeline.NoiseSourceBuilder;
import de.articdive.jnoise.core.util.HashUtil;
import de.articdive.jnoise.core.util.vectors.Vector;
import de.articdive.jnoise.core.util.vectors.Vector1D;
import de.articdive.jnoise.core.util.vectors.Vector2D;
import de.articdive.jnoise.core.util.vectors.Vector3D;
import de.articdive.jnoise.core.util.vectors.Vector4D;
import de.articdive.jnoise.generators.noise_parameters.distance_functions.DistanceFunction;
import de.articdive.jnoise.generators.noise_parameters.distance_functions.DistanceFunctionType;
import java.util.Random;
import java.util.function.IntToLongFunction;
import org.jetbrains.annotations.NotNull;

public final class WorleyNoiseGenerator implements SeededExplicitNoiseGenerator<WorleyNoiseResult<Vector>> {
   private final long seed;
   private final DistanceFunction distanceFunction;
   private final IntToLongFunction fpAmountFunction;

   private WorleyNoiseGenerator(long seed, DistanceFunction distanceFunction, IntToLongFunction fpAmountFunction) {
      this.seed = seed;
      this.distanceFunction = distanceFunction;
      this.fpAmountFunction = fpAmountFunction;
   }

   @Override
   public double evaluateNoise(double x, long seed) {
      return this.evaluateNoiseResult(x, seed).getValue();
   }

   @Override
   public double evaluateNoise(double x, double y, long seed) {
      return this.evaluateNoiseResult(x, y, seed).getValue();
   }

   @Override
   public double evaluateNoise(double x, double y, double z, long seed) {
      return this.evaluateNoiseResult(x, y, z, seed).getValue();
   }

   @Override
   public double evaluateNoise(double x, double y, double z, double w, long seed) {
      return this.evaluateNoiseResult(x, y, z, w, seed).getValue();
   }

   @Override
   public double evaluateNoise(double x) {
      return this.evaluateNoiseResult(x, this.seed).getValue();
   }

   @Override
   public double evaluateNoise(double x, double y) {
      return this.evaluateNoiseResult(x, y, this.seed).getValue();
   }

   @Override
   public double evaluateNoise(double x, double y, double z) {
      return this.evaluateNoiseResult(x, y, z, this.seed).getValue();
   }

   @Override
   public double evaluateNoise(double x, double y, double z, double w) {
      return this.evaluateNoiseResult(x, y, z, w, this.seed).getValue();
   }

   @NotNull
   public WorleyNoiseResult<Vector> evaluateNoiseResult(double x, long seed) {
      long iX = (long)Math.floor(x);
      double shortestDistance = Double.MAX_VALUE;
      Vector1D closestPoint = null;

      for (int xOffset = -1; xOffset <= 1; xOffset++) {
         long secX = iX + xOffset;
         int hash = HashUtil.hash1D(seed, secX);
         Random fpRNG = new Random(hash);

         for (int i = 0; i < Math.max(1L, Math.min(this.fpAmountFunction.applyAsLong(hash), 10L)); i++) {
            double pointX = fpRNG.nextDouble() + secX;
            double distance = this.distanceFunction.distance(x, pointX);
            if (distance < shortestDistance) {
               shortestDistance = distance;
               closestPoint = new Vector1D(pointX);
            }
         }
      }

      return new WorleyNoiseResult<>(shortestDistance, closestPoint);
   }

   @NotNull
   public WorleyNoiseResult<Vector> evaluateNoiseResult(double x, double y, long seed) {
      long iX = (long)Math.floor(x);
      long iY = (long)Math.floor(y);
      double shortestDistance = Double.MAX_VALUE;
      Vector2D closestPoint = null;

      for (int xOffset = -1; xOffset <= 1; xOffset++) {
         long secX = iX + xOffset;

         for (int yOffset = -1; yOffset <= 1; yOffset++) {
            long secY = iY + yOffset;
            int hash = HashUtil.hash2D(seed, secX, secY);
            Random fpRNG = new Random(hash);

            for (int i = 0; i < Math.max(1L, Math.min(this.fpAmountFunction.applyAsLong(hash), 10L)); i++) {
               double pointX = fpRNG.nextDouble() + secX;
               double pointY = fpRNG.nextDouble() + secY;
               double distance = this.distanceFunction.distance(x, y, pointX, pointY);
               if (distance < shortestDistance) {
                  shortestDistance = distance;
                  closestPoint = new Vector2D(pointX, pointY);
               }
            }
         }
      }

      return new WorleyNoiseResult<>(shortestDistance, closestPoint);
   }

   @NotNull
   public WorleyNoiseResult<Vector> evaluateNoiseResult(double x, double y, double z, long seed) {
      long iX = (long)Math.floor(x);
      long iY = (long)Math.floor(y);
      long iZ = (long)Math.floor(z);
      double shortestDistance = Double.MAX_VALUE;
      Vector3D closestPoint = null;

      for (int xOffset = -1; xOffset <= 1; xOffset++) {
         long secX = iX + xOffset;

         for (int yOffset = -1; yOffset <= 1; yOffset++) {
            long secY = iY + yOffset;

            for (int zOffset = -1; zOffset <= 1; zOffset++) {
               long secZ = iZ + zOffset;
               int hash = HashUtil.hash3D(seed, secX, secY, secZ);
               Random fpRNG = new Random(hash);

               for (int i = 0; i < Math.max(1L, Math.min(this.fpAmountFunction.applyAsLong(hash), 10L)); i++) {
                  double pointX = fpRNG.nextDouble() + secX;
                  double pointY = fpRNG.nextDouble() + secY;
                  double pointZ = fpRNG.nextDouble() + secZ;
                  double distance = this.distanceFunction.distance(x, y, z, pointX, pointY, pointZ);
                  if (distance < shortestDistance) {
                     shortestDistance = distance;
                     closestPoint = new Vector3D(pointX, pointY, pointZ);
                  }
               }
            }
         }
      }

      return new WorleyNoiseResult<>(shortestDistance, closestPoint);
   }

   @NotNull
   public WorleyNoiseResult<Vector> evaluateNoiseResult(double x, double y, double z, double w, long seed) {
      long iX = (long)Math.floor(x);
      long iY = (long)Math.floor(y);
      long iZ = (long)Math.floor(z);
      long iW = (long)Math.floor(w);
      double shortestDistance = Double.MAX_VALUE;
      Vector4D closestPoint = null;

      for (int xOffset = -1; xOffset <= 1; xOffset++) {
         long secX = iX + xOffset;

         for (int yOffset = -1; yOffset <= 1; yOffset++) {
            long secY = iY + yOffset;

            for (int zOffset = -1; zOffset <= 1; zOffset++) {
               long secZ = iZ + zOffset;

               for (int wOffset = -1; wOffset <= 1; wOffset++) {
                  long secW = iW + wOffset;
                  int hash = HashUtil.hash4D(seed, secX, secY, secZ, secW);
                  Random fpRNG = new Random(hash);

                  for (int i = 0; i < Math.max(1L, Math.min(this.fpAmountFunction.applyAsLong(hash), 10L)); i++) {
                     double pointX = fpRNG.nextDouble() + secX;
                     double pointY = fpRNG.nextDouble() + secY;
                     double pointZ = fpRNG.nextDouble() + secZ;
                     double pointW = fpRNG.nextDouble() + secW;
                     double distance = this.distanceFunction.distance(x, y, z, w, pointX, pointY, pointZ, pointW);
                     if (distance < shortestDistance) {
                        shortestDistance = distance;
                        closestPoint = new Vector4D(pointX, pointY, pointZ, pointW);
                     }
                  }
               }
            }
         }
      }

      return new WorleyNoiseResult<>(shortestDistance, closestPoint);
   }

   @NotNull
   public WorleyNoiseResult<Vector> evaluateNoiseResult(double x) {
      return this.evaluateNoiseResult(x, this.seed);
   }

   @NotNull
   public WorleyNoiseResult<Vector> evaluateNoiseResult(double x, double y) {
      return this.evaluateNoiseResult(x, y, this.seed);
   }

   @NotNull
   public WorleyNoiseResult<Vector> evaluateNoiseResult(double x, double y, double z) {
      return this.evaluateNoiseResult(x, y, z, this.seed);
   }

   @NotNull
   public WorleyNoiseResult<Vector> evaluateNoiseResult(double x, double y, double z, double w) {
      return this.evaluateNoiseResult(x, y, z, w, this.seed);
   }

   @Override
   public long getSeed() {
      return this.seed;
   }

   @NotNull
   public static WorleyNoiseGenerator.WorleyNoiseBuilder newBuilder() {
      return new WorleyNoiseGenerator.WorleyNoiseBuilder();
   }

   public static final class WorleyNoiseBuilder implements NoiseSourceBuilder {
      private long seed = 1729L;
      private DistanceFunction distanceFunction = DistanceFunctionType.EUCLIDEAN_SQUARED;
      private IntToLongFunction fpAmountFunction = i -> 1L;

      private WorleyNoiseBuilder() {
      }

      @NotNull
      public WorleyNoiseGenerator.WorleyNoiseBuilder setSeed(long seed) {
         this.seed = seed;
         return this;
      }

      @NotNull
      public WorleyNoiseGenerator.WorleyNoiseBuilder setDistanceFunction(DistanceFunction distanceFunction) {
         if (distanceFunction == null) {
            throw new IllegalArgumentException("Distance function cannot be null.");
         }

         this.distanceFunction = distanceFunction;
         return this;
      }

      @NotNull
      public WorleyNoiseGenerator.WorleyNoiseBuilder setFeaturePointAmountFunction(IntToLongFunction fpAmountFunction) {
         if (fpAmountFunction == null) {
            throw new IllegalArgumentException("Featurepoint amount function cannot be null.");
         }

         this.fpAmountFunction = fpAmountFunction;
         return this;
      }

      @NotNull
      public WorleyNoiseGenerator build() {
         return new WorleyNoiseGenerator(this.seed, this.distanceFunction, this.fpAmountFunction);
      }
   }
}

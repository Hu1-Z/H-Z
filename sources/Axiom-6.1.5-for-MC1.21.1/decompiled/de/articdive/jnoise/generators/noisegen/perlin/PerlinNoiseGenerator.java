package de.articdive.jnoise.generators.noisegen.perlin;

import de.articdive.jnoise.core.api.noisegen.SeededNoiseGenerator;
import de.articdive.jnoise.core.api.pipeline.NoiseSourceBuilder;
import de.articdive.jnoise.core.util.HashUtil;
import de.articdive.jnoise.core.util.vectors.Vector1D;
import de.articdive.jnoise.core.util.vectors.Vector2D;
import de.articdive.jnoise.core.util.vectors.Vector3D;
import de.articdive.jnoise.core.util.vectors.Vector4D;
import de.articdive.jnoise.generators.noise_parameters.fade_functions.FadeFunction;
import de.articdive.jnoise.generators.noise_parameters.interpolation.Interpolation;
import org.jetbrains.annotations.NotNull;

public final class PerlinNoiseGenerator implements SeededNoiseGenerator {
   private static final Vector1D[] VECTOR_1D = new Vector1D[]{new Vector1D(1.0), new Vector1D(-1.0)};
   private static final Vector2D[] VECTOR_2D = new Vector2D[]{
      new Vector2D(1.0, 1.0),
      new Vector2D(-1.0, 1.0),
      new Vector2D(1.0, -1.0),
      new Vector2D(-1.0, -1.0),
      new Vector2D(0.0, 1.0),
      new Vector2D(0.0, -1.0),
      new Vector2D(1.0, 0.0),
      new Vector2D(-1.0, 0.0)
   };
   private static final Vector3D[] VECTOR_3D = new Vector3D[]{
      new Vector3D(1.0, 1.0, 1.0),
      new Vector3D(-1.0, 1.0, 1.0),
      new Vector3D(1.0, -1.0, 1.0),
      new Vector3D(-1.0, -1.0, 1.0),
      new Vector3D(1.0, 1.0, -1.0),
      new Vector3D(-1.0, 1.0, -1.0),
      new Vector3D(1.0, -1.0, -1.0),
      new Vector3D(-1.0, -1.0, -1.0),
      new Vector3D(0.0, 1.0, 1.0),
      new Vector3D(0.0, -1.0, 1.0),
      new Vector3D(0.0, 1.0, -1.0),
      new Vector3D(0.0, -1.0, -1.0),
      new Vector3D(1.0, 0.0, 1.0),
      new Vector3D(-1.0, 0.0, 1.0),
      new Vector3D(1.0, 0.0, -1.0),
      new Vector3D(-1.0, 0.0, -1.0),
      new Vector3D(1.0, 1.0, 0.0),
      new Vector3D(-1.0, 1.0, 0.0),
      new Vector3D(1.0, -1.0, 0.0),
      new Vector3D(-1.0, -1.0, 0.0)
   };
   private static final Vector4D[] VECTOR_4D = new Vector4D[]{
      new Vector4D(1.0, 1.0, 1.0, 1.0),
      new Vector4D(1.0, 1.0, -1.0, 1.0),
      new Vector4D(1.0, -1.0, 1.0, 1.0),
      new Vector4D(1.0, -1.0, -1.0, 1.0),
      new Vector4D(-1.0, 1.0, 1.0, 1.0),
      new Vector4D(-1.0, 1.0, -1.0, 1.0),
      new Vector4D(-1.0, -1.0, 1.0, 1.0),
      new Vector4D(-1.0, -1.0, -1.0, 1.0),
      new Vector4D(1.0, 1.0, 1.0, -1.0),
      new Vector4D(1.0, 1.0, -1.0, -1.0),
      new Vector4D(1.0, -1.0, 1.0, -1.0),
      new Vector4D(1.0, -1.0, -1.0, -1.0),
      new Vector4D(-1.0, 1.0, 1.0, -1.0),
      new Vector4D(-1.0, 1.0, -1.0, -1.0),
      new Vector4D(-1.0, -1.0, 1.0, -1.0),
      new Vector4D(-1.0, -1.0, -1.0, -1.0),
      new Vector4D(0.0, 1.0, 1.0, 1.0),
      new Vector4D(0.0, 1.0, -1.0, 1.0),
      new Vector4D(0.0, -1.0, 1.0, 1.0),
      new Vector4D(0.0, -1.0, -1.0, 1.0),
      new Vector4D(0.0, 1.0, 1.0, -1.0),
      new Vector4D(0.0, 1.0, -1.0, -1.0),
      new Vector4D(0.0, -1.0, 1.0, -1.0),
      new Vector4D(0.0, -1.0, -1.0, -1.0),
      new Vector4D(1.0, 0.0, 1.0, 1.0),
      new Vector4D(1.0, 0.0, -1.0, 1.0),
      new Vector4D(-1.0, 0.0, 1.0, 1.0),
      new Vector4D(-1.0, 0.0, -1.0, 1.0),
      new Vector4D(1.0, 0.0, 1.0, -1.0),
      new Vector4D(1.0, 0.0, -1.0, -1.0),
      new Vector4D(-1.0, 0.0, 1.0, -1.0),
      new Vector4D(-1.0, 0.0, -1.0, -1.0),
      new Vector4D(1.0, 1.0, 0.0, 1.0),
      new Vector4D(1.0, -1.0, 0.0, 1.0),
      new Vector4D(-1.0, 1.0, 0.0, 1.0),
      new Vector4D(-1.0, -1.0, 0.0, 1.0),
      new Vector4D(1.0, 1.0, 0.0, -1.0),
      new Vector4D(1.0, -1.0, 0.0, -1.0),
      new Vector4D(-1.0, 1.0, 0.0, -1.0),
      new Vector4D(-1.0, -1.0, 0.0, -1.0),
      new Vector4D(1.0, 1.0, 1.0, 0.0),
      new Vector4D(1.0, -1.0, 1.0, 0.0),
      new Vector4D(-1.0, 1.0, 1.0, 0.0),
      new Vector4D(-1.0, -1.0, 1.0, 0.0),
      new Vector4D(1.0, 1.0, -1.0, 0.0),
      new Vector4D(1.0, -1.0, -1.0, 0.0),
      new Vector4D(-1.0, 1.0, -1.0, 0.0),
      new Vector4D(-1.0, -1.0, -1.0, 0.0)
   };
   private final long seed;
   private final Interpolation interpolation;
   private final FadeFunction fadeFunction;

   private PerlinNoiseGenerator(long seed, @NotNull Interpolation interpolation, @NotNull FadeFunction fadeFunction) {
      this.seed = seed;
      this.interpolation = interpolation;
      this.fadeFunction = fadeFunction;
   }

   @Override
   public double evaluateNoise(double x, long seed) {
      long iX = (long)Math.floor(x);
      x -= iX;
      double[] fractals = new double[]{this.fadeFunction.fade(x)};
      double[] dots = new double[]{
         new Vector1D(x).dot(VECTOR_1D[HashUtil.hash1D(seed, iX) & 1]), new Vector1D(x - 1.0).dot(VECTOR_1D[HashUtil.hash1D(seed, iX + 1L) & 1])
      };
      return this.interpolation.lerp(fractals, dots);
   }

   @Override
   public double evaluateNoise(double x, double y, long seed) {
      long iX = (long)Math.floor(x);
      long iY = (long)Math.floor(y);
      x -= iX;
      y -= iY;
      double[] fractals = new double[]{this.fadeFunction.fade(x), this.fadeFunction.fade(y)};
      double[] dots = new double[]{
         new Vector2D(x, y).dot(VECTOR_2D[HashUtil.hash2D(seed, iX, iY) & 7]),
         new Vector2D(x - 1.0, y).dot(VECTOR_2D[HashUtil.hash2D(seed, iX + 1L, iY) & 7]),
         new Vector2D(x, y - 1.0).dot(VECTOR_2D[HashUtil.hash2D(seed, iX, iY + 1L) & 7]),
         new Vector2D(x - 1.0, y - 1.0).dot(VECTOR_2D[HashUtil.hash2D(seed, iX + 1L, iY + 1L) & 7])
      };
      return this.interpolation.lerp(fractals, dots);
   }

   @Override
   public double evaluateNoise(double x, double y, double z, long seed) {
      long iX = (long)Math.floor(x);
      long iY = (long)Math.floor(y);
      long iZ = (long)Math.floor(z);
      x -= iX;
      y -= iY;
      z -= iZ;
      double[] fractals = new double[]{this.fadeFunction.fade(x), this.fadeFunction.fade(y), this.fadeFunction.fade(z)};
      double[] dots = new double[]{
         new Vector3D(x, y, z).dot(VECTOR_3D[HashUtil.hash3D(seed, iX, iY, iZ) & 19]),
         new Vector3D(x - 1.0, y, z).dot(VECTOR_3D[HashUtil.hash3D(seed, iX + 1L, iY, iZ) & 19]),
         new Vector3D(x, y - 1.0, z).dot(VECTOR_3D[HashUtil.hash3D(seed, iX, iY + 1L, iZ) & 19]),
         new Vector3D(x - 1.0, y - 1.0, z).dot(VECTOR_3D[HashUtil.hash3D(seed, iX + 1L, iY + 1L, iZ) & 19]),
         new Vector3D(x, y, z - 1.0).dot(VECTOR_3D[HashUtil.hash3D(seed, iX, iY, iZ + 1L) & 19]),
         new Vector3D(x - 1.0, y, z - 1.0).dot(VECTOR_3D[HashUtil.hash3D(seed, iX + 1L, iY, iZ + 1L) & 19]),
         new Vector3D(x, y - 1.0, z - 1.0).dot(VECTOR_3D[HashUtil.hash3D(seed, iX, iY + 1L, iZ + 1L) & 19]),
         new Vector3D(x - 1.0, y - 1.0, z - 1.0).dot(VECTOR_3D[HashUtil.hash3D(seed, iX + 1L, iY + 1L, iZ + 1L) & 19])
      };
      return this.interpolation.lerp(fractals, dots);
   }

   @Override
   public double evaluateNoise(double x, double y, double z, double w, long seed) {
      long iX = (long)Math.floor(x);
      long iY = (long)Math.floor(y);
      long iZ = (long)Math.floor(z);
      long iW = (long)Math.floor(w);
      x -= iX;
      y -= iY;
      z -= iZ;
      w -= iW;
      double[] fractals = new double[]{this.fadeFunction.fade(x), this.fadeFunction.fade(y), this.fadeFunction.fade(z), this.fadeFunction.fade(w)};
      double[] dots = new double[]{
         new Vector4D(x, y, z, w).dot(VECTOR_4D[HashUtil.hash4D(seed, iX, iY, iZ, iW) & 47]),
         new Vector4D(x - 1.0, y, z, w).dot(VECTOR_4D[HashUtil.hash4D(seed, iX + 1L, iY, iZ, iW) & 47]),
         new Vector4D(x, y - 1.0, z, w).dot(VECTOR_4D[HashUtil.hash4D(seed, iX, iY + 1L, iZ, iW) & 47]),
         new Vector4D(x - 1.0, y - 1.0, z, w).dot(VECTOR_4D[HashUtil.hash4D(seed, iX + 1L, iY + 1L, iZ, iW) & 47]),
         new Vector4D(x, y, z - 1.0, w).dot(VECTOR_4D[HashUtil.hash4D(seed, iX, iY, iZ + 1L, iW) & 47]),
         new Vector4D(x - 1.0, y, z - 1.0, w).dot(VECTOR_4D[HashUtil.hash4D(seed, iX + 1L, iY, iZ + 1L, iW) & 47]),
         new Vector4D(x, y - 1.0, z - 1.0, w).dot(VECTOR_4D[HashUtil.hash4D(seed, iX, iY + 1L, iZ + 1L, iW) & 47]),
         new Vector4D(x - 1.0, y - 1.0, z - 1.0, w).dot(VECTOR_4D[HashUtil.hash4D(seed, iX + 1L, iY + 1L, iZ + 1L, iW) & 47]),
         new Vector4D(x, y, z, w - 1.0).dot(VECTOR_4D[HashUtil.hash4D(seed, iX, iY, iZ, iW + 1L) & 47]),
         new Vector4D(x - 1.0, y, z, w - 1.0).dot(VECTOR_4D[HashUtil.hash4D(seed, iX + 1L, iY, iZ, iW + 1L) & 47]),
         new Vector4D(x, y - 1.0, z, w - 1.0).dot(VECTOR_4D[HashUtil.hash4D(seed, iX, iY + 1L, iZ, iW + 1L) & 47]),
         new Vector4D(x - 1.0, y - 1.0, z, w - 1.0).dot(VECTOR_4D[HashUtil.hash4D(seed, iX + 1L, iY + 1L, iZ, iW + 1L) & 47]),
         new Vector4D(x, y, z - 1.0, w - 1.0).dot(VECTOR_4D[HashUtil.hash4D(seed, iX, iY, iZ + 1L, iW + 1L) & 47]),
         new Vector4D(x - 1.0, y, z - 1.0, w - 1.0).dot(VECTOR_4D[HashUtil.hash4D(seed, iX + 1L, iY, iZ + 1L, iW + 1L) & 47]),
         new Vector4D(x, y - 1.0, z - 1.0, w - 1.0).dot(VECTOR_4D[HashUtil.hash4D(seed, iX, iY + 1L, iZ + 1L, iW + 1L) & 47]),
         new Vector4D(x - 1.0, y - 1.0, z - 1.0, w - 1.0).dot(VECTOR_4D[HashUtil.hash4D(seed, iX + 1L, iY + 1L, iZ + 1L, iW + 1L) & 47])
      };
      return this.interpolation.lerp(fractals, dots);
   }

   @Override
   public double evaluateNoise(double x) {
      return this.evaluateNoise(x, this.seed);
   }

   @Override
   public double evaluateNoise(double x, double y) {
      return this.evaluateNoise(x, y, this.seed);
   }

   @Override
   public double evaluateNoise(double x, double y, double z) {
      return this.evaluateNoise(x, y, z, this.seed);
   }

   @Override
   public double evaluateNoise(double x, double y, double z, double w) {
      return this.evaluateNoise(x, y, z, w, this.seed);
   }

   @Override
   public long getSeed() {
      return this.seed;
   }

   @NotNull
   public static PerlinNoiseGenerator.PerlinNoiseBuilder newBuilder() {
      return new PerlinNoiseGenerator.PerlinNoiseBuilder();
   }

   public static final class PerlinNoiseBuilder implements NoiseSourceBuilder {
      private long seed = 1729L;
      private Interpolation interpolation = Interpolation.LINEAR;
      private FadeFunction fadeFunction = FadeFunction.IMPROVED_PERLIN_NOISE;

      private PerlinNoiseBuilder() {
      }

      @NotNull
      public PerlinNoiseGenerator.PerlinNoiseBuilder setSeed(long seed) {
         this.seed = seed;
         return this;
      }

      @NotNull
      public PerlinNoiseGenerator.PerlinNoiseBuilder setInterpolation(Interpolation interpolation) {
         if (interpolation == null) {
            throw new IllegalArgumentException("Interpolation cannot be null.");
         }

         this.interpolation = interpolation;
         return this;
      }

      @NotNull
      public PerlinNoiseGenerator.PerlinNoiseBuilder setFadeFunction(FadeFunction fadeFunction) {
         if (fadeFunction == null) {
            throw new IllegalArgumentException("Fade function cannot be null.");
         }

         this.fadeFunction = fadeFunction;
         return this;
      }

      @NotNull
      public PerlinNoiseGenerator build() {
         return new PerlinNoiseGenerator(this.seed, this.interpolation, this.fadeFunction);
      }
   }
}

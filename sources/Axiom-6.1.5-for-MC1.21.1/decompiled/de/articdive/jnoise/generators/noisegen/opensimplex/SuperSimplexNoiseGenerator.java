package de.articdive.jnoise.generators.noisegen.opensimplex;

import de.articdive.jnoise.core.api.noisegen.SeededNoiseGenerator;
import de.articdive.jnoise.core.api.pipeline.NoiseSourceBuilder;
import de.articdive.jnoise.generators.noise_parameters.simplex_variants.Simplex2DVariant;
import de.articdive.jnoise.generators.noise_parameters.simplex_variants.Simplex3DVariant;
import de.articdive.jnoise.generators.noise_parameters.simplex_variants.Simplex4DVariant;
import org.jetbrains.annotations.NotNull;

public final class SuperSimplexNoiseGenerator implements SeededNoiseGenerator {
   private final long seed;
   private final Simplex2DVariant variant2D;
   private final Simplex3DVariant variant3D;
   private final Simplex4DVariant variant4D;

   private SuperSimplexNoiseGenerator(long seed, @NotNull Simplex2DVariant variant2D, @NotNull Simplex3DVariant variant3D, @NotNull Simplex4DVariant variant4D) {
      this.seed = seed;
      this.variant2D = variant2D;
      this.variant3D = variant3D;
      this.variant4D = variant4D;
   }

   @Override
   public double evaluateNoise(double x, long seed) {
      return OpenSimplex2S.noise2(seed, x, 1.0);
   }

   @Override
   public double evaluateNoise(double x, double y, long seed) {
      return switch (this.variant2D) {
         case IMPROVE_X -> OpenSimplex2S.noise2_ImproveX(seed, x, y);
         case CLASSIC -> OpenSimplex2S.noise2(seed, x, y);
      };
   }

   @Override
   public double evaluateNoise(double x, double y, double z, long seed) {
      return switch (this.variant3D) {
         case IMPROVE_XY -> OpenSimplex2S.noise3_ImproveXY(seed, x, y, z);
         case IMPROVE_XZ -> OpenSimplex2S.noise3_ImproveXZ(seed, x, y, z);
         case CLASSIC -> OpenSimplex2S.noise3_Fallback(seed, x, y, z);
      };
   }

   @Override
   public double evaluateNoise(double x, double y, double z, double w, long seed) {
      return switch (this.variant4D) {
         case IMPROVE_XY_IMPROVE_ZW -> OpenSimplex2S.noise4_ImproveXY_ImproveZW(seed, x, y, z, w);
         case IMPROVE_XYZ_IMPROVE_XY -> OpenSimplex2S.noise4_ImproveXYZ_ImproveXY(seed, x, y, z, w);
         case IMPROVE_XYZ_IMPROVE_XZ -> OpenSimplex2S.noise4_ImproveXYZ_ImproveXZ(seed, x, y, z, w);
         case IMRPOVE_XYZ -> OpenSimplex2S.noise4_ImproveXYZ(seed, x, y, z, w);
         case CLASSIC -> OpenSimplex2S.noise4_Fallback(seed, x, y, z, w);
      };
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
   public static SuperSimplexNoiseGenerator.SuperSimplexNoiseBuilder newBuilder() {
      return new SuperSimplexNoiseGenerator.SuperSimplexNoiseBuilder();
   }

   public static final class SuperSimplexNoiseBuilder implements NoiseSourceBuilder {
      private long seed = 1729L;
      private Simplex2DVariant variant2D = Simplex2DVariant.CLASSIC;
      private Simplex3DVariant variant3D = Simplex3DVariant.CLASSIC;
      private Simplex4DVariant variant4D = Simplex4DVariant.CLASSIC;

      private SuperSimplexNoiseBuilder() {
      }

      @NotNull
      public SuperSimplexNoiseGenerator.SuperSimplexNoiseBuilder setSeed(long seed) {
         this.seed = seed;
         return this;
      }

      @NotNull
      public SuperSimplexNoiseGenerator.SuperSimplexNoiseBuilder setVariant2D(Simplex2DVariant variant2D) {
         if (variant2D == null) {
            throw new IllegalArgumentException("Simplex 2D Variant cannot be null.");
         }

         this.variant2D = variant2D;
         return this;
      }

      @NotNull
      public SuperSimplexNoiseGenerator.SuperSimplexNoiseBuilder setVariant3D(Simplex3DVariant variant3D) {
         if (variant3D == null) {
            throw new IllegalArgumentException("Simplex 3D Variant cannot be null.");
         }

         this.variant3D = variant3D;
         return this;
      }

      @NotNull
      public SuperSimplexNoiseGenerator.SuperSimplexNoiseBuilder setVariant4D(Simplex4DVariant variant4D) {
         if (variant4D == null) {
            throw new IllegalArgumentException("Simplex 4D Variant cannot be null.");
         }

         this.variant4D = variant4D;
         return this;
      }

      @NotNull
      public SuperSimplexNoiseGenerator build() {
         return new SuperSimplexNoiseGenerator(this.seed, this.variant2D, this.variant3D, this.variant4D);
      }
   }
}

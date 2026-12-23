package de.articdive.jnoise.generators.noisegen.constant;

import de.articdive.jnoise.core.api.noisegen.NoiseGenerator;
import de.articdive.jnoise.core.api.pipeline.NoiseSourceBuilder;
import org.jetbrains.annotations.NotNull;

public final class ConstantNoiseGenerator implements NoiseGenerator {
   private final double constant;

   private ConstantNoiseGenerator(double constant) {
      this.constant = constant;
   }

   @Override
   public double evaluateNoise(double x) {
      return this.constant;
   }

   @Override
   public double evaluateNoise(double x, double y) {
      return this.constant;
   }

   @Override
   public double evaluateNoise(double x, double y, double z) {
      return this.constant;
   }

   @Override
   public double evaluateNoise(double x, double y, double z, double w) {
      return this.constant;
   }

   @NotNull
   public static ConstantNoiseGenerator.ConstantNoiseBuilder newBuilder() {
      return new ConstantNoiseGenerator.ConstantNoiseBuilder();
   }

   public static final class ConstantNoiseBuilder implements NoiseSourceBuilder {
      private double constant = 0.0;

      private ConstantNoiseBuilder() {
      }

      @NotNull
      public ConstantNoiseGenerator.ConstantNoiseBuilder setConstant(double constant) {
         this.constant = constant;
         return this;
      }

      @NotNull
      public ConstantNoiseGenerator build() {
         return new ConstantNoiseGenerator(this.constant);
      }
   }
}

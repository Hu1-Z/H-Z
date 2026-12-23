package de.articdive.jnoise.modules.selection;

import de.articdive.jnoise.core.api.modules.NoiseModule;
import de.articdive.jnoise.core.api.pipeline.NoiseSource;
import de.articdive.jnoise.core.api.pipeline.NoiseSourceBuilder;
import org.jetbrains.annotations.NotNull;

public final class SelectionModule implements NoiseModule {
   private final NoiseSource a;
   private final NoiseSource b;
   private final NoiseSource controlSource;
   private final double boundary;

   private SelectionModule(@NotNull NoiseSource a, @NotNull NoiseSource b, @NotNull NoiseSource controlSource, double boundary) {
      this.a = a;
      this.b = b;
      this.controlSource = controlSource;
      this.boundary = boundary;
   }

   @Override
   public double evaluateNoise(double x) {
      return this.controlSource.evaluateNoise(x) >= this.boundary ? this.a.evaluateNoise(x) : this.b.evaluateNoise(x);
   }

   @Override
   public double evaluateNoise(double x, double y) {
      return this.controlSource.evaluateNoise(x, y) >= this.boundary ? this.a.evaluateNoise(x, y) : this.b.evaluateNoise(x, y);
   }

   @Override
   public double evaluateNoise(double x, double y, double z) {
      return this.controlSource.evaluateNoise(x, y, z) >= this.boundary ? this.a.evaluateNoise(x, y, z) : this.b.evaluateNoise(x, y, z);
   }

   @Override
   public double evaluateNoise(double x, double y, double z, double w) {
      return this.controlSource.evaluateNoise(x, y, z, w) >= this.boundary ? this.a.evaluateNoise(x, y, z, w) : this.b.evaluateNoise(x, y, z, w);
   }

   @NotNull
   public static SelectionModule.SelectionModuleBuilder newBuilder() {
      return new SelectionModule.SelectionModuleBuilder();
   }

   public static final class SelectionModuleBuilder implements NoiseSourceBuilder {
      private NoiseSource a;
      private NoiseSource b;
      private NoiseSource controlSource;
      private double boundary = 0.0;

      private SelectionModuleBuilder() {
      }

      @NotNull
      public SelectionModule.SelectionModuleBuilder setA(NoiseSource noiseSource) {
         if (noiseSource == null) {
            throw new IllegalArgumentException("First noise source cannot be null.");
         }

         this.a = noiseSource;
         return this;
      }

      @NotNull
      public SelectionModule.SelectionModuleBuilder setA(NoiseSourceBuilder noiseSourceBuilder) {
         if (noiseSourceBuilder == null) {
            throw new IllegalArgumentException("First noise source cannot be null.");
         }

         this.a = noiseSourceBuilder.build();
         return this;
      }

      @NotNull
      public SelectionModule.SelectionModuleBuilder setB(NoiseSource noiseSource) {
         if (noiseSource == null) {
            throw new IllegalArgumentException("Second noise source cannot be null.");
         }

         this.b = noiseSource;
         return this;
      }

      @NotNull
      public SelectionModule.SelectionModuleBuilder setB(NoiseSourceBuilder noiseSourceBuilder) {
         if (noiseSourceBuilder == null) {
            throw new IllegalArgumentException("Second noise source cannot be null.");
         }

         this.b = noiseSourceBuilder.build();
         return this;
      }

      @NotNull
      public SelectionModule.SelectionModuleBuilder setControl(NoiseSource noiseSource) {
         if (noiseSource == null) {
            throw new IllegalArgumentException("Second noise source cannot be null.");
         }

         this.controlSource = noiseSource;
         return this;
      }

      @NotNull
      public SelectionModule.SelectionModuleBuilder setControl(NoiseSourceBuilder noiseSourceBuilder) {
         if (noiseSourceBuilder == null) {
            throw new IllegalArgumentException("Second noise source cannot be null.");
         }

         this.controlSource = noiseSourceBuilder.build();
         return this;
      }

      @NotNull
      public SelectionModule.SelectionModuleBuilder setBoundary(double boundary) {
         this.boundary = boundary;
         return this;
      }

      @NotNull
      public SelectionModule build() {
         if (this.a == null) {
            throw new IllegalArgumentException("First noise source cannot be null.");
         } else if (this.b == null) {
            throw new IllegalArgumentException("Second noise source cannot be null.");
         } else if (this.controlSource == null) {
            throw new IllegalArgumentException("Control noise source cannot be null.");
         } else {
            return new SelectionModule(this.a, this.b, this.controlSource, this.boundary);
         }
      }
   }
}

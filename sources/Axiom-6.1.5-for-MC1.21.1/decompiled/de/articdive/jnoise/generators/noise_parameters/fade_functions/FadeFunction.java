package de.articdive.jnoise.generators.noise_parameters.fade_functions;

@FunctionalInterface
public interface FadeFunction {
   FadeFunction NONE = t -> t;
   FadeFunction SMOOTHSTEP = t -> t * t * (3.0 - 2.0 * t);
   FadeFunction IMPROVED_PERLIN_NOISE = t -> t * t * t * (t * (t * 6.0 - 15.0) + 10.0);

   double fade(double var1);
}

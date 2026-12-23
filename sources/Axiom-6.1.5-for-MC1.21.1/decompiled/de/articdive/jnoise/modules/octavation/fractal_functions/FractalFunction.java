package de.articdive.jnoise.modules.octavation.fractal_functions;

@FunctionalInterface
public interface FractalFunction {
   FractalFunction FBM = a -> a;
   FractalFunction BILLOW = a -> Math.abs(a) * 2.0 - 1.0;
   FractalFunction RIDGED_MULTI = a -> 1.0 - Math.abs(a);

   double fractalize(double var1);
}

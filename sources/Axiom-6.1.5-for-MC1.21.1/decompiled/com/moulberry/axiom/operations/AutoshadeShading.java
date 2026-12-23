package com.moulberry.axiom.operations;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_243;

public class AutoshadeShading {
   public List<class_243> vectors;
   public List<AutoshadeShading.PositionWithIntensity> positions;

   public AutoshadeShading(List<class_243> vectors, List<AutoshadeShading.PositionWithIntensity> positions) {
      List<class_243> normalizedVectors = new ArrayList<>();

      for (class_243 vector : vectors) {
         normalizedVectors.add(vector.method_1029());
      }

      this.vectors = normalizedVectors;
      this.positions = positions;
   }

   public record PositionWithIntensity(double x, double y, double z, double intensity) {
   }
}

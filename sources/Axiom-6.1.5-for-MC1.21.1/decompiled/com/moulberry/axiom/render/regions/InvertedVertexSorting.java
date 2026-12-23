package com.moulberry.axiom.render.regions;

import net.minecraft.class_8251;
import org.joml.Vector3f;

public class InvertedVertexSorting {
   public static class_8251 byDistance(float f, float g, float h) {
      return byDistance(new Vector3f(f, g, h));
   }

   public static class_8251 byDistance(Vector3f vector3f) {
      return class_8251.method_49907(other -> -vector3f.distanceSquared(other));
   }
}

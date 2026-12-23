package com.tacz.guns.client.util;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class FirstPersonConstraintMath {
   private FirstPersonConstraintMath() {
   }

   public static Vector3f translationCorrection(Matrix4fc modelView, Matrix4fc pose, Vector3fc difference, Vector3fc constraint, float weight) {
      if (weight == 0.0F) {
         return new Vector3f();
      }

      Matrix4f viewPose = new Matrix4f(modelView).mul(pose);
      Vector3f correction = new Vector3f(difference)
         .mulDirection(viewPose)
         .mul(1.0F - constraint.x(), 1.0F - constraint.y(), 1.0F - constraint.z())
         .mul(weight);
      return correction.mulDirection(new Matrix4f(modelView).invert());
   }
}

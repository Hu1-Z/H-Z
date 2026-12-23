package com.tacz.guns.client.util;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

public final class FirstPersonRenderMath {
   private FirstPersonRenderMath() {
   }

   public static Vector3f viewPosition(Matrix4fc modelView, Matrix4fc pose) {
      return viewPose(modelView, pose).getTranslation(new Vector3f());
   }

   public static Matrix4f viewPose(Matrix4fc modelView, Matrix4fc pose) {
      return new Matrix4f(modelView).mul(pose);
   }

   public static float projectNdcY(Matrix4fc projection, Matrix4fc modelView, Matrix4fc pose, float localY) {
      Vector4f point = new Vector4f(0.0F, localY, 0.0F, 1.0F);
      point.mul(pose).mul(modelView).mul(projection);
      return point.w() <= 0.0F ? Float.NaN : point.y() / point.w();
   }

   public static Matrix4f viewToRender(Matrix4fc modelView) {
      return new Matrix4f(modelView).invert();
   }

   public static Vector3f muzzleOffset(Matrix4fc modelView, Matrix4fc pose, double itemFov, double worldFov) {
      Vector3f position = viewPosition(modelView, pose);
      double itemTan = Math.tan(Math.toRadians(itemFov) / 2.0);
      double worldTan = Math.tan(Math.toRadians(worldFov) / 2.0);
      float lateral = itemTan > 1.0E-6 ? (float)(worldTan / itemTan) : 1.0F;
      return position.mul(lateral, lateral, 1.0F);
   }

   public static Vector3f worldOffset(Quaternionfc cameraRotation, Vector3fc viewOffset) {
      return cameraRotation.transform(viewOffset, new Vector3f());
   }

   public static Matrix4f worldParticlePose(Matrix4fc modelView, Matrix4fc pose, Quaternionfc cameraRotation, float handToWorldRatio) {
      float lateral = Float.isFinite(handToWorldRatio) && handToWorldRatio > 1.0E-4F ? 1.0F / handToWorldRatio : 1.0F;
      return new Matrix4f().rotation(cameraRotation).scale(lateral, lateral, 1.0F).mul(modelView).mul(pose);
   }
}

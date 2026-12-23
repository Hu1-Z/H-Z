package org.admany.taczt.platform.v21.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class MeshVertexEmitter {
   private static final ThreadLocal<Vector3f> NORMAL = ThreadLocal.withInitial(Vector3f::new);

   private MeshVertexEmitter() {
   }

   public static void emit(
      Pose pose,
      VertexConsumer consumer,
      int count,
      float[] x,
      float[] y,
      float[] z,
      float[] nx,
      float[] ny,
      float[] nz,
      float[] u,
      float[] v,
      int light,
      int overlay,
      float r,
      float g,
      float b,
      float a
   ) {
      Matrix4f m = pose.pose();
      float m00 = m.m00();
      float m01 = m.m01();
      float m02 = m.m02();
      float m10 = m.m10();
      float m11 = m.m11();
      float m12 = m.m12();
      float m20 = m.m20();
      float m21 = m.m21();
      float m22 = m.m22();
      float m30 = m.m30();
      float m31 = m.m31();
      float m32 = m.m32();
      Vector3f normal = NORMAL.get();
      float oldX = Float.NaN;
      float oldY = Float.NaN;
      float oldZ = Float.NaN;
      float normalX = 0.0F;
      float normalY = 0.0F;
      float normalZ = 0.0F;

      for (int i = 0; i < count; i++) {
         float sx = x[i];
         float sy = y[i];
         float sz = z[i];
         float snx = -nx[i];
         float sny = -ny[i];
         float snz = -nz[i];
         if (snx != oldX || sny != oldY || snz != oldZ) {
            pose.transformNormal(snx, sny, snz, normal);
            normalX = normal.x;
            normalY = normal.y;
            normalZ = normal.z;
            oldX = snx;
            oldY = sny;
            oldZ = snz;
         }

         VertexEmission.vertex(
            consumer,
            sx * m00 + sy * m10 + sz * m20 + m30,
            sx * m01 + sy * m11 + sz * m21 + m31,
            sx * m02 + sy * m12 + sz * m22 + m32,
            r,
            g,
            b,
            a,
            u[i],
            v[i],
            overlay,
            light,
            normalX,
            normalY,
            normalZ
         );
      }
   }
}

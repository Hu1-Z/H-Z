package org.admany.taczt.platform.fabric.v21.client.gpu;

import java.nio.ByteBuffer;
import net.minecraft.class_4587.class_4665;
import org.admany.taczt.platform.fabric.v21.mixin.client.PoseNormalAccess;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class BonePalette {
   public static final int STRIDE = 160;

   private BonePalette() {
   }

   public static void write(ByteBuffer buffer, int offset, class_4665 pose, int light, int overlay, float r, float g, float b, float a) {
      if (buffer.isDirect()) {
         pose.method_23761().get(offset, buffer);
      } else {
         Matrix4f m = pose.method_23761();
         buffer.putFloat(offset, m.m00()).putFloat(offset + 4, m.m01()).putFloat(offset + 8, m.m02()).putFloat(offset + 12, m.m03());
         buffer.putFloat(offset + 16, m.m10()).putFloat(offset + 20, m.m11()).putFloat(offset + 24, m.m12()).putFloat(offset + 28, m.m13());
         buffer.putFloat(offset + 32, m.m20()).putFloat(offset + 36, m.m21()).putFloat(offset + 40, m.m22()).putFloat(offset + 44, m.m23());
         buffer.putFloat(offset + 48, m.m30()).putFloat(offset + 52, m.m31()).putFloat(offset + 56, m.m32()).putFloat(offset + 60, m.m33());
      }

      Matrix3f n = pose.method_23762();
      buffer.putFloat(offset + 64, n.m00()).putFloat(offset + 68, n.m01()).putFloat(offset + 72, n.m02()).putFloat(offset + 76, 0.0F);
      buffer.putFloat(offset + 80, n.m10()).putFloat(offset + 84, n.m11()).putFloat(offset + 88, n.m12()).putFloat(offset + 92, 0.0F);
      buffer.putFloat(offset + 96, n.m20()).putFloat(offset + 100, n.m21()).putFloat(offset + 104, n.m22()).putFloat(offset + 108, 0.0F);
      buffer.putFloat(offset + 112, r).putFloat(offset + 116, g).putFloat(offset + 120, b).putFloat(offset + 124, a);
      buffer.putFloat(offset + 128, light & 65535).putFloat(offset + 132, light >>> 16 & 65535);
      buffer.putFloat(offset + 136, overlay & 65535).putFloat(offset + 140, overlay >>> 16 & 65535);
      buffer.putFloat(offset + 144, 1.0F)
         .putFloat(offset + 148, ((PoseNormalAccess)pose).taczt$trustedNormals() ? 0.0F : 1.0F)
         .putFloat(offset + 152, 0.0F)
         .putFloat(offset + 156, 0.0F);
   }
}

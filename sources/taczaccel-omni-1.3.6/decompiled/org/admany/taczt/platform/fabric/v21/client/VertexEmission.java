package org.admany.taczt.platform.fabric.v21.client;

import net.minecraft.class_4588;

public final class VertexEmission {
   private VertexEmission() {
   }

   public static byte normalIntValue(float value) {
      return (byte)(Math.max(-1.0F, Math.min(1.0F, value)) * 127.0F);
   }

   public static void vertex(
      class_4588 consumer,
      float x,
      float y,
      float z,
      float r,
      float g,
      float b,
      float a,
      float u,
      float v,
      int overlay,
      int light,
      float nx,
      float ny,
      float nz
   ) {
      int color = ((int)(a * 255.0F) & 0xFF) << 24 | ((int)(r * 255.0F) & 0xFF) << 16 | ((int)(g * 255.0F) & 0xFF) << 8 | (int)(b * 255.0F) & 0xFF;
      consumer.method_23919(x, y, z, color, u, v, overlay, light, nx, ny, nz);
   }
}

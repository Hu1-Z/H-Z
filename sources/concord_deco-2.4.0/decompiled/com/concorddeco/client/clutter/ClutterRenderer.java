package com.concorddeco.client.clutter;

import com.concorddeco.clutter.ClutterAtlas;
import com.concorddeco.clutter.Decal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;

public final class ClutterRenderer {
   public static final RenderType WEBS = RenderType.entityTranslucent(ClutterAtlas.TEXTURE);
   public static final RenderType STAINS = RenderType.entityTranslucentCull(ClutterAtlas.TEXTURE);

   private ClutterRenderer() {
   }

   public static RenderType type(Decal decal) {
      return decal.twoSided() ? WEBS : STAINS;
   }

   public static void emit(VertexConsumer out, PoseStack pose, Decal decal, double x, double y, double z, int light, float fade) {
      Matrix4f matrix = pose.last().pose();
      Pose normals = pose.last();
      float[] c = decal.corners();
      float[] uv = decal.uvs();
      float ax = c[3] - c[0];
      float ay = c[4] - c[1];
      float az = c[5] - c[2];
      float bx = c[6] - c[0];
      float by = c[7] - c[1];
      float bz = c[8] - c[2];
      float nx = ay * bz - az * by;
      float ny = az * bx - ax * bz;
      float nz = ax * by - ay * bx;
      float length = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
      if (!(length < 1.0E-6F)) {
         nx /= length;
         ny /= length;
         nz /= length;
         int colour = decal.colour();
         int alpha = Math.round((colour >>> 24 & 0xFF) * fade);
         int red = colour >> 16 & 0xFF;
         int green = colour >> 8 & 0xFF;
         int blue = colour & 0xFF;

         for (int i = 0; i < 4; i++) {
            out.addVertex(matrix, (float)(x + c[i * 3]), (float)(y + c[i * 3 + 1]), (float)(z + c[i * 3 + 2]))
               .setColor(red, green, blue, alpha)
               .setUv(uv[i * 2], uv[i * 2 + 1])
               .setOverlay(OverlayTexture.NO_OVERLAY)
               .setLight(light)
               .setNormal(normals, nx, ny, nz);
         }
      }
   }
}

package com.moulberry.axiom.utils;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.core_rendering.AxiomBlending;
import com.moulberry.axiom.core_rendering.AxiomGpuTexture;
import com.moulberry.axiom.core_rendering.AxiomRenderPipeline;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.render.AxiomVertexData;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_1011;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_293.class_5596;
import org.lwjgl.opengl.GL11;

public class FramebufferUtils {
   private static int dynamicReadFbo = -1;
   private static final AxiomVertexData blitToVerticesFull = new AxiomVertexData();
   private static final AxiomVertexData blitToVertices = new AxiomVertexData();
   private static float lastX1 = -1.0F;
   private static float lastX2 = -1.0F;
   private static float lastY1 = -1.0F;
   private static float lastY2 = -1.0F;

   public static CompletableFuture<float[]> readDepth(class_276 renderTarget, int x, int y, int width, int height) {
      int oldReadFbo = GL11.glGetInteger(36010);
      int oldDrawFbo = GL11.glGetInteger(36006);
      renderTarget.method_1235(false);
      float[] pixels = new float[width * height];
      GL11.glReadPixels(x, y, width, height, 6402, 5126, pixels);
      GlStateManager._glBindFramebuffer(36008, oldReadFbo);
      GlStateManager._glBindFramebuffer(36009, oldDrawFbo);
      return CompletableFuture.completedFuture(pixels);
   }

   public static void unbind() {
      GlStateManager._glBindFramebuffer(36008, 0);
   }

   public static CompletableFuture<class_1011> downloadAsync(class_276 renderTarget) {
      class_1011 nativeImage = new class_1011(renderTarget.field_1482, renderTarget.field_1481, false);
      RenderSystem.bindTexture(renderTarget.method_30277());
      nativeImage.method_4327(0, false);
      return CompletableFuture.completedFuture(nativeImage);
   }

   public static void copyDepth(class_276 from, class_276 to) {
      int oldReadFbo = GL11.glGetInteger(36010);
      int oldDrawFbo = GL11.glGetInteger(36006);
      to.method_29329(from);
      GlStateManager._glBindFramebuffer(36008, oldReadFbo);
      GlStateManager._glBindFramebuffer(36009, oldDrawFbo);
   }

   public static void clear(class_276 renderTarget, int colour) {
      boolean opengl = RenderHelper.isOpenGl();
      int oldReadFbo = 0;
      int oldDrawFbo = 0;
      if (opengl) {
         oldReadFbo = GL11.glGetInteger(36010);
         oldDrawFbo = GL11.glGetInteger(36006);
      }

      renderTarget.method_1236((colour >> 16 & 0xFF) / 255.0F, (colour >> 8 & 0xFF) / 255.0F, (colour & 0xFF) / 255.0F, (colour >> 24 & 0xFF) / 255.0F);
      renderTarget.method_1230(class_310.field_1703);
      if (opengl) {
         GlStateManager._glBindFramebuffer(36008, oldReadFbo);
         GlStateManager._glBindFramebuffer(36009, oldDrawFbo);
      }
   }

   public static class_276 resizeOrCreateFramebuffer(class_276 renderTarget, int width, int height) {
      return resizeOrCreateFramebuffer(renderTarget, width, height, true);
   }

   public static class_276 resizeOrCreateFramebuffer(class_276 renderTarget, int width, int height, boolean depth) {
      if (renderTarget == null) {
         renderTarget = VersionUtilsClient.legacyCreateNewTextureTarget(null, width, height, Dummy.RGBA8_UNORM, depth ? Dummy.D32_FLOAT : null);
         renderTarget.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
      } else if (renderTarget.field_1482 != width || renderTarget.field_1481 != height) {
         renderTarget.method_1234(width, height, class_310.field_1703);
      }

      return renderTarget;
   }

   public static void blitToMainBlend(class_276 renderTarget) {
      blitToMainBlend(new AxiomGpuTexture(renderTarget.method_30277()));
   }

   public static void blitToMainBlend(class_276 renderTarget, AxiomBlending blending) {
      blitToMainBlend(new AxiomGpuTexture(renderTarget.method_30277()), blending);
   }

   public static void blitToMainBlend(AxiomGpuTexture textureId) {
      blitToMainBlend(textureId, AxiomBlending.DEFAULT);
   }

   public static void blitToMainBlend(AxiomGpuTexture textureId, AxiomBlending blending) {
      blitTo(textureId, null, 0.0F, 0.0F, 1.0F, 1.0F, blending);
   }

   public static void blitTo(AxiomGpuTexture from, class_276 to, float x1, float y1, float x2, float y2, AxiomBlending blending) {
      AxiomRenderer.setMainTexture(from);
      AxiomVertexData vertexData;
      if (x1 == 0.0F && y1 == 0.0F && x2 == 1.0F && y2 == 1.0F) {
         if (blitToVerticesFull.isEmpty()) {
            blitToVerticesFull.update(class_5596.field_27382, class_290.field_1585, builder -> {
               builder.method_22912(-1.0F, -1.0F, 0.0F).method_22913(0.0F, 0.0F);
               builder.method_22912(1.0F, -1.0F, 0.0F).method_22913(1.0F, 0.0F);
               builder.method_22912(1.0F, 1.0F, 0.0F).method_22913(1.0F, 1.0F);
               builder.method_22912(-1.0F, 1.0F, 0.0F).method_22913(0.0F, 1.0F);
            });
         }

         vertexData = blitToVerticesFull;
      } else {
         if (blitToVertices.isEmpty() || lastX1 != x1 || lastX2 != x2 || lastY1 != y1 || lastY2 != y2) {
            lastX1 = x1;
            lastX2 = x2;
            lastY1 = y1;
            lastY2 = y2;
            blitToVertices.update(class_5596.field_27382, class_290.field_1585, builder -> {
               builder.method_22912(x1 * 2.0F - 1.0F, 1.0F - y2 * 2.0F, 0.0F).method_22913(0.0F, 0.0F);
               builder.method_22912(x2 * 2.0F - 1.0F, 1.0F - y2 * 2.0F, 0.0F).method_22913(1.0F, 0.0F);
               builder.method_22912(x2 * 2.0F - 1.0F, 1.0F - y1 * 2.0F, 0.0F).method_22913(1.0F, 1.0F);
               builder.method_22912(x1 * 2.0F - 1.0F, 1.0F - y1 * 2.0F, 0.0F).method_22913(0.0F, 1.0F);
            });
         }

         vertexData = blitToVertices;
      }

      AxiomRenderPipeline pipeline;
      if (blending == null) {
         pipeline = AxiomRenderPipelines.BLIT_NO_BLEND;
      } else {
         pipeline = switch (blending) {
            case ONE_ONE_MINUS_SRC_ALPHA -> AxiomRenderPipelines.BLIT_ONE_ONE_MINUS_SRC_ALPHA;
            default -> AxiomRenderPipelines.BLIT;
         };
      }

      pipeline.render(to, vertexData.upload());
   }
}

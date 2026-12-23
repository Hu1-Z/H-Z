package com.moulberry.axiom.core_rendering;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.render.ShaderManager;
import com.moulberry.axiom.utils.RenderHelper;
import java.util.List;
import net.minecraft.class_1041;
import net.minecraft.class_276;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5944;
import org.lwjgl.opengl.GL11;

public class AxiomRenderer {
   public static void setMainTexture(class_2960 resourceLocation) {
      RenderSystem.setShaderTexture(0, resourceLocation);
   }

   public static void setMainTexture(AxiomGpuTexture axiomGpuTexture) {
      RenderSystem.setShaderTexture(0, axiomGpuTexture.glId());
   }

   public static void dirtyDynamicUniforms() {
   }

   public static void setShaderColour(float r, float g, float b, float a) {
      RenderSystem.setShaderColor(r, g, b, a);
   }

   public static void enableScissor(int x, int y, int width, int height) {
      RenderSystem.enableScissor(x, y, width, height);
   }

   public static void setLineWidthLegacy(float f) {
      RenderSystem.lineWidth(f);
   }

   public static void disableScissor() {
      RenderSystem.disableScissor();
   }

   public static void renderPipeline(AxiomRenderPipeline pipeline, class_276 target, AxiomDrawBuffer axiomDrawBuffer) {
      if (axiomDrawBuffer != null && axiomDrawBuffer.vertexBuffer != null) {
         int lastFbo = GL11.glGetInteger(36006);
         int[] lastViewport = new int[4];
         GL11.glGetIntegerv(2978, lastViewport);
         class_5944 shader = setupPipeline(pipeline);
         if (target != null && target != RenderHelper.getMainRenderTarget()) {
            target.method_1235(false);
            GL11.glViewport(0, 0, target.field_1480, target.field_1477);
         }

         axiomDrawBuffer.draw();
         finish(pipeline, shader);
         GlStateManager._glBindFramebuffer(36160, lastFbo);
         GlStateManager._viewport(lastViewport[0], lastViewport[1], lastViewport[2], lastViewport[3]);
      }
   }

   public static void renderPipeline(AxiomRenderPipeline pipeline, class_276 target, List<AxiomDraw> axiomDraws) {
      if (!axiomDraws.isEmpty()) {
         int lastFbo = GL11.glGetInteger(36006);
         int[] lastViewport = new int[4];
         GL11.glGetIntegerv(2978, lastViewport);
         class_5944 shader = setupPipeline(pipeline);
         if (target != null && target != RenderHelper.getMainRenderTarget()) {
            target.method_1235(false);
            GL11.glViewport(0, 0, target.field_1480, target.field_1477);
         }

         for (AxiomDraw axiomDraw : axiomDraws) {
            if (axiomDraw.modelViewMatrix() != null && shader.field_29470 != null) {
               shader.field_29470.method_1250(axiomDraw.modelViewMatrix());
               shader.field_29470.method_1300();
            }

            if (axiomDraw.modelOffset() != null && shader.field_29482 != null) {
               shader.field_29482.method_34413(axiomDraw.modelOffset());
               shader.field_29482.method_1300();
            }

            axiomDraw.drawBuffer().draw();
         }

         finish(pipeline, shader);
         if (shader.field_29482 != null) {
            shader.field_29482.method_1249(0.0F, 0.0F, 0.0F);
         }

         GlStateManager._glBindFramebuffer(36160, lastFbo);
         GlStateManager._viewport(lastViewport[0], lastViewport[1], lastViewport[2], lastViewport[3]);
      }
   }

   private static class_5944 setupPipeline(AxiomRenderPipeline pipeline) {
      pipeline.shader.setupRenderState();

      class_5944 shaderProgram = switch (pipeline.shader) {
         case BLIT_SCREEN_OLD -> {
            class_5944 shader = ShaderManager.enableBlitScreenOldShader();
            GlStateManager._colorMask(true, true, true, false);
            yield shader;
         }
         case LINES -> ShaderManager.enableLinesShader();
         case AXIOM_BLOCK -> ShaderManager.enableAxiomBlockShader();
         case POSITION_COLOR -> ShaderManager.enablePositionColorShader();
         case POSITION_TEX_COLOR -> ShaderManager.enablePositionTexColorShader();
         case POSITION_TEX -> ShaderManager.enablePositionTexShader();
         case TERRAIN_SOLID -> ShaderManager.enableRendertypeSolidShader();
         case TERRAIN_CUTOUT -> ShaderManager.enableRendertypeCutoutShader();
         case TERRAIN_CUTOUT_MIPPED -> ShaderManager.enableRendertypeCutoutMippedShader();
         case TERRAIN_TRANSLUCENT -> ShaderManager.enableRendertypeTranslucentShader();
         case TERRAIN_TRIPWIRE -> ShaderManager.enableRendertypeTripwireShader();
         case POSITION_COLOR_NO_VERTEX_COLOR -> ShaderManager.enablePositionColorNoVertexColorShader();
         case BIOME_OVERLAY -> ShaderManager.enableBorderShader();
         case COLLISION_MESH_OVERLAY -> ShaderManager.enableCollisionMeshShader();
         case BRIGHTEN_LIGHT_TEXTURE -> ShaderManager.enableBrightenLightmapShader();
      };
      if (pipeline.polygonOffset != 0.0F) {
         RenderSystem.enablePolygonOffset();
         RenderSystem.polygonOffset(pipeline.polygonOffset, pipeline.polygonOffset);
      }

      if (pipeline.blend) {
         RenderSystem.enableBlend();
         switch (pipeline.blendFunction) {
            case DEFAULT:
               RenderSystem.defaultBlendFunc();
               break;
            case ONE_ZERO:
               RenderSystem.blendFuncSeparate(1, 0, 1, 0);
               break;
            case ONE_ONE_MINUS_SRC_ALPHA:
               RenderSystem.blendFuncSeparate(1, 771, 1, 771);
         }
      } else {
         RenderSystem.disableBlend();
      }

      if (pipeline.depthTest) {
         RenderSystem.enableDepthTest();
         RenderSystem.depthFunc(pipeline.depthFunc);
      } else {
         RenderSystem.disableDepthTest();
      }

      RenderSystem.depthMask(pipeline.depthWrite);
      if (pipeline.cull) {
         RenderSystem.enableCull();
      } else {
         RenderSystem.disableCull();
      }

      if (!pipeline.fog) {
         RenderHelper.pushDisableFog();
      }

      if (pipeline.useLightLayer) {
         class_310.method_1551().field_1773.method_22974().method_3316();
      }

      if (pipeline.cullFrontFace) {
         GL11.glCullFace(1028);
      } else {
         GL11.glCullFace(1029);
      }

      class_1041 window = class_310.method_1551().method_22683();
      RenderHelper.setupShader(shaderProgram, RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), window.method_4489(), window.method_4506());
      return shaderProgram;
   }

   private static void finish(AxiomRenderPipeline pipeline, class_5944 shader) {
      RenderHelper.finishShader(shader);
      pipeline.shader.clearRenderState();
      if (!pipeline.fog) {
         RenderHelper.popDisableFog();
      }

      if (pipeline.useLightLayer) {
         class_310.method_1551().field_1773.method_22974().method_3315();
      }

      if (pipeline.polygonOffset != 0.0) {
         RenderSystem.disablePolygonOffset();
      }

      if (!pipeline.blend) {
         RenderSystem.enableBlend();
      }

      if (!pipeline.depthTest) {
         RenderSystem.enableDepthTest();
      }

      if (!pipeline.cull) {
         RenderSystem.enableCull();
      }

      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(true);
      RenderSystem.depthFunc(515);
      RenderSystem.colorMask(true, true, true, true);
      GL11.glCullFace(1029);
   }
}

package com.tacz.guns.util;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.tacz.guns.client.animation.third.AnimationRenderContext;
import com.tacz.guns.client.animation.third.PlayerModelRenderState;
import com.tacz.guns.compat.ar.ARCompat;
import com.tacz.guns.compat.iris.IrisCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

@OnlyIn(Dist.CLIENT)
public final class RenderHelper {
   private static final boolean IS_OPTIFINE_INSTALLED = isClassFound("net.optifine.Config");

   public static void blit(
      PoseStack poseStack, float x, float y, float uOffset, float vOffset, float pWidth, float height, float textureWidth, float textureHeight
   ) {
      blit(poseStack, x, y, pWidth, height, uOffset, vOffset, pWidth, height, textureWidth, textureHeight);
   }

   private static void blit(
      PoseStack poseStack,
      float x,
      float y,
      float pWidth,
      float height,
      float uOffset,
      float vOffset,
      float uWidth,
      float vHeight,
      float textureWidth,
      float textureHeight
   ) {
      innerBlit(poseStack, x, x + pWidth, y, y + height, 0.0F, uWidth, vHeight, uOffset, vOffset, textureWidth, textureHeight);
   }

   private static void innerBlit(
      PoseStack poseStack,
      float x1,
      float x2,
      float y1,
      float y2,
      float blitOffset,
      float uWidth,
      float vHeight,
      float uOffset,
      float vOffset,
      float textureWidth,
      float textureHeight
   ) {
      innerBlit(
         poseStack.last().pose(),
         x1,
         x2,
         y1,
         y2,
         blitOffset,
         (uOffset + 0.0F) / textureWidth,
         (uOffset + uWidth) / textureWidth,
         (vOffset + 0.0F) / textureHeight,
         (vOffset + vHeight) / textureHeight
      );
   }

   private static void innerBlit(Matrix4f matrix, float x1, float x2, float y1, float y2, float blitOffset, float minU, float maxU, float minV, float maxV) {
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      BufferBuilder bufferbuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      bufferbuilder.addVertex(matrix, x1, y2, blitOffset).setUv(minU, maxV);
      bufferbuilder.addVertex(matrix, x2, y2, blitOffset).setUv(maxU, maxV);
      bufferbuilder.addVertex(matrix, x2, y1, blitOffset).setUv(maxU, minV);
      bufferbuilder.addVertex(matrix, x1, y1, blitOffset).setUv(minU, minV);
      BufferUploader.draw(bufferbuilder.buildOrThrow());
   }

   public static void initializeItemEntityStencil() {
      RenderSystem.assertOnRenderThread();
      if (!IS_OPTIFINE_INSTALLED) {
         Minecraft.getInstance().getMainRenderTarget().enableStencil();
      }
   }

   public static void enableItemEntityStencilTest() {
      RenderSystem.assertOnRenderThread();
      if (IS_OPTIFINE_INSTALLED) {
         int depthTextureId = GL30.glGetFramebufferAttachmentParameteri(36160, 36096, 36049);
         int stencilTextureId = GL30.glGetFramebufferAttachmentParameteri(36160, 36128, 36048);
         if (depthTextureId != 0 && stencilTextureId == 0) {
            GL30.glBindTexture(3553, depthTextureId);
            int dataType = GL30.glGetTexLevelParameteri(3553, 0, 35862);
            if (dataType == 35863) {
               int width = GL30.glGetTexLevelParameteri(3553, 0, 4096);
               int height = GL30.glGetTexLevelParameteri(3553, 0, 4097);
               GlStateManager._texImage2D(3553, 0, 35056, width, height, 0, 34041, 34042, null);
               GlStateManager._glFramebufferTexture2D(36160, 33306, 3553, depthTextureId, 0);
            }
         }
      }

      GL11.glEnable(2960);
   }

   public static void disableItemEntityStencilTest() {
      RenderSystem.assertOnRenderThread();
      GL11.glDisable(2960);
   }

   private static boolean isClassFound(String className) {
      try {
         Class.forName(className, false, Thread.currentThread().getContextClassLoader());
         return true;
      } catch (ClassNotFoundException e) {
         return false;
      }
   }

   public static MultiBufferSource getBufferSource(ItemDisplayContext context) {
      if (context.firstPerson()) {
         MultiBufferSource handBuffer = IrisCompat.getHandBufferSource();
         if (handBuffer != null) {
            return handBuffer;
         }
      }

      return Minecraft.getInstance().renderBuffers().bufferSource();
   }

   public static void renderFirstPersonArm(LocalPlayer player, HumanoidArm hand, PoseStack matrixStack, int combinedLight) {
      renderFirstPersonArm(player, hand, matrixStack, combinedLight, getBufferSource(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND));
   }

   public static void renderFirstPersonArm(LocalPlayer player, HumanoidArm hand, PoseStack matrixStack, int combinedLight, MultiBufferSource buffer) {
      Minecraft mc = Minecraft.getInstance();
      EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();
      PlayerRenderer renderer = (PlayerRenderer)renderManager.getRenderer(player);
      boolean accelerated = ARCompat.shouldAccelerate();
      if (accelerated) {
         ARCompat.setRenderingLevel();
      }

      try (
         PlayerModelRenderState state = new PlayerModelRenderState((PlayerModel<?>)renderer.getModel());
         AnimationRenderContext scope = AnimationRenderContext.hand(player);
      ) {
         state.prepareArm(hand, !player.isSpectator());
         if (hand == HumanoidArm.RIGHT) {
            renderer.renderRightHand(matrixStack, buffer, combinedLight, player);
         } else {
            renderer.renderLeftHand(matrixStack, buffer, combinedLight, player);
         }
      } finally {
         if (accelerated) {
            ARCompat.resetRenderingLevel();
         }
      }
   }

   public static void endBatch(MultiBufferSource buffer, RenderType renderType) {
      if (buffer instanceof BufferSource source) {
         source.endBatch(renderType);
      }
   }

   public static void endBatch(MultiBufferSource buffer) {
      if (buffer instanceof BufferSource source) {
         source.endBatch();
      }
   }
}

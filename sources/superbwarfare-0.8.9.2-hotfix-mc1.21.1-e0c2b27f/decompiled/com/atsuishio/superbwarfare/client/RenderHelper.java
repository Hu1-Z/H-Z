package com.atsuishio.superbwarfare.client;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class RenderHelper {
   public static void preciseBlit(GuiGraphics gui, ResourceLocation atlasLocation, float x, float y, float uOffset, float vOffset, float uWidth, float vHeight) {
      preciseBlit(gui, atlasLocation, x, y, 0.0F, uOffset, vOffset, uWidth, vHeight, 256.0F, 256.0F);
   }

   public static void preciseBlit(
      GuiGraphics gui,
      ResourceLocation atlasLocation,
      float x,
      float y,
      float blitOffset,
      float uOffset,
      float vOffset,
      float uWidth,
      float vHeight,
      float textureWidth,
      float textureHeight
   ) {
      preciseBlit(gui, atlasLocation, x, x + uWidth, y, y + vHeight, blitOffset, uWidth, vHeight, uOffset, vOffset, textureWidth, textureHeight);
   }

   public static void preciseBlit(
      GuiGraphics gui,
      ResourceLocation atlasLocation,
      float x,
      float y,
      float width,
      float height,
      float uOffset,
      float vOffset,
      float uWidth,
      float vHeight,
      float textureWidth,
      float textureHeight
   ) {
      preciseBlit(gui, atlasLocation, x, x + width, y, y + height, 0.0F, uWidth, vHeight, uOffset, vOffset, textureWidth, textureHeight);
   }

   public static void preciseBlit(
      GuiGraphics gui,
      ResourceLocation atlasLocation,
      float x,
      float y,
      float uOffset,
      float vOffset,
      float width,
      float height,
      float textureWidth,
      float textureHeight
   ) {
      preciseBlit(gui, atlasLocation, x, y, width, height, uOffset, vOffset, width, height, textureWidth, textureHeight);
   }

   public static void preciseBlitWithColor(
      GuiGraphics gui,
      ResourceLocation atlasLocation,
      float x,
      float y,
      float uOffset,
      float vOffset,
      float width,
      float height,
      float textureWidth,
      float textureHeight,
      int color
   ) {
      preciseBlitWithColor(gui, atlasLocation, x, y, uOffset, vOffset, 0.0F, width, height, textureWidth, textureHeight, color);
   }

   public static void preciseBlitWithColor(
      GuiGraphics gui,
      ResourceLocation atlasLocation,
      float x,
      float y,
      float uOffset,
      float vOffset,
      float blitOffset,
      float width,
      float height,
      float textureWidth,
      float textureHeight,
      int color
   ) {
      innerBlit(
         gui,
         atlasLocation,
         x,
         x + width,
         y,
         y + height,
         blitOffset,
         uOffset / textureWidth,
         (uOffset + width) / textureWidth,
         vOffset / textureHeight,
         (vOffset + height) / textureHeight,
         color | 0xFF000000
      );
   }

   public static void preciseBlit(
      GuiGraphics gui,
      ResourceLocation atlasLocation,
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
         gui,
         atlasLocation,
         x1,
         x2,
         y1,
         y2,
         blitOffset,
         uOffset / textureWidth,
         (uOffset + uWidth) / textureWidth,
         vOffset / textureHeight,
         (vOffset + vHeight) / textureHeight
      );
   }

   public static void innerBlit(
      GuiGraphics gui, ResourceLocation atlasLocation, float x1, float x2, float y1, float y2, float blitOffset, float minU, float maxU, float minV, float maxV
   ) {
      RenderSystem.setShaderTexture(0, atlasLocation);
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      Matrix4f matrix4f = gui.pose().last().pose();
      BufferBuilder bufferbuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      bufferbuilder.addVertex(matrix4f, x1, y1, blitOffset).setUv(minU, minV);
      bufferbuilder.addVertex(matrix4f, x1, y2, blitOffset).setUv(minU, maxV);
      bufferbuilder.addVertex(matrix4f, x2, y2, blitOffset).setUv(maxU, maxV);
      bufferbuilder.addVertex(matrix4f, x2, y1, blitOffset).setUv(maxU, minV);
      BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());
   }

   public static void innerBlit(
      GuiGraphics gui,
      ResourceLocation atlasLocation,
      float x1,
      float x2,
      float y1,
      float y2,
      float blitOffset,
      float minU,
      float maxU,
      float minV,
      float maxV,
      int color
   ) {
      RenderSystem.setShaderTexture(0, atlasLocation);
      RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
      RenderSystem.enableBlend();
      Matrix4f matrix4f = gui.pose().last().pose();
      BufferBuilder bufferbuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      bufferbuilder.addVertex(matrix4f, x1, y1, blitOffset).setUv(minU, minV).setColor(color);
      bufferbuilder.addVertex(matrix4f, x1, y2, blitOffset).setUv(minU, maxV).setColor(color);
      bufferbuilder.addVertex(matrix4f, x2, y2, blitOffset).setUv(maxU, maxV).setColor(color);
      bufferbuilder.addVertex(matrix4f, x2, y1, blitOffset).setUv(maxU, minV).setColor(color);
      BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());
      RenderSystem.disableBlend();
   }

   public static void fill(GuiGraphics guiGraphics, RenderType renderType, float minX, float minY, float maxX, float maxY, float z, int color) {
      Matrix4f matrix4f = guiGraphics.pose().last().pose();
      if (minX < maxX) {
         float i = minX;
         minX = maxX;
         maxX = i;
      }

      if (minY < maxY) {
         float j = minY;
         minY = maxY;
         maxY = j;
      }

      VertexConsumer vertexconsumer = guiGraphics.bufferSource().getBuffer(renderType);
      vertexconsumer.addVertex(matrix4f, minX, minY, z).setColor(color);
      vertexconsumer.addVertex(matrix4f, minX, maxY, z).setColor(color);
      vertexconsumer.addVertex(matrix4f, maxX, maxY, z).setColor(color);
      vertexconsumer.addVertex(matrix4f, maxX, minY, z).setColor(color);
      guiGraphics.flush();
   }

   public static void renderScrollingString(
      GuiGraphics pGuiGraphics, Font pFont, Component pText, float scale, int pMinX, int pMinY, int pMaxX, int pMaxY, int pColor
   ) {
      int width = pFont.width(pText);
      int borderWidth = pMaxX - pMinX;
      if (width > borderWidth) {
         int l = width - borderWidth;
         double rate = Util.getMillis() / 1000.0;
         double d1 = Math.max(l * 0.5, 3.0);
         double d2 = Math.sin((Math.PI / 2) * Math.cos((Math.PI * 2) * rate / d1)) / 2.0 + 0.5;
         double d3 = Mth.lerp(d2, 0.0, l);
         pGuiGraphics.enableScissor((int)(pMinX * scale), (int)(pMinY * scale), (int)(pMaxX * scale), (int)(pMaxY * scale));
         pGuiGraphics.drawString(pFont, pText, pMinX - (int)d3, pMinY, pColor);
         pGuiGraphics.disableScissor();
      } else {
         pGuiGraphics.drawString(pFont, pText, pMinX, pMinY, pColor);
      }
   }

   public static void renderCenteredScrollingString(
      GuiGraphics pGuiGraphics, Font pFont, Component pText, float scale, int pMinX, int pMinY, int pMaxX, int pMaxY, int pColor
   ) {
      int width = pFont.width(pText);
      int borderWidth = pMaxX - pMinX;
      if (width > borderWidth) {
         int l = width - borderWidth;
         double rate = Util.getMillis() / 1000.0;
         double d1 = Math.max(l * 0.5, 3.0);
         double d2 = Math.sin((Math.PI / 2) * Math.cos((Math.PI * 2) * rate / d1)) / 2.0 + 0.5;
         double d3 = Mth.lerp(d2, 0.0, l);
         pGuiGraphics.enableScissor((int)(pMinX * scale), (int)(pMinY * scale), (int)(pMaxX * scale), (int)(pMaxY * scale));
         pGuiGraphics.drawString(pFont, pText, pMinX - (int)d3, pMinY, pColor);
         pGuiGraphics.disableScissor();
      } else {
         pGuiGraphics.drawCenteredString(pFont, pText, (pMinX + pMaxX) / 2, pMinY, pColor);
      }
   }

   public static void renderCircularRing(
      GuiGraphics guiGraphics,
      float centerX,
      float centerY,
      float outerRadius,
      float innerRadius,
      float[] backgroundColor,
      float[] progressColor,
      float progress,
      boolean useRate
   ) {
      PoseStack poseStack = guiGraphics.pose();
      poseStack.pushPose();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      poseStack.rotateAround(Axis.ZP.rotationDegrees(-90.0F), centerX, centerY, 0.0F);
      Window window = Minecraft.getInstance().getWindow();
      float scale = useRate ? Math.min(window.getGuiScaledWidth(), window.getGuiScaledHeight()) : 1.0F;
      drawCircularRing(guiGraphics, centerX, centerY, outerRadius * scale, innerRadius * scale, backgroundColor, 1.0F);
      drawCircularRing(guiGraphics, centerX, centerY, outerRadius * scale, innerRadius * scale, progressColor, progress);
      poseStack.popPose();
      RenderSystem.disableBlend();
   }

   public static void drawCircularRing(
      GuiGraphics guiGraphics, float centerX, float centerY, float outerRadius, float innerRadius, float[] color, float progressAngle
   ) {
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
      Pose pose = guiGraphics.pose().last();
      Matrix4f matrix = pose.pose();
      float angleStep = 0.034906585F;
      float maxAngle = (float)((Math.PI * 2) * progressAngle);

      for (int i = 0; i <= 180.0F * progressAngle; i++) {
         float angle = i * angleStep;
         if (angle > maxAngle) {
            angle = maxAngle;
         }

         float cos = (float)Math.cos(angle);
         float sin = (float)Math.sin(angle);
         float outerX = centerX + outerRadius * cos;
         float outerY = centerY + outerRadius * sin;
         buffer.addVertex(matrix, outerX, outerY, 0.0F).setColor(color[0], color[1], color[2], color[3]);
         float innerX = centerX + innerRadius * cos;
         float innerY = centerY + innerRadius * sin;
         buffer.addVertex(matrix, innerX, innerY, 0.0F).setColor(color[0], color[1], color[2], color[3]);
         if (angle >= maxAngle) {
            break;
         }
      }

      BufferUploader.drawWithShader(buffer.buildOrThrow());
   }
}

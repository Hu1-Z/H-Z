package fi.dy.masa.malilib.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import fi.dy.masa.malilib.config.HudAlignment;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.util.Color4f;
import fi.dy.masa.malilib.util.EntityUtils;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.IntBoundingBox;
import fi.dy.masa.malilib.util.InventoryUtils;
import fi.dy.masa.malilib.util.MathUtils;
import fi.dy.masa.malilib.util.PositionUtils;
import fi.dy.masa.malilib.util.nbt.NbtBlockUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public class RenderUtils {
   public static final ResourceLocation TEXTURE_MAP_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/map/map_background.png");
   public static final ResourceLocation TEXTURE_MAP_BACKGROUND_CHECKERBOARD = ResourceLocation.withDefaultNamespace(
      "textures/map/map_background_checkerboard.png"
   );
   private static final SingleThreadedRandomSource RAND = new SingleThreadedRandomSource(0L);

   public static void setupBlend() {
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
   }

   public static void setupBlendSimple() {
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
   }

   public static void bindTexture(ResourceLocation texture) {
      RenderSystem.setShaderTexture(0, texture);
   }

   public static void forceDraw(GuiGraphics drawContext) {
      drawContext.flush();
   }

   public static void color(float r, float g, float b, float a) {
      RenderSystem.setShaderColor(r, g, b, a);
   }

   public static void disableDiffuseLighting() {
      Lighting.setupForFlatItems();
   }

   public static void enableDiffuseLightingForLevel() {
      Lighting.setupNetherLevel();
   }

   public static void enableDiffuseLightingGui3D() {
      Lighting.setupFor3DItems();
   }

   public static void drawOutlinedBox(int x, int y, int width, int height, int colorBg, int colorBorder) {
      drawOutlinedBox(x, y, width, height, colorBg, colorBorder, 0.0F);
   }

   public static void drawOutlinedBox(int x, int y, int width, int height, int colorBg, int colorBorder, float zLevel) {
      drawRect(x, y, width, height, colorBg, zLevel);
      drawOutline(x - 1, y - 1, width + 2, height + 2, colorBorder, zLevel);
   }

   public static void drawOutline(int x, int y, int width, int height, int colorBorder) {
      drawOutline(x, y, width, height, colorBorder, 0.0F);
   }

   public static void drawOutline(int x, int y, int width, int height, int colorBorder, float zLevel) {
      drawRect(x, y, 1, height, colorBorder, zLevel);
      drawRect(x + width - 1, y, 1, height, colorBorder, zLevel);
      drawRect(x + 1, y, width - 2, 1, colorBorder, zLevel);
      drawRect(x + 1, y + height - 1, width - 2, 1, colorBorder, zLevel);
   }

   public static void drawOutline(int x, int y, int width, int height, int borderWidth, int colorBorder) {
      drawOutline(x, y, width, height, borderWidth, colorBorder, 0.0F);
   }

   public static void drawOutline(int x, int y, int width, int height, int borderWidth, int colorBorder, float zLevel) {
      drawRect(x, y, borderWidth, height, colorBorder, zLevel);
      drawRect(x + width - borderWidth, y, borderWidth, height, colorBorder, zLevel);
      drawRect(x + borderWidth, y, width - 2 * borderWidth, borderWidth, colorBorder, zLevel);
      drawRect(x + borderWidth, y + height - borderWidth, width - 2 * borderWidth, borderWidth, colorBorder, zLevel);
   }

   public static void drawTexturedRect(int x, int y, int u, int v, int width, int height) {
      drawTexturedRect(x, y, u, v, width, height, 0.0F);
   }

   public static void drawRect(int x, int y, int width, int height, int color) {
      drawRect(x, y, width, height, color, 0.0F);
   }

   public static void drawRect(int x, int y, int width, int height, int color, float zLevel) {
      float a = (color >> 24 & 0xFF) / 255.0F;
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      RenderSystem.applyModelViewMatrix();
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      setupBlend();
      buffer.addVertex(x, y, zLevel).setColor(r, g, b, a);
      buffer.addVertex(x, y + height, zLevel).setColor(r, g, b, a);
      buffer.addVertex(x + width, y + height, zLevel).setColor(r, g, b, a);
      buffer.addVertex(x + width, y, zLevel).setColor(r, g, b, a);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var14) {
      }
   }

   public static void drawScreenBlur(Minecraft mc) {
      mc.gameRenderer.processBlurEffect(mc.options.getMenuBackgroundBlurriness());
   }

   public static void drawTexturedRect(int x, int y, int u, int v, int width, int height, float zLevel) {
      float pixelWidth = 0.00390625F;
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.applyModelViewMatrix();
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      setupBlend();
      buffer.addVertex(x, y + height, zLevel).setUv(u * pixelWidth, (v + height) * pixelWidth);
      buffer.addVertex(x + width, y + height, zLevel).setUv((u + width) * pixelWidth, (v + height) * pixelWidth);
      buffer.addVertex(x + width, y, zLevel).setUv((u + width) * pixelWidth, v * pixelWidth);
      buffer.addVertex(x, y, zLevel).setUv(u * pixelWidth, v * pixelWidth);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var12) {
      }
   }

   public static void drawTexturedRectBatched(int x, int y, int u, int v, int width, int height, BufferBuilder buffer) {
      drawTexturedRectBatched(x, y, u, v, width, height, 0.0F, buffer);
   }

   public static void drawTexturedRectBatched(int x, int y, int u, int v, int width, int height, float zLevel, BufferBuilder buffer) {
      float pixelWidth = 0.00390625F;
      buffer.addVertex(x, y + height, zLevel).setUv(u * pixelWidth, (v + height) * pixelWidth);
      buffer.addVertex(x + width, y + height, zLevel).setUv((u + width) * pixelWidth, (v + height) * pixelWidth);
      buffer.addVertex(x + width, y, zLevel).setUv((u + width) * pixelWidth, v * pixelWidth);
      buffer.addVertex(x, y, zLevel).setUv(u * pixelWidth, v * pixelWidth);
   }

   public static void drawHoverText(int x, int y, List<String> textLines, GuiGraphics drawContext) {
      Minecraft mc = mc();
      if (!textLines.isEmpty() && GuiUtils.getCurrentScreen() != null) {
         RenderSystem.enableDepthTest();
         Font font = mc.font;
         int maxLineLength = 0;
         int maxWidth = GuiUtils.getCurrentScreen().width;
         List<String> linesNew = new ArrayList<>();

         for (String lineOrig : textLines) {
            String[] lines = lineOrig.split("\\n");

            for (String line : lines) {
               int length = font.width(line);
               if (length > maxLineLength) {
                  maxLineLength = length;
               }

               linesNew.add(line);
            }
         }

         textLines = linesNew;
         int lineHeight = 9 + 1;
         int textHeight = textLines.size() * lineHeight - 2;
         int textStartX = x + 4;
         int textStartY = Math.max(8, y - textHeight - 6);
         if (textStartX + maxLineLength + 6 > maxWidth) {
            textStartX = Math.max(2, maxWidth - maxLineLength - 8);
         }

         PoseStack matrixStack = drawContext.pose();
         matrixStack.pushPose();
         matrixStack.translate(0.0F, 0.0F, 300.0F);
         RenderSystem.applyModelViewMatrix();
         float zLevel = 300.0F;
         int borderColor = -267386864;
         drawGradientRect(textStartX - 3, textStartY - 4, textStartX + maxLineLength + 3, textStartY - 3, zLevel, borderColor, borderColor);
         drawGradientRect(
            textStartX - 3, textStartY + textHeight + 3, textStartX + maxLineLength + 3, textStartY + textHeight + 4, zLevel, borderColor, borderColor
         );
         drawGradientRect(textStartX - 3, textStartY - 3, textStartX + maxLineLength + 3, textStartY + textHeight + 3, zLevel, borderColor, borderColor);
         drawGradientRect(textStartX - 4, textStartY - 3, textStartX - 3, textStartY + textHeight + 3, zLevel, borderColor, borderColor);
         drawGradientRect(
            textStartX + maxLineLength + 3, textStartY - 3, textStartX + maxLineLength + 4, textStartY + textHeight + 3, zLevel, borderColor, borderColor
         );
         int fillColor1 = 1347420415;
         int fillColor2 = 1344798847;
         drawGradientRect(textStartX - 3, textStartY - 3 + 1, textStartX - 3 + 1, textStartY + textHeight + 3 - 1, zLevel, fillColor1, fillColor2);
         drawGradientRect(
            textStartX + maxLineLength + 2, textStartY - 3 + 1, textStartX + maxLineLength + 3, textStartY + textHeight + 3 - 1, zLevel, fillColor1, fillColor2
         );
         drawGradientRect(textStartX - 3, textStartY - 3, textStartX + maxLineLength + 3, textStartY - 3 + 1, zLevel, fillColor1, fillColor1);
         drawGradientRect(
            textStartX - 3, textStartY + textHeight + 2, textStartX + maxLineLength + 3, textStartY + textHeight + 3, zLevel, fillColor2, fillColor2
         );

         for (int i = 0; i < textLines.size(); i++) {
            String str = textLines.get(i);
            drawContext.drawString(font, str, textStartX, textStartY, -1, false);
            textStartY += lineHeight;
         }

         matrixStack.popPose();
         RenderSystem.applyModelViewMatrix();
      }
   }

   public static void drawGradientRect(float left, float top, float right, float bottom, float zLevel, int startColor, int endColor) {
      int sa = startColor >> 24 & 0xFF;
      int sr = startColor >> 16 & 0xFF;
      int sg = startColor >> 8 & 0xFF;
      int sb = startColor & 0xFF;
      int ea = endColor >> 24 & 0xFF;
      int er = endColor >> 16 & 0xFF;
      int eg = endColor >> 8 & 0xFF;
      int eb = endColor & 0xFF;
      setupBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      RenderSystem.applyModelViewMatrix();
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex(right, top, zLevel).setColor(sr, sg, sb, sa);
      buffer.addVertex(left, top, zLevel).setColor(sr, sg, sb, sa);
      buffer.addVertex(left, bottom, zLevel).setColor(er, eg, eb, ea);
      buffer.addVertex(right, bottom, zLevel).setColor(er, eg, eb, ea);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var19) {
      }

      RenderSystem.disableBlend();
   }

   public static void drawCenteredString(int x, int y, int color, String text, GuiGraphics drawContext) {
      Font textRenderer = mc().font;
      drawContext.drawCenteredString(textRenderer, text, x, y, color);
   }

   public static void drawHorizontalLine(int x, int y, int width, int color) {
      drawRect(x, y, width, 1, color);
   }

   public static void drawVerticalLine(int x, int y, int height, int color) {
      drawRect(x, y, 1, height, color);
   }

   public static void renderSprite(int x, int y, int width, int height, ResourceLocation atlas, ResourceLocation texture, GuiGraphics drawContext) {
      if (texture != null) {
         TextureAtlasSprite sprite = (TextureAtlasSprite)mc().getTextureAtlas(atlas).apply(texture);
         drawContext.blit(x, y, 0, width, height, sprite);
      }
   }

   public static void renderText(int x, int y, int color, String text, GuiGraphics drawContext) {
      String[] parts = text.split("\\\\n");
      Font textRenderer = mc().font;

      for (String line : parts) {
         drawContext.drawString(textRenderer, line, x, y, color, true);
         y += 9 + 1;
      }
   }

   public static void renderText(int x, int y, int color, List<String> lines, GuiGraphics drawContext) {
      if (!lines.isEmpty()) {
         Font textRenderer = mc().font;

         for (String line : lines) {
            drawContext.drawString(textRenderer, line, x, y, color, false);
            y += 9 + 2;
         }
      }
   }

   public static int renderText(
      int xOff,
      int yOff,
      double scale,
      int textColor,
      int bgColor,
      HudAlignment alignment,
      boolean useBackground,
      boolean useShadow,
      List<String> lines,
      GuiGraphics drawContext
   ) {
      return renderText(xOff, yOff, scale, textColor, bgColor, alignment, useBackground, useShadow, true, lines, drawContext);
   }

   public static int renderText(
      int xOff,
      int yOff,
      double scale,
      int textColor,
      int bgColor,
      HudAlignment alignment,
      boolean useBackground,
      boolean useShadow,
      boolean useStatusShift,
      List<String> lines,
      GuiGraphics drawContext
   ) {
      Font fontRenderer = mc().font;
      int scaledWidth = GuiUtils.getScaledWindowWidth();
      int lineHeight = 9 + 2;
      int contentHeight = lines.size() * lineHeight - 2;
      int bgMargin = 2;
      if (scale < 0.0125) {
         return 0;
      }

      Matrix4fStack global4fStack = RenderSystem.getModelViewStack();
      boolean scaled = scale != 1.0;
      if (scaled) {
         if (scale != 0.0) {
            xOff = (int)(xOff * scale);
            yOff = (int)(yOff * scale);
         }

         global4fStack.pushMatrix();
         global4fStack.scale((float)scale, (float)scale, 1.0F);
         RenderSystem.applyModelViewMatrix();
      }

      double posX = xOff + 2;
      double posY = yOff + 2;
      posY = getHudPosY((int)posY, yOff, contentHeight, scale, alignment);
      if (useStatusShift) {
         posY += getHudOffsetForPotions(alignment, scale, mc().player);
      }

      for (String line : lines) {
         int width = fontRenderer.width(line);
         switch (alignment) {
            case TOP_RIGHT:
            case BOTTOM_RIGHT:
               posX = scaledWidth / scale - width - xOff - 2.0;
               break;
            case CENTER:
               posX = scaledWidth / scale / 2.0 - width / 2.0 - xOff;
         }

         int x = (int)posX;
         int y = (int)posY;
         posY += lineHeight;
         if (useBackground) {
            drawRect(x - 2, y - 2, width + 2, 2 + 9, bgColor);
         }

         drawContext.drawString(fontRenderer, line, x, y, textColor, useShadow);
      }

      if (scaled) {
         global4fStack.popMatrix();
         RenderSystem.applyModelViewMatrix();
      }

      return contentHeight + 4;
   }

   public static int getHudOffsetForPotions(HudAlignment alignment, double scale, Player player) {
      if (alignment == HudAlignment.TOP_RIGHT) {
         if (scale == 0.0) {
            return 0;
         }

         Collection<MobEffectInstance> effects = player.getActiveEffects();
         boolean hasTurtleHelmet = EntityUtils.hasTurtleHelmetEquipped(player);
         if (!effects.isEmpty()) {
            int y1 = 0;
            int y2 = 0;

            for (MobEffectInstance effectInstance : effects) {
               MobEffect effect = (MobEffect)effectInstance.getEffect().value();
               if (effectInstance.isVisible() && effectInstance.showIcon()) {
                  if (!effect.isBeneficial()) {
                     y2 = 52;
                     break;
                  }

                  y1 = 26;
               }
            }

            if (hasTurtleHelmet && y1 == 0) {
               y1 = 26;
            }

            return (int)(Math.max(y1, y2) / scale);
         }

         if (hasTurtleHelmet) {
            return (int)(26.0 / scale);
         }
      }

      return 0;
   }

   public static int getHudPosY(int yOrig, int yOffset, int contentHeight, double scale, HudAlignment alignment) {
      int scaledHeight = GuiUtils.getScaledWindowHeight();
      int posY = yOrig;
      switch (alignment) {
         case BOTTOM_RIGHT:
         case BOTTOM_LEFT:
            posY = (int)(scaledHeight / scale - contentHeight - yOffset);
            break;
         case CENTER:
            posY = (int)(scaledHeight / scale / 2.0 - contentHeight / 2.0 + yOffset);
      }

      return posY;
   }

   public static void drawBlockBoundingBoxSidesBatchedQuads(BlockPos pos, Color4f color, double expand, BufferBuilder buffer) {
      float minX = (float)(pos.getX() - expand);
      float minY = (float)(pos.getY() - expand);
      float minZ = (float)(pos.getZ() - expand);
      float maxX = (float)(pos.getX() + expand + 1.0);
      float maxY = (float)(pos.getY() + expand + 1.0);
      float maxZ = (float)(pos.getZ() + expand + 1.0);
      drawBoxAllSidesBatchedQuads(minX, minY, minZ, maxX, maxY, maxZ, color, buffer);
   }

   public static void drawBlockBoundingBoxSidesBatchedQuads(BlockPos pos, Vec3 cameraPos, Color4f color, double expand, BufferBuilder buffer) {
      float minX = (float)(pos.getX() - cameraPos.x - expand);
      float minY = (float)(pos.getY() - cameraPos.y - expand);
      float minZ = (float)(pos.getZ() - cameraPos.z - expand);
      float maxX = (float)(pos.getX() - cameraPos.x + expand + 1.0);
      float maxY = (float)(pos.getY() - cameraPos.y + expand + 1.0);
      float maxZ = (float)(pos.getZ() - cameraPos.z + expand + 1.0);
      drawBoxAllSidesBatchedQuads(minX, minY, minZ, maxX, maxY, maxZ, color, buffer);
   }

   public static void drawBlockBoundingBoxOutlinesBatchedLines(BlockPos pos, Color4f color, double expand, BufferBuilder buffer) {
      drawBlockBoundingBoxOutlinesBatchedLines(pos, Vec3.ZERO, color, expand, buffer);
   }

   public static void drawBlockBoundingBoxOutlinesBatchedLines(BlockPos pos, Vec3 cameraPos, Color4f color, double expand, BufferBuilder buffer) {
      float minX = (float)(pos.getX() - expand - cameraPos.x);
      float minY = (float)(pos.getY() - expand - cameraPos.y);
      float minZ = (float)(pos.getZ() - expand - cameraPos.z);
      float maxX = (float)(pos.getX() + expand - cameraPos.x + 1.0);
      float maxY = (float)(pos.getY() + expand - cameraPos.y + 1.0);
      float maxZ = (float)(pos.getZ() + expand - cameraPos.z + 1.0);
      drawBoxAllEdgesBatchedLines(minX, minY, minZ, maxX, maxY, maxZ, color, buffer);
   }

   public static void drawBoxAllSidesBatchedQuads(float minX, float minY, float minZ, float maxX, float maxY, float maxZ, Color4f color, BufferBuilder buffer) {
      drawBoxHorizontalSidesBatchedQuads(minX, minY, minZ, maxX, maxY, maxZ, color, buffer);
      drawBoxTopBatchedQuads(minX, minZ, maxX, maxY, maxZ, color, buffer);
      drawBoxBottomBatchedQuads(minX, minY, minZ, maxX, maxZ, color, buffer);
   }

   public static void drawBoxWithEdgesBatched(
      BlockPos posMin, BlockPos posMax, Color4f colorLines, Color4f colorSides, BufferBuilder bufferQuads, BufferBuilder bufferLines
   ) {
      drawBoxWithEdgesBatched(posMin, posMax, Vec3.ZERO, colorLines, colorSides, bufferQuads, bufferLines);
   }

   public static void drawBoxWithEdgesBatched(
      BlockPos posMin, BlockPos posMax, Vec3 cameraPos, Color4f colorLines, Color4f colorSides, BufferBuilder bufferQuads, BufferBuilder bufferLines
   ) {
      float x1 = (float)(posMin.getX() - cameraPos.x);
      float y1 = (float)(posMin.getY() - cameraPos.y);
      float z1 = (float)(posMin.getZ() - cameraPos.z);
      float x2 = (float)(posMax.getX() + 1 - cameraPos.x);
      float y2 = (float)(posMax.getY() + 1 - cameraPos.y);
      float z2 = (float)(posMax.getZ() + 1 - cameraPos.z);
      drawBoxAllSidesBatchedQuads(x1, y1, z1, x2, y2, z2, colorSides, bufferQuads);
      drawBoxAllEdgesBatchedLines(x1, y1, z1, x2, y2, z2, colorLines, bufferLines);
   }

   public static void drawBoxHorizontalSidesBatchedQuads(
      float minX, float minY, float minZ, float maxX, float maxY, float maxZ, Color4f color, BufferBuilder buffer
   ) {
      buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
   }

   public static void drawBoxTopBatchedQuads(float minX, float minZ, float maxX, float maxY, float maxZ, Color4f color, BufferBuilder buffer) {
      buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
   }

   public static void drawBoxBottomBatchedQuads(float minX, float minY, float minZ, float maxX, float maxZ, Color4f color, BufferBuilder buffer) {
      buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
   }

   public static void drawBoxAllEdgesBatchedLines(float minX, float minY, float minZ, float maxX, float maxY, float maxZ, Color4f color, BufferBuilder buffer) {
      buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
   }

   public static void drawBox(IntBoundingBox bb, Vec3 cameraPos, Color4f color, BufferBuilder bufferQuads, BufferBuilder bufferLines) {
      float minX = (float)(bb.minX - cameraPos.x);
      float minY = (float)(bb.minY - cameraPos.y);
      float minZ = (float)(bb.minZ - cameraPos.z);
      float maxX = (float)(bb.maxX + 1 - cameraPos.x);
      float maxY = (float)(bb.maxY + 1 - cameraPos.y);
      float maxZ = (float)(bb.maxZ + 1 - cameraPos.z);
      drawBoxAllSidesBatchedQuads(minX, minY, minZ, maxX, maxY, maxZ, color, bufferQuads);
      drawBoxAllEdgesBatchedLines(minX, minY, minZ, maxX, maxY, maxZ, color, bufferLines);
   }

   public static void drawTextPlate(List<String> text, double x, double y, double z, float scale) {
      Entity entity = mc().getCameraEntity();
      if (entity != null) {
         drawTextPlate(text, x, y, z, entity.getYRot(), entity.getXRot(), scale, -1, 1073741824, true);
      }
   }

   public static void drawTextPlate(
      List<String> text, double x, double y, double z, float yaw, float pitch, float scale, int textColor, int bgColor, boolean disableDepth
   ) {
      Vec3 cameraPos = mc().gameRenderer.getMainCamera().getPosition();
      double cx = cameraPos.x;
      double cy = cameraPos.y;
      double cz = cameraPos.z;
      Font textRenderer = mc().font;
      Matrix4fStack global4fStack = RenderSystem.getModelViewStack();
      global4fStack.pushMatrix();
      global4fStack.translate((float)(x - cx), (float)(y - cy), (float)(z - cz));
      global4fStack.rotateYXZ(-yaw * (float) (Math.PI / 180.0), pitch * (float) (Math.PI / 180.0), 0.0F);
      global4fStack.scale(-scale, -scale, scale);
      RenderSystem.applyModelViewMatrix();
      RenderSystem.disableCull();
      setupBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      int maxLineLen = 0;

      for (String line : text) {
         maxLineLen = Math.max(maxLineLen, textRenderer.width(line));
      }

      int strLenHalf = maxLineLen / 2;
      int textHeight = 9 * text.size() - 1;
      int bga = bgColor >>> 24 & 0xFF;
      int bgr = bgColor >>> 16 & 0xFF;
      int bgg = bgColor >>> 8 & 0xFF;
      int bgb = bgColor & 0xFF;
      if (disableDepth) {
         RenderSystem.disableDepthTest();
      }

      buffer.addVertex(-strLenHalf - 1, -1.0F, 0.0F).setColor(bgr, bgg, bgb, bga);
      buffer.addVertex(-strLenHalf - 1, textHeight, 0.0F).setColor(bgr, bgg, bgb, bga);
      buffer.addVertex(strLenHalf, textHeight, 0.0F).setColor(bgr, bgg, bgb, bga);
      buffer.addVertex(strLenHalf, -1.0F, 0.0F).setColor(bgr, bgg, bgb, bga);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var38) {
      }

      int textY = 0;
      if (!disableDepth) {
         RenderSystem.enablePolygonOffset();
         RenderSystem.polygonOffset(-0.6F, -1.2F);
      }

      Matrix4f modelMatrix = new Matrix4f();
      modelMatrix.identity();
      ByteBufferBuilder allocator = new ByteBufferBuilder(1536);

      for (String line : text) {
         if (disableDepth) {
            RenderSystem.disableDepthTest();
            BufferSource immediate = MultiBufferSource.immediate(allocator);
            textRenderer.drawInBatch(
               line, -strLenHalf, textY, 536870912 | textColor & 16777215, false, modelMatrix, immediate, DisplayMode.SEE_THROUGH, 0, 15728880
            );
            immediate.endBatch();
            RenderSystem.enableDepthTest();
         }

         BufferSource immediate = MultiBufferSource.immediate(allocator);
         textRenderer.drawInBatch(line, -strLenHalf, textY, textColor, false, modelMatrix, immediate, DisplayMode.SEE_THROUGH, 0, 15728880);
         immediate.endBatch();
         textY += 9;
      }

      allocator.close();
      if (!disableDepth) {
         RenderSystem.polygonOffset(0.0F, 0.0F);
         RenderSystem.disablePolygonOffset();
      }

      color(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableCull();
      global4fStack.popMatrix();
   }

   public static void renderBlockTargetingOverlay(Entity entity, BlockPos pos, Direction side, Vec3 hitVec, Color4f color, Matrix4f posMatrix, Minecraft mc) {
      Direction playerFacing = entity.getDirection();
      PositionUtils.HitPart part = PositionUtils.getHitPart(side, playerFacing, pos, hitVec);
      Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
      double x = pos.getX() + 0.5 - cameraPos.x;
      double y = pos.getY() + 0.5 - cameraPos.y;
      double z = pos.getZ() + 0.5 - cameraPos.z;
      Matrix4fStack global4fStack = RenderSystem.getModelViewStack();
      global4fStack.pushMatrix();
      blockTargetingOverlayTranslations(x, y, z, side, playerFacing, global4fStack);
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      int quadAlpha = 45;
      int hr = (int)(color.r * 255.0F);
      int hg = (int)(color.g * 255.0F);
      int hb = (int)(color.b * 255.0F);
      int ha = (int)(color.a * 255.0F);
      int c = 255;
      buffer.addVertex((float)(x - 0.5), (float)(y - 0.5), (float)z).setColor(c, c, c, quadAlpha);
      buffer.addVertex((float)(x + 0.5), (float)(y - 0.5), (float)z).setColor(c, c, c, quadAlpha);
      buffer.addVertex((float)(x + 0.5), (float)(y + 0.5), (float)z).setColor(c, c, c, quadAlpha);
      buffer.addVertex((float)(x - 0.5), (float)(y + 0.5), (float)z).setColor(c, c, c, quadAlpha);
      switch (part) {
         case CENTER:
            buffer.addVertex((float)(x - 0.25), (float)(y - 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x + 0.25), (float)(y - 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x + 0.25), (float)(y + 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x - 0.25), (float)(y + 0.25), (float)z).setColor(hr, hg, hb, ha);
            break;
         case LEFT:
            buffer.addVertex((float)(x - 0.5), (float)(y - 0.5), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x - 0.25), (float)(y - 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x - 0.25), (float)(y + 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x - 0.5), (float)(y + 0.5), (float)z).setColor(hr, hg, hb, ha);
            break;
         case RIGHT:
            buffer.addVertex((float)(x + 0.5), (float)(y - 0.5), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x + 0.25), (float)(y - 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x + 0.25), (float)(y + 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x + 0.5), (float)(y + 0.5), (float)z).setColor(hr, hg, hb, ha);
            break;
         case TOP:
            buffer.addVertex((float)(x - 0.5), (float)(y + 0.5), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x - 0.25), (float)(y + 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x + 0.25), (float)(y + 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x + 0.5), (float)(y + 0.5), (float)z).setColor(hr, hg, hb, ha);
            break;
         case BOTTOM:
            buffer.addVertex((float)(x - 0.5), (float)(y - 0.5), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x - 0.25), (float)(y - 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x + 0.25), (float)(y - 0.25), (float)z).setColor(hr, hg, hb, ha);
            buffer.addVertex((float)(x + 0.5), (float)(y - 0.5), (float)z).setColor(hr, hg, hb, ha);
      }

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var29) {
      }

      RenderSystem.lineWidth(1.6F);
      buffer = tessellator.begin(Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex((float)(x - 0.25), (float)(y - 0.25), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x + 0.25), (float)(y - 0.25), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x + 0.25), (float)(y + 0.25), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x - 0.25), (float)(y + 0.25), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x - 0.25), (float)(y - 0.25), (float)z).setColor(c, c, c, c);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var28) {
      }

      buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex((float)(x - 0.5), (float)(y - 0.5), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x - 0.25), (float)(y - 0.25), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x - 0.5), (float)(y + 0.5), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x - 0.25), (float)(y + 0.25), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x + 0.5), (float)(y - 0.5), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x + 0.25), (float)(y - 0.25), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x + 0.5), (float)(y + 0.5), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x + 0.25), (float)(y + 0.25), (float)z).setColor(c, c, c, c);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var27) {
      }

      global4fStack.popMatrix();
      RenderSystem.applyModelViewMatrix();
   }

   public static void renderBlockTargetingOverlaySimple(Entity entity, BlockPos pos, Direction side, Color4f color, Matrix4f posMatrix, Minecraft mc) {
      Direction playerFacing = entity.getDirection();
      Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
      double x = pos.getX() + 0.5 - cameraPos.x;
      double y = pos.getY() + 0.5 - cameraPos.y;
      double z = pos.getZ() + 0.5 - cameraPos.z;
      Matrix4fStack global4fStack = RenderSystem.getModelViewStack();
      global4fStack.pushMatrix();
      blockTargetingOverlayTranslations(x, y, z, side, playerFacing, global4fStack);
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      int a = (int)(color.a * 255.0F);
      int r = (int)(color.r * 255.0F);
      int g = (int)(color.g * 255.0F);
      int b = (int)(color.b * 255.0F);
      int c = 255;
      buffer.addVertex((float)(x - 0.5), (float)(y - 0.5), (float)z).setColor(r, g, b, a);
      buffer.addVertex((float)(x + 0.5), (float)(y - 0.5), (float)z).setColor(r, g, b, a);
      buffer.addVertex((float)(x + 0.5), (float)(y + 0.5), (float)z).setColor(r, g, b, a);
      buffer.addVertex((float)(x - 0.5), (float)(y + 0.5), (float)z).setColor(r, g, b, a);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var25) {
      }

      RenderSystem.lineWidth(1.6F);
      buffer = tessellator.begin(Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex((float)(x - 0.375), (float)(y - 0.375), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x + 0.375), (float)(y - 0.375), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x + 0.375), (float)(y + 0.375), (float)z).setColor(c, c, c, c);
      buffer.addVertex((float)(x - 0.375), (float)(y + 0.375), (float)z).setColor(c, c, c, c);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var24) {
      }

      global4fStack.popMatrix();
      RenderSystem.applyModelViewMatrix();
   }

   private static void blockTargetingOverlayTranslations(double x, double y, double z, Direction side, Direction playerFacing, Matrix4fStack matrix4fStack) {
      matrix4fStack.translate((float)x, (float)y, (float)z);
      switch (side) {
         case DOWN:
            matrix4fStack.rotateY(matrix4fRotateFix(180.0F - playerFacing.toYRot()));
            matrix4fStack.rotateX(matrix4fRotateFix(90.0F));
            break;
         case UP:
            matrix4fStack.rotateY(matrix4fRotateFix(180.0F - playerFacing.toYRot()));
            matrix4fStack.rotateX(matrix4fRotateFix(-90.0F));
            break;
         case NORTH:
            matrix4fStack.rotateY(matrix4fRotateFix(180.0F));
         case SOUTH:
         default:
            break;
         case WEST:
            matrix4fStack.rotateY(matrix4fRotateFix(-90.0F));
            break;
         case EAST:
            matrix4fStack.rotateY(matrix4fRotateFix(90.0F));
      }

      matrix4fStack.translate((float)(-x), (float)(-y), (float)(-z + 0.51));
   }

   public static void renderMapPreview(ItemStack stack, int x, int y, int dimensions) {
      renderMapPreview(stack, x, y, dimensions, true);
   }

   public static void renderMapPreview(ItemStack stack, int x, int y, int dimensions, boolean requireShift) {
      if (stack.getItem() instanceof MapItem && (!requireShift || GuiBase.isShiftDown())) {
         color(1.0F, 1.0F, 1.0F, 1.0F);
         int y1 = y - dimensions - 20;
         int y2 = y1 + dimensions;
         int x1 = x + 8;
         int x2 = x1 + dimensions;
         int z = 300;
         MapItemSavedData mapState = MapItem.getSavedData(stack, mc().level);
         DataComponentMap data = stack.getComponents();
         MapId mapId = (MapId)data.get(DataComponents.MAP_ID);
         ResourceLocation bgTexture = mapState == null ? TEXTURE_MAP_BACKGROUND : TEXTURE_MAP_BACKGROUND_CHECKERBOARD;
         bindTexture(bgTexture);
         setupBlend();
         RenderSystem.setShader(GameRenderer::getPositionTexShader);
         RenderSystem.applyModelViewMatrix();
         Tesselator tessellator = Tesselator.getInstance();
         BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
         buffer.addVertex(x1, y2, z).setUv(0.0F, 1.0F);
         buffer.addVertex(x2, y2, z).setUv(1.0F, 1.0F);
         buffer.addVertex(x2, y1, z).setUv(1.0F, 0.0F);
         buffer.addVertex(x1, y1, z).setUv(0.0F, 0.0F);

         try {
            MeshData builtBuffer = buffer.buildOrThrow();
            BufferUploader.drawWithShader(builtBuffer);
            builtBuffer.close();
         } catch (Exception var22) {
         }

         RenderSystem.disableBlend();
         if (mapState != null) {
            x1 += 8;
            y1 += 8;
            int var25 = 310;
            ByteBufferBuilder allocator = new ByteBufferBuilder(1536);
            BufferSource consumer = MultiBufferSource.immediate(allocator);
            double scale = (dimensions - 16) / 128.0;
            PoseStack matrixStack = new PoseStack();
            matrixStack.pushPose();
            matrixStack.translate(x1, y1, var25);
            matrixStack.scale((float)scale, (float)scale, 0.0F);
            mc().gameRenderer.getMapRenderer().render(matrixStack, consumer, mapId, mapState, false, 15728880);
            consumer.endBatch();
            matrixStack.popPose();
            allocator.close();
         }
      }
   }

   public static void renderShulkerBoxPreview(ItemStack stack, int baseX, int baseY, boolean useBgColors, GuiGraphics drawContext) {
      if (stack.getComponents().has(DataComponents.CONTAINER)) {
         NonNullList<ItemStack> items = InventoryUtils.getStoredItems(stack, -1);
         if (items.isEmpty()) {
            return;
         }

         CompoundTag nbt = InventoryUtils.getStoredBlockEntityNbt(stack);
         new HashSet();
         Container inv = InventoryUtils.getAsInventory(items);
         InventoryOverlay.InventoryRenderType type = InventoryOverlay.getInventoryType(stack);
         InventoryOverlay.InventoryProperties props = InventoryOverlay.getInventoryPropsTemp(type, items.size());
         int screenWidth = GuiUtils.getScaledWindowWidth();
         int screenHeight = GuiUtils.getScaledWindowHeight();
         int height = props.height + 18;
         int x = Mth.clamp(baseX + 8, 0, screenWidth - props.width);
         int y = Mth.clamp(baseY - height, 0, screenHeight - height);
         if (stack.getItem() instanceof BlockItem && ((BlockItem)stack.getItem()).getBlock() instanceof ShulkerBoxBlock) {
            setShulkerboxBackgroundTintColor((ShulkerBoxBlock)((BlockItem)stack.getItem()).getBlock(), useBgColors);
         } else {
            color(1.0F, 1.0F, 1.0F, 1.0F);
         }

         disableDiffuseLighting();
         Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
         matrix4fStack.pushMatrix();
         matrix4fStack.translate(0.0F, 0.0F, 500.0F);
         RenderSystem.applyModelViewMatrix();
         InventoryOverlay.renderInventoryBackground(type, x, y, props.slotsPerRow, props.totalSlots, mc());
         color(1.0F, 1.0F, 1.0F, 1.0F);
         enableDiffuseLightingGui3D();
         if (type == InventoryOverlay.InventoryRenderType.CRAFTER && !nbt.isEmpty()) {
            Set<Integer> lockedSlots = NbtBlockUtils.getDisabledSlotsFromNbt(nbt);
            InventoryOverlay.renderInventoryStacks(
               type, inv, x + props.slotOffsetX, y + props.slotOffsetY, props.slotsPerRow, 0, -1, lockedSlots, mc(), drawContext
            );
         } else {
            InventoryOverlay.renderInventoryStacks(type, inv, x + props.slotOffsetX, y + props.slotOffsetY, props.slotsPerRow, 0, -1, mc(), drawContext);
         }

         matrix4fStack.popMatrix();
         RenderSystem.applyModelViewMatrix();
      }
   }

   public static void renderBundlePreview(ItemStack stack, int baseX, int baseY, boolean useBgColors, GuiGraphics drawContext) {
      renderBundlePreview(stack, baseX, baseY, 9, useBgColors, drawContext);
   }

   public static void renderBundlePreview(ItemStack stack, int baseX, int baseY, int slotsPerRow, boolean useBgColors, GuiGraphics drawContext) {
      if (stack.getComponents().has(DataComponents.BUNDLE_CONTENTS)) {
         int count = InventoryUtils.bundleCountItems(stack);
         NonNullList<ItemStack> items = InventoryUtils.getBundleItems(stack, count);
         slotsPerRow = slotsPerRow != 9 ? MathUtils.clamp(slotsPerRow, 6, 9) : 9;
         if (items.isEmpty()) {
            return;
         }

         Container inv = InventoryUtils.getAsInventory(items);
         InventoryOverlay.InventoryRenderType type = InventoryOverlay.getInventoryType(stack);
         InventoryOverlay.InventoryProperties props = InventoryOverlay.getInventoryPropsTemp(type, count, slotsPerRow);
         int screenWidth = GuiUtils.getScaledWindowWidth();
         int screenHeight = GuiUtils.getScaledWindowHeight();
         int height = props.height + 18;
         int x = Mth.clamp(baseX + 8, 0, screenWidth - props.width);
         int y = Mth.clamp(baseY - height, 0, screenHeight - height);
         setBundleBackgroundTintColor(stack, useBgColors);
         disableDiffuseLighting();
         Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
         matrix4fStack.pushMatrix();
         matrix4fStack.translate(0.0F, 0.0F, 500.0F);
         InventoryOverlay.renderInventoryBackground(type, x, y, props.slotsPerRow, props.totalSlots, mc());
         color(1.0F, 1.0F, 1.0F, 1.0F);
         enableDiffuseLightingGui3D();
         InventoryOverlay.renderInventoryStacks(type, inv, x + props.slotOffsetX, y + props.slotOffsetY, props.slotsPerRow, 0, count, mc(), drawContext);
         matrix4fStack.popMatrix();
      }
   }

   public static void renderNbtItemsPreview(
      ItemStack stackIn, @Nonnull CompoundTag itemsTag, int baseX, int baseY, boolean useBgColors, GuiGraphics drawContext
   ) {
      if (InventoryUtils.hasNbtItems(itemsTag)) {
         if (mc().level == null) {
            return;
         }

         NonNullList<ItemStack> items = InventoryUtils.getNbtItems(itemsTag, -1, mc().level.registryAccess());
         if (items.size() == 0) {
            return;
         }

         InventoryOverlay.InventoryRenderType type = InventoryOverlay.getInventoryType(stackIn);
         InventoryOverlay.InventoryProperties props = InventoryOverlay.getInventoryPropsTemp(type, items.size());
         int screenWidth = GuiUtils.getScaledWindowWidth();
         int screenHeight = GuiUtils.getScaledWindowHeight();
         int height = props.height + 18;
         int x = Mth.clamp(baseX + 8, 0, screenWidth - props.width);
         int y = Mth.clamp(baseY - height, 0, screenHeight - height);
         color(1.0F, 1.0F, 1.0F, 1.0F);
         disableDiffuseLighting();
         Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
         matrix4fStack.pushMatrix();
         matrix4fStack.translate(0.0F, 0.0F, 500.0F);
         RenderSystem.applyModelViewMatrix();
         InventoryOverlay.renderInventoryBackground(type, x, y, props.slotsPerRow, items.size(), mc());
         enableDiffuseLightingGui3D();
         Container inv = InventoryUtils.getAsInventory(items);
         InventoryOverlay.renderInventoryStacks(type, inv, x + props.slotOffsetX, y + props.slotOffsetY, props.slotsPerRow, 0, -1, mc(), drawContext);
         matrix4fStack.popMatrix();
         RenderSystem.applyModelViewMatrix();
      }
   }

   public static void setShulkerboxBackgroundTintColor(@Nullable ShulkerBoxBlock block, boolean useBgColors) {
      if (block != null && useBgColors) {
         float[] colors = getColorComponents(block.getColor() != null ? block.getColor().getTextureDiffuseColor() : -7905401);
         color(colors[0], colors[1], colors[2], 1.0F);
      } else {
         color(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public static float[] getColorComponents(int color) {
      int j = (color & 0xFF0000) >> 16;
      int k = (color & 0xFF00) >> 8;
      int l = (color & 0xFF) >> 0;
      return new float[]{j / 255.0F, k / 255.0F, l / 255.0F};
   }

   public static void setBundleBackgroundTintColor(ItemStack bundle, boolean useBgColors) {
      if (bundle.is(Items.BUNDLE) && useBgColors) {
         float[] colors = getColorComponents(getBundleColor(bundle));
         color(colors[0], colors[1], colors[2], 1.0F);
      } else {
         color(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public static int getBundleColor(ItemStack bundle) {
      Item item = bundle.getItem();
      return item == null ? -1 : -5875924;
   }

   public static void setVillagerBackgroundTintColor(VillagerData data, boolean useBgColors) {
      if (useBgColors && data != null) {
         VillagerProfession profession = data != null ? data.getProfession() : null;
         setVillagerBackgroundTintColor(profession, useBgColors);
      } else {
         color(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public static void setVillagerBackgroundTintColor(VillagerProfession profession, boolean useBgColors) {
      if (useBgColors && profession != null) {
         DyeColor dye = getVillagerColor(profession);
         if (dye != null) {
            float[] colors = getColorComponents(dye.getTextureDiffuseColor());
            color(colors[0], colors[1], colors[2], 1.0F);
            return;
         }
      }

      color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static DyeColor getVillagerColor(VillagerProfession profession) {
      if (profession == null) {
         return null;
      } else if (profession.equals(VillagerProfession.NONE)) {
         return DyeColor.BLUE;
      } else if (profession.equals(VillagerProfession.ARMORER)) {
         return DyeColor.GRAY;
      } else if (profession.equals(VillagerProfession.BUTCHER)) {
         return DyeColor.PINK;
      } else if (profession.equals(VillagerProfession.CARTOGRAPHER)) {
         return DyeColor.LIGHT_BLUE;
      } else if (profession.equals(VillagerProfession.CLERIC)) {
         return DyeColor.PURPLE;
      } else if (profession.equals(VillagerProfession.FARMER)) {
         return DyeColor.YELLOW;
      } else if (profession.equals(VillagerProfession.FISHERMAN)) {
         return DyeColor.CYAN;
      } else if (profession.equals(VillagerProfession.FLETCHER)) {
         return DyeColor.ORANGE;
      } else if (profession.equals(VillagerProfession.LEATHERWORKER)) {
         return DyeColor.BROWN;
      } else if (profession.equals(VillagerProfession.LIBRARIAN)) {
         return DyeColor.RED;
      } else if (profession.equals(VillagerProfession.MASON)) {
         return DyeColor.MAGENTA;
      } else if (profession.equals(VillagerProfession.NITWIT)) {
         return DyeColor.GREEN;
      } else if (profession.equals(VillagerProfession.SHEPHERD)) {
         return DyeColor.WHITE;
      } else if (profession.equals(VillagerProfession.TOOLSMITH)) {
         return DyeColor.LIGHT_GRAY;
      } else {
         return profession.equals(VillagerProfession.WEAPONSMITH) ? DyeColor.BLACK : DyeColor.LIME;
      }
   }

   public static void renderModelInGui(int x, int y, BakedModel model, BlockState state, float zLevel) {
      if (state.getBlock() != Blocks.AIR) {
         Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
         matrix4fStack.pushMatrix();
         bindTexture(InventoryMenu.BLOCK_ATLAS);
         mc().getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS).setFilter(false, false);
         RenderSystem.enableBlend();
         setupBlendSimple();
         color(1.0F, 1.0F, 1.0F, 1.0F);
         setupGuiTransform(x, y, model.isGui3d(), zLevel);
         matrix4fStack.rotateX(matrix4fRotateFix(30.0F));
         matrix4fStack.rotateY(matrix4fRotateFix(225.0F));
         matrix4fStack.scale(0.625F, 0.625F, 0.625F);
         renderModel(model, state);
         matrix4fStack.popMatrix();
      }
   }

   public static void setupGuiTransform(int xPosition, int yPosition, boolean isGui3d, float zLevel) {
      setupGuiTransform(RenderSystem.getModelViewStack(), xPosition, yPosition, zLevel);
   }

   public static void setupGuiTransform(Matrix4fStack matrix4fStack, int xPosition, int yPosition, float zLevel) {
      matrix4fStack.translate((float)(xPosition + 8.0), (float)(yPosition + 8.0), (float)(zLevel + 100.0));
      matrix4fStack.scale(16.0F, -16.0F, 16.0F);
   }

   private static void renderModel(BakedModel model, BlockState state) {
      Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
      matrix4fStack.pushMatrix();
      matrix4fStack.translate(-0.5F, -0.5F, -0.5F);
      int color = -1;
      if (!model.isCustomRenderer()) {
         RenderSystem.setShader(GameRenderer::getRendertypeSolidShader);
         RenderSystem.applyModelViewMatrix();
         Tesselator tessellator = Tesselator.getInstance();
         BufferBuilder bufferbuilder = tessellator.begin(Mode.QUADS, DefaultVertexFormat.BLOCK);

         for (Direction face : Direction.values()) {
            RAND.setSeed(0L);
            renderQuads(bufferbuilder, model.getQuads(state, face, RAND), state, color);
         }

         RAND.setSeed(0L);
         renderQuads(bufferbuilder, model.getQuads(state, null, RAND), state, color);

         try {
            MeshData builtBuffer = bufferbuilder.buildOrThrow();
            BufferUploader.drawWithShader(builtBuffer);
            builtBuffer.close();
         } catch (Exception var11) {
         }
      }

      matrix4fStack.popMatrix();
   }

   private static void renderQuads(BufferBuilder renderer, List<BakedQuad> quads, BlockState state, int color) {
      int quadCount = quads.size();

      for (int i = 0; i < quadCount; i++) {
         BakedQuad quad = quads.get(i);
         renderQuad(renderer, quad, state, -1);
      }
   }

   private static void renderQuad(BufferBuilder buffer, BakedQuad quad, BlockState state, int color) {
   }

   private static Minecraft mc() {
      return Minecraft.getInstance();
   }

   public static float matrix4fRotateFix(float ang) {
      return ang * (float) (Math.PI / 180.0);
   }

   public static void renderBlockOutline(BlockPos pos, float expand, float lineWidth, Color4f color, Minecraft mc) {
      RenderSystem.lineWidth(lineWidth);
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      drawBlockBoundingBoxOutlinesBatchedLines(pos, color, expand, buffer, mc);

      try {
         MeshData meshData = buffer.buildOrThrow();
         BufferUploader.drawWithShader(meshData);
         meshData.close();
      } catch (Exception var9) {
      }
   }

   public static void drawBlockBoundingBoxOutlinesBatchedLines(BlockPos pos, Color4f color, double expand, BufferBuilder buffer, Minecraft mc) {
      Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
      double dx = cameraPos.x;
      double dy = cameraPos.y;
      double dz = cameraPos.z;
      float minX = (float)(pos.getX() - dx - expand);
      float minY = (float)(pos.getY() - dy - expand);
      float minZ = (float)(pos.getZ() - dz - expand);
      float maxX = (float)(pos.getX() - dx + expand + 1.0);
      float maxY = (float)(pos.getY() - dy + expand + 1.0);
      float maxZ = (float)(pos.getZ() - dz + expand + 1.0);
      drawBoxAllEdgesBatchedLines(minX, minY, minZ, maxX, maxY, maxZ, color, buffer);
   }

   public static void drawConnectingLineBatchedLines(BlockPos pos1, BlockPos pos2, boolean center, Color4f color, BufferBuilder buffer, Minecraft mc) {
      Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
      double dx = cameraPos.x;
      double dy = cameraPos.y;
      double dz = cameraPos.z;
      float x1 = (float)(pos1.getX() - dx);
      float y1 = (float)(pos1.getY() - dy);
      float z1 = (float)(pos1.getZ() - dz);
      float x2 = (float)(pos2.getX() - dx);
      float y2 = (float)(pos2.getY() - dy);
      float z2 = (float)(pos2.getZ() - dz);
      if (center) {
         x1 += 0.5F;
         y1 += 0.5F;
         z1 += 0.5F;
         x2 += 0.5F;
         y2 += 0.5F;
         z2 += 0.5F;
      }

      buffer.addVertex(x1, y1, z1).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(x2, y2, z2).setColor(color.r, color.g, color.b, color.a);
   }

   public static void renderBlockOutlineOverlapping(
      BlockPos pos, float expand, float lineWidth, Color4f color1, Color4f color2, Color4f color3, Matrix4f matrix4f, Minecraft mc
   ) {
      Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
      double dx = cameraPos.x;
      double dy = cameraPos.y;
      double dz = cameraPos.z;
      float minX = (float)(pos.getX() - dx - expand);
      float minY = (float)(pos.getY() - dy - expand);
      float minZ = (float)(pos.getZ() - dz - expand);
      float maxX = (float)(pos.getX() - dx + expand + 1.0);
      float maxY = (float)(pos.getY() - dy + expand + 1.0);
      float maxZ = (float)(pos.getZ() - dz + expand + 1.0);
      RenderSystem.lineWidth(lineWidth);
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex(minX, minY, minZ).setColor(color1.r, color1.g, color1.b, color1.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color1.r, color1.g, color1.b, color1.a);
      buffer.addVertex(minX, minY, minZ).setColor(color1.r, color1.g, color1.b, color1.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color1.r, color1.g, color1.b, color1.a);
      buffer.addVertex(minX, minY, minZ).setColor(color1.r, color1.g, color1.b, color1.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color1.r, color1.g, color1.b, color1.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color2.r, color2.g, color2.b, color2.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color2.r, color2.g, color2.b, color2.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color2.r, color2.g, color2.b, color2.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color2.r, color2.g, color2.b, color2.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color2.r, color2.g, color2.b, color2.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color2.r, color2.g, color2.b, color2.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color3.r, color3.g, color3.b, color3.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color3.r, color3.g, color3.b, color3.a);

      try {
         MeshData meshData = buffer.buildOrThrow();
         BufferUploader.drawWithShader(meshData);
         meshData.close();
      } catch (Exception var25) {
      }
   }

   public static void renderAreaOutline(BlockPos pos1, BlockPos pos2, float lineWidth, Color4f colorX, Color4f colorY, Color4f colorZ, Minecraft mc) {
      RenderSystem.lineWidth(lineWidth);
      Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
      double dx = cameraPos.x;
      double dy = cameraPos.y;
      double dz = cameraPos.z;
      double minX = Math.min(pos1.getX(), pos2.getX()) - dx;
      double minY = Math.min(pos1.getY(), pos2.getY()) - dy;
      double minZ = Math.min(pos1.getZ(), pos2.getZ()) - dz;
      double maxX = Math.max(pos1.getX(), pos2.getX()) - dx + 1.0;
      double maxY = Math.max(pos1.getY(), pos2.getY()) - dy + 1.0;
      double maxZ = Math.max(pos1.getZ(), pos2.getZ()) - dz + 1.0;
      drawBoundingBoxEdges((float)minX, (float)minY, (float)minZ, (float)maxX, (float)maxY, (float)maxZ, colorX, colorY, colorZ);
   }

   private static void drawBoundingBoxEdges(
      float minX, float minY, float minZ, float maxX, float maxY, float maxZ, Color4f colorX, Color4f colorY, Color4f colorZ
   ) {
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      drawBoundingBoxLinesX(buffer, minX, minY, minZ, maxX, maxY, maxZ, colorX);
      drawBoundingBoxLinesY(buffer, minX, minY, minZ, maxX, maxY, maxZ, colorY);
      drawBoundingBoxLinesZ(buffer, minX, minY, minZ, maxX, maxY, maxZ, colorZ);

      try {
         MeshData meshData = buffer.buildOrThrow();
         BufferUploader.drawWithShader(meshData);
         meshData.close();
      } catch (Exception var13) {
      }
   }

   private static void drawBoundingBoxLinesX(BufferBuilder buffer, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, Color4f color) {
      buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
   }

   private static void drawBoundingBoxLinesY(BufferBuilder buffer, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, Color4f color) {
      buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
   }

   private static void drawBoundingBoxLinesZ(BufferBuilder buffer, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, Color4f color) {
      buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
   }

   public static void renderAreaSides(BlockPos pos1, BlockPos pos2, Color4f color, Matrix4f matrix4f, Minecraft mc) {
      RenderSystem.enableBlend();
      RenderSystem.disableCull();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      renderAreaSidesBatched(pos1, pos2, color, 0.002, buffer, mc);

      try {
         MeshData meshData = buffer.buildOrThrow();
         BufferUploader.drawWithShader(meshData);
         meshData.close();
      } catch (Exception var9) {
      }

      RenderSystem.enableCull();
      RenderSystem.disableBlend();
   }

   public static void renderAreaSidesBatched(BlockPos pos1, BlockPos pos2, Color4f color, double expand, BufferBuilder buffer, Minecraft mc) {
      Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
      double dx = cameraPos.x;
      double dy = cameraPos.y;
      double dz = cameraPos.z;
      double minX = Math.min(pos1.getX(), pos2.getX()) - dx - expand;
      double minY = Math.min(pos1.getY(), pos2.getY()) - dy - expand;
      double minZ = Math.min(pos1.getZ(), pos2.getZ()) - dz - expand;
      double maxX = Math.max(pos1.getX(), pos2.getX()) + 1 - dx + expand;
      double maxY = Math.max(pos1.getY(), pos2.getY()) + 1 - dy + expand;
      double maxZ = Math.max(pos1.getZ(), pos2.getZ()) + 1 - dz + expand;
      drawBoxAllSidesBatchedQuads((float)minX, (float)minY, (float)minZ, (float)maxX, (float)maxY, (float)maxZ, color, buffer);
   }

   public static void renderAreaOutlineNoCorners(BlockPos pos1, BlockPos pos2, float lineWidth, Color4f colorX, Color4f colorY, Color4f colorZ, Minecraft mc) {
      int xMin = Math.min(pos1.getX(), pos2.getX());
      int yMin = Math.min(pos1.getY(), pos2.getY());
      int zMin = Math.min(pos1.getZ(), pos2.getZ());
      int xMax = Math.max(pos1.getX(), pos2.getX());
      int yMax = Math.max(pos1.getY(), pos2.getY());
      int zMax = Math.max(pos1.getZ(), pos2.getZ());
      double expand = 0.001;
      Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
      double dx = cameraPos.x;
      double dy = cameraPos.y;
      double dz = cameraPos.z;
      float dxMin = (float)(-dx - 0.001);
      float dyMin = (float)(-dy - 0.001);
      float dzMin = (float)(-dz - 0.001);
      float dxMax = (float)(-dx + 0.001);
      float dyMax = (float)(-dy + 0.001);
      float dzMax = (float)(-dz + 0.001);
      float minX = xMin + dxMin;
      float minY = yMin + dyMin;
      float minZ = zMin + dzMin;
      float maxX = xMax + dxMax;
      float maxY = yMax + dyMax;
      float maxZ = zMax + dzMax;
      RenderSystem.lineWidth(lineWidth);
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      int start = (pos1.getX() != xMin || pos1.getY() != yMin || pos1.getZ() != zMin) && (pos2.getX() != xMin || pos2.getY() != yMin || pos2.getZ() != zMin)
         ? xMin
         : xMin + 1;
      int end = (pos1.getX() != xMax || pos1.getY() != yMin || pos1.getZ() != zMin) && (pos2.getX() != xMax || pos2.getY() != yMin || pos2.getZ() != zMin)
         ? xMax + 1
         : xMax;
      if (end > start) {
         buffer.addVertex(start + dxMin, minY, minZ).setColor(colorX.r, colorX.g, colorX.b, colorX.a);
         buffer.addVertex(end + dxMax, minY, minZ).setColor(colorX.r, colorX.g, colorX.b, colorX.a);
      }

      start = (pos1.getX() != xMin || pos1.getY() != yMax || pos1.getZ() != zMin) && (pos2.getX() != xMin || pos2.getY() != yMax || pos2.getZ() != zMin)
         ? xMin
         : xMin + 1;
      end = (pos1.getX() != xMax || pos1.getY() != yMax || pos1.getZ() != zMin) && (pos2.getX() != xMax || pos2.getY() != yMax || pos2.getZ() != zMin)
         ? xMax + 1
         : xMax;
      if (end > start) {
         buffer.addVertex(start + dxMin, maxY + 1.0F, minZ).setColor(colorX.r, colorX.g, colorX.b, colorX.a);
         buffer.addVertex(end + dxMax, maxY + 1.0F, minZ).setColor(colorX.r, colorX.g, colorX.b, colorX.a);
      }

      start = (pos1.getX() != xMin || pos1.getY() != yMin || pos1.getZ() != zMax) && (pos2.getX() != xMin || pos2.getY() != yMin || pos2.getZ() != zMax)
         ? xMin
         : xMin + 1;
      end = (pos1.getX() != xMax || pos1.getY() != yMin || pos1.getZ() != zMax) && (pos2.getX() != xMax || pos2.getY() != yMin || pos2.getZ() != zMax)
         ? xMax + 1
         : xMax;
      if (end > start) {
         buffer.addVertex(start + dxMin, minY, maxZ + 1.0F).setColor(colorX.r, colorX.g, colorX.b, colorX.a);
         buffer.addVertex(end + dxMax, minY, maxZ + 1.0F).setColor(colorX.r, colorX.g, colorX.b, colorX.a);
      }

      start = (pos1.getX() != xMin || pos1.getY() != yMax || pos1.getZ() != zMax) && (pos2.getX() != xMin || pos2.getY() != yMax || pos2.getZ() != zMax)
         ? xMin
         : xMin + 1;
      end = (pos1.getX() != xMax || pos1.getY() != yMax || pos1.getZ() != zMax) && (pos2.getX() != xMax || pos2.getY() != yMax || pos2.getZ() != zMax)
         ? xMax + 1
         : xMax;
      if (end > start) {
         buffer.addVertex(start + dxMin, maxY + 1.0F, maxZ + 1.0F).setColor(colorX.r, colorX.g, colorX.b, colorX.a);
         buffer.addVertex(end + dxMax, maxY + 1.0F, maxZ + 1.0F).setColor(colorX.r, colorX.g, colorX.b, colorX.a);
      }

      start = (pos1.getX() != xMin || pos1.getY() != yMin || pos1.getZ() != zMin) && (pos2.getX() != xMin || pos2.getY() != yMin || pos2.getZ() != zMin)
         ? yMin
         : yMin + 1;
      end = (pos1.getX() != xMin || pos1.getY() != yMax || pos1.getZ() != zMin) && (pos2.getX() != xMin || pos2.getY() != yMax || pos2.getZ() != zMin)
         ? yMax + 1
         : yMax;
      if (end > start) {
         buffer.addVertex(minX, start + dyMin, minZ).setColor(colorY.r, colorY.g, colorY.b, colorY.a);
         buffer.addVertex(minX, end + dyMax, minZ).setColor(colorY.r, colorY.g, colorY.b, colorY.a);
      }

      start = (pos1.getX() != xMax || pos1.getY() != yMin || pos1.getZ() != zMin) && (pos2.getX() != xMax || pos2.getY() != yMin || pos2.getZ() != zMin)
         ? yMin
         : yMin + 1;
      end = (pos1.getX() != xMax || pos1.getY() != yMax || pos1.getZ() != zMin) && (pos2.getX() != xMax || pos2.getY() != yMax || pos2.getZ() != zMin)
         ? yMax + 1
         : yMax;
      if (end > start) {
         buffer.addVertex(maxX + 1.0F, start + dyMin, minZ).setColor(colorY.r, colorY.g, colorY.b, colorY.a);
         buffer.addVertex(maxX + 1.0F, end + dyMax, minZ).setColor(colorY.r, colorY.g, colorY.b, colorY.a);
      }

      start = (pos1.getX() != xMin || pos1.getY() != yMin || pos1.getZ() != zMax) && (pos2.getX() != xMin || pos2.getY() != yMin || pos2.getZ() != zMax)
         ? yMin
         : yMin + 1;
      end = (pos1.getX() != xMin || pos1.getY() != yMax || pos1.getZ() != zMax) && (pos2.getX() != xMin || pos2.getY() != yMax || pos2.getZ() != zMax)
         ? yMax + 1
         : yMax;
      if (end > start) {
         buffer.addVertex(minX, start + dyMin, maxZ + 1.0F).setColor(colorY.r, colorY.g, colorY.b, colorY.a);
         buffer.addVertex(minX, end + dyMax, maxZ + 1.0F).setColor(colorY.r, colorY.g, colorY.b, colorY.a);
      }

      start = (pos1.getX() != xMax || pos1.getY() != yMin || pos1.getZ() != zMax) && (pos2.getX() != xMax || pos2.getY() != yMin || pos2.getZ() != zMax)
         ? yMin
         : yMin + 1;
      end = (pos1.getX() != xMax || pos1.getY() != yMax || pos1.getZ() != zMax) && (pos2.getX() != xMax || pos2.getY() != yMax || pos2.getZ() != zMax)
         ? yMax + 1
         : yMax;
      if (end > start) {
         buffer.addVertex(maxX + 1.0F, start + dyMin, maxZ + 1.0F).setColor(colorY.r, colorY.g, colorY.b, colorY.a);
         buffer.addVertex(maxX + 1.0F, end + dyMax, maxZ + 1.0F).setColor(colorY.r, colorY.g, colorY.b, colorY.a);
      }

      start = (pos1.getX() != xMin || pos1.getY() != yMin || pos1.getZ() != zMin) && (pos2.getX() != xMin || pos2.getY() != yMin || pos2.getZ() != zMin)
         ? zMin
         : zMin + 1;
      end = (pos1.getX() != xMin || pos1.getY() != yMin || pos1.getZ() != zMax) && (pos2.getX() != xMin || pos2.getY() != yMin || pos2.getZ() != zMax)
         ? zMax + 1
         : zMax;
      if (end > start) {
         buffer.addVertex(minX, minY, start + dzMin).setColor(colorZ.r, colorZ.g, colorZ.b, colorZ.a);
         buffer.addVertex(minX, minY, end + dzMax).setColor(colorZ.r, colorZ.g, colorZ.b, colorZ.a);
      }

      start = (pos1.getX() != xMax || pos1.getY() != yMin || pos1.getZ() != zMin) && (pos2.getX() != xMax || pos2.getY() != yMin || pos2.getZ() != zMin)
         ? zMin
         : zMin + 1;
      end = (pos1.getX() != xMax || pos1.getY() != yMin || pos1.getZ() != zMax) && (pos2.getX() != xMax || pos2.getY() != yMin || pos2.getZ() != zMax)
         ? zMax + 1
         : zMax;
      if (end > start) {
         buffer.addVertex(maxX + 1.0F, minY, start + dzMin).setColor(colorZ.r, colorZ.g, colorZ.b, colorZ.a);
         buffer.addVertex(maxX + 1.0F, minY, end + dzMax).setColor(colorZ.r, colorZ.g, colorZ.b, colorZ.a);
      }

      start = (pos1.getX() != xMin || pos1.getY() != yMax || pos1.getZ() != zMin) && (pos2.getX() != xMin || pos2.getY() != yMax || pos2.getZ() != zMin)
         ? zMin
         : zMin + 1;
      end = (pos1.getX() != xMin || pos1.getY() != yMax || pos1.getZ() != zMax) && (pos2.getX() != xMin || pos2.getY() != yMax || pos2.getZ() != zMax)
         ? zMax + 1
         : zMax;
      if (end > start) {
         buffer.addVertex(minX, maxY + 1.0F, start + dzMin).setColor(colorZ.r, colorZ.g, colorZ.b, colorZ.a);
         buffer.addVertex(minX, maxY + 1.0F, end + dzMax).setColor(colorZ.r, colorZ.g, colorZ.b, colorZ.a);
      }

      start = (pos1.getX() != xMax || pos1.getY() != yMax || pos1.getZ() != zMin) && (pos2.getX() != xMax || pos2.getY() != yMax || pos2.getZ() != zMin)
         ? zMin
         : zMin + 1;
      end = (pos1.getX() != xMax || pos1.getY() != yMax || pos1.getZ() != zMax) && (pos2.getX() != xMax || pos2.getY() != yMax || pos2.getZ() != zMax)
         ? zMax + 1
         : zMax;
      if (end > start) {
         buffer.addVertex(maxX + 1.0F, maxY + 1.0F, start + dzMin).setColor(colorZ.r, colorZ.g, colorZ.b, colorZ.a);
         buffer.addVertex(maxX + 1.0F, maxY + 1.0F, end + dzMax).setColor(colorZ.r, colorZ.g, colorZ.b, colorZ.a);
      }

      try {
         MeshData meshData = buffer.buildOrThrow();
         BufferUploader.drawWithShader(meshData);
         meshData.close();
      } catch (Exception var40) {
      }
   }
}

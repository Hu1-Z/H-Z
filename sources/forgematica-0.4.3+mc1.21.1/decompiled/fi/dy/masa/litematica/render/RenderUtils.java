package fi.dy.masa.litematica.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.util.BlockInfoAlignment;
import fi.dy.masa.litematica.util.InventoryUtils;
import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.render.InventoryOverlay;
import fi.dy.masa.malilib.render.InventoryOverlay.Context;
import fi.dy.masa.malilib.render.InventoryOverlay.InventoryProperties;
import fi.dy.masa.malilib.render.InventoryOverlay.InventoryRenderType;
import fi.dy.masa.malilib.util.Color4f;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.PositionUtils;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.game.BlockUtils;
import fi.dy.masa.malilib.util.nbt.NbtBlockUtils;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class RenderUtils {
   private static final SingleThreadedRandomSource RAND = new SingleThreadedRandomSource(0L);

   public static int getMaxStringRenderLength(List<String> list) {
      int length = 0;

      for (String str : list) {
         length = Math.max(length, StringUtils.getStringWidth(str));
      }

      return length;
   }

   static void startDrawingLines() {
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      RenderSystem.applyModelViewMatrix();
   }

   public static void renderBlockOutline(BlockPos pos, float expand, float lineWidth, Color4f color, Minecraft mc) {
      RenderSystem.lineWidth(lineWidth);
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      startDrawingLines();
      drawBlockBoundingBoxOutlinesBatchedLines(pos, color, expand, buffer, mc);

      try {
         MeshData meshData = buffer.buildOrThrow();
         BufferUploader.drawWithShader(meshData);
         meshData.close();
      } catch (Exception e) {
         Litematica.LOGGER.error("renderBlockOutline: Failed to draw Area Selection box (Error: {})", e.getLocalizedMessage());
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
      fi.dy.masa.malilib.render.RenderUtils.drawBoxAllEdgesBatchedLines(minX, minY, minZ, maxX, maxY, maxZ, color, buffer);
   }

   public static void drawBlockBoundingBoxOutlinesBatchedLines(BlockPos pos, BlockPos relPos, Color4f color, double expand, BufferBuilder buffer) {
      Vec3 cameraPos = relPos.getCenter();
      double dx = cameraPos.x;
      double dy = cameraPos.y;
      double dz = cameraPos.z;
      float minX = (float)(pos.getX() - dx - expand);
      float minY = (float)(pos.getY() - dy - expand);
      float minZ = (float)(pos.getZ() - dz - expand);
      float maxX = (float)(pos.getX() - dx + expand + 1.0);
      float maxY = (float)(pos.getY() - dy + expand + 1.0);
      float maxZ = (float)(pos.getZ() - dz + expand + 1.0);
      fi.dy.masa.malilib.render.RenderUtils.drawBoxAllEdgesBatchedLines(minX, minY, minZ, maxX, maxY, maxZ, color, buffer);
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
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      startDrawingLines();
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
      } catch (Exception e) {
         Litematica.LOGGER.error("renderBlockOutlineOverlapping: Failed to draw Area Selection box (Error: {})", e.getLocalizedMessage());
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
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      startDrawingLines();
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
      fi.dy.masa.malilib.render.RenderUtils.drawBoxAllSidesBatchedQuads(
         (float)minX, (float)minY, (float)minZ, (float)maxX, (float)maxY, (float)maxZ, color, buffer
      );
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
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      startDrawingLines();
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

   public static void drawBlockModelOutlinesBatched(BakedModel model, BlockState state, BlockPos pos, Color4f color, double expand, BufferBuilder buffer) {
      for (Direction side : PositionUtils.ALL_DIRECTIONS) {
         renderModelQuadOutlines(model, state, pos, side, color, expand, buffer);
      }

      renderModelQuadOutlines(model, state, pos, null, color, expand, buffer);
   }

   public static void renderModelQuadOutlines(
      BakedModel model, BlockState state, BlockPos pos, Direction side, Color4f color, double expand, BufferBuilder buffer
   ) {
      try {
         renderModelQuadOutlines(pos, buffer, color, model.getQuads(state, side, RAND));
      } catch (Exception var9) {
      }
   }

   public static void renderModelQuadOutlines(BlockPos pos, BufferBuilder buffer, Color4f color, List<BakedQuad> quads) {
      int size = quads.size();

      for (int i = 0; i < size; i++) {
         renderQuadOutlinesBatched(pos, buffer, color, quads.get(i).getVertices());
      }
   }

   public static void renderQuadOutlinesBatched(BlockPos pos, BufferBuilder buffer, Color4f color, int[] vertexData) {
      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();
      int vertexSize = vertexData.length / 4;
      float[] fx = new float[4];
      float[] fy = new float[4];
      float[] fz = new float[4];

      for (int index = 0; index < 4; index++) {
         fx[index] = x + Float.intBitsToFloat(vertexData[index * vertexSize]);
         fy[index] = y + Float.intBitsToFloat(vertexData[index * vertexSize + 1]);
         fz[index] = z + Float.intBitsToFloat(vertexData[index * vertexSize + 2]);
      }

      buffer.addVertex(fx[0], fy[0], fz[0]).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(fx[1], fy[1], fz[1]).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(fx[1], fy[1], fz[1]).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(fx[2], fy[2], fz[2]).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(fx[2], fy[2], fz[2]).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(fx[3], fy[3], fz[3]).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(fx[3], fy[3], fz[3]).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex(fx[0], fy[0], fz[0]).setColor(color.r, color.g, color.b, color.a);
   }

   public static boolean stateModelHasQuads(BlockState state, RandomSource rand) {
      return modelHasQuads(Objects.requireNonNull(Minecraft.getInstance().getBlockRenderer().getBlockModel(state)), state, rand);
   }

   public static boolean modelHasQuads(@Nullable BakedModel model, BlockState state, RandomSource rand) {
      if (model == null) {
         return false;
      }

      int totalSize = 0;

      for (Direction face : PositionUtils.ALL_DIRECTIONS) {
         totalSize += model.getQuads(state, face, rand).size();
      }

      totalSize += model.getQuads(state, null, rand).size();
      return totalSize > 0;
   }

   public static boolean hasQuadsForModel(BakedModel model, BlockState state, @Nullable Direction side, RandomSource rand) {
      return !model.getQuads(state, side, rand).isEmpty();
   }

   public static void drawBlockModelQuadOverlayBatched(BakedModel model, BlockState state, BlockPos pos, Color4f color, double expand, BufferBuilder buffer) {
      for (Direction side : PositionUtils.ALL_DIRECTIONS) {
         drawBlockModelQuadOverlayBatched(model, state, pos, side, color, expand, buffer);
      }

      drawBlockModelQuadOverlayBatched(model, state, pos, null, color, expand, buffer);
   }

   public static void drawBlockModelQuadOverlayBatched(
      BakedModel model, BlockState state, BlockPos pos, Direction side, Color4f color, double expand, BufferBuilder buffer
   ) {
      try {
         renderModelQuadOverlayBatched(pos, buffer, color, model.getQuads(state, side, RAND));
      } catch (Exception var9) {
      }
   }

   private static void renderModelQuadOverlayBatched(BlockPos pos, BufferBuilder buffer, Color4f color, List<BakedQuad> quads) {
      for (BakedQuad quad : quads) {
         renderModelQuadOverlayBatched(pos, buffer, color, quad.getVertices());
      }
   }

   private static void renderModelQuadOverlayBatched(BlockPos pos, BufferBuilder buffer, Color4f color, int[] vertexData) {
      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();
      int vertexSize = vertexData.length / 4;

      for (int index = 0; index < 4; index++) {
         float fx = x + Float.intBitsToFloat(vertexData[index * vertexSize]);
         float fy = y + Float.intBitsToFloat(vertexData[index * vertexSize + 1]);
         float fz = z + Float.intBitsToFloat(vertexData[index * vertexSize + 2]);
         buffer.addVertex(fx, fy, fz).setColor(color.r, color.g, color.b, color.a);
      }
   }

   public static void drawBlockBoxSideBatchedQuads(BlockPos pos, Direction side, Color4f color, double expand, BufferBuilder buffer) {
      float minX = (float)(pos.getX() - expand);
      float minY = (float)(pos.getY() - expand);
      float minZ = (float)(pos.getZ() - expand);
      float maxX = (float)(pos.getX() + expand + 1.0);
      float maxY = (float)(pos.getY() + expand + 1.0);
      float maxZ = (float)(pos.getZ() + expand + 1.0);
      switch (side) {
         case DOWN:
            buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
            break;
         case UP:
            buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
            break;
         case NORTH:
            buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
            break;
         case SOUTH:
            buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
            break;
         case WEST:
            buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
            break;
         case EAST:
            buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a);
            buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a);
      }
   }

   public static void drawBlockBoxEdgeBatchedLines(BlockPos pos, Axis axis, int cornerIndex, Color4f color, BufferBuilder buffer) {
      Vec3i offset = fi.dy.masa.litematica.util.PositionUtils.getEdgeNeighborOffsets(axis, cornerIndex)[cornerIndex];
      double minX = pos.getX() + offset.getX();
      double minY = pos.getY() + offset.getY();
      double minZ = pos.getZ() + offset.getZ();
      double maxX = pos.getX() + offset.getX() + (axis == Axis.X ? 1 : 0);
      double maxY = pos.getY() + offset.getY() + (axis == Axis.Y ? 1 : 0);
      double maxZ = pos.getZ() + offset.getZ() + (axis == Axis.Z ? 1 : 0);
      buffer.addVertex((float)minX, (float)minY, (float)minZ).setColor(color.r, color.g, color.b, color.a);
      buffer.addVertex((float)maxX, (float)maxY, (float)maxZ).setColor(color.r, color.g, color.b, color.a);
   }

   public static int renderInventoryOverlays(
      BlockInfoAlignment align, int offY, Level worldSchematic, Level worldClient, BlockPos pos, Minecraft mc, GuiGraphics drawContext
   ) {
      int heightSch = renderInventoryOverlay(align, LeftRight.LEFT, offY, worldSchematic, pos, mc, drawContext);
      int heightCli = renderInventoryOverlay(align, LeftRight.RIGHT, offY, worldClient, pos, mc, drawContext);
      return Math.max(heightSch, heightCli);
   }

   public static int renderInventoryOverlay(
      BlockInfoAlignment align, LeftRight side, int offY, Level world, BlockPos pos, Minecraft mc, GuiGraphics drawContext
   ) {
      Context ctx = InventoryUtils.getTargetInventory(world, pos);
      if (ctx != null && ctx.inv() != null) {
         InventoryProperties props = InventoryOverlay.getInventoryPropsTemp(ctx.type(), ctx.inv().getContainerSize());
         if (ctx.type() != InventoryRenderType.CRAFTER) {
            return renderInventoryOverlay(align, side, offY, ctx.inv(), ctx.type(), props, mc, drawContext);
         }

         Set<Integer> disabledSlots = new HashSet<>();
         if (ctx.nbt() != null && !ctx.nbt().isEmpty()) {
            disabledSlots = NbtBlockUtils.getDisabledSlotsFromNbt(ctx.nbt());
         } else if (ctx.be() instanceof CrafterBlockEntity cbe) {
            disabledSlots = BlockUtils.getDisabledSlots(cbe);
         }

         return renderInventoryOverlay(align, side, offY, ctx.inv(), ctx.type(), props, disabledSlots, mc, drawContext);
      } else {
         return 0;
      }
   }

   public static int renderInventoryOverlay(
      BlockInfoAlignment align,
      LeftRight side,
      int offY,
      Container inv,
      InventoryRenderType type,
      InventoryProperties props,
      Minecraft mc,
      GuiGraphics drawContext
   ) {
      return renderInventoryOverlay(align, side, offY, inv, type, props, Set.of(), mc, drawContext);
   }

   public static int renderInventoryOverlay(
      BlockInfoAlignment align,
      LeftRight side,
      int offY,
      Container inv,
      InventoryRenderType type,
      InventoryProperties props,
      Set<Integer> disabledSlots,
      Minecraft mc,
      GuiGraphics drawContext
   ) {
      int xInv = 0;
      int yInv = 0;
      switch (align) {
         case CENTER:
            xInv = GuiUtils.getScaledWindowWidth() / 2 - props.width / 2;
            yInv = GuiUtils.getScaledWindowHeight() / 2 - props.height - offY;
            break;
         case TOP_CENTER:
            xInv = GuiUtils.getScaledWindowWidth() / 2 - props.width / 2;
            yInv = offY;
      }

      if (side == LeftRight.LEFT) {
         xInv -= props.width / 2 + 4;
      } else if (side == LeftRight.RIGHT) {
         xInv += props.width / 2 + 4;
      }

      fi.dy.masa.malilib.render.RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      InventoryOverlay.renderInventoryBackground(type, xInv, yInv, props.slotsPerRow, props.totalSlots, mc);
      InventoryOverlay.renderInventoryStacks(
         type, inv, xInv + props.slotOffsetX, yInv + props.slotOffsetY, props.slotsPerRow, 0, inv.getContainerSize(), disabledSlots, mc, drawContext
      );
      return props.height;
   }

   public static void drawBlockBoundingBoxOutlinesBatchedDebugLines(BlockPos pos, Color4f color, double expand, BufferBuilder buffer) {
      drawBoxAllEdgesBatchedDebugLines(pos, Vec3.ZERO, color, expand, buffer);
   }

   public static void drawBoxAllEdgesBatchedDebugLines(BlockPos pos, Vec3 cameraPos, Color4f color, double expand, BufferBuilder buffer) {
      float minX = (float)(pos.getX() - expand - cameraPos.x);
      float minY = (float)(pos.getY() - expand - cameraPos.y);
      float minZ = (float)(pos.getZ() - expand - cameraPos.z);
      float maxX = (float)(pos.getX() + expand - cameraPos.x + 1.0);
      float maxY = (float)(pos.getY() + expand - cameraPos.y + 1.0);
      float maxZ = (float)(pos.getZ() + expand - cameraPos.z + 1.0);
      drawBoxAllEdgesBatchedDebugLines(minX, minY, minZ, maxX, maxY, maxZ, color, buffer);
   }

   public static void drawBoxAllEdgesBatchedDebugLines(
      float minX, float minY, float minZ, float maxX, float maxY, float maxZ, Color4f color, BufferBuilder buffer
   ) {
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
}

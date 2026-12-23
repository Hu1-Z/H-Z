package com.moulberry.axiom.render;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.BiomeDataManager;
import com.moulberry.axiom.core_rendering.AxiomBufferUsage;
import com.moulberry.axiom.core_rendering.AxiomDraw;
import com.moulberry.axiom.core_rendering.AxiomDrawBuffer;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.tools.biome_painter.BiomePainterTool;
import com.moulberry.axiom.utils.ARGB32;
import com.moulberry.axiom.utils.AxiomVertexFormats;
import com.moulberry.axiom.utils.FramebufferUtils;
import com.moulberry.axiom.utils.RenderHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1923;
import net.minecraft.class_1959;
import net.minecraft.class_276;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_287;
import net.minecraft.class_291;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_6880;
import net.minecraft.class_7522;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_6880.class_6883;
import org.joml.Matrix4f;

public enum BiomeOverlayRenderer {
   INSTANCE;

   private final Long2ObjectMap<BiomeOverlayRenderer.ChunkData> chunkDataMap = new Long2ObjectOpenHashMap();
   private LongSet tickDirtyChunkSet = new LongOpenHashSet();
   private LongSet forgetChunkSet = new LongOpenHashSet();
   private boolean clearChunkData = false;
   private class_276 renderTarget;

   public void render(AxiomWorldRenderContext rc) {
      if (this.clearChunkData) {
         this.clearChunkData = false;
         this.chunkDataMap.values().forEach(BiomeOverlayRenderer.ChunkData::close);
         this.chunkDataMap.clear();
      }

      class_638 level = class_310.method_1551().field_1687;
      if (level != null) {
         boolean biomeToolActive = false;
         if (EditorUI.isActive() && ToolManager.isToolActive() && ToolManager.getCurrentTool() instanceof BiomePainterTool biomePainterTool) {
            biomeToolActive = biomePainterTool.shouldRenderBiomeOverlay();
         }

         boolean setBiomeWindowIsActive = EditorUI.isActive() && EditorWindowType.SET_BIOME.isOpenAndActive();
         if (Axiom.configuration.visuals.showBiomes || setBiomeWindowIsActive || biomeToolActive) {
            this.uploadDirty();
            float offsetY = level.method_31607();
            int mainWidth = RenderHelper.getMainRenderTarget().field_1482;
            int mainHeight = RenderHelper.getMainRenderTarget().field_1481;
            this.renderTarget = FramebufferUtils.resizeOrCreateFramebuffer(this.renderTarget, mainWidth, mainHeight);
            FramebufferUtils.clear(this.renderTarget, 0);
            FramebufferUtils.copyDepth(RenderHelper.getMainRenderTarget(), this.renderTarget);
            List<AxiomDraw> axiomDraws = new ArrayList<>();
            Matrix4f modelViewMatrix = rc.poseStack().method_23760().method_23761();
            ObjectIterator var10 = this.chunkDataMap.values().iterator();

            while (var10.hasNext()) {
               BiomeOverlayRenderer.ChunkData chunkData = (BiomeOverlayRenderer.ChunkData)var10.next();
               Matrix4f translated = new Matrix4f(modelViewMatrix);
               translated.translate((float)(chunkData.offsetX - rc.x()), (float)(offsetY - rc.y()), (float)(chunkData.offsetZ - rc.z()));
               axiomDraws.add(new AxiomDraw(chunkData.vertexBuffer, translated, null, null));
            }

            AxiomRenderer.renderPipeline(AxiomRenderPipelines.BIOME_OVERLAY_PIPELINE, this.renderTarget, axiomDraws);
            FramebufferUtils.blitToMainBlend(this.renderTarget);
         }
      }
   }

   public void uploadDirty() {
      class_638 level = class_310.method_1551().field_1687;
      if (level != null) {
         if (!this.forgetChunkSet.isEmpty()) {
            LongSet forgetChunkSet = this.forgetChunkSet;
            LongIterator longIterator = forgetChunkSet.longIterator();

            while (longIterator.hasNext()) {
               long pos = longIterator.nextLong();
               BiomeOverlayRenderer.ChunkData data = (BiomeOverlayRenderer.ChunkData)this.chunkDataMap.remove(pos);
               if (data != null) {
                  data.close();
               }
            }

            this.forgetChunkSet = new LongOpenHashSet();
         }

         if (!this.tickDirtyChunkSet.isEmpty()) {
            LongSet dirtyChunkSet = this.tickDirtyChunkSet;
            this.tickDirtyChunkSet = new LongOpenHashSet();
            BiomeDataManager biomeDataManager = BiomeDataManager.get();
            LongIterator longIterator = dirtyChunkSet.longIterator();

            while (longIterator.hasNext()) {
               long pos = longIterator.nextLong();
               int chunkX = class_1923.method_8325(pos);
               int chunkZ = class_1923.method_8332(pos);
               class_2818 chunk = (class_2818)level.method_8402(chunkX, chunkZ, class_2806.field_12803, false);
               if (chunk != null) {
                  BiomeOverlayRenderer.ChunkData chunkData = (BiomeOverlayRenderer.ChunkData)this.chunkDataMap.get(pos);
                  if (chunkData == null) {
                     chunkData = new BiomeOverlayRenderer.ChunkData(chunkX * 16, chunkZ * 16);
                     this.chunkDataMap.put(pos, chunkData);
                  }

                  if (chunkData.vertexBuffer == null) {
                     chunkData.vertexBuffer = new AxiomDrawBuffer(AxiomBufferUsage.STATIC_WRITE);
                  }

                  VertexConsumerProvider provider = VertexConsumerProvider.shared();
                  renderChunk(biomeDataManager, level, chunk, chunkX, chunkZ, provider);
                  chunkData.vertexBuffer.upload(provider.build());
               }
            }

            class_291.method_1354();
         }
      }
   }

   private static void renderChunk(
      BiomeDataManager biomeDataManager, class_638 level, class_2818 chunk, int chunkX, int chunkZ, VertexConsumerProvider provider
   ) {
      class_287 bufferBuilder = provider.begin(class_5596.field_27382, AxiomVertexFormats.BORDER_VERTEX_FORMAT);
      int alpha = 160;
      int minSection = chunk.method_32891();
      int maxSection = chunk.method_31597() - 1;
      class_2818 northChunk = (class_2818)level.method_8402(chunkX, chunkZ - 1, class_2806.field_12803, false);
      class_2818 westChunk = (class_2818)level.method_8402(chunkX - 1, chunkZ, class_2806.field_12803, false);
      class_7522<class_6880<class_1959>> aboveSection = chunk.method_38259(0).method_38294();

      for (int sectionY = minSection; sectionY <= maxSection; sectionY++) {
         class_7522<class_6880<class_1959>> section = aboveSection;
         aboveSection = sectionY == maxSection ? null : chunk.method_38259(sectionY - minSection + 1).method_38294();
         class_7522<class_6880<class_1959>> northSection = northChunk == null ? null : northChunk.method_38259(sectionY - minSection).method_38294();
         class_7522<class_6880<class_1959>> westSection = westChunk == null ? null : westChunk.method_38259(sectionY - minSection).method_38294();
         int offsetY = (sectionY - minSection) * 16;

         for (int x = 0; x < 16; x += 4) {
            for (int y = 0; y < 16; y += 4) {
               for (int z = 0; z < 16; z += 4) {
                  int bx = x >> 2;
                  int by = y >> 2;
                  int bz = z >> 2;
                  class_6883<class_1959> biome = (class_6883<class_1959>)section.method_12321(bx, by, bz);
                  int argb = biomeDataManager.getData(biome.method_40237()).colour();
                  int red = ARGB32.red(argb);
                  int green = ARGB32.green(argb);
                  int blue = ARGB32.blue(argb);
                  class_6883<class_1959> aboveBiome;
                  if (by == 3) {
                     aboveBiome = aboveSection == null ? null : (class_6883)aboveSection.method_12321(bx, 0, bz);
                  } else {
                     aboveBiome = (class_6883<class_1959>)section.method_12321(bx, by + 1, bz);
                  }

                  if (biome != aboveBiome) {
                     bufferBuilder.method_22912(x, offsetY + y + 4, z).method_1336(red, green, blue, alpha).method_22921(0, 0);
                     bufferBuilder.method_22912(x, offsetY + y + 4, z + 4).method_1336(red, green, blue, alpha).method_22921(0, 1);
                     bufferBuilder.method_22912(x + 4, offsetY + y + 4, z + 4).method_1336(red, green, blue, alpha).method_22921(1, 1);
                     bufferBuilder.method_22912(x + 4, offsetY + y + 4, z).method_1336(red, green, blue, alpha).method_22921(1, 0);
                     if (aboveBiome != null) {
                        int invArgb = biomeDataManager.getData(aboveBiome.method_40237()).colour();
                        int invRed = ARGB32.red(invArgb);
                        int invGreen = ARGB32.green(invArgb);
                        int invBlue = ARGB32.blue(invArgb);
                        bufferBuilder.method_22912(x + 4, offsetY + y + 4, z).method_1336(invRed, invGreen, invBlue, alpha).method_22921(1, 0);
                        bufferBuilder.method_22912(x + 4, offsetY + y + 4, z + 4).method_1336(invRed, invGreen, invBlue, alpha).method_22921(1, 1);
                        bufferBuilder.method_22912(x, offsetY + y + 4, z + 4).method_1336(invRed, invGreen, invBlue, alpha).method_22921(0, 1);
                        bufferBuilder.method_22912(x, offsetY + y + 4, z).method_1336(invRed, invGreen, invBlue, alpha).method_22921(0, 0);
                     }
                  }

                  class_6883<class_1959> northBiome;
                  if (bz == 0) {
                     northBiome = northSection == null ? null : (class_6883)northSection.method_12321(bx, by, 3);
                  } else {
                     northBiome = (class_6883<class_1959>)section.method_12321(bx, by, bz - 1);
                  }

                  if (northBiome != null && biome != northBiome) {
                     bufferBuilder.method_22912(x, offsetY + y + 4, z).method_1336(red, green, blue, alpha).method_22921(1, 0);
                     bufferBuilder.method_22912(x + 4, offsetY + y + 4, z).method_1336(red, green, blue, alpha).method_22921(1, 1);
                     bufferBuilder.method_22912(x + 4, offsetY + y, z).method_1336(red, green, blue, alpha).method_22921(0, 1);
                     bufferBuilder.method_22912(x, offsetY + y, z).method_1336(red, green, blue, alpha).method_22921(0, 0);
                     int invArgb = biomeDataManager.getData(northBiome.method_40237()).colour();
                     int invRed = ARGB32.red(invArgb);
                     int invGreen = ARGB32.green(invArgb);
                     int invBlue = ARGB32.blue(invArgb);
                     bufferBuilder.method_22912(x, offsetY + y, z).method_1336(invRed, invGreen, invBlue, alpha).method_22921(0, 0);
                     bufferBuilder.method_22912(x + 4, offsetY + y, z).method_1336(invRed, invGreen, invBlue, alpha).method_22921(0, 1);
                     bufferBuilder.method_22912(x + 4, offsetY + y + 4, z).method_1336(invRed, invGreen, invBlue, alpha).method_22921(1, 1);
                     bufferBuilder.method_22912(x, offsetY + y + 4, z).method_1336(invRed, invGreen, invBlue, alpha).method_22921(1, 0);
                  }

                  class_6883<class_1959> westBiome;
                  if (bx == 0) {
                     westBiome = westSection == null ? null : (class_6883)westSection.method_12321(3, by, bz);
                  } else {
                     westBiome = (class_6883<class_1959>)section.method_12321(bx - 1, by, bz);
                  }

                  if (westBiome != null && biome != westBiome) {
                     bufferBuilder.method_22912(x, offsetY + y, z).method_1336(red, green, blue, alpha).method_22921(0, 0);
                     bufferBuilder.method_22912(x, offsetY + y, z + 4).method_1336(red, green, blue, alpha).method_22921(0, 1);
                     bufferBuilder.method_22912(x, offsetY + y + 4, z + 4).method_1336(red, green, blue, alpha).method_22921(1, 1);
                     bufferBuilder.method_22912(x, offsetY + y + 4, z).method_1336(red, green, blue, alpha).method_22921(1, 0);
                     int invArgb = biomeDataManager.getData(westBiome.method_40237()).colour();
                     int invRed = ARGB32.red(invArgb);
                     int invGreen = ARGB32.green(invArgb);
                     int invBlue = ARGB32.blue(invArgb);
                     bufferBuilder.method_22912(x, offsetY + y + 4, z).method_1336(invRed, invGreen, invBlue, alpha).method_22921(1, 0);
                     bufferBuilder.method_22912(x, offsetY + y + 4, z + 4).method_1336(invRed, invGreen, invBlue, alpha).method_22921(1, 1);
                     bufferBuilder.method_22912(x, offsetY + y, z + 4).method_1336(invRed, invGreen, invBlue, alpha).method_22921(0, 1);
                     bufferBuilder.method_22912(x, offsetY + y, z).method_1336(invRed, invGreen, invBlue, alpha).method_22921(0, 0);
                  }

                  if (by == 0 && sectionY == minSection) {
                     bufferBuilder.method_22912(x + 4, offsetY + y, z).method_1336(red, green, blue, alpha).method_22921(1, 0);
                     bufferBuilder.method_22912(x + 4, offsetY + y, z + 4).method_1336(red, green, blue, alpha).method_22921(1, 1);
                     bufferBuilder.method_22912(x, offsetY + y, z + 4).method_1336(red, green, blue, alpha).method_22921(0, 1);
                     bufferBuilder.method_22912(x, offsetY + y, z).method_1336(red, green, blue, alpha).method_22921(0, 0);
                  }
               }
            }
         }
      }
   }

   public void clear() {
      this.tickDirtyChunkSet.clear();
      this.forgetChunkSet.clear();
      this.clearChunkData = true;
   }

   public void markDirty(int chunkX, int chunkZ) {
      long pos = class_1923.method_8331(chunkX, chunkZ);
      this.tickDirtyChunkSet.add(pos);
   }

   public void forgetChunk(int chunkX, int chunkZ) {
      long pos = class_1923.method_8331(chunkX, chunkZ);
      this.forgetChunkSet.add(pos);
      this.tickDirtyChunkSet.remove(pos);
   }

   private static class ChunkData {
      private AxiomDrawBuffer vertexBuffer = new AxiomDrawBuffer(AxiomBufferUsage.STATIC_WRITE);
      private final int offsetX;
      private final int offsetZ;

      public ChunkData(int offsetX, int offsetZ) {
         this.offsetX = offsetX;
         this.offsetZ = offsetZ;
      }

      public void close() {
         this.vertexBuffer.close();
         this.vertexBuffer = null;
      }
   }
}

package com.tacz.guns.client.renderer.scope;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.tacz.guns.GunMod;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.lwjgl.opengl.GL11;

@OnlyIn(Dist.CLIENT)
final class ScopeLensContour {
   private static final int MAX_SIZE = 512;
   private static final TextureTarget[] TARGETS = new TextureTarget[2];
   private static ShaderInstance maskShader;
   private static ShaderInstance seedShader;
   private static ShaderInstance distanceShader;

   private ScopeLensContour() {
   }

   static void registerShaders(RegisterShadersEvent event) {
      maskShader = null;
      seedShader = null;
      distanceShader = null;

      try {
         event.registerShader(
            new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("tacz", "scope_lens_mask"), DefaultVertexFormat.POSITION),
            instance -> maskShader = instance
         );
         event.registerShader(
            new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("tacz", "scope_lens_seed"), DefaultVertexFormat.POSITION),
            instance -> seedShader = instance
         );
         event.registerShader(
            new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("tacz", "scope_lens_distance"), DefaultVertexFormat.POSITION),
            instance -> distanceShader = instance
         );
      } catch (IOException exception) {
         GunMod.LOGGER.error("Could not load scope contour shaders; using elliptical lens edges", exception);
      }
   }

   static ScopeLensContour.Lookup prepare(TextureTarget ocular, int stencil, int screenWidth, int screenHeight, float minU, float minV, float maxU, float maxV) {
      if (maskShader != null && seedShader != null && distanceShader != null) {
         int x = (int)Math.max(0.0, Math.min(screenWidth, Math.floor((double)minU * screenWidth) - 2.0));
         int y = (int)Math.max(0.0, Math.min(screenHeight, Math.floor((double)minV * screenHeight) - 2.0));
         int right = (int)Math.max(0.0, Math.min(screenWidth, Math.ceil((double)maxU * screenWidth) + 2.0));
         int top = (int)Math.max(0.0, Math.min(screenHeight, Math.ceil((double)maxV * screenHeight) + 2.0));
         int width = right - x;
         int height = top - y;
         if (width > 0 && height > 0) {
            float scale = Math.min(1.0F, 512.0F / Math.max(width, height));
            int mapWidth = Math.min(512, Math.max(1, (int)Math.ceil(width * scale)));
            int mapHeight = Math.min(512, Math.max(1, (int)Math.ceil(height * scale)));
            RenderSystem.activeTexture(33984);

            for (int i = 0; i < TARGETS.length; i++) {
               if (TARGETS[i] == null) {
                  TARGETS[i] = new TextureTarget(512, 512, false, Minecraft.ON_OSX);
                  TARGETS[i].setFilterMode(9728);
               }
            }

            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableBlend();
            GL11.glDisable(3024);
            RenderSystem.disableCull();
            RenderSystem.colorMask(true, true, true, true);
            ocular.bindWrite(false);
            RenderSystem.viewport(0, 0, screenWidth, screenHeight);
            RenderSystem.enableScissor(x, y, width, height);
            RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
            RenderSystem.clear(16384, Minecraft.ON_OSX);
            GL11.glEnable(2960);
            RenderSystem.stencilOp(7680, 7680, 7680);
            RenderSystem.setShader(() -> maskShader);
            RenderSystem.stencilFunc(514, stencil, 255);
            drawQuad();
            RenderSystem.stencilFunc(514, ~stencil & 0xFF, 255);
            drawQuad();
            RenderSystem.disableScissor();
            GL11.glDisable(2960);
            TARGETS[0].bindWrite(false);
            RenderSystem.viewport(0, 0, mapWidth, mapHeight);
            RenderSystem.setShaderTexture(0, ocular.getColorTextureId());
            RenderSystem.setShader(() -> seedShader);
            seedShader.safeGetUniform("SourceSize").set(screenWidth, screenHeight);
            seedShader.safeGetUniform("MapSize").set(mapWidth, mapHeight);
            seedShader.safeGetUniform("MaskRect").set(x, y, width, height);
            drawQuad();
            int source = 0;

            for (int step = Integer.highestOneBit(Math.max(mapWidth, mapHeight) - 1); step > 0; step >>= 1) {
               flood(source, 1 - source, mapWidth, mapHeight, width, height, step);
               source = 1 - source;
            }

            flood(source, 1 - source, mapWidth, mapHeight, width, height, 1);
            source = 1 - source;
            return new ScopeLensContour.Lookup(TARGETS[source].getColorTextureId(), x, y, width, height, mapWidth, mapHeight);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static void flood(int source, int destination, int width, int height, int pixelWidth, int pixelHeight, int step) {
      TARGETS[destination].bindWrite(false);
      RenderSystem.viewport(0, 0, width, height);
      RenderSystem.setShaderTexture(0, TARGETS[source].getColorTextureId());
      RenderSystem.setShader(() -> distanceShader);
      distanceShader.safeGetUniform("MapSize").set(width, height);
      distanceShader.safeGetUniform("PixelScale").set((float)pixelWidth / width, (float)pixelHeight / height);
      distanceShader.safeGetUniform("JumpStep").set(step);
      drawQuad();
   }

   private static void drawQuad() {
      BufferBuilder builder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION);
      builder.addVertex(-1.0F, -1.0F, 0.0F);
      builder.addVertex(1.0F, -1.0F, 0.0F);
      builder.addVertex(1.0F, 1.0F, 0.0F);
      builder.addVertex(-1.0F, 1.0F, 0.0F);
      BufferUploader.drawWithShader(builder.buildOrThrow());
   }

   static void close() {
      for (int i = 0; i < TARGETS.length; i++) {
         if (TARGETS[i] != null) {
            TARGETS[i].destroyBuffers();
         }

         TARGETS[i] = null;
      }
   }

   record Lookup(int texture, int x, int y, int width, int height, int mapWidth, int mapHeight) {
   }
}

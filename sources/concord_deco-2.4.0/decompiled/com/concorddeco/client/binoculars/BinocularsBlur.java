package com.concorddeco.client.binoculars;

import com.concorddeco.client.ClientConfig;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.joml.Matrix4f;

public final class BinocularsBlur {
   public static final float BINOCULAR_OFFSET = 0.24F;
   public static final float MONOCULAR = 0.0F;
   private static final float LENS_RADIUS = 0.387F;
   private static final float RIM_OUTSIDE = 0.088F;
   private static final float RIM_INSIDE = 0.176F;
   private static final float SEAM = 0.031F;
   private static final float MASK_HALF_HEIGHT = 0.5F;
   private static final float MASK_BINOCULAR_HALF_WIDTH = 0.75F;
   private static final int MASK_PIXELS = 256;
   @Nullable
   private static ShaderInstance shader;
   @Nullable
   private static TextureTarget copy;
   @Nullable
   private static DynamicTexture binocularMask;
   @Nullable
   private static DynamicTexture monocularMask;

   private BinocularsBlur() {
   }

   static void setShader(ShaderInstance instance) {
      shader = instance;
   }

   public static void apply(GuiGraphics graphics, int width, int height, float centreX, float centreY, float scale, float strength, float lensOffset) {
      ShaderInstance blur = shader;
      if (!(strength <= 0.0F)) {
         if (blur != null && (Boolean)ClientConfig.SHADERS.get()) {
            graphics.flush();
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            TextureTarget frame = copyOf(main);
            blur.safeGetUniform("Centre").set(centreX / width, centreY / height);
            blur.safeGetUniform("Scale").set(scale);
            blur.safeGetUniform("Strength").set(strength);
            blur.safeGetUniform("Blur").set(((Double)ClientConfig.BLUR.get()).floatValue());
            blur.safeGetUniform("LensOffset").set(lensOffset);
            RenderSystem.setShader(() -> blur);
            RenderSystem.setShaderTexture(0, frame.getColorTextureId());
            RenderSystem.disableBlend();
            Matrix4f pose = graphics.pose().last().pose();
            BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            buffer.addVertex(pose, 0.0F, height, 0.0F).setUv(0.0F, 0.0F);
            buffer.addVertex(pose, width, height, 0.0F).setUv(1.0F, 0.0F);
            buffer.addVertex(pose, width, 0.0F, 0.0F).setUv(1.0F, 1.0F);
            buffer.addVertex(pose, 0.0F, 0.0F, 0.0F).setUv(0.0F, 1.0F);
            BufferUploader.drawWithShader(buffer.buildOrThrow());
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
         } else {
            plain(graphics, width, height, centreX, centreY, scale, strength, lensOffset);
         }
      }
   }

   private static void plain(GuiGraphics graphics, int width, int height, float centreX, float centreY, float scale, float strength, float lensOffset) {
      boolean binocular = lensOffset > 0.0F;
      DynamicTexture mask = mask(binocular, lensOffset);
      float unit = scale * height;
      float x0 = centreX - (binocular ? 0.75F : 0.5F) * unit;
      float x1 = 2.0F * centreX - x0;
      float y0 = centreY - 0.5F * unit;
      float y1 = 2.0F * centreY - y0;
      int black = Math.round(Math.min(1.0F, strength) * 255.0F) << 24;
      int left = Math.max(0, (int)Math.floor(x0));
      int right = Math.min(width, (int)Math.ceil(x1));
      int top = Math.max(0, (int)Math.floor(y0));
      int bottom = Math.min(height, (int)Math.ceil(y1));
      graphics.fill(0, 0, width, top, black);
      graphics.fill(0, bottom, width, height, black);
      graphics.fill(0, top, left, bottom, black);
      graphics.fill(right, top, width, bottom, black);
      graphics.flush();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderTexture(0, mask.getId());
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, Math.min(1.0F, strength));
      Matrix4f pose = graphics.pose().last().pose();
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      buffer.addVertex(pose, x0, y1, 0.0F).setUv(0.0F, 1.0F);
      buffer.addVertex(pose, x1, y1, 0.0F).setUv(1.0F, 1.0F);
      buffer.addVertex(pose, x1, y0, 0.0F).setUv(1.0F, 0.0F);
      buffer.addVertex(pose, x0, y0, 0.0F).setUv(0.0F, 0.0F);
      BufferUploader.drawWithShader(buffer.buildOrThrow());
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private static DynamicTexture mask(boolean binocular, float lensOffset) {
      DynamicTexture made = binocular ? binocularMask : monocularMask;
      if (made != null) {
         return made;
      }

      float halfWidth = binocular ? 0.75F : 0.5F;
      int pixelsHigh = 256;
      int pixelsWide = Math.round(256.0F * halfWidth / 0.5F);
      NativeImage image = new NativeImage(pixelsWide, pixelsHigh, false);

      for (int y = 0; y < pixelsHigh; y++) {
         float qy = ((y + 0.5F) / pixelsHigh * 2.0F - 1.0F) * 0.5F;

         for (int x = 0; x < pixelsWide; x++) {
            float qx = ((x + 0.5F) / pixelsWide * 2.0F - 1.0F) * halfWidth;
            int alpha = Math.round(darkness(insideLenses(qx, qy, lensOffset)) * 255.0F);
            image.setPixelRGBA(x, y, alpha << 24);
         }
      }

      made = new DynamicTexture(image);
      made.setFilter(true, false);
      if (binocular) {
         binocularMask = made;
      } else {
         monocularMask = made;
      }

      return made;
   }

   private static float insideLenses(float qx, float qy, float lensOffset) {
      float a = 0.387F - (float)Math.sqrt((qx + lensOffset) * (qx + lensOffset) + qy * qy);
      float b = 0.387F - (float)Math.sqrt((qx - lensOffset) * (qx - lensOffset) + qy * qy);
      float m = Math.max(a, b);
      return m + 0.031F * (float)Math.log(Math.exp((a - m) / 0.031F) + Math.exp((b - m) / 0.031F));
   }

   private static float darkness(float into) {
      float t = Math.min(1.0F, Math.max(0.0F, (into + 0.088F) / 0.264F));
      t = t * t * (3.0F - 2.0F * t);
      return (float)Math.pow(1.0F - t, 2.2);
   }

   private static TextureTarget copyOf(RenderTarget main) {
      TextureTarget target = copy;
      if (target == null) {
         target = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
         target.setFilterMode(9729);
         copy = target;
      } else if (target.width != main.width || target.height != main.height) {
         target.resize(main.width, main.height, Minecraft.ON_OSX);
         target.setFilterMode(9729);
      }

      GlStateManager._glBindFramebuffer(36008, main.frameBufferId);
      GlStateManager._glBindFramebuffer(36009, target.frameBufferId);
      GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, target.width, target.height, 16384, 9728);
      main.bindWrite(true);
      return target;
   }
}

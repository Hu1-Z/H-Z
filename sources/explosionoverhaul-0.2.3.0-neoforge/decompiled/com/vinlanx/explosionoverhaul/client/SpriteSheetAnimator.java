package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

public class SpriteSheetAnimator {
   private static final AtomicInteger NEXT_TEXTURE_ID = new AtomicInteger();
   private final ResourceLocation spriteSheetLocation;
   private final int frameWidth;
   private final int frameHeight;
   private final int columns;
   private final int rows;
   private final int totalFrames;
   private final float frameTime;
   private NativeImage spriteSheet;
   private DynamicTexture dynamicTexture;
   private ResourceLocation dynamicTextureLocation;
   private int currentFrame = 0;
   private float animationTime = 0.0F;
   private boolean isPlaying = false;
   private boolean reachedLastFrame = false;
   private Map<Integer, Runnable> frameCallbacks = new HashMap<>();
   private Map<Integer, Boolean> frameCallbacksTriggered = new HashMap<>();

   public SpriteSheetAnimator(ResourceLocation spriteSheetLocation, int frameWidth, int frameHeight, int columns, int rows, int totalFrames, int fps) {
      this.spriteSheetLocation = spriteSheetLocation;
      this.frameWidth = frameWidth;
      this.frameHeight = frameHeight;
      this.columns = columns;
      this.rows = rows;
      this.totalFrames = totalFrames;
      this.frameTime = 1.0F / fps;
   }

   public void load() {
      Minecraft mc = Minecraft.getInstance();

      try (InputStream stream = ((Resource)mc.getResourceManager().getResource(this.spriteSheetLocation).orElseThrow()).open()) {
         this.spriteSheet = NativeImage.read(stream);
         NativeImage frameImage = new NativeImage(this.frameWidth, this.frameHeight, false);
         this.dynamicTexture = new DynamicTexture(frameImage);
         String textureName = "explosionoverhaul_anim_" + NEXT_TEXTURE_ID.getAndIncrement();
         this.dynamicTextureLocation = mc.getTextureManager().register(textureName, this.dynamicTexture);
         this.updateTexture();
      } catch (Exception e) {
         if (this.dynamicTextureLocation != null) {
            mc.getTextureManager().release(this.dynamicTextureLocation);
            this.dynamicTextureLocation = null;
         } else if (this.dynamicTexture != null) {
            this.dynamicTexture.close();
         }

         this.dynamicTexture = null;
         if (this.spriteSheet != null) {
            this.spriteSheet.close();
         }

         this.spriteSheet = null;
      }
   }

   public void tick(float deltaTime) {
      if (this.isPlaying && this.spriteSheet != null) {
         this.animationTime += deltaTime;
         if (this.animationTime >= this.frameTime) {
            this.animationTime = 0.0F;
            this.currentFrame++;
            if (this.currentFrame == this.totalFrames - 1) {
               this.reachedLastFrame = true;
            }

            if (this.currentFrame >= this.totalFrames) {
               this.currentFrame = 0;
               this.frameCallbacksTriggered.clear();
            }

            this.updateTexture();
            if (this.frameCallbacks.containsKey(this.currentFrame)) {
               Boolean wasTriggered = this.frameCallbacksTriggered.getOrDefault(this.currentFrame, false);
               if (!wasTriggered) {
                  this.frameCallbacks.get(this.currentFrame).run();
                  this.frameCallbacksTriggered.put(this.currentFrame, true);
               }
            }
         }
      }
   }

   private void updateTexture() {
      if (this.spriteSheet != null && this.dynamicTexture != null) {
         if (this.currentFrame < 0) {
            this.currentFrame = 0;
         }

         if (this.currentFrame >= this.totalFrames) {
            this.currentFrame = this.totalFrames - 1;
         }

         int col = this.currentFrame % this.columns;
         int row = this.currentFrame / this.columns;
         int srcX = col * this.frameWidth;
         int srcY = row * this.frameHeight;
         NativeImage frameImage = this.dynamicTexture.getPixels();
         if (frameImage != null) {
            for (int y = 0; y < this.frameHeight; y++) {
               for (int x = 0; x < this.frameWidth; x++) {
                  if (srcX + x < this.spriteSheet.getWidth() && srcY + y < this.spriteSheet.getHeight()) {
                     int pixel = this.spriteSheet.getPixelRGBA(srcX + x, srcY + y);
                     frameImage.setPixelRGBA(x, y, pixel);
                  } else {
                     frameImage.setPixelRGBA(x, y, 0);
                  }
               }
            }

            this.dynamicTexture.upload();
         }
      }
   }

   public void play() {
      this.isPlaying = true;
   }

   public void pause() {
      this.isPlaying = false;
   }

   public void reset() {
      this.currentFrame = 0;
      this.animationTime = 0.0F;
      this.isPlaying = false;
      this.reachedLastFrame = false;
      this.frameCallbacksTriggered.clear();
      this.updateTexture();
   }

   public ResourceLocation getTextureLocation() {
      return this.dynamicTextureLocation;
   }

   public int getFrameWidth() {
      return this.frameWidth;
   }

   public int getFrameHeight() {
      return this.frameHeight;
   }

   public int getCurrentFrame() {
      return this.currentFrame;
   }

   public boolean hasReachedLastFrame() {
      return this.reachedLastFrame;
   }

   public void registerFrameCallback(int frameNumber, Runnable callback) {
      if (frameNumber >= 0 && frameNumber < this.totalFrames) {
         this.frameCallbacks.put(frameNumber, callback);
      }
   }

   public void unregisterFrameCallback(int frameNumber) {
      this.frameCallbacks.remove(frameNumber);
      this.frameCallbacksTriggered.remove(frameNumber);
   }

   public void clearFrameCallbacks() {
      this.frameCallbacks.clear();
      this.frameCallbacksTriggered.clear();
   }

   public void close() {
      if (this.dynamicTextureLocation != null) {
         Minecraft.getInstance().getTextureManager().release(this.dynamicTextureLocation);
         this.dynamicTextureLocation = null;
         this.dynamicTexture = null;
      } else if (this.dynamicTexture != null) {
         this.dynamicTexture.close();
         this.dynamicTexture = null;
      }

      if (this.spriteSheet != null) {
         this.spriteSheet.close();
         this.spriteSheet = null;
      }
   }
}

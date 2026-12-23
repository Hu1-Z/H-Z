package com.mrcrayfish.furniture.refurbished.image;

import com.mojang.blaze3d.platform.NativeImage;
import com.mrcrayfish.furniture.refurbished.blockentity.IPaintable;
import com.mrcrayfish.furniture.refurbished.platform.ClientServices;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraft.util.FastColor.ARGB32;
import org.jetbrains.annotations.Nullable;

public class TextureCache {
   private static final long EXPIRE_TIME = 10000L;
   private static TextureCache instance;
   private final Map<ResourceLocation, TextureCache.Entry> entries = new HashMap<>();

   public static TextureCache get() {
      if (instance == null) {
         instance = new TextureCache();
      }

      return instance;
   }

   private TextureCache() {
   }

   public void tick() {
      this.entries.entrySet().removeIf(e -> {
         TextureCache.Entry entry = e.getValue();
         if (entry.isExpired()) {
            entry.release();
            return true;
         } else {
            return false;
         }
      });
   }

   @Nullable
   public ResourceLocation getOrCacheImage(IPaintable paintable) {
      PaletteImage image = paintable.getImage();
      if (image == null) {
         return null;
      }

      TextureCache.Entry entry = this.entries.get(image.getId());
      if (entry == null || entry.isExpired()) {
         if (entry != null) {
            entry.release();
         }

         entry = new TextureCache.Entry(image);
         this.entries.put(image.getId(), entry);
      }

      entry.ping();
      return image.getId();
   }

   @Nullable
   public RenderType getRenderType(IPaintable paintable) {
      ResourceLocation id = this.getOrCacheImage(paintable);
      TextureCache.Entry entry = this.entries.get(id);
      return entry != null && !entry.isExpired() ? entry.getRenderType() : null;
   }

   public AbstractTexture getTexture(ResourceLocation id) {
      TextureCache.Entry entry = this.entries.get(id);
      return (AbstractTexture)(entry != null && !entry.isExpired()
         ? entry.texture
         : Minecraft.getInstance().getTextureManager().getTexture(MissingTextureAtlasSprite.getLocation()));
   }

   private static NativeImage convertToNativeImage(PaletteImage image) {
      NativeImage nativeImage = new NativeImage(image.width, image.height, false);

      for (int y = 0; y < image.height; y++) {
         for (int x = 0; x < image.width; x++) {
            int colour = PaletteImage.COLOURS[image.get(x, y)];
            colour = convertARGBToABGR(colour);
            nativeImage.setPixelRGBA(x, y, colour);
         }
      }

      return nativeImage;
   }

   private static int convertARGBToABGR(int value) {
      int alpha = ARGB32.alpha(value);
      int red = ARGB32.red(value);
      int green = ARGB32.green(value);
      int blue = ARGB32.blue(value);
      return ABGR32.color(alpha, blue, green, red);
   }

   private static class Entry {
      private final ResourceLocation id;
      private final DynamicTexture texture;
      private final RenderType renderType;
      private long lastDrawTime;
      private boolean expired;

      public Entry(PaletteImage image) {
         this.id = image.getId();
         this.texture = new DynamicTexture(TextureCache.convertToNativeImage(image));
         Minecraft.getInstance().getTextureManager().register(image.getId(), this.texture);
         this.lastDrawTime = Util.getMillis();
         this.renderType = ClientServices.PLATFORM.createPaletteImageRenderType(this.id);
      }

      public ResourceLocation getId() {
         return this.id;
      }

      public RenderType getRenderType() {
         return this.renderType;
      }

      public void ping() {
         this.lastDrawTime = Util.getMillis();
      }

      public boolean isExpired() {
         return this.expired || Util.getMillis() - this.lastDrawTime > 10000L;
      }

      public void release() {
         if (!this.expired) {
            Minecraft.getInstance().getTextureManager().release(this.id);
            this.expired = true;
         }
      }
   }
}

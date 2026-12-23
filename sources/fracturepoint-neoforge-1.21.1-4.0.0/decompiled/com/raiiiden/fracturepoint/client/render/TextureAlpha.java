package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

final class TextureAlpha {
   private static final Map<ResourceLocation, Optional<TextureAlpha>> CACHE = new ConcurrentHashMap<>();
   private final int width;
   private final int height;
   private final byte[] alpha;

   private TextureAlpha(int width, int height, byte[] alpha) {
      this.width = width;
      this.height = height;
      this.alpha = alpha;
   }

   static float at(ResourceLocation texture, float u, float v) {
      TextureAlpha image = CACHE.computeIfAbsent(texture, TextureAlpha::load).orElse(null);
      if (image == null) {
         return 1.0F;
      }

      int x = Math.floorMod((int)Math.floor(u * image.width), image.width);
      int y = Math.floorMod((int)Math.floor(v * image.height), image.height);
      return (image.alpha[y * image.width + x] & 0xFF) / 255.0F;
   }

   static void clear() {
      CACHE.clear();
   }

   private static Optional<TextureAlpha> load(ResourceLocation texture) {
      try {
         Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
         if (resource.isEmpty()) {
            return Optional.empty();
         }

         Optional var14;
         try (InputStream in = resource.get().open()) {
            NativeImage image = NativeImage.read(in);

            try {
               int w = image.getWidth();
               int h = image.getHeight();
               byte[] alpha = new byte[w * h];

               for (int y = 0; y < h; y++) {
                  for (int x = 0; x < w; x++) {
                     alpha[y * w + x] = (byte)(image.getPixelRGBA(x, y) >>> 24);
                  }
               }

               var14 = Optional.of(new TextureAlpha(w, h, alpha));
            } catch (Throwable var11) {
               if (image != null) {
                  try {
                     image.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (image != null) {
               image.close();
            }
         }

         return var14;
      } catch (Exception e) {
         return Optional.empty();
      }
   }
}

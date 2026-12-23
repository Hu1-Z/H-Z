package com.raiiiden.fracturepoint.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.raiiiden.fracturepoint.FracturePoint;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class RimField {
   private static final Map<ResourceLocation, Optional<DynamicTexture>> FIELDS = new HashMap<>();
   private static DynamicTexture open;
   private static DynamicTexture noFrame;

   private RimField() {
   }

   public static int id(ResourceLocation texture) {
      return FIELDS.computeIfAbsent(texture, RimField::build).orElseGet(RimField::open).getId();
   }

   public static int openId() {
      return open().getId();
   }

   public static int noFrameId() {
      if (noFrame == null) {
         NativeImage image = new NativeImage(1, 1, false);
         image.setPixelRGBA(0, 0, 0);
         noFrame = new DynamicTexture(image);
      }

      return noFrame.getId();
   }

   private static DynamicTexture open() {
      if (open == null) {
         NativeImage image = new NativeImage(1, 1, false);
         image.setPixelRGBA(0, 0, -1);
         open = new DynamicTexture(image);
      }

      return open;
   }

   public static void clear() {
      FIELDS.values().forEach(field -> field.ifPresent(DynamicTexture::close));
      FIELDS.clear();
   }

   private static Optional<DynamicTexture> build(ResourceLocation texture) {
      try (InputStream in = Minecraft.getInstance().getResourceManager().open(texture)) {
         NativeImage source = NativeImage.read(in);

         Optional var19;
         try {
            int width = source.getWidth();
            int height = source.getHeight();
            float[] distance = new float[width * height];

            for (int y = 0; y < height; y++) {
               for (int x = 0; x < width; x++) {
                  boolean frame = source.getPixelRGBA(x, y) >>> 24 >= 128;
                  distance[y * width + x] = frame ? 0.0F : 1.7014117E38F;
               }
            }

            chamfer(distance, width, height);
            NativeImage field = new NativeImage(width, height, false);

            for (int y = 0; y < height; y++) {
               for (int x = 0; x < width; x++) {
                  int v = (int)Math.min(255.0F, distance[y * width + x] * 4.0F);
                  field.setPixelRGBA(x, y, 0xFF000000 | v << 16 | v << 8 | v);
               }
            }

            DynamicTexture uploaded = new DynamicTexture(field);
            uploaded.setFilter(true, false);
            var19 = Optional.of(uploaded);
         } catch (Throwable var12) {
            if (source != null) {
               try {
                  source.close();
               } catch (Throwable var11) {
                  var12.addSuppressed(var11);
               }
            }

            throw var12;
         }

         if (source != null) {
            source.close();
         }

         return var19;
      } catch (Exception e) {
         FracturePoint.LOGGER.warn("Could not read overlay {} to find its rim; its glass is drawn without one", texture, e);
         return Optional.empty();
      }
   }

   private static void chamfer(float[] d, int width, int height) {
      float diagonal = 1.4142135F;

      for (int y = 0; y < height; y++) {
         for (int x = 0; x < width; x++) {
            int i = y * width + x;
            float v = d[i];
            if (v != 0.0F) {
               if (x > 0) {
                  v = Math.min(v, d[i - 1] + 1.0F);
               }

               if (y > 0) {
                  v = Math.min(v, d[i - width] + 1.0F);
                  if (x > 0) {
                     v = Math.min(v, d[i - width - 1] + 1.4142135F);
                  }

                  if (x < width - 1) {
                     v = Math.min(v, d[i - width + 1] + 1.4142135F);
                  }
               }

               d[i] = v;
            }
         }
      }

      for (int y = height - 1; y >= 0; y--) {
         for (int x = width - 1; x >= 0; x--) {
            int i = y * width + x;
            float v = d[i];
            if (x < width - 1) {
               v = Math.min(v, d[i + 1] + 1.0F);
            }

            if (y < height - 1) {
               v = Math.min(v, d[i + width] + 1.0F);
               if (x < width - 1) {
                  v = Math.min(v, d[i + width + 1] + 1.4142135F);
               }

               if (x > 0) {
                  v = Math.min(v, d[i + width - 1] + 1.4142135F);
               }
            }

            d[i] = v;
         }
      }
   }
}

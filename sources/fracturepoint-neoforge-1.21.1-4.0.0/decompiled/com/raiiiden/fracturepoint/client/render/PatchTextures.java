package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.item.PatchItem;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class PatchTextures {
   private static final int MAX_CACHED = 256;
   private static final ResourceLocation BLANK = FracturePoint.id("textures/patch/blank.png");
   private static final Map<String, ResourceLocation> PAINTED = new LinkedHashMap<String, ResourceLocation>(16, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, ResourceLocation> eldest) {
         if (this.size() <= 256) {
            return false;
         }

         Minecraft.getInstance().getTextureManager().release(eldest.getValue());
         return true;
      }
   };

   private PatchTextures() {
   }

   public static ResourceLocation texture(ItemStack stack) {
      if (stack.getItem() instanceof PatchItem item) {
         if (!item.definition().custom()) {
            return item.definition().texture();
         }

         if (PatchItem.isPainted(stack) && FPConfig.customPatches()) {
            byte[] pixels = PatchItem.pixels(stack);
            String key = Arrays.toString(pixels);
            ResourceLocation cached = PAINTED.get(key);
            if (cached != null) {
               return cached;
            }

            NativeImage image = new NativeImage(16, 16, true);

            for (int y = 0; y < 16; y++) {
               for (int x = 0; x < 16; x++) {
                  int argb = PatchItem.paletteColor(pixels[y * 16 + x]);
                  int abgr = argb & -16711936 | argb >> 16 & 0xFF | (argb & 0xFF) << 16;
                  image.setPixelRGBA(x, y, abgr);
               }
            }

            ResourceLocation location = Minecraft.getInstance().getTextureManager().register("fracturepoint_patch", new DynamicTexture(image));
            PAINTED.put(key, location);
            return location;
         } else {
            return item.definition().texture() != null ? item.definition().texture() : BLANK;
         }
      } else {
         return null;
      }
   }
}

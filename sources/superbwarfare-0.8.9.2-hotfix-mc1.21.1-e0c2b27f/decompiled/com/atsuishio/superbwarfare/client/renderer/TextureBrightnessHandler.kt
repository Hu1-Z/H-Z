package com.atsuishio.superbwarfare.client.renderer

import com.mojang.blaze3d.platform.NativeImage
import java.util.HashMap
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.Resource

public object TextureBrightnessHandler {
   private final val BRIGHTENED_TEXTURES: MutableMap<ResourceLocation, ResourceLocation> = HashMap() as java.util.Map

   public fun getBrightenedTexture(originalTextureLoc: ResourceLocation, brightnessMultiplier: Float): ResourceLocation {
      if (BRIGHTENED_TEXTURES.containsKey(originalTextureLoc)) {
         val var9: Any = BRIGHTENED_TEXTURES.get(originalTextureLoc)
         return var9 as ResourceLocation
      } else {
         try {
            val originalImage: NativeImage = NativeImage.read((mc.getResourceManager().getResource(originalTextureLoc).orElseThrow() as Resource).open())
            val brightenedImage: NativeImage = this.brightenImage(originalImage, brightnessMultiplier)
            val var10000: java.lang.String = originalTextureLoc.getNamespace()
            val var10001: java.lang.String = originalTextureLoc.getPath()
            val newTextureLoc: ResourceLocation = ResourceLocation.fromNamespaceAndPath(
               var10000, StringsKt.replace$default(var10001, ".png", "_bright.png", false, 4, null)
            )
            mc.getTextureManager().register(newTextureLoc, DynamicTexture(brightenedImage) as AbstractTexture)
            BRIGHTENED_TEXTURES.put(originalTextureLoc, newTextureLoc)
            return newTextureLoc
         } catch (var8: Exception) {
            var8.printStackTrace()
            return originalTextureLoc
         }
      }
   }

   public fun brightenImage(original: NativeImage, multiplier: Float): NativeImage {
      val brightened: NativeImage = NativeImage(original.getWidth(), original.getHeight(), false)
      var x: Int = 0

      for (var5 in original.getWidth()..x) {
         var y: Int = 0

         for (var7 in original.getHeight()..y) {
            val color: Int = original.getPixelRGBA(x, y)
            brightened.setPixelRGBA(
               x,
               y,
               (color shr 24 and 255) shl 24 or Math.min(255, (int)((float)(color shr 16 and 255) * multiplier)) shl 16 or Math.min(
                  255, (int)((float)(color shr 8 and 255) * multiplier)
               ) shl 8 or Math.min(255, (int)((float)(color and 255) * multiplier))
            )
         }
      }

      return brightened
   }
}

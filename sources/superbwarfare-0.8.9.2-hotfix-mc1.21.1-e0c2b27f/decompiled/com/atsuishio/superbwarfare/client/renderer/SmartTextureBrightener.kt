package com.atsuishio.superbwarfare.client.renderer

import com.mojang.blaze3d.platform.NativeImage
import java.util.HashMap
import kotlin.enums.EnumEntries
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.Resource

public object SmartTextureBrightener {
   private final val BRIGHTNESS_CACHE: MutableMap<ResourceLocation, Float> = HashMap() as java.util.Map
   private final val PROCESSED_TEXTURES: MutableMap<ResourceLocation, ResourceLocation> = HashMap() as java.util.Map

   public fun calculatePerceivedBrightness(image: NativeImage): Float {
      var totalLuminance: Long = 0L
      var pixelCount: Int = 0
      var x: Int = 0

      for (var6 in image.getWidth()..x) {
         var y: Int = 0

         for (var8 in image.getHeight()..y) {
            val color: Int = image.getPixelRGBA(x, y)
            if ((color shr 24 and 255) > 10) {
               totalLuminance += (int)(
                  (0.2126F * ((color shr 16 and 255) / 255.0F) + 0.7152F * ((color shr 8 and 255) / 255.0F) + 0.0722F * ((color and 255) / 255.0F)) * 255
               )
               pixelCount++
            }
         }
      }

      return if (pixelCount == 0) 0.5F else (float)totalLuminance / (pixelCount * 255)
   }

   public fun analyzeBrightnessDistribution(image: NativeImage): com.atsuishio.superbwarfare.client.renderer.SmartTextureBrightener.BrightnessCategory {
      var darkPixels: Int = 0
      var midPixels: Int = 0
      var brightPixels: Int = 0
      var totalPixels: Int = 0
      var darkRatio: Int = 0

      for (brightRatio in image.getWidth()..darkRatio) {
         var y: Int = 0

         for (var9 in image.getHeight()..y) {
            val color: Int = image.getPixelRGBA(darkRatio, y)
            if ((color shr 24 and 255) > 10) {
               val r: Float = (color shr 16 and 255) / 255.0F
               val g: Float = (color shr 8 and 255) / 255.0F
               val luminance: Float = 0.2126F * r + 0.7152F * ((color shr 8 and 255) / 255.0F) + 0.0722F * ((color and 255) / 255.0F)
               if (0.2126F * r + 0.7152F * g + 0.0722F * ((color and 255) / 255.0F) < 0.3F) {
                  darkPixels++
               } else if (luminance < 0.7F) {
                  midPixels++
               } else {
                  brightPixels++
               }

               totalPixels++
            }
         }
      }

      if (totalPixels == 0) {
         return SmartTextureBrightener.BrightnessCategory.NORMAL
      } else {
         val var16: Float = (float)darkPixels / totalPixels
         val var17: Float = (float)brightPixels / totalPixels
         if (var16 > 0.6F) {
            return SmartTextureBrightener.BrightnessCategory.DARK
         } else {
            return if (var17 > 0.6F) SmartTextureBrightener.BrightnessCategory.BRIGHT else SmartTextureBrightener.BrightnessCategory.NORMAL
         }
      }
   }

   public fun calculateDynamicBrightnessFactor(image: NativeImage): Float {
      val averageBrightness: Float = this.calculatePerceivedBrightness(image)
      val category: SmartTextureBrightener.BrightnessCategory = this.analyzeBrightnessDistribution(image)
      var baseFactor: Float = 0.0F
      if (averageBrightness < 0.2F) {
         baseFactor = 1.8F + (0.2F - averageBrightness) * 2.0F
      } else if (averageBrightness < 0.4F) {
         baseFactor = 1.3F + (0.4F - averageBrightness) * 1.25F
      } else if (averageBrightness < 0.6F) {
         baseFactor = 1.0F + (0.6F - averageBrightness) * 0.5F
      } else if (averageBrightness < 0.8F) {
         baseFactor = 1.0F - (averageBrightness - 0.6F) * 0.25F
      } else {
         baseFactor = 0.85F - (averageBrightness - 0.8F) * 0.5F
      }

      var var10001: Float
      when (SmartTextureBrightener.WhenMappings.$EnumSwitchMapping$0[category.ordinal()]) {
         1 -> var10001 = 1.1F
         2 -> var10001 = 0.9F
         else -> var10001 = 1.0F
      }

      return Math.max(0.5F, Math.min(3.0F, baseFactor * var10001))
   }

   public fun smartBrighten(original: NativeImage, targetBrightness: Float): NativeImage {
      val currentBrightness: Float = this.calculatePerceivedBrightness(original)
      val dynamicFactor: Float = this.calculateDynamicBrightnessFactor(original)
      var factor: Float = 0.0F
      if (targetBrightness > 0.0F) {
         factor = (targetBrightness / Math.max(currentBrightness, 0.01F) + dynamicFactor) / 2.0F
      } else {
         factor = dynamicFactor
      }

      return this.applyAdaptiveBrightness(original, factor)
   }

   public fun applyAdaptiveBrightness(original: NativeImage, baseFactor: Float): NativeImage {
      val result: NativeImage = NativeImage(original.getWidth(), original.getHeight(), false)
      var x: Int = 0

      for (var5 in original.getWidth()..x) {
         var y: Int = 0

         for (var7 in original.getHeight()..y) {
            val color: Int = original.getPixelRGBA(x, y)
            val alpha: Int = color shr 24 and 255
            if ((color shr 24 and 255) > 10) {
               val r: Float = (color shr 16 and 255) / 255.0F
               val g: Float = (color shr 8 and 255) / 255.0F
               result.setPixelRGBA(
                  x,
                  y,
                  alpha shl 24 or (int)(
                     this.applyBrightnessCurve(
                           r + 0.05F,
                           if (0.2126F * r + 0.7152F * ((float)(color shr 8 and 255) / 255.0F) + 0.0722F * ((float)(color and 255) / 255.0F) < 0.2F)
                              baseFactor * 1.1F
                              else
                              (
                                 if (0.2126F * r + 0.7152F * ((float)(color shr 8 and 255) / 255.0F) + 0.0722F * ((float)(color and 255) / 255.0F) < 0.5F)
                                    baseFactor
                                    else
                                    (
                                       if (0.2126F * r + 0.7152F * ((float)(color shr 8 and 255) / 255.0F) + 0.0722F * ((float)(color and 255) / 255.0F) < 0.8F)
                                          baseFactor * 0.95F
                                          else
                                          baseFactor * 0.9F
                                    )
                              )
                        )
                        * (float)255
                  ) shl 16 or (int)(
                     this.applyBrightnessCurve(
                           (float)(color shr 8 and 255) / 255.0F + 0.05F,
                           if (0.2126F * r + 0.7152F * ((float)(color shr 8 and 255) / 255.0F) + 0.0722F * ((float)(color and 255) / 255.0F) < 0.2F)
                              baseFactor * 1.1F
                              else
                              (
                                 if (0.2126F * r + 0.7152F * ((float)(color shr 8 and 255) / 255.0F) + 0.0722F * ((float)(color and 255) / 255.0F) < 0.5F)
                                    baseFactor
                                    else
                                    (
                                       if (0.2126F * r + 0.7152F * ((float)(color shr 8 and 255) / 255.0F) + 0.0722F * ((float)(color and 255) / 255.0F) < 0.8F)
                                          baseFactor * 0.95F
                                          else
                                          baseFactor * 0.9F
                                    )
                              )
                        )
                        * (float)255
                  ) shl 8 or (int)(
                     this.applyBrightnessCurve(
                           (float)(color and 255) / 255.0F + 0.05F,
                           if (0.2126F * r + 0.7152F * ((float)(color shr 8 and 255) / 255.0F) + 0.0722F * ((float)(color and 255) / 255.0F) < 0.2F)
                              baseFactor * 1.1F
                              else
                              (
                                 if (0.2126F * r + 0.7152F * ((float)(color shr 8 and 255) / 255.0F) + 0.0722F * ((float)(color and 255) / 255.0F) < 0.5F)
                                    baseFactor
                                    else
                                    (
                                       if (0.2126F * r + 0.7152F * ((float)(color shr 8 and 255) / 255.0F) + 0.0722F * ((float)(color and 255) / 255.0F) < 0.8F)
                                          baseFactor * 0.95F
                                          else
                                          baseFactor * 0.9F
                                    )
                              )
                        )
                        * (float)255
                  )
               )
            } else {
               result.setPixelRGBA(x, y, color)
            }
         }
      }

      return result
   }

   private fun applyBrightnessCurve(value: Float, factor: Float): Float {
      return if (factor >= 1.0F) 1.0F - (float)Math.exp((double)(-factor * value)) else (float)Math.pow((double)value, (double)(1.0F / factor))
   }

   @JvmStatic
   public fun getSmartBrightenedTexture(originalLoc: ResourceLocation, targetBrightness: Float): ResourceLocation {
      if (PROCESSED_TEXTURES.containsKey(originalLoc)) {
         val var11: Any = PROCESSED_TEXTURES.get(originalLoc)
         return var11 as ResourceLocation
      } else {
         try {
            val originalImage: NativeImage = NativeImage.read((mc.getResourceManager().getResource(originalLoc).orElseThrow() as Resource).open())
            val var10000: SmartTextureBrightener = INSTANCE
            val brightenedImage: NativeImage = var10000.smartBrighten(originalImage, targetBrightness)
            originalImage.close()
            val var10: java.lang.String = originalLoc.getNamespace()
            val var10001: java.lang.String = originalLoc.getPath()
            val newTextureLoc: ResourceLocation = ResourceLocation.fromNamespaceAndPath(
               var10, StringsKt.replace$default(var10001, ".png", "_smartbright.png", false, 4, null)
            )
            mc.getTextureManager().register(newTextureLoc, DynamicTexture(brightenedImage) as AbstractTexture)
            BRIGHTNESS_CACHE.put(originalLoc, INSTANCE.calculateDynamicBrightnessFactor(brightenedImage))
            PROCESSED_TEXTURES.put(originalLoc, newTextureLoc)
            brightenedImage.close()
            return newTextureLoc
         } catch (var9: Exception) {
            var9.printStackTrace()
            return originalLoc
         }
      }
   }

   public enum class BrightnessCategory {
      DARK,
      NORMAL,
      BRIGHT;

      @JvmStatic
      fun getEntries(): EnumEntries<SmartTextureBrightener.BrightnessCategory> {
         $ENTRIES
      }
   }
}

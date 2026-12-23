package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.screens.DogTagEditorScreen
import com.mojang.blaze3d.platform.NativeImage
import java.util.Locale
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.random.Random
import kotlin.random.Random.Default
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.resources.ResourceLocation

@SourceDebugExtension(["SMAP\nSpritePixelHelper.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SpritePixelHelper.kt\ncom/atsuishio/superbwarfare/tools/SpritePixelHelper\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,79:1\n1878#2,2:80\n1878#2,3:82\n1880#2:85\n*S KotlinDebug\n*F\n+ 1 SpritePixelHelper.kt\ncom/atsuishio/superbwarfare/tools/SpritePixelHelper\n*L\n57#1:80,2\n59#1:82,3\n57#1:85\n*E\n"])
public object SpritePixelHelper {
   private final val RANDOM: Default = Random.Default

   public fun getRandomPixelRGB(sprite: TextureAtlasSprite, frame: Int): Int {
      val colors: Int = sprite.getPixelRGBA(frame, RANDOM.nextInt(sprite.contents().width()), RANDOM.nextInt(sprite.contents().height()))
      return (colors and 255) shl 16 or (colors shr 8 and 255) shl 8 or colors shr 16 and 255
   }

   public fun getDogTagIcon(list: List<List<Short>>, path: String): ResourceLocation {
      val newDogTagIcon: NativeImage = this.createDogTagImage(list)
      val var10000: Mod.Companion = Mod.Companion
      val var10001: Locale = Locale.ROOT
      val var6: java.lang.String = path.toLowerCase(var10001)
      val newTextureLoc: ResourceLocation = var10000.loc("$var6_dog_tag.png")
      mc.getTextureManager().register(newTextureLoc, DynamicTexture(newDogTagIcon) as AbstractTexture)
      return newTextureLoc
   }

   private fun createDogTagImage(icon: List<List<Short>>): NativeImage {
      val dogTag: NativeImage = NativeImage(16, 16, false)
      val `$this$forEachIndexed$iv`: java.lang.Iterable = icon
      var `index$iv`: Int = 0

      for (`item$iv` in `$this$forEachIndexed$iv`) {
         val var8: Int = `index$iv`++
         if (var8 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         val shorts: java.util.List = `item$iv` as java.util.List
         val x: Int = var8
         if (var8 < 16) {
            val `$this$forEachIndexed$ivx`: java.lang.Iterable = shorts
            var `index$ivx`: Int = 0

            for (`item$ivx` in `$this$forEachIndexed$ivx`) {
               val var17: Int = `index$ivx`++
               if (var17 < 0) {
                  CollectionsKt.throwIndexOverflow()
               }

               val s: Short = (`item$ivx` as java.lang.Number).shortValue()
               if (var17 < 16) {
                  if (s == -1) {
                     dogTag.setPixelRGBA(x, var17, 0)
                  } else {
                     dogTag.setPixelRGBA(x, var17, INSTANCE.argbToAbgr(DogTagEditorScreen.Companion.getColorByNum(s)))
                  }
               }
            }
         }
      }

      return dogTag
   }

   public fun argbToAbgr(argb: Int): Int {
      return (argb shr 24 and 255) shl 24 or (argb and 255) shl 16 or (argb shr 8 and 255) shl 8 or argb shr 16 and 255
   }
}

package com.atsuishio.superbwarfare.client.renderer.armor

import com.atsuishio.superbwarfare.Mod
import com.github.mcmodderanchor.simplebedrockmodel.v2.client.renderer.GeoArmorRendererV2
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.tree.TreeBedrockModel
import com.mojang.blaze3d.platform.NativeImage
import com.mojang.blaze3d.vertex.PoseStack
import java.io.IOException
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.Resource
import net.minecraft.world.entity.EquipmentSlot

public class HandsomeGogglesRenderer(model: TreeBedrockModel, slot: EquipmentSlot) : GeoArmorRendererV2(model, slot, GLASS) {
   public open fun renderArmorToBuffer(
      poseStack: PoseStack,
      bufferSource: MultiBufferSource,
      light: Int,
      packedOverlay: Int,
      r: Float,
      g: Float,
      b: Float,
      a: Float
   ) {
      val mc: Minecraft = mc
      val bufferSourcex: BufferSource = mc.renderBuffers().bufferSource()
      val partialTick: Float = deltaFrameTime
      poseStack.pushPose()
      if (this.livingEntity != null && this.equipmentSlot != null && this.original != null) {
         this.scaleModelForBaby(poseStack, this.livingEntity, partialTick, this.equipmentSlot, this.original)
      }

      this.instance.renderToBuffer(poseStack, bufferSourcex.getBuffer(RenderType.entityTranslucent(TEXTURE)), light, packedOverlay, r, g, b, a)
      this.instance.renderToBuffer(poseStack, bufferSourcex.getBuffer(RenderType.eyes(this.getTexture())), light, packedOverlay, r, g, b, a)
      poseStack.popPose()
   }

   public open fun getTexture(): ResourceLocation {
      Companion.ensureFlowTexturesLoaded()
      val var10000: ClientLevel = mc.level
      return if (flowTexturesReady) Companion.getFlowFrame(if (var10000 != null) (int)var10000.getGameTime() else 0) else GLASS
   }

   public companion object {
      public final val GLASS: ResourceLocation
      public final val TEXTURE: ResourceLocation
      private const val CYCLE_TICKS: Int = 80
      private final var flowFrames: Array<ResourceLocation?>
      private final var flowTexturesReady: Boolean

      @Synchronized
      private fun ensureFlowTexturesLoaded() {
         if (!HandsomeGogglesRenderer.flowTexturesReady) {
            try {
               val var10000: Any = mc.getResourceManager().getResource(this.GLASS).get()
               val sourceImage: NativeImage = NativeImage.read((var10000 as Resource).open())

               repeat(79) { frame ->
                  val hueShift: Float = (float)frame / 80
                  val frameTexture: DynamicTexture = DynamicTexture(this.createHueShiftedFrame(sourceImage, hueShift))
                  val frameLoc: ResourceLocation = Mod.Companion.loc("textures/bedrock/vehicle/happiest_ghast_glass_flow_$frame")
                  mc.getTextureManager().register(frameLoc, frameTexture as AbstractTexture)
                  HandsomeGogglesRenderer.flowFrames[frame] = frameLoc
               }

               sourceImage.close()
               HandsomeGogglesRenderer.flowTexturesReady = true
            } catch (var8: IOException) {
            }
         }
      }

      private fun getFlowFrame(tickCount: Int): ResourceLocation {
         var var10000: ResourceLocation = HandsomeGogglesRenderer.flowFrames[tickCount % 80]
         if (var10000 == null) {
            var10000 = this.GLASS
         }

         return var10000
      }

      private fun createHueShiftedFrame(source: NativeImage, hueShift: Float): NativeImage {
         val dest: NativeImage = NativeImage(source.getWidth(), source.getHeight(), true)
         var y: Int = 0

         for (var5 in source.getHeight()..y) {
            var x: Int = 0

            for (var7 in source.getWidth()..x) {
               val argb: Int = source.getPixelRGBA(x, y)
               val a: Int = argb shr 24 and 255
               if ((argb shr 24 and 255) == 0) {
                  dest.setPixelRGBA(x, y, 0)
               } else {
                  val var13: Triple = this.rgbToHsv((float)(argb shr 16 and 255) / 255.0F, (float)(argb shr 8 and 255) / 255.0F, (float)(argb and 255) / 255.0F)
                  val var18: Triple = this.hsvToRgbScalar(
                     ((var13.component1() as java.lang.Number).floatValue() + hueShift) % 1.0F,
                     (var13.component2() as java.lang.Number).floatValue(),
                     (var13.component3() as java.lang.Number).floatValue()
                  )
                  dest.setPixelRGBA(
                     x,
                     y,
                     a shl 24 or RangesKt.coerceIn((int)((var18.component1() as java.lang.Number).floatValue() * (float)255), 0, 255) shl 16 or RangesKt.coerceIn(
                        (int)((var18.component2() as java.lang.Number).floatValue() * (float)255), 0, 255
                     ) shl 8 or RangesKt.coerceIn((int)((var18.component3() as java.lang.Number).floatValue() * (float)255), 0, 255)
                  )
               }
            }
         }

         return dest
      }

      private fun rgbToHsv(r: Float, g: Float, b: Float): Triple<Float, Float, Float> {
         val max: Float = Math.max(r, Math.max(g, b))
         val delta: Float = max - Math.min(r, Math.min(g, b))
         return Triple(
            (
                  if ((
                           if (delta == 0.0F)
                              0.0F
                              else
                              (if (max == r) (g - b) / delta % 6.0F else (if (max == g) (b - r) / delta + 2.0F else (r - g) / delta + 4.0F))
                        )
                        < 0.0F)
                     (
                           if (delta == 0.0F)
                              0.0F
                              else
                              (if (max == r) (g - b) / delta % 6.0F else (if (max == g) (b - r) / delta + 2.0F else (r - g) / delta + 4.0F))
                        )
                        + 6.0F
                     else
                     (
                        if (delta == 0.0F)
                           0.0F
                           else
                           (if (max == r) (g - b) / delta % 6.0F else (if (max == g) (b - r) / delta + 2.0F else (r - g) / delta + 4.0F))
                     )
               )
               / 6.0F,
            if (max == 0.0F) 0.0F else delta / max,
            max
         )
      }

      private fun hsvToRgbScalar(h: Float, s: Float, v: Float): Triple<Float, Float, Float> {
         if (s == 0.0F) {
            return Triple(v, v, v)
         } else {
            val sector: Int = (int)(h * 6.0F)
val fraction: Float = h * 6.0F - (int)(h * 6.0F)
val p: Float = v * (1.0F - s)
val q: Float = v * (1.0F - s * fraction)
val t: Float = v * (1.0F - s * (1.0F - fraction))
var var10000: Triple
            when (sector % 6) {
               0 -> var10000 = Triple(v, t, p)
               1 -> var10000 = Triple(q, v, p)
               2 -> var10000 = Triple(p, v, t)
               3 -> var10000 = Triple(p, q, v)
               4 -> var10000 = Triple(t, p, v)
               5 -> var10000 = Triple(v, p, q)
               else -> var10000 = Triple(v, v, v)
            }

            return var10000
         }
      }
   }
}

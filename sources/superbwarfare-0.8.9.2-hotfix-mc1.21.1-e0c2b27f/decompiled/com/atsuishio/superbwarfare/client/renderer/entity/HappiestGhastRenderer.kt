package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.platform.NativeImage
import com.mojang.blaze3d.vertex.PoseStack
import java.io.IOException
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.Resource
import net.minecraft.util.Mth

public class HappiestGhastRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val turretRight: BoneState = instance.getBone("move_turret_right")
      if (turretRight != null) {
         turretRight.rotation.rotationY(this.getTurretYRot() * (float) (Math.PI / 180.0))
         turretRight.visible = !entity.isWreck || !entity.hasTurret() || !entity.sympatheticDetonated
      }

      val controlP: BoneState = instance.getBone("move_controlP")
      if (controlP != null && controlP.rotation != null) {
         controlP.rotation.rotationX(Mth.clamp(-entity.power * (float)40, -20.0F, 20.0F) * (float) (Math.PI / 180.0))
      }

      val controlT: BoneState = instance.getBone("move_controlT")
      if (controlT != null && controlT.rotation != null) {
         controlT.rotation.rotationZ(Mth.clamp(entity.deltaRot * (float)16, -20.0F, 20.0F) * (float) (Math.PI / 180.0))
      }
   }

   public override fun renderCustomPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float,
      buffer: MultiBufferSource,
      packedLight: Int
   ) {
      super.renderCustomPart(entity, instance, poseStack, entityYaw, partialTicks, buffer, packedLight)
      Companion.ensureFlowTexturesLoaded()
      val texLocation: ResourceLocation = if (flowTexturesReady && !entity.sympatheticDetonated) Companion.getFlowFrame(entity.tickCount) else GLASS
      val renderType: RenderType = RenderType.entityTranslucent(texLocation)
      val renderTypeLight: RenderType = RenderType.eyes(texLocation)
      val polyMeshType: RenderType = BedrockModelRenderTypes.polyMeshCutout(texLocation)
      instance.renderToBuffer(poseStack, buffer, renderType, polyMeshType, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F)
      if (!entity.sympatheticDetonated) {
         instance.renderToBuffer(poseStack, buffer, renderTypeLight, polyMeshType, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F)
      }
   }

   public companion object {
      public final val GLASS: ResourceLocation
      private const val CYCLE_TICKS: Int = 80
      private final var flowFrames: Array<ResourceLocation?>
      private final var flowTexturesReady: Boolean

      @Synchronized
      private fun ensureFlowTexturesLoaded() {
         if (!HappiestGhastRenderer.flowTexturesReady) {
            try {
               val var10000: Any = mc.getResourceManager().getResource(this.GLASS).get()
               val sourceImage: NativeImage = NativeImage.read((var10000 as Resource).open())

               repeat(79) { frame ->
                  val hueShift: Float = (float)frame / 80
                  val frameTexture: DynamicTexture = DynamicTexture(this.createHueShiftedFrame(sourceImage, hueShift))
                  val frameLoc: ResourceLocation = Mod.Companion.loc("textures/bedrock/vehicle/happiest_ghast_glass_flow_$frame")
                  mc.getTextureManager().register(frameLoc, frameTexture as AbstractTexture)
                  HappiestGhastRenderer.flowFrames[frame] = frameLoc
               }

               sourceImage.close()
               HappiestGhastRenderer.flowTexturesReady = true
            } catch (var8: IOException) {
            }
         }
      }

      private fun getFlowFrame(tickCount: Int): ResourceLocation {
         var var10000: ResourceLocation = HappiestGhastRenderer.flowFrames[tickCount % 80]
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

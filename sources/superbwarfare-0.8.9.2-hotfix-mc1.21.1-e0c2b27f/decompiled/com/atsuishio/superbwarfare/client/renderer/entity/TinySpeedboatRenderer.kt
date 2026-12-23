package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.TinySpeedboatEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.item.DyeColor

public class TinySpeedboatRenderer(manager: Context) : GeoVehicleRenderer(manager) {
   public open fun transformCustomModelPart(
      entity: TinySpeedboatEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      if (!entity.isWreck()) {
         val control: BoneState = instance.getBone("move_control")
         val rudder: BoneState = instance.getBone("move_rudder")
         if (control != null && control.rotation != null) {
            control.rotation.rotationZ((float)-3 * Mth.lerp(partialTicks, entity.getRudderRotO(), entity.getRudderRot()))
         }

         if (rudder != null && rudder.rotation != null) {
            rudder.rotation.rotationY(Mth.lerp(partialTicks, entity.getRudderRotO(), entity.getRudderRot()))
         }
      }
   }

   public open fun renderCustomPart(
      entity: TinySpeedboatEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float,
      buffer: MultiBufferSource,
      packedLight: Int
   ) {
      super.renderCustomPart(entity, instance, poseStack, entityYaw, partialTicks, buffer, packedLight)
      val var10000: ResourceLocation = this.getEmissiveTextureLocation(poseStack, entity)
      if (var10000 != null) {
         var renderType: RenderType
         var packedLightx: Int
         var var15: FloatArray
         run label26@{
            renderType = RenderType.entityTranslucent(var10000)
            packedLightx = packedLight
            val id: Int = entity.colorId
            if (entity.getCustomName() != null) {
               val var17: Component = entity.getCustomName()
               if (var17.getString() == "jeb_") {
                  var15 = this.getRainbowColorHSL(entity.tickCount)
                  packedLightx = 15728880
                  return@label26
               }
            }

            val intColor: Int = DyeColor.byId(id).getTextureDiffuseColor()
            var15 = floatArrayOf(intColor shr 16 and 255, intColor shr 8 and 255, intColor and 255)
         }

         if (ClientEventHandler.activeThermalImaging) {
            var15 = floatArrayOf(1.0F, 1.0F, 1.0F)
            packedLightx = 15728880
         }

         instance.renderToBuffer(
            poseStack,
            buffer,
            renderType,
            BedrockModelRenderTypes.polyMeshCutout(var10000),
            packedLightx,
            OverlayTexture.NO_OVERLAY,
            var15[0] / 255.0F,
            var15[1] / 255.0F,
            var15[2] / 255.0F,
            1.0F
         )
      }
   }

   public fun getRainbowColorHSL(tickCount: Int): FloatArray {
      return this.hsvToRgb((float)(tickCount % 80) / (float)80, 1.0F, 1.0F)
   }

   public fun hsvToRgb(h: Float, s: Float, v: Float): FloatArray {
      if (s == 0.0F) {
         return floatArrayOf(v, v, v, 1.0F)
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

         return floatArrayOf(
            (var10000.component1() as java.lang.Number).floatValue(),
            (var10000.component2() as java.lang.Number).floatValue(),
            (var10000.component3() as java.lang.Number).floatValue(),
            1.0F
         )
      }
   }
}

package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.AnnihilatorEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth

public class AnnihilatorRenderer(manager: Context) : BasicArtilleryRenderer(manager) {
   public open fun transformCustomModelPart(
      entity: ArtilleryEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val laser1: BoneState = instance.getBone("laser1")
      val laser2: BoneState = instance.getBone("laser2")
      val laser3: BoneState = instance.getBone("laser3")
      if (laser1 != null) {
         laser1.zScale = (entity.getEntityData().get(AnnihilatorEntity.LASER_LEFT_LENGTH) as java.lang.Number).floatValue() * 10
      }

      if (laser2 != null) {
         laser2.zScale = (entity.getEntityData().get(AnnihilatorEntity.LASER_MIDDLE_LENGTH) as java.lang.Number).floatValue() * 10
      }

      if (laser3 != null) {
         laser3.zScale = (entity.getEntityData().get(AnnihilatorEntity.LASER_RIGHT_LENGTH) as java.lang.Number).floatValue() * 10
      }

      val energy: Float = entity.getChargeProgress()

      for (i in 1..5) {
         val greenBoneName: java.lang.String = "move_light_on$i"
         val redBoneName: java.lang.String = "move_light_off$i"
         val greenBone: BoneState = instance.getBone(greenBoneName)
         val redBone: BoneState = instance.getBone(redBoneName)
         if (greenBone != null && redBone != null) {
            greenBone.visible = energy >= i / 5.0
            redBone.visible = energy < i / 5.0
         }
      }
   }

   public open fun customLaserLength(laserBones: List<BoneState>, entity: ArtilleryEntity, partialTicks: Float) {
      for (laser in laserBones) {
         laser.visible = false
         val scale: Float = RangesKt.coerceAtMost(Mth.lerp(partialTicks, entity.getLaserScaleO(), entity.getLaserScale()), 1.2F)
         laser.xScale = scale
         laser.yScale = scale
      }
   }

   public open fun renderCustomPart(
      entity: ArtilleryEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float,
      buffer: MultiBufferSource,
      packedLight: Int
   ) {
      super.renderCustomPart(entity, instance, poseStack, entityYaw, partialTicks, buffer, packedLight)
      val red: Float = 1 - Mth.clamp(2.5F * (float)entity.getEnergy() / (float)entity.getMaxEnergy(), 0.0F, 1.0F)
      val green: Float = Mth.clamp(2.5F * (float)entity.getEnergy() / (float)entity.getMaxEnergy(), 0.0F, 1.0F)
      instance.renderToBuffer(
         poseStack,
         buffer,
         RenderType.entityTranslucent(TEXTURE_POWER),
         BedrockModelRenderTypes.polyMeshCutout(TEXTURE_POWER),
         packedLight,
         OverlayTexture.NO_OVERLAY,
         red,
         green,
         0.0F,
         1.0F
      )
      instance.renderToBuffer(
         poseStack,
         buffer,
         RenderType.eyes(TEXTURE_POWER),
         BedrockModelRenderTypes.polyMeshCutout(TEXTURE_POWER),
         packedLight,
         OverlayTexture.NO_OVERLAY,
         red,
         green,
         0.0F,
         1.0F
      )
      instance.renderToBuffer(
         poseStack, buffer, RenderType.eyes(TEXTURE_GLOW), BedrockModelRenderTypes.polyMeshCutout(TEXTURE_GLOW), packedLight, OverlayTexture.NO_OVERLAY
      )
   }

   public companion object {
      public final val TEXTURE_GLOW: ResourceLocation
      public final val TEXTURE_POWER: ResourceLocation
   }
}

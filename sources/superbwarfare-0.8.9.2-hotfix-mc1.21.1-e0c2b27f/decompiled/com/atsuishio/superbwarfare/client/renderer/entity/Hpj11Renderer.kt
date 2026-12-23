package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth

public class Hpj11Renderer(manager: Context) : BasicAutoAimableRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

   public open fun transformCustomModelPart(
      entity: AutoAimableEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val radar2: BoneState = instance.getBone("move_radar2")
      if (radar2 != null) {
         radar2.visible = entity.getNthEntity(entity.getTurretControllerIndex()) != localPlayer
            || options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle
         }

      val rdr: BoneState = instance.getBone("move_rdr")
      val rdr2: BoneState = instance.getBone("move_rdr2")
      val rot: Float = Mth.clamp(-this.getTurretXRot(), entity.getTurretMinPitch(), entity.getTurretMaxPitch()) * (float) (Math.PI / 180.0)
      if (rdr != null && rdr.rotation != null) {
         rdr.rotation.rotationX(rot)
      }

      if (rdr2 != null && rdr2.rotation != null) {
         rdr2.rotation.rotationX(rot)
      }
   }

   public open fun renderCustomPart(
      entity: AutoAimableEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float,
      buffer: MultiBufferSource,
      packedLight: Int
   ) {
      super.renderCustomPart(entity, instance, poseStack, entityYaw, partialTicks, buffer, packedLight)
      val heat: Float = Mth.clamp((float)entity.getWeaponHeat(0), 0.0F, 100.0F)
      if (heat > 0.0F) {
         instance.renderToBuffer(
            poseStack,
            buffer.getBuffer(RenderType.eyes(HEAT)),
            packedLight,
            OverlayTexture.NO_OVERLAY,
            heat / (float)100,
            heat / (float)100,
            heat / (float)100,
            1.0F
         )
      }
   }

   public companion object {
      public final val HEAT: ResourceLocation
   }
}

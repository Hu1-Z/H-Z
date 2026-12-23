package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth

public class LavAdRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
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
      val heat: Float = Mth.clamp((float)entity.getWeaponHeat(0, 0), 0.0F, 100.0F)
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

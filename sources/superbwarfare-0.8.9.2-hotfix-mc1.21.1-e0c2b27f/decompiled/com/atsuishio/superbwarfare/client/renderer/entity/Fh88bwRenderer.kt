package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class Fh88bwRenderer(manager: Context) : BasicArtilleryRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

   public open fun transformCustomModelPart(
      entity: ArtilleryEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val pitch: Float = Mth.clamp(-this.getTurretXRot(), entity.getTurretMinPitch(), entity.getTurretMaxPitch()) * (float) (Math.PI / 180.0)
      val barrel: BoneState = instance.getBone("barrel")
      val angle: Float = if (!entity.lockTurret) pitch else 0.0F
      if (barrel != null && barrel.rotation != null) {
         barrel.rotation.rotationX(angle)
      }

      val b: Double = Math.atan2(11.8113, -14.0761)
         - Math.atan2(
            32.1847 * (double)((float)Math.sin((double)pitch)) + 9.4012 * (double)((float)Math.cos((double)pitch)) + 2.4101,
            -32.1847 * (double)((float)Math.cos((double)pitch)) + 9.4012 * (double)((float)Math.sin((double)pitch)) + 18.1086
         )
         var var10000: BoneState = instance.getBone("move_yeyagan")
      if (var10000 != null && var10000.rotation != null) {
         var10000.rotation.rotationX((float)b)
      }

      var10000 = instance.getBone("move_yeya")
      if (var10000 != null && var10000.rotation != null) {
         var10000.rotation.rotationX((float)(b - (double)angle))
      }

      var10000 = instance.getBone("move_control")
      if (var10000 != null && var10000.rotation != null) {
         var10000.rotation.rotationY((float)12 * Mth.lerp(partialTicks, entity.getRudderRotO(), entity.getRudderRot()))
      }

      var10000 = instance.getBone("move_hmg")
      if (var10000 != null) {
         var10000.visible = !(localPlayer == entity.getNthEntity(2)) || options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle
      }
   }

   public open fun tickVariables(entity: ArtilleryEntity, entityYaw: Float, partialTicks: Float) {
      super.tickVariables(entity, entityYaw, partialTicks)
      this.setHideFlare(localPlayer == entity.getNthEntity(2) && (options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle))
   }
}

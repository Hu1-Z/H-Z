package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.TowEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.world.entity.Entity

public class TowRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val guanMiao: BoneState = instance.getBone("move_guanmiao")
      val missile: BoneState = instance.getBone("move_missile")
      if (guanMiao != null) {
         guanMiao.visible = entity.turretControllerIndex != entity.getSeatIndex(localPlayer as Entity)
            || options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle
         }

      if (missile != null) {
         val var10001: Any = entity.getEntityData().get(TowEntity.LOADED)
         missile.visible = var10001 as java.lang.Boolean
      }
   }
}

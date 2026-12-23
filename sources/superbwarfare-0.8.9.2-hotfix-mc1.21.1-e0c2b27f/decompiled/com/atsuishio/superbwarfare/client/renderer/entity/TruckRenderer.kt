package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class TruckRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val control: BoneState = instance.getBone("move_control")
      if (control != null && control.rotation != null) {
         control.rotation.rotationY((float)12 * Mth.lerp(partialTicks, entity.rudderRotO, entity.rudderRot))
      }
   }
}

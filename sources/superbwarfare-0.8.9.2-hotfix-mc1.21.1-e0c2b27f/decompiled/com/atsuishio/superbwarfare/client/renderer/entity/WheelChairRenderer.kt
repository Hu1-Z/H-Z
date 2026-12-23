package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class WheelChairRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   init {
      this.shadowRadius = 0.5F
   }

   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      val rightWheelRot: Float = Mth.lerp(partialTicks, entity.rightWheelRotO, entity.rightWheelRot)
      val leftWheelRot: Float = Mth.lerp(partialTicks, entity.leftWheelRotO, entity.leftWheelRot)
      var var10000: BoneState = instance.getBone("w_rb")
      if (var10000 != null && var10000.rotation != null) {
         var10000.rotation.rotationX(rightWheelRot)
      }

      var10000 = instance.getBone("w_lb")
      if (var10000 != null && var10000.rotation != null) {
         var10000.rotation.rotationX(leftWheelRot)
      }

      var10000 = instance.getBone("w_rr")
      if (var10000 != null && var10000.rotation != null) {
         var10000.rotation.rotationX(4.0F * rightWheelRot)
      }

      var10000 = instance.getBone("w_lr")
      if (var10000 != null && var10000.rotation != null) {
         var10000.rotation.rotationX(4.0F * leftWheelRot)
      }
   }
}

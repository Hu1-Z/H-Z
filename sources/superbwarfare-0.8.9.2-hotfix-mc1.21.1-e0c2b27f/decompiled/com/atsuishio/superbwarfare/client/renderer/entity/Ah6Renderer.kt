package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class Ah6Renderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      if (!entity.isWreck) {
         val propeller: BoneState = instance.getBone("move_propeller")
         val tailPropeller: BoneState = instance.getBone("move_tailPropeller")
         if (propeller != null && propeller.rotation != null) {
            propeller.rotation.rotationY(Mth.lerp(partialTicks, entity.propellerRotO, entity.propellerRot))
         }

         if (tailPropeller != null && tailPropeller.rotation != null) {
            tailPropeller.rotation.rotationX((float)-6 * Mth.lerp(partialTicks, entity.propellerRotO, entity.propellerRot))
         }
      }
   }
}

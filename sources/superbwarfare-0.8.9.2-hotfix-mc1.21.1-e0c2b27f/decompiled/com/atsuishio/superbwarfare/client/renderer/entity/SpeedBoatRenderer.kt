package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class SpeedBoatRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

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
         val propeller2: BoneState = instance.getBone("move_propeller2")
         val turret: BoneState = instance.getBone("turret")
         val control: BoneState = instance.getBone("move_control")
         val rudder: BoneState = instance.getBone("move_rudder")
         if (propeller != null && propeller.rotation != null) {
            propeller.rotation.rotationZ(Mth.lerp(partialTicks, entity.propellerRotO, entity.propellerRot))
         }

         if (propeller2 != null && propeller2.rotation != null) {
            propeller2.rotation.rotationZ(-Mth.lerp(partialTicks, entity.propellerRotO, entity.propellerRot))
         }

         if (turret != null) {
            turret.visible = entity.getNthEntity(entity.turretControllerIndex) != localPlayer || !ClientEventHandler.zoomVehicle
         }

         if (control != null && control.rotation != null) {
            control.rotation.rotationZ((float)-4 * Mth.lerp(partialTicks, entity.rudderRotO, entity.rudderRot))
         }

         if (rudder != null && rudder.rotation != null) {
            rudder.rotation.rotationY(Mth.lerp(partialTicks, entity.rudderRotO, entity.rudderRot))
         }
      }
   }
}

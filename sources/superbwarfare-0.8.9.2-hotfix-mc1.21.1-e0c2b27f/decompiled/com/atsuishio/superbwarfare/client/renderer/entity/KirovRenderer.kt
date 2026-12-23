package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.KirovEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class KirovRenderer(manager: Context) : GeoVehicleRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

   public open fun transformCustomModelPart(entity: KirovEntity, instance: VehicleModelInstance, poseStack: PoseStack, entityYaw: Float, partialTicks: Float) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      if (!entity.isWreck()) {
         val propeller: BoneState = instance.getBone("move_prop1")
         val propeller2: BoneState = instance.getBone("move_prop2")
         val propeller3: BoneState = instance.getBone("move_prop3")
         val propeller4: BoneState = instance.getBone("move_prop4")
         val propeller5: BoneState = instance.getBone("move_prop5")
         val rot: Float = Mth.lerp(partialTicks, entity.propellerO, entity.propeller)
         if (propeller != null && propeller.rotation != null) {
            propeller.rotation.rotateZ(rot)
         }

         val rotL: Float = Mth.lerp(partialTicks, entity.propellerLO, entity.propellerL)
         if (propeller2 != null && propeller2.rotation != null) {
            propeller2.rotation.rotateZ(rotL)
         }

         val rotR: Float = Mth.lerp(partialTicks, entity.propellerRO, entity.propellerR)
         if (propeller3 != null && propeller3.rotation != null) {
            propeller3.rotation.rotateZ(rotR)
         }

         val rotV: Float = Mth.lerp(partialTicks, entity.propellerVO, entity.propellerV)
         if (propeller4 != null && propeller4.rotation != null) {
            propeller4.rotation.rotateZ(rotV)
         }

         if (propeller5 != null && propeller5.rotation != null) {
            propeller5.rotation.rotateZ(rotV)
         }

         val turretRight: BoneState = instance.getBone("move_turret_right")
         if (turretRight != null) {
            turretRight.rotation.rotationY(this.getTurretYRot() * (float) (Math.PI / 180.0))
            turretRight.visible = !entity.isWreck() || !entity.hasTurret() || !entity.getSympatheticDetonated()
         }

         val controlP: BoneState = instance.getBone("move_controlP")
         if (controlP != null && controlP.rotation != null) {
            controlP.rotation.rotationX(Mth.clamp(-entity.getPower() * (float)48, -20.0F, 20.0F) * (float) (Math.PI / 180.0))
         }

         val rudder: BoneState = instance.getBone("move_rudder")
         if (rudder != null && rudder.rotation != null) {
            rudder.rotation.rotationZ((float)12 * Mth.lerp(partialTicks, entity.getRudderRotO(), entity.getRudderRot()))
         }
      }
   }
}

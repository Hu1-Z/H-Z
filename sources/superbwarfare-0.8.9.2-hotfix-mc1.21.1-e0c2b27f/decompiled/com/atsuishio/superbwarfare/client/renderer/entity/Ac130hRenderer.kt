package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity

public class Ac130hRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      if (!entity.isWreck) {
         val wingFL: BoneState = instance.getBone("move_wingFL")
         val wingFR: BoneState = instance.getBone("move_wingFR")
         val xRotL: Float = -1.5F * Mth.lerp(partialTicks, entity.flap2RRotO, entity.flap2RRot) * (float) (Math.PI / 180.0)
         val xRotR: Float = -1.5F * Mth.lerp(partialTicks, entity.flap2RRotO, entity.flap2RRot) * (float) (Math.PI / 180.0)
         if (wingFL != null && wingFL.rotation != null) {
            wingFL.rotation.rotateX(xRotL)
         }

         if (wingFR != null && wingFR.rotation != null) {
            wingFR.rotation.rotateX(xRotR)
         }

         val tailWingHL: BoneState = instance.getBone("move_tailWingHL")
         if (tailWingHL != null && tailWingHL.rotation != null) {
            tailWingHL.rotation.rotateX(Mth.lerp(partialTicks, entity.flap2LRotO, entity.flap2LRot) * (float) (Math.PI / 180.0))
         }

         val tailWingHR: BoneState = instance.getBone("move_tailWingHR")
         if (tailWingHR != null && tailWingHR.rotation != null) {
            tailWingHR.rotation.rotateX(Mth.lerp(partialTicks, entity.flap2RRotO, entity.flap2RRot) * (float) (Math.PI / 180.0))
         }

         val tailWingV: BoneState = instance.getBone("move_tailWingV")
         if (tailWingV != null && tailWingV.rotation != null) {
            tailWingV.rotation.rotateY(Mth.clamp(Mth.lerp(partialTicks, entity.flap3RotO, entity.flap3Rot), -20.0F, 20.0F) * (float) (Math.PI / 180.0))
         }

         val propeller: BoneState = instance.getBone("move_prop1")
         val propeller2: BoneState = instance.getBone("move_prop2")
         val propeller3: BoneState = instance.getBone("move_prop3")
         val propeller4: BoneState = instance.getBone("move_prop4")
         val rot: Float = Mth.lerp(partialTicks, entity.propellerRotO, entity.propellerRot)
         if (propeller != null && propeller.rotation != null) {
            propeller.rotation.rotateZ(rot)
         }

         if (propeller2 != null && propeller2.rotation != null) {
            propeller2.rotation.rotateZ(rot)
         }

         if (propeller3 != null && propeller3.rotation != null) {
            propeller3.rotation.rotateZ(rot)
         }

         if (propeller4 != null && propeller4.rotation != null) {
            propeller4.rotation.rotateZ(rot)
         }

         val player: LocalPlayer = localPlayer
         val hide: Boolean = player != null
            && entity === player.getVehicle()
            && entity.hasWeapon(entity.getSeatIndex(player as Entity))
            && (options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle)
            val gd: BoneState = instance.getBone("move_gd")
         if (gd != null) {
            gd.visible = !hide
         }
      }
   }
}

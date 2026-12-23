package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.Ju87Entity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class Ju87Renderer(manager: Context) : GeoVehicleRenderer(manager) {
   public open fun transformCustomModelPart(entity: Ju87Entity, instance: VehicleModelInstance, poseStack: PoseStack, entityYaw: Float, partialTicks: Float) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val root: BoneState = instance.getBone("root")
      if (root != null) {
         root.visible = !ClientEventHandler.zoomVehicle
            || !(entity.getFirstPassenger() == Minecraft.getInstance().player)
            || entity.getWeaponIndex(0) != 1 && entity.getWeaponIndex(0) != 2
         }

      if (!entity.isWreck()) {
         val wingLR: BoneState = instance.getBone("move_wingLR")
         val wingLR2: BoneState = instance.getBone("move_wingLR2")
         val wingLR3: BoneState = instance.getBone("move_wingLR3")
         if (wingLR != null && wingLR.rotation != null) {
            wingLR.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.getFlap2LRotO(), entity.getFlap2LRot()) * (float) (Math.PI / 180.0))
         }

         if (wingLR2 != null && wingLR2.rotation != null) {
            wingLR2.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.getFlap2LRotO(), entity.getFlap2LRot()) * (float) (Math.PI / 180.0))
         }

         if (wingLR3 != null && wingLR3.rotation != null) {
            wingLR3.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.getFlap2LRotO(), entity.getFlap2LRot()) * (float) (Math.PI / 180.0))
         }

         val wingRR: BoneState = instance.getBone("move_wingRR")
         val wingRR2: BoneState = instance.getBone("move_wingRR2")
         val wingRR3: BoneState = instance.getBone("move_wingRR3")
         if (wingRR != null && wingRR.rotation != null) {
            wingRR.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.getFlap2RRotO(), entity.getFlap2RRot()) * (float) (Math.PI / 180.0))
         }

         if (wingRR2 != null && wingRR2.rotation != null) {
            wingRR2.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.getFlap2RRotO(), entity.getFlap2RRot()) * (float) (Math.PI / 180.0))
         }

         if (wingRR3 != null && wingRR3.rotation != null) {
            wingRR3.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.getFlap2RRotO(), entity.getFlap2RRot()) * (float) (Math.PI / 180.0))
         }

         val wingLB: BoneState = instance.getBone("move_wingLB")
         if (wingLB != null && wingLB.rotation != null) {
            wingLB.rotation.rotateX(Mth.lerp(partialTicks, entity.getFlap2LRotO(), entity.getFlap2LRot()) * (float) (Math.PI / 180.0))
         }

         val wingRB: BoneState = instance.getBone("move_wingRB")
         if (wingRB != null && wingRB.rotation != null) {
            wingRB.rotation.rotateX(Mth.lerp(partialTicks, entity.getFlap2RRotO(), entity.getFlap2RRot()) * (float) (Math.PI / 180.0))
         }

         val breakerL: BoneState = instance.getBone("move_breakerL")
         val breakerR: BoneState = instance.getBone("move_breakerR")
         if (breakerL != null && breakerL.rotation != null) {
            breakerL.rotation.rotateX((float)2 * entity.getPlaneBreak() * (float) (Math.PI / 180.0))
         }

         if (breakerR != null && breakerR.rotation != null) {
            breakerR.rotation.rotateX((float)2 * entity.getPlaneBreak() * (float) (Math.PI / 180.0))
         }

         val tailWing: BoneState = instance.getBone("move_tailWing")
         if (tailWing != null && tailWing.rotation != null) {
            tailWing.rotation
               .rotateY(Mth.clamp(Mth.lerp(partialTicks, entity.getFlap3RotO(), entity.getFlap3Rot()), -20.0F, 20.0F) * (float) (Math.PI / 180.0))
            }

         val propeller: BoneState = instance.getBone("move_propeller")
         val propeller2: BoneState = instance.getBone("move_propeller2")
         val propeller3: BoneState = instance.getBone("move_propeller3")
         if (propeller != null && propeller.rotation != null) {
            propeller.rotation.rotateZ(-Mth.lerp(partialTicks, entity.getPropellerRotO(), entity.getPropellerRot()))
         }

         val rot: Float = Mth.lerp(partialTicks, entity.smallPropellerO, entity.smallPropeller)
         if (propeller2 != null && propeller2.rotation != null) {
            propeller2.rotation.rotateZ(-rot)
         }

         if (propeller3 != null && propeller3.rotation != null) {
            propeller3.rotation.rotateZ(rot)
         }
      }
   }
}

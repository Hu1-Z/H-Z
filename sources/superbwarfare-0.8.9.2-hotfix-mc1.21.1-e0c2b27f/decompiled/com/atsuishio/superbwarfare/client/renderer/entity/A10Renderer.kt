package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class A10Renderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val root: BoneState = instance.getBone("root")
      if (root != null) {
         root.visible = !this.getHideForTurretControllerWhileZooming() || entity.getWeaponIndex(0) != 2
      }

      if (!entity.isWreck) {
         val wingLR: BoneState = instance.getBone("move_wingLR")
         if (wingLR != null && wingLR.rotation != null) {
            wingLR.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.flap1LRotO, entity.flap1LRot) * (float) (Math.PI / 180.0))
         }

         val wingRR: BoneState = instance.getBone("move_wingRR")
         if (wingRR != null && wingRR.rotation != null) {
            wingRR.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.flap1RRotO, entity.flap1RRot) * (float) (Math.PI / 180.0))
         }

         val wingLR2: BoneState = instance.getBone("move_wingLR2")
         if (wingLR2 != null && wingLR2.rotation != null) {
            wingLR2.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.flap1L2RotO, entity.flap1L2Rot) * (float) (Math.PI / 180.0))
         }

         val wingRR2: BoneState = instance.getBone("move_wingRR2")
         if (wingRR2 != null && wingRR2.rotation != null) {
            wingRR2.rotation.rotateX(1.5F * Mth.lerp(partialTicks, entity.flap1R2RotO, entity.flap1R2Rot) * (float) (Math.PI / 180.0))
         }

         val wingLB: BoneState = instance.getBone("move_wingLB")
         if (wingLB != null && wingLB.rotation != null) {
            wingLB.rotation.rotateX(Mth.lerp(partialTicks, entity.flap2LRotO, entity.flap2LRot) * (float) (Math.PI / 180.0))
         }

         val wingRB: BoneState = instance.getBone("move_wingRB")
         if (wingRB != null && wingRB.rotation != null) {
            wingRB.rotation.rotateX(Mth.lerp(partialTicks, entity.flap2RRotO, entity.flap2RRot) * (float) (Math.PI / 180.0))
         }

         val weiyiL: BoneState = instance.getBone("move_weiyiL")
         val weiyiR: BoneState = instance.getBone("move_weiyiR")
         if (weiyiL != null && weiyiL.rotation != null) {
            weiyiL.rotation.rotateY(Mth.clamp(Mth.lerp(partialTicks, entity.flap3RotO, entity.flap3Rot), -20.0F, 20.0F) * (float) (Math.PI / 180.0))
         }

         if (weiyiR != null && weiyiR.rotation != null) {
            weiyiR.rotation.rotateY(Mth.clamp(Mth.lerp(partialTicks, entity.flap3RotO, entity.flap3Rot), -20.0F, 20.0F) * (float) (Math.PI / 180.0))
         }

         val qianzhou: BoneState = instance.getBone("move_qianzhou")
         val qianzhou2: BoneState = instance.getBone("move_qianzhou2")
         if (qianzhou != null && qianzhou.rotation != null) {
            qianzhou.rotation.rotateZ(Mth.lerp(partialTicks, entity.propellerRotO, entity.propellerRot))
         }

         if (qianzhou2 != null && qianzhou2.rotation != null) {
            qianzhou2.rotation.rotateZ(Mth.lerp(partialTicks, entity.propellerRotO, entity.propellerRot))
         }
      }
   }
}

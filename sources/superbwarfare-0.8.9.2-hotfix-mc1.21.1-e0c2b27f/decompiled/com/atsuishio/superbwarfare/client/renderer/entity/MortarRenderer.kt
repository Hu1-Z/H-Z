package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3

public class MortarRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      val paoguan: BoneState = instance.getBone("move_paoguan")
      val monitor: BoneState = instance.getBone("move_monitor")
      val jiaojia: BoneState = instance.getBone("move_jiaojia")
      val headPitch: Float = -Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())
      if (paoguan != null && paoguan.rotation != null) {
         paoguan.rotation.rotationX(headPitch * (float) (Math.PI / 180.0))
      }

      if (jiaojia != null && jiaojia.rotation != null) {
         jiaojia.rotation.rotationX((float)-2 * ((headPitch - ((float)10 - headPitch * 0.1F)) * (float) (Math.PI / 180.0)))
      }

      if (monitor != null) {
         val var10001: Any = entity.getEntityData().get(MortarEntity.INTELLIGENT)
         monitor.visible = var10001 as java.lang.Boolean
      }
   }

   public override fun rotateVehicleAxis(entity: VehicleEntity, poseStack: PoseStack, entityYaw: Float, partialTicks: Float) {
      val root: Vec3 = Vec3(0.0, entity.rotateOffsetHeight, 0.0)
      poseStack.rotateAround(Axis.YP.rotationDegrees(-entityYaw + (float)180), (float)root.x, (float)root.y, (float)root.z)
   }
}

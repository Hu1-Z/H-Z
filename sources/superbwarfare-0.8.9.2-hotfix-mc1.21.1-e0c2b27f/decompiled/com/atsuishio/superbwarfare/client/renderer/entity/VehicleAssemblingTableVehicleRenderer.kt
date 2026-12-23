package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3

public class VehicleAssemblingTableVehicleRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun rotateVehicleAxis(entity: VehicleEntity, poseStack: PoseStack, entityYaw: Float, partialTicks: Float) {
      poseStack.translate(0.5, 0.0, -0.5)
      val root: Vec3 = Vec3(-0.5, 0.5, 0.5)
      poseStack.rotateAround(Axis.YP.rotationDegrees(-entityYaw + (float)180), (float)root.x, (float)root.y, (float)root.z)
      poseStack.rotateAround(Axis.XP.rotationDegrees(-Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())), (float)root.x, (float)root.y, (float)root.z)
      poseStack.rotateAround(Axis.ZP.rotationDegrees(-Mth.lerp(partialTicks, entity.prevRoll, entity.roll)), (float)root.x, (float)root.y, (float)root.z)
   }
}

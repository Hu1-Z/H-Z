package com.atsuishio.superbwarfare.client.renderer.special

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.OBB
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Quaternionf
import org.joml.Vector3d

public object OBBRenderer {
   public fun render(
      entity: VehicleEntity,
      obbList: MutableList<OBB>,
      poseStack: PoseStack,
      buffer: VertexConsumer,
      red: Float,
      green: Float,
      blue: Float,
      alpha: Float,
      pPartialTicks: Float
   ) {
      val position: Vec3 = entity.position()

      for (obb in obbList) {
         val center: Vector3d = obb.center
         val halfExtents: Vector3d = obb.extents
         val rotation: Quaterniond = obb.rotation
         if (obb.part === OBB.Part.INTERACTIVE) {
            this.renderOBB(
               poseStack,
               buffer,
               center.x() - position.x(),
               center.y() - position.y(),
               center.z() - position.z(),
               rotation,
               halfExtents.x(),
               halfExtents.y(),
               halfExtents.z(),
               1.0F,
               0.8F,
               0.0F,
               1.0F
            )
         } else if (obb.part === OBB.Part.COLLISION) {
            this.renderOBB(
               poseStack,
               buffer,
               center.x() - position.x(),
               center.y() - position.y(),
               center.z() - position.z(),
               rotation,
               halfExtents.x(),
               halfExtents.y(),
               halfExtents.z(),
               1.0F,
               0.0F,
               0.0F,
               1.0F
            )
         } else {
            this.renderOBB(
               poseStack,
               buffer,
               center.x() - position.x(),
               center.y() - position.y(),
               center.z() - position.z(),
               rotation,
               halfExtents.x(),
               halfExtents.y(),
               halfExtents.z(),
               red,
               green,
               blue,
               alpha
            )
         }
      }
   }

   public fun renderOBB(
      poseStack: PoseStack,
      buffer: VertexConsumer,
      centerX: Double,
      centerY: Double,
      centerZ: Double,
      rotation: Quaterniond,
      halfX: Double,
      halfY: Double,
      halfZ: Double,
      red: Float,
      green: Float,
      blue: Float,
      alpha: Float
   ) {
      poseStack.pushPose()
      poseStack.translate(centerX, centerY, centerZ)
      poseStack.mulPose(Quaternionf(rotation.x, rotation.y, rotation.z, rotation.w))
      LevelRenderer.renderLineBox(poseStack, buffer, -halfX, -halfY, -halfZ, halfX, halfY, halfZ, red, green, blue, alpha)
      poseStack.popPose()
   }
}

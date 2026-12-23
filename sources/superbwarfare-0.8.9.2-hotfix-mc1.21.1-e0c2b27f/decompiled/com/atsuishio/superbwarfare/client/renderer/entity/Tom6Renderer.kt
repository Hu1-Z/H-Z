package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.Tom6Entity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.block.BlockRenderDispatcher
import net.minecraft.client.renderer.entity.TntMinecartRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.world.level.block.Blocks

public class Tom6Renderer(manager: Context) : GeoVehicleRenderer(manager) {
   private final val blockRenderer: BlockRenderDispatcher

   init {
      val var10001: BlockRenderDispatcher = manager.getBlockRenderDispatcher()
      this.blockRenderer = var10001
   }

   public open fun renderCustomPart(
      entity: Tom6Entity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float,
      buffer: MultiBufferSource,
      packedLight: Int
   ) {
      if (entity.hasMelon) {
         poseStack.pushPose()
         poseStack.scale(0.85F, 0.85F, 0.85F)
         poseStack.pushPose()
         poseStack.translate(0.0, 0.7, 0.0)
         poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F))
         poseStack.translate(-0.5, -0.5, 0.5)
         poseStack.mulPose(Axis.YP.rotationDegrees(90.0F))
         TntMinecartRenderer.renderWhiteSolidBlock(this.blockRenderer, Blocks.MELON.defaultBlockState(), poseStack, buffer, packedLight, false)
         poseStack.popPose()
         poseStack.popPose()
      }
   }
}

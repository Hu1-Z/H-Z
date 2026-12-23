package com.atsuishio.superbwarfare.client.renderer.block

import com.atsuishio.superbwarfare.block.ChargingStationBlock
import com.atsuishio.superbwarfare.block.entity.ChargingStationBlockEntity
import com.atsuishio.superbwarfare.client.renderer.ModRenderTypes
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Matrix4f

@OnlyIn(Dist.CLIENT)
public class ChargingStationBlockEntityRenderer : BlockEntityRenderer<ChargingStationBlockEntity> {
   public open fun render(
      pBlockEntity: ChargingStationBlockEntity,
      pPartialTick: Float,
      pPoseStack: PoseStack,
      pBuffer: MultiBufferSource,
      pPackedLight: Int,
      pPackedOverlay: Int
   ) {
      if (pBlockEntity.getBlockState().getValue(ChargingStationBlock.Companion.SHOW_RANGE as Property) as java.lang.Boolean) {
         pPoseStack.pushPose()
         val pos: BlockPos = pBlockEntity.getBlockPos()
         pPoseStack.translate(-((float)pos.getX()), -((float)pos.getY()), -((float)pos.getZ()))
         val aabb: AABB = AABB(pos).inflate((double)ChargingStationBlockEntity.CHARGE_RADIUS)
         val startX: Float = (float)aabb.minX - 0.001F
         val startY: Float = (float)aabb.minY - 0.001F
         val startZ: Float = (float)aabb.minZ - 0.001F
         val endX: Float = (float)aabb.maxX + 0.001F
         val endY: Float = (float)aabb.maxY + 0.001F
         val endZ: Float = (float)aabb.maxZ + 0.001F
         val builder: VertexConsumer = pBuffer.getBuffer(ModRenderTypes.BLOCK_OVERLAY)
         val m4f: Matrix4f = pPoseStack.last().pose()
         builder.addVertex(m4f, startX, startY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, endY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, endY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, startY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, startY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, startY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, endY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, endY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, startY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, endY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, endY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, startY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, startY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, startY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, endY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, endY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, endY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, endY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, endY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, endY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, startY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, startY, startZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, endX, startY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         builder.addVertex(m4f, startX, startY, endZ).setColor(0.0F, 1.0F, 0.0F, 0.2F)
         pPoseStack.popPose()
      }
   }

   public open fun shouldRenderOffScreen(pBlockEntity: ChargingStationBlockEntity): Boolean {
      return true
   }

   public open fun shouldRender(pBlockEntity: ChargingStationBlockEntity, pCameraPos: Vec3): Boolean {
      return true
   }
}

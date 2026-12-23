package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.entity.projectile.PrismaticBoltEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation

public class PrismaticBoltEntityRenderer(pContext: Context) : EntityRenderer(pContext) {
   protected open fun getBlockLightLevel(pEntity: PrismaticBoltEntity, pPos: BlockPos): Int {
      return 15
   }

   public open fun render(
      pEntity: PrismaticBoltEntity,
      pEntityYaw: Float,
      pPartialTicks: Float,
      pMatrixStack: PoseStack,
      pBuffer: MultiBufferSource,
      pPackedLight: Int
   ) {
      pMatrixStack.pushPose()
      pMatrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation())
      pMatrixStack.mulPose(Axis.YP.rotationDegrees(180.0F))
      pMatrixStack.rotateAround(Axis.ZP.rotationDegrees(pEntity.randomAngle), 0.0F, 0.0F, 0.0F)
      val lastPose: Pose = pMatrixStack.last()
      val ySpeed: Float = 5 - 2.5F * pEntity.getLerpTick(pPartialTicks)
      val consumer: VertexConsumer = pBuffer.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE))
      val var10000: PrismaticBoltEntityRenderer.Companion = Companion
      var10000.vertex(consumer, lastPose, pPackedLight, -1.5F, -1.5F + ySpeed, 0, 1)
      Companion.vertex(consumer, lastPose, pPackedLight, 1.5F, -1.5F + ySpeed, 1, 1)
      Companion.vertex(consumer, lastPose, pPackedLight, 1.5F, 1.5F + ySpeed, 1, 0)
      Companion.vertex(consumer, lastPose, pPackedLight, -1.5F, 1.5F + ySpeed, 0, 0)
      pMatrixStack.popPose()
      super.render(pEntity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight)
   }

   public open fun shouldRender(pLivingEntity: PrismaticBoltEntity, pCamera: Frustum, pCamX: Double, pCamY: Double, pCamZ: Double): Boolean {
      return true
   }

   public open fun getTextureLocation(pEntity: PrismaticBoltEntity): ResourceLocation {
      return TEXTURE
   }

   public companion object {
      public final val TEXTURE: ResourceLocation

      private fun vertex(pConsumer: VertexConsumer, pPose: Pose, pLightmapUV: Int, pX: Float, pY: Float, pU: Int, pV: Int) {
         pConsumer.addVertex(pPose, pX, pY, 0.0F)
            .setColor(255, 255, 255, 255)
            .setUv((float)pU, (float)pV)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(pLightmapUV)
            .setNormal(pPose, 0.0F, 1.0F, 0.0F)
         }
   }
}

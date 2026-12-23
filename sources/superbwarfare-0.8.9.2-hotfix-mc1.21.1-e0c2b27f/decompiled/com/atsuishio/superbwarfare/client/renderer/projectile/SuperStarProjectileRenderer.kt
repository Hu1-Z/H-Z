package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.entity.projectile.SuperStarProjectileEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

public class SuperStarProjectileRenderer(pContext: Context) : EntityRenderer(pContext) {
   protected open fun getBlockLightLevel(pEntity: SuperStarProjectileEntity, pPos: BlockPos): Int {
      return 15
   }

   public open fun render(
      pEntity: SuperStarProjectileEntity,
      pEntityYaw: Float,
      pPartialTicks: Float,
      pMatrixStack: PoseStack,
      pBuffer: MultiBufferSource,
      pPackedLight: Int
   ) {
      pMatrixStack.pushPose()
      pMatrixStack.translate(0.0, Math.min(-0.75 + (double)pEntity.tickCount * 0.05, 0.0), 0.0)
      val viewXRot: Boolean = mc.gameRenderer.getMainCamera().getXRot() > 0.0F
      pMatrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation())
      pMatrixStack.mulPose(Axis.XP.rotationDegrees(if (viewXRot) -90.0F else 90.0F))
      pMatrixStack.translate(0.0F, -1.0F, 0.0F)
      pMatrixStack.mulPose(Axis.YP.rotationDegrees(pEntity.getLerpTick(pPartialTicks) * (float)(if (viewXRot) 18 else -18)))
      val lastPose: Pose = pMatrixStack.last()
      val consumer: VertexConsumer = pBuffer.getBuffer(RenderType.entityCutoutNoCull(this.getTextureLocation(pEntity)))
      val var10000: SuperStarProjectileRenderer.Companion = Companion
      var10000.vertex(consumer, lastPose, pPackedLight, -0.5F, -0.5F, 0, 1)
      Companion.vertex(consumer, lastPose, pPackedLight, 0.5F, -0.5F, 1, 1)
      Companion.vertex(consumer, lastPose, pPackedLight, 0.5F, 0.5F, 1, 0)
      Companion.vertex(consumer, lastPose, pPackedLight, -0.5F, 0.5F, 0, 0)
      pMatrixStack.popPose()
      super.render(pEntity as Entity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight)
   }

   public open fun getTextureLocation(pEntity: SuperStarProjectileEntity): ResourceLocation {
      return TEXTURE
   }

   public companion object {
      public final val TEXTURE: ResourceLocation

      private fun vertex(pConsumer: VertexConsumer, pose: Pose, pLightmapUV: Int, pX: Float, pY: Float, pU: Int, pV: Int) {
         pConsumer.addVertex(pose, pX, 0.0F, pY)
            .setColor(255, 255, 0, 255)
            .setUv((float)pU, (float)pV)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(pLightmapUV)
            .setNormal(pose, 0.0F, 1.0F, 0.0F)
         }
   }
}

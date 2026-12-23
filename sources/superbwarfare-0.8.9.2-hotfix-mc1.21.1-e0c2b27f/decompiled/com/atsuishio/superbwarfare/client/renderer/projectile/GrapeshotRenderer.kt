package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.entity.projectile.GrapeshotEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

public class GrapeshotRenderer(pContext: Context) : EntityRenderer(pContext) {
   public open fun render(
      pEntity: GrapeshotEntity,
      pEntityYaw: Float,
      pPartialTicks: Float,
      pMatrixStack: PoseStack,
      pBuffer: MultiBufferSource,
      pPackedLight: Int
   ) {
      pMatrixStack.pushPose()
      pMatrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation())
      pMatrixStack.mulPose(Axis.YP.rotationDegrees(180.0F))
      val lastPose: Pose = pMatrixStack.last()
      val consumer: VertexConsumer = pBuffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(pEntity)))
      val var10000: GrapeshotRenderer.Companion = Companion
      var10000.vertex(consumer, lastPose, pPackedLight, 0.0F, 0.0F, 0, 1)
      Companion.vertex(consumer, lastPose, pPackedLight, 1.0F, 0.0F, 1, 1)
      Companion.vertex(consumer, lastPose, pPackedLight, 1.0F, 1.0F, 1, 0)
      Companion.vertex(consumer, lastPose, pPackedLight, 0.0F, 1.0F, 0, 0)
      pMatrixStack.popPose()
      super.render(pEntity as Entity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight)
   }

   public open fun getTextureLocation(pEntity: GrapeshotEntity): ResourceLocation {
      return TEXTURE
   }

   public companion object {
      public final val TEXTURE: ResourceLocation

      private fun vertex(pConsumer: VertexConsumer, pPose: Pose, pLightmapUV: Int, pX: Float, pY: Float, pU: Int, pV: Int) {
         pConsumer.addVertex(pPose, pX - 0.5F, pY - 0.25F, 0.0F)
            .setColor(255, 255, 255, 255)
            .setUv((float)pU, (float)pV)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(pLightmapUV)
            .setNormal(pPose, 0.0F, 1.0F, 0.0F)
         }
   }
}

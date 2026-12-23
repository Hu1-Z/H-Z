package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.entity.projectile.Blu43Entity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation

public class Blu43Renderer(renderManager: Context) : EntityRenderer(renderManager) {
   public open fun getTextureLocation(pEntity: Blu43Entity): ResourceLocation {
      return TEXTURE
   }

   public open fun render(entityIn: Blu43Entity, entityYaw: Float, pPartialTick: Float, poseStack: PoseStack, bufferIn: MultiBufferSource, packedLightIn: Int) {
      val var10000: BakedModelInstance = entityIn.modelInstance
      if (var10000 != null) {
         poseStack.pushPose()
         poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw + 180.0F))
         var10000.renderToBuffer(
            poseStack, bufferIn.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(entityIn))), packedLightIn, OverlayTexture.NO_OVERLAY
         )
         poseStack.popPose()
      }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}

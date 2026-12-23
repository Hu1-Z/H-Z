package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.entity.projectile.Tm62Entity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth

public class Tm62Renderer(renderManager: Context) : EntityRenderer(renderManager) {
   public open fun render(entityIn: Tm62Entity, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, bufferIn: MultiBufferSource, packedLightIn: Int) {
      val var10000: BakedModelInstance = entityIn.modelInstance
      if (var10000 != null) {
         poseStack.pushPose()
         poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()) + 180.0F))
         var10000.renderToBuffer(
            poseStack, bufferIn.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(entityIn))), packedLightIn, OverlayTexture.NO_OVERLAY
         )
         poseStack.popPose()
      }
   }

   public open fun getTextureLocation(pEntity: Tm62Entity): ResourceLocation {
      return TEXTURE
   }

   protected open fun shouldShowName(pEntity: Tm62Entity): Boolean {
      return false
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}

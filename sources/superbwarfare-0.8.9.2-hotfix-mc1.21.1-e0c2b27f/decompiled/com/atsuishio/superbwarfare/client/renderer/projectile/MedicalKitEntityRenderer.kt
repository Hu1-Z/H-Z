package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.entity.projectile.MedicalKitEntity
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

public class MedicalKitEntityRenderer(renderManager: Context) : EntityRenderer(renderManager) {
   init {
      this.shadowRadius = 0.0F
   }

   protected open fun shouldShowName(pEntity: MedicalKitEntity): Boolean {
      return false
   }

   public open fun render(
      entityIn: MedicalKitEntity,
      entityYaw: Float,
      partialTicks: Float,
      poseStack: PoseStack,
      bufferIn: MultiBufferSource,
      packedLightIn: Int
   ) {
      val var10000: BakedModelInstance = entityIn.modelInstance
      if (var10000 != null) {
         poseStack.pushPose()
         if (entityIn.getDeltaMovement().lengthSqr() > 0.0) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw + 180.0F))
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot()) + (float)90))
         }

         var10000.renderToBuffer(
            poseStack, bufferIn.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(entityIn))), packedLightIn, OverlayTexture.NO_OVERLAY
         )
         poseStack.popPose()
      }
   }

   public open fun getTextureLocation(pEntity: MedicalKitEntity): ResourceLocation {
      return TEXTURE
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}

package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.animation.entity.TargetAnimationInstance
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.maydaymemory.mae.blend.EulerAdditiveBlender
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation

public class TargetRenderer(renderManager: Context) : EntityRenderer(renderManager) {
   public open fun getTextureLocation(pEntity: TargetEntity): ResourceLocation {
      return TEXTURE
   }

   public open fun render(entity: TargetEntity, entityYaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val var10000: TargetAnimationInstance = entity.animationInstance
      if (var10000 != null) {
         val var13: BakedModelInstance = entity.modelInstance
         if (var13 != null) {
            poseStack.pushPose()
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F))
            poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getViewYRot(partialTick)))
            val vertexConsumer: VertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(entity)))
            var10000.context.setPartialTick(partialTick)
            var10000.tick()
            var13.applyPose(BLENDER.blend(var13.getBindPose(), var10000.getPose()))
            var13.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.pack(0.0F, entity.hurtTime > 0 || entity.deathTime > 0))
            poseStack.pushPose()
            var13.renderSingleBonePass(
               poseStack,
               var13.getIndex("move_ba"),
               buffer.getBuffer(RenderType.eyes(TEXTURE_E)),
               packedLight,
               OverlayTexture.NO_OVERLAY,
               1.0F,
               1.0F,
               1.0F,
               1.0F,
               true,
               false
            )
            poseStack.popPose()
            poseStack.popPose()
         }
      }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val TEXTURE_E: ResourceLocation
      public final val BLENDER: EulerAdditiveBlender
   }
}

package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.animation.entity.Ptkm1rAnimationInstance
import com.atsuishio.superbwarfare.entity.projectile.Ptkm1rEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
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
import net.minecraft.util.Mth
import org.joml.Quaternionfc

public class Ptkm1rRenderer(renderManager: Context) : EntityRenderer(renderManager) {
   protected open fun shouldShowName(pEntity: Ptkm1rEntity): Boolean {
      return false
   }

   public open fun getTextureLocation(pEntity: Ptkm1rEntity): ResourceLocation {
      return TEXTURE
   }

   public open fun render(entity: Ptkm1rEntity, entityYaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val var10000: BakedModelInstance = entity.modelInstance
      if (var10000 != null) {
         val var13: Ptkm1rAnimationInstance = entity.animationInstance
         if (var13 != null) {
            poseStack.pushPose()
            val vertexConsumer: VertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(entity)))
            var13.context.setPartialTick(partialTick)
            var13.tick()
            var10000.applyPose(BLENDER.blend(var10000.getBindPose(), var13.getPose()))
            val bodyBone: BoneState = var10000.getBone("move_body")
            if (bodyBone != null && bodyBone.rotation != null) {
               bodyBone.rotation.mul(Axis.YP.rotationDegrees(-entityYaw) as Quaternionfc)
            }

            val zhuBone: BoneState = var10000.getBone("move_zhu2")
            if (zhuBone != null && zhuBone.rotation != null) {
               zhuBone.rotation.mul(Axis.XP.rotationDegrees(-0.5F * Mth.lerp(partialTick, entity.xRotO, entity.getXRot())) as Quaternionfc)
            }

            var10000.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY)
            poseStack.popPose()
         }
      }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val BLENDER: EulerAdditiveBlender
   }
}

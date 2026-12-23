package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.animation.entity.SenpaiAnimationInstance
import com.atsuishio.superbwarfare.entity.living.SenpaiEntity
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.maydaymemory.mae.blend.EulerAdditiveBlender
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation

public class SenpaiRenderer(renderManager: Context) : EntityRenderer(renderManager) {
   init {
      this.shadowRadius = 0.5F
   }

   public open fun getTextureLocation(pEntity: SenpaiEntity): ResourceLocation {
      return TEXTURE
   }

   public open fun render(pEntity: SenpaiEntity, pEntityYaw: Float, pPartialTick: Float, pPoseStack: PoseStack, pBuffer: MultiBufferSource, pPackedLight: Int) {
      val var10000: SenpaiAnimationInstance = pEntity.animationInstance
      if (var10000 != null) {
         val var9: BakedModelInstance = pEntity.modelInstance
         if (var9 != null) {
            pPoseStack.pushPose()
            pPoseStack.mulPose(Axis.YP.rotationDegrees(180.0F))
            pPoseStack.mulPose(Axis.YP.rotationDegrees(-pEntity.getViewYRot(pPartialTick)))
            var10000.context.setPartialTick(pPartialTick)
            var10000.tick()
            var9.applyPose(BLENDER.blend(var9.getBindPose(), var10000.getPose()))
            var9.renderToBuffer(
               pPoseStack,
               pBuffer,
               RenderType.entityCutout(this.getTextureLocation(pEntity)),
               BedrockModelRenderTypes.polyMeshCutout(this.getTextureLocation(pEntity)),
               pPackedLight,
               OverlayTexture.pack(0.0F, pEntity.hurtTime > 0 || pEntity.deathTime > 0)
            )
            pPoseStack.popPose()
         }
      }
   }

   public companion object {
      public final var TEXTURE: ResourceLocation
         internal set

      public final val BLENDER: EulerAdditiveBlender
   }
}

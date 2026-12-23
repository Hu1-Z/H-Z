package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.entity.living.SteelCoilEntity
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import org.joml.Quaternionfc

public class SteelCoilRenderer(renderManager: Context) : EntityRenderer(renderManager) {
   public open fun render(entity: SteelCoilEntity, entityYaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val var10000: BakedModelInstance = entity.modelInstance
      if (var10000 != null) {
         val var9: BoneState = var10000.getBone("move_main")
         if (var9 != null) {
            poseStack.pushPose()
            poseStack.scale(2.0F, 2.0F, 2.0F)
            poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw + 180.0F))
            var9.rotation.mul(Axis.XP.rotationDegrees(-entity.getRotation(partialTick)) as Quaternionfc)
            var10000.renderToBuffer(
               poseStack,
               buffer,
               RenderType.entityCutout(this.getTextureLocation(entity)),
               BedrockModelRenderTypes.polyMeshCutout(this.getTextureLocation(entity)),
               packedLight,
               OverlayTexture.NO_OVERLAY
            )
            poseStack.popPose()
         }
      }
   }

   public open fun getTextureLocation(entity: SteelCoilEntity): ResourceLocation {
      return if (entity.getUUID().getLeastSignificantBits() % 810 == 0L) TEXTURE_ALTER else TEXTURE
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val TEXTURE_ALTER: ResourceLocation
   }
}

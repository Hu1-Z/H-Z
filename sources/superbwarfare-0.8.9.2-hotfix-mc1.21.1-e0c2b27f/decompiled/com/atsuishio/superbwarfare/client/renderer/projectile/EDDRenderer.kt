package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.projectile.EDDEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation

public class EDDRenderer(renderManager: Context) : EntityRenderer(renderManager) {
   public open fun render(entity: EDDEntity, yaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val var10000: BakedModelInstance = entity.modelInstance
      if (var10000 != null) {
         val var10: BoneState = var10000.getBone("move_laser")
         if (var10 != null) {
            poseStack.pushPose()
            val direction: Direction = entity.getDirection()
            poseStack.mulPose(Axis.XP.rotationDegrees(180.0F))
            poseStack.mulPose(Axis.YN.rotationDegrees(direction.toYRot() + 180.0F))
            if (direction === Direction.EAST || direction === Direction.WEST) {
               poseStack.mulPose(Axis.YP.rotationDegrees(180.0F))
            }

            if (!entity.isFacingLeft()) {
               poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F))
            }

            var10.visible = entity.tickCount <= 20
            var10.zScale = (ExplosionConfig.EDD_TRACE_RANGE.get() as java.lang.Number).intValue()
            var10000.renderToBuffer(
               poseStack, buffer.getBuffer(RenderType.entityCutout(this.getTextureLocation(entity))), packedLight, OverlayTexture.NO_OVERLAY
            )
            poseStack.popPose()
         }
      }
   }

   public open fun getTextureLocation(entity: EDDEntity): ResourceLocation {
      return if (entity.getUUID().getLeastSignificantBits() % 191 == 0L) TEXTURE_ALTER else TEXTURE
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val TEXTURE_ALTER: ResourceLocation
   }
}

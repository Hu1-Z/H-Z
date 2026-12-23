package com.atsuishio.superbwarfare.client.renderer.block

import com.atsuishio.superbwarfare.block.entity.FuMO25BlockEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import org.joml.Quaternionfc

public class FuMO25BlockEntityRenderer : BlockEntityRenderer<FuMO25BlockEntity> {
   public open fun render(
      blockEntity: FuMO25BlockEntity,
      partialTick: Float,
      poseStack: PoseStack,
      buffer: MultiBufferSource,
      packedLight: Int,
      packedOverlay: Int
   ) {
      val var10000: BakedModelInstance = blockEntity.modelInstance
      if (var10000 != null) {
         val var9: BoneState = var10000.getBone("rolling")
         if (var9 != null) {
            poseStack.pushPose()
            var10000.resetPose()
            poseStack.translate(0.5, 0.0, 0.5)
            var9.rotation.mul(Axis.YN.rotationDegrees(Mth.lerp(partialTick, (float)blockEntity.tickO, (float)blockEntity.tick)) as Quaternionfc)
            var10000.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(TEXTURE)), packedLight, packedOverlay)
            poseStack.popPose()
         }
      }
   }

   public open fun getViewDistance(): Int {
      return 256
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val MODEL: ResourceLocation
   }
}

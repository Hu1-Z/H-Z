package com.atsuishio.superbwarfare.client.renderer.block

import com.atsuishio.superbwarfare.block.LuckyContainerBlock
import com.atsuishio.superbwarfare.block.entity.LuckyContainerBlockEntity
import com.atsuishio.superbwarfare.client.animation.block.LuckyContainerBlockAnimationInstance
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.maydaymemory.mae.blend.EulerAdditiveBlender
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.state.properties.Property

public class LuckyContainerBlockEntityRenderer : BlockEntityRenderer<LuckyContainerBlockEntity> {
   public open fun render(
      blockEntity: LuckyContainerBlockEntity,
      partialTick: Float,
      poseStack: PoseStack,
      buffer: MultiBufferSource,
      packedLight: Int,
      packedOverlay: Int
   ) {
      val var10000: BakedModelInstance = blockEntity.modelInstance
      if (var10000 != null) {
         if (blockEntity.animationInstance == null) {
            blockEntity.animationInstance = LuckyContainerBlockAnimationInstance(blockEntity)
         }

         val var10: LuckyContainerBlockAnimationInstance = blockEntity.animationInstance
         if (var10 != null) {
            poseStack.pushPose()
val var11: Direction = blockEntity.getBlockState().getValue(LuckyContainerBlock.FACING as Property) as Direction
var var12: Float
            when (if (var11 == null) -1 else LuckyContainerBlockEntityRenderer.WhenMappings.$EnumSwitchMapping$0[var11.ordinal()]) {
               1 -> var12 = -90.0F
               2 -> var12 = 180.0F
               3 -> var12 = 90.0F
               else -> var12 = 0.0F
            }

            poseStack.translate(0.5, 0.0, 0.5)
            poseStack.mulPose(Axis.YP.rotationDegrees(var12))
            var10.context.partialTick = partialTick
            var10.tick()
            var10000.applyPose(BLENDER.blend(var10000.getBindPose(), var10.getPose()))
            var10000.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(TEXTURE)), packedLight, packedOverlay)
            poseStack.popPose()
         }
      }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val MODEL: ResourceLocation
      public final val BLENDER: EulerAdditiveBlender
   }
}

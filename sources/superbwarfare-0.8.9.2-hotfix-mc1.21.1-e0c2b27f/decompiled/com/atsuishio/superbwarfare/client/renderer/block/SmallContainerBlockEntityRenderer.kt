package com.atsuishio.superbwarfare.client.renderer.block

import com.atsuishio.superbwarfare.block.SmallContainerBlock
import com.atsuishio.superbwarfare.block.entity.SmallContainerBlockEntity
import com.atsuishio.superbwarfare.client.animation.block.SmallContainerBlockAnimationInstance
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

public class SmallContainerBlockEntityRenderer : BlockEntityRenderer<SmallContainerBlockEntity> {
   public open fun render(
      blockEntity: SmallContainerBlockEntity,
      partialTick: Float,
      poseStack: PoseStack,
      buffer: MultiBufferSource,
      packedLight: Int,
      packedOverlay: Int
   ) {
      val var10000: BakedModelInstance = blockEntity.modelInstance
      if (var10000 != null) {
         if (blockEntity.animationInstance == null) {
            blockEntity.animationInstance = SmallContainerBlockAnimationInstance(blockEntity)
         }

         val var11: SmallContainerBlockAnimationInstance = blockEntity.animationInstance
         if (var11 != null) {
            poseStack.pushPose()
val var12: Direction = blockEntity.getBlockState().getValue(SmallContainerBlock.FACING as Property) as Direction
var var13: Float
            when (if (var12 == null) -1 else SmallContainerBlockEntityRenderer.WhenMappings.$EnumSwitchMapping$0[var12.ordinal()]) {
               1 -> var13 = -90.0F
               2 -> var13 = 180.0F
               3 -> var13 = 90.0F
               else -> var13 = 0.0F
            }

            poseStack.translate(0.5, 0.0, 0.5)
            poseStack.mulPose(Axis.YP.rotationDegrees(var13))
            var11.context.partialTick = partialTick
            var11.tick()
            var10000.applyPose(BLENDER.blend(var10000.getBindPose(), var11.getPose()))
            var10000.renderToBuffer(
               poseStack,
               buffer.getBuffer(
                  RenderType.entityTranslucent(if (blockEntity.lootTableSeed != 0L && blockEntity.lootTableSeed % (long)205 == 0L) TEXTURE_SUI else TEXTURE)
               ),
               packedLight,
               packedOverlay
            )
            poseStack.popPose()
         }
      }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val TEXTURE_SUI: ResourceLocation
      public final val MODEL: ResourceLocation
      public final val BLENDER: EulerAdditiveBlender
   }
}

package com.atsuishio.superbwarfare.client.renderer.block

import com.atsuishio.superbwarfare.block.BlueprintResearchTableBlock
import com.atsuishio.superbwarfare.block.entity.BlueprintResearchTableBlockEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.state.properties.BedPart
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionfc

public class BlueprintResearchTableBlockEntityRenderer : BlockEntityRenderer<BlueprintResearchTableBlockEntity> {
   public open fun render(
      blockEntity: BlueprintResearchTableBlockEntity,
      partialTick: Float,
      poseStack: PoseStack,
      buffer: MultiBufferSource,
      packedLight: Int,
      packedOverlay: Int
   ) {
      val var10000: BakedModelInstance = blockEntity.modelInstance
      if (var10000 != null) {
         val var10: BoneState = var10000.getBone("rolling")
         if (var10 != null) {
            poseStack.pushPose()
var10000.resetPose()
val var11: Direction = blockEntity.getBlockState().getValue(BlueprintResearchTableBlock.FACING as Property) as Direction
var var12: Float
            when (if (var11 == null) -1 else BlueprintResearchTableBlockEntityRenderer.WhenMappings.$EnumSwitchMapping$0[var11.ordinal()]) {
               1 -> var12 = -90.0F
               2 -> var12 = 180.0F
               3 -> var12 = 90.0F
               else -> var12 = 0.0F
            }

            poseStack.translate(0.5, 0.0, 0.5)
            poseStack.mulPose(Axis.YP.rotationDegrees(var12))
            if (blockEntity.crafting) {
               var10.rotation.mul(Axis.XP.rotationDegrees((float)(blockEntity.tick * 8) % 360.0F) as Quaternionfc)
            }

            var10000.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(TEXTURE)), packedLight, packedOverlay)
            var10000.renderToBuffer(poseStack, buffer.getBuffer(RenderType.eyes(TEXTURE_E)), packedLight, packedOverlay)
            poseStack.popPose()
         }
      }
   }

   public open fun shouldRender(pBlockEntity: BlueprintResearchTableBlockEntity, pCameraPos: Vec3): Boolean {
      return pBlockEntity.getBlockState().getValue(BlueprintResearchTableBlock.PART as Property) === BedPart.FOOT
   }

   public open fun getRenderBoundingBox(blockEntity: BlueprintResearchTableBlockEntity): AABB {
      val worldPosition: BlockPos = blockEntity.getBlockPos()
      return AABB(
         worldPosition.getX() - 1,
         worldPosition.getY(),
         worldPosition.getZ() - 1,
         worldPosition.getX() + 2,
         worldPosition.getY() + 2.0,
         worldPosition.getZ() + 2
      )
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val TEXTURE_E: ResourceLocation
      public final val MODEL: ResourceLocation
   }
}

package com.atsuishio.superbwarfare.client.renderer.block

import com.atsuishio.superbwarfare.block.VehicleAssemblingTableBlock
import com.atsuishio.superbwarfare.block.entity.VehicleAssemblingTableBlockEntity
import com.atsuishio.superbwarfare.block.property.BlockPart
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

public class VehicleAssemblingTableBlockEntityRenderer : BlockEntityRenderer<VehicleAssemblingTableBlockEntity> {
   public open fun render(
      blockEntity: VehicleAssemblingTableBlockEntity,
      partialTick: Float,
      poseStack: PoseStack,
      buffer: MultiBufferSource,
      packedLight: Int,
      packedOverlay: Int
   ) {
      val var10000: BakedModelInstance = blockEntity.modelInstance
      if (var10000 != null) {
         poseStack.pushPose()
val var9: Direction = blockEntity.getBlockState().getValue(VehicleAssemblingTableBlock.FACING as Property) as Direction
var var10: Float
         when (if (var9 == null) -1 else VehicleAssemblingTableBlockEntityRenderer.WhenMappings.$EnumSwitchMapping$0[var9.ordinal()]) {
            1 -> var10 = -90.0F
            2 -> var10 = 180.0F
            3 -> var10 = 90.0F
            else -> var10 = 0.0F
         }

         poseStack.translate(0.5, 0.0, 0.5)
         poseStack.mulPose(Axis.YP.rotationDegrees(var10))
         var10000.resetPose()
         var10000.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(TEXTURE)), packedLight, packedOverlay)
         val var11: Level = blockEntity.getLevel()
         if (var11 != null && var11.isNight()) {
            var10000.renderToBuffer(poseStack, buffer.getBuffer(RenderType.eyes(TEXTURE_E)), packedLight, packedOverlay)
         }

         poseStack.popPose()
      }
   }

   public open fun shouldRender(blockEntity: VehicleAssemblingTableBlockEntity, cameraPos: Vec3): Boolean {
      return blockEntity.getBlockState().getValue(VehicleAssemblingTableBlock.BLOCK_PART as Property) === BlockPart.FLB
   }

   public open fun getRenderBoundingBox(blockEntity: VehicleAssemblingTableBlockEntity): AABB {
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

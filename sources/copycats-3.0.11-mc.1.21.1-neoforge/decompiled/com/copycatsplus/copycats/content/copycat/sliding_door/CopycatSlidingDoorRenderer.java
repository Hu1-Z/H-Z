package com.copycatsplus.copycats.content.copycat.sliding_door;

import com.copycatsplus.copycats.CCCopycatPartialModels;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.IKineticCopycatBlockRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlock;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.Vec3;

public class CopycatSlidingDoorRenderer extends SafeBlockEntityRenderer<CopycatSlidingDoorBlockEntity> implements IKineticCopycatBlockRenderer {
   public CopycatSlidingDoorRenderer(Context context) {
   }

   protected void renderSafe(CopycatSlidingDoorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      BlockState blockState = be.getBlockState();
      if (be.shouldRenderSpecial(blockState)) {
         Direction facing = (Direction)blockState.getValue(DoorBlock.FACING);
         Direction movementDirection = facing.getClockWise();
         if (blockState.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT) {
            movementDirection = movementDirection.getOpposite();
         }

         float value = be.animation().getValue(partialTicks);
         float value2 = Mth.clamp(value * 10.0F, 0.0F, 1.0F);
         VertexConsumer vb = buffer.getBuffer(RenderType.translucentMovingBlock());
         Vec3 offset = Vec3.atLowerCornerOf(movementDirection.getNormal())
            .scale(value * value * 13.0F / 16.0F)
            .add(Vec3.atLowerCornerOf(facing.getNormal()).scale(value2 * 1.0F / 32.0F));
         if (((SlidingDoorBlock)blockState.getBlock()).isFoldingDoor()) {
            boolean flip = blockState.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT;

            for (boolean left : Iterate.trueAndFalse) {
               SuperByteBuffer partial = left ^ flip
                  ? IKineticCopycatBlockRenderer.super.getRotatedModel(CCCopycatPartialModels.FOLDING_DOOR_LEFT, be)
                  : IKineticCopycatBlockRenderer.super.getRotatedModel(CCCopycatPartialModels.FOLDING_DOOR_RIGHT, be);
               float f = flip ? -1.0F : 1.0F;
               ((SuperByteBuffer)partial.translate(0.0F, -0.001953125F, 0.0F)).translate(Vec3.atLowerCornerOf(facing.getNormal()).scale(value2 * 1.0F / 32.0F));
               partial.rotateCentered((float) (Math.PI / 180.0) * AngleHelper.horizontalAngle(facing.getClockWise()), Direction.UP);
               if (flip) {
                  partial.translate(0.0F, 0.0F, 1.0F);
               }

               partial.rotateYDegrees(91.0F * f * value * value);
               if (!left) {
                  ((SuperByteBuffer)partial.translate(0.0F, 0.0F, f / 2.0F)).rotateYDegrees(-181.0F * f * value * value);
               }

               if (flip) {
                  partial.translate(0.0F, 0.0F, -0.5F);
               }

               partial.light(light).renderInto(ms, vb);
            }
         } else {
            ((SuperByteBuffer)IKineticCopycatBlockRenderer.super.getRotatedModel(CCCopycatPartialModels.SLIDING_DOOR, be).translate(offset))
               .light(light)
               .renderInto(ms, vb);
         }
      }
   }
}

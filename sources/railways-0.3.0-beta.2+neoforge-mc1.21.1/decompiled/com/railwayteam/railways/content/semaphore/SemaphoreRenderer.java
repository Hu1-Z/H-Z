package com.railwayteam.railways.content.semaphore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.simibubi.create.foundation.render.RenderTypes;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class SemaphoreRenderer extends SafeBlockEntityRenderer<SemaphoreBlockEntity> {
   public SemaphoreRenderer(Context context) {
   }

   protected void renderSafe(SemaphoreBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      ms.pushPose();
      BlockState blockState = te.getBlockState();
      float yRot = AngleHelper.horizontalAngle((Direction)blockState.getValue(NixieTubeBlock.FACING)) + 180.0F;
      TransformStack<PoseTransformStack> msr = TransformStack.of(ms);
      ((PoseTransformStack)((PoseTransformStack)msr.center()).rotateYDegrees(yRot)).uncenter();
      boolean yellow = te.isDistantSignal;
      float pos = te.armPosition.getValue(partialTicks);
      float target = te.armPosition.getChaseTarget();
      pos = (2.0F * pos - 1.0F) * (target - 0.5F) + 0.5F;
      float fallTime = 0.3F;
      if (pos < fallTime) {
         pos = 1.0F - pos * pos / (fallTime * fallTime);
      } else {
         pos = (pos - fallTime) / (1.0F - fallTime);
         float bounce = (float)(Math.exp(-pos * 4.0) * Math.sin(pos * Math.PI * 3.0));
         float smoothing = 0.1F;
         bounce = (float)Math.sqrt(bounce * bounce + smoothing * smoothing) - smoothing;
         pos = bounce / 3.0F;
      }

      pos = -(2.0F * pos - 1.0F) * (target - 0.5F) + 0.5F;
      float angle = pos * 0.78F;
      boolean top = pos < 0.2;
      boolean bottom = pos > 0.8;
      boolean flipped = (Boolean)blockState.getValue(SemaphoreBlock.FLIPPED);
      boolean upside_down = (Boolean)blockState.getValue(SemaphoreBlock.UPSIDE_DOWN);
      PartialModel arm;
      if (upside_down) {
         arm = flipped
            ? (yellow ? CRBlockPartials.SEMAPHORE_ARM_YELLOW_FLIPPED_UPSIDE_DOWN : CRBlockPartials.SEMAPHORE_ARM_RED_FLIPPED_UPSIDE_DOWN)
            : (yellow ? CRBlockPartials.SEMAPHORE_ARM_YELLOW_UPSIDE_DOWN : CRBlockPartials.SEMAPHORE_ARM_RED_UPSIDE_DOWN);
      } else {
         arm = flipped
            ? (yellow ? CRBlockPartials.SEMAPHORE_ARM_YELLOW_FLIPPED : CRBlockPartials.SEMAPHORE_ARM_RED_FLIPPED)
            : (yellow ? CRBlockPartials.SEMAPHORE_ARM_YELLOW : CRBlockPartials.SEMAPHORE_ARM_RED);
      }

      ((SuperByteBuffer)CachedBuffers.partial(arm, blockState).light(light).rotateCentered(angle * (upside_down ? -1 : 1), Direction.EAST))
         .renderInto(ms, buffer.getBuffer(RenderType.solid()));
      float renderTime = AnimationTickHolder.getRenderTime(te.getLevel());
      top = top && (renderTime % 40.0F < 3.0F || te.isValid);
      if (top || bottom) {
         ms.pushPose();
         if (upside_down) {
            if (bottom) {
               ms.translate(0.5, 0.5625, 0.9375);
            } else {
               ms.translate(0.5, 0.25, 0.875);
            }
         } else if (bottom) {
            ms.translate(0.5, 0.4375, 0.9375);
         } else {
            ms.translate(0.5, 0.75, 0.875);
         }

         ((SuperByteBuffer)CachedBuffers.partial(
                  bottom ? AllPartialModels.SIGNAL_WHITE_GLOW : (yellow ? AllPartialModels.SIGNAL_YELLOW_GLOW : AllPartialModels.SIGNAL_RED_GLOW), blockState
               )
               .light(15728880)
               .disableDiffuse()
               .scale(1.5F, 2.0F, 2.0F))
            .renderInto(ms, buffer.getBuffer(RenderTypes.additive()));
         ((SuperByteBuffer)CachedBuffers.partial(
                  bottom ? CRBlockPartials.SEMAPHORE_LAMP_WHITE : (yellow ? CRBlockPartials.SEMAPHORE_LAMP_YELLOW : CRBlockPartials.SEMAPHORE_LAMP_RED),
                  blockState
               )
               .light(15728880)
               .disableDiffuse()
               .scale(1.0625F))
            .renderInto(ms, buffer.getBuffer(RenderType.solid()));
         ms.popPose();
      }

      ms.popPose();
   }
}

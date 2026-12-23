package com.railwayteam.railways.content.coupling.coupler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.mixin.AccessorTrackTargetingBehavior;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.util.CustomTrackOverlayRendering;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TrackCouplerRenderer extends SmartBlockEntityRenderer<TrackCouplerBlockEntity> {
   public TrackCouplerRenderer(Context context) {
      super(context);
   }

   @Nullable
   public static PartialModel getCouplerOverlayModel(TrackCouplerBlockEntity te) {
      if (te.areEdgePointsOk()) {
         TrackCouplerBlockEntity.AllowedOperationMode mode = te.getAllowedOperationMode();
         if (mode.canCouple && mode.canDecouple) {
            return CRBlockPartials.COUPLER_BOTH;
         } else if (mode.canCouple) {
            return CRBlockPartials.COUPLER_COUPLE;
         } else {
            return mode.canDecouple ? CRBlockPartials.COUPLER_DECOUPLE : null;
         }
      } else {
         return CRBlockPartials.COUPLER_NONE;
      }
   }

   protected void renderSafe(TrackCouplerBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(te, partialTicks, ms, buffer, light, overlay);
      this.renderEdgePoint(te, ms, buffer, light, overlay, te.edgePoint);
      this.renderEdgePoint(te, ms, buffer, light, overlay, te.secondEdgePoint);
   }

   private void renderEdgePoint(
      TrackCouplerBlockEntity te, PoseStack ms, MultiBufferSource buffer, int light, int overlay, TrackTargetingBehaviour<TrackCoupler> target
   ) {
      BlockPos pos = te.getBlockPos();
      boolean offsetToSide = CustomTrackOverlayRendering.overlayWillOverlap(target);
      BlockPos targetPosition = target.getGlobalPosition();
      AxisDirection targetDirection = target.getTargetDirection();
      Level level = te.getLevel();
      BlockState trackState = level.getBlockState(targetPosition);
      Block block = trackState.getBlock();
      if (!(block instanceof ITrackBlock)) {
         boolean found = false;

         try {
            BlockPos rawTarget = ((AccessorTrackTargetingBehavior)target).getTargetTrack();
            BlockState tryState = level.getBlockState(rawTarget);
            if (tryState.getBlock() instanceof ITrackBlock) {
               targetPosition = rawTarget;
               block = tryState.getBlock();
               found = true;
            } else {
               BlockPos worldPos = pos.offset(rawTarget);
               tryState = level.getBlockState(worldPos);
               if (tryState.getBlock() instanceof ITrackBlock) {
                  targetPosition = worldPos;
                  block = tryState.getBlock();
                  found = true;
               }
            }

            if (!found) {
               return;
            }
         } catch (Exception ignored) {
            return;
         }
      }

      ms.pushPose();
      TransformStack.of(ms).translate(targetPosition.subtract(pos));
      CustomTrackOverlayRendering.renderOverlay(
         level, targetPosition, targetDirection, target.getTargetBezier(), ms, buffer, light, overlay, getCouplerOverlayModel(te), 1.0F, offsetToSide
      );
      ms.popPose();
   }
}

package com.railwayteam.railways.content.switches;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.util.CustomTrackOverlayRendering;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import java.util.Map.Entry;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.theme.Color;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class TrackSwitchRenderer extends SmartBlockEntityRenderer<TrackSwitchBlockEntity> {
   public TrackSwitchRenderer(Context ctx) {
      super(ctx);
   }

   protected void renderSafe(TrackSwitchBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(te, partialTicks, ms, buffer, light, overlay);
      this.renderFlagState(te, partialTicks, ms, buffer, light);
      this.renderTrackOverlay(te, ms, buffer, light, overlay, te.edgePoint);
      if (te.ponderData != null && te.getLevel() instanceof PonderLevel ponderWorld) {
         this.renderPonderData(ponderWorld, te.getState(), te.ponderData, partialTicks, ms, buffer, light, overlay);
      }
   }

   private void renderPonderData(
      PonderLevel ponderWorld,
      TrackSwitchBlock.SwitchState state,
      TrackSwitchBlockEntity.PonderData ponderData,
      float partialTicks,
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      int overlay
   ) {
      ms.pushPose();
      Vec3 offset = new Vec3(0.0, 0.4, 0.0);
      float width = 0.0625F;
      Vec3 from = ponderData.basePos();

      for (Entry<TrackSwitchBlock.SwitchState, Vec3> to : ponderData.getBranches().entrySet()) {
         boolean active = to.getKey() == state;
         ponderWorld.scene
            .getOutliner()
            .showLine(to, from.add(offset), to.getValue().add(offset))
            .colored(active ? new Color(0, 203, 150) : new Color(255, 50, 150))
            .lineWidth(width);
      }

      ms.popPose();
   }

   private void renderFlagState(TrackSwitchBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light) {
      BlockState state = te.getBlockState();
      ms.pushPose();
      float yRot = AngleHelper.horizontalAngle((Direction)state.getValue(TrackSwitchBlock.FACING));
      ((PoseTransformStack)((PoseTransformStack)TransformStack.of(ms).center()).rotateYDegrees(yRot)).uncenter();
      if (te.isAutomatic()) {
         ms.pushPose();
         ms.translate(0.0, -0.125, 0.0);
         SuperByteBuffer buf = (SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(CRBlockPartials.BRASS_SWITCH_FLAG, state)
               .light(light)
               .rotateCentered(1.5708F, Direction.UP))
            .translate(0.5, 0.53125, 0.5);
         if (!te.isReverseLeft() && (!te.isNormal() || te.exitCount != 2 || !te.hasExit(TrackSwitchBlock.SwitchState.REVERSE_RIGHT))) {
            if (!te.isReverseRight() && (!te.isNormal() || te.exitCount != 2 || !te.hasExit(TrackSwitchBlock.SwitchState.REVERSE_LEFT))) {
               te.lerpedAngle.updateChaseTarget(0.0F);
            } else {
               te.lerpedAngle.updateChaseTarget(0.4F);
            }
         } else {
            te.lerpedAngle.updateChaseTarget(-0.4F);
         }

         buf = (SuperByteBuffer)buf.rotate(te.lerpedAngle.getValue(partialTicks), Direction.NORTH);
         ((SuperByteBuffer)buf.translate(-0.5, -0.46875, -0.5)).renderInto(ms, buffer.getBuffer(RenderType.solid()));
         ms.popPose();
      } else {
         SuperByteBuffer buf = CachedBuffers.partial(CRBlockPartials.ANDESITE_SWITCH_FLAG, state).light(light);
         if (te.isReverseLeft()) {
            te.lerpedAngle.updateChaseTarget(1.5708F);
         } else if (te.isReverseRight()) {
            te.lerpedAngle.updateChaseTarget(-1.5708F);
         } else {
            te.lerpedAngle.updateChaseTarget(0.0F);
         }

         buf = (SuperByteBuffer)buf.rotateCentered(te.lerpedAngle.getValue(partialTicks), Direction.UP);
         buf.renderInto(ms, buffer.getBuffer(RenderType.solid()));
         ((SuperByteBuffer)CachedBuffers.partial(CRBlockPartials.ANDESITE_SWITCH_HANDLE, state).light(light).rotateCentered(-1.5708F, Direction.UP))
            .renderInto(ms, buffer.getBuffer(RenderType.solid()));
      }

      ms.popPose();
   }

   private void renderTrackOverlay(
      TrackSwitchBlockEntity te, PoseStack ms, MultiBufferSource buffer, int light, int overlay, TrackTargetingBehaviour<TrackSwitch> target
   ) {
      BlockPos pos = te.getBlockPos();
      boolean offsetToSide = CustomTrackOverlayRendering.overlayWillOverlap(target);
      BlockPos targetPosition = target.getGlobalPosition();
      Level level = te.getLevel();
      BlockState trackState = level.getBlockState(targetPosition);
      Block block = trackState.getBlock();
      if (block instanceof ITrackBlock) {
         ms.pushPose();
         TransformStack.of(ms).translate(targetPosition.subtract(pos));
         CustomTrackOverlayRendering.renderOverlay(
            level, targetPosition, target.getTargetDirection(), target.getTargetBezier(), ms, buffer, light, overlay, te.getOverlayModel(), 1.0F, offsetToSide
         );
         ms.popPose();
      }
   }
}

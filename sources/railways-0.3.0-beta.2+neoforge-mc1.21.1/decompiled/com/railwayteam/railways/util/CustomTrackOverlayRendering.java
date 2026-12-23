package com.railwayteam.railways.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.custom_tracks.phantom.PhantomSpriteManager;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraphLocation;
import com.simibubi.create.content.trains.graph.TrackNodeLocation;
import com.simibubi.create.content.trains.signal.TrackEdgePoint;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackRenderer;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import java.util.HashMap;
import java.util.Map;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class CustomTrackOverlayRendering {
   public static final Map<EdgePointType<?>, PartialModel> CUSTOM_OVERLAYS = new HashMap<>();

   public static void register(EdgePointType<?> edgePointType, PartialModel model) {
      CUSTOM_OVERLAYS.put(edgePointType, model);
   }

   @OnlyIn(Dist.CLIENT)
   public static void renderOverlay(
      LevelAccessor level,
      BlockPos pos,
      AxisDirection direction,
      BezierTrackPointLocation bezier,
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      int overlay,
      EdgePointType<?> type,
      float scale
   ) {
      if (CUSTOM_OVERLAYS.containsKey(type)) {
         renderOverlay(level, pos, direction, bezier, ms, buffer, light, overlay, CUSTOM_OVERLAYS.get(type), scale, false);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void renderOverlay(
      LevelAccessor level,
      BlockPos pos,
      AxisDirection direction,
      BezierTrackPointLocation bezier,
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      int overlay,
      PartialModel model,
      float scale
   ) {
      renderOverlay(level, pos, direction, bezier, ms, buffer, light, overlay, model, scale, false);
   }

   @OnlyIn(Dist.CLIENT)
   public static void renderOverlay(
      LevelAccessor level,
      BlockPos pos,
      AxisDirection direction,
      BezierTrackPointLocation bezier,
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      int overlay,
      PartialModel model,
      float scale,
      boolean offsetToSide
   ) {
      if (!(level instanceof SchematicLevel) || level instanceof PonderLevel) {
         BlockState trackState = level.getBlockState(pos);
         Block block = trackState.getBlock();
         if (block instanceof ITrackBlock) {
            ms.pushPose();
            PartialModel partial = prepareTrackOverlay(level, pos, trackState, bezier, direction, ms, model);
            if (partial != null) {
               ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(partial, trackState).translate(0.5, 0.0, 0.5)).scale(scale))
                     .translate(offsetToSide ? 0.5 : -0.5, 0.0, -0.5))
                  .light(LevelRenderer.getLightColor(level, pos))
                  .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
            }

            ms.popPose();
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static PartialModel prepareTrackOverlay(
      BlockGetter world, BlockPos pos, BlockState state, BezierTrackPointLocation bezierPoint, AxisDirection direction, PoseStack ms, PartialModel model
   ) {
      PoseTransformStack msr = TransformStack.of(ms);
      Vec3 axis = null;
      Vec3 diff = null;
      Vec3 normal = null;
      Vec3 offset = null;
      if (bezierPoint != null && world.getBlockEntity(pos) instanceof TrackBlockEntity trackTE) {
         BezierConnection bc = (BezierConnection)trackTE.getConnections().get(bezierPoint.curveTarget());
         if (bc == null) {
            return null;
         }

         if (isPhantomTrack(bc.getMaterial()) && !PhantomSpriteManager.isVisible()) {
            return null;
         }

         double length = Mth.floor(bc.getLength() * 2.0);
         int seg = bezierPoint.segment() + 1;
         double t = seg / length;
         double tpre = (seg - 1) / length;
         double tpost = (seg + 1) / length;
         offset = bc.getPosition(t);
         normal = bc.getNormal(t);
         diff = bc.getPosition(tpost).subtract(bc.getPosition(tpre)).normalize();
         msr.translate(offset.subtract(Vec3.atBottomCenterOf(pos)));
         msr.translate(0.0F, -0.25F, 0.0F);
         IHasTrackCasing casingBc = (IHasTrackCasing)bc;
         if (bc.getMaterial().trackType == CRTrackMaterials.CRTrackType.MONORAIL) {
            msr.translate(0.0F, 0.875F, 0.0F);
         } else if (casingBc.getTrackCasing() != null) {
            if (((BlockPos)bc.bePositions.getFirst()).getY() == ((BlockPos)bc.bePositions.getSecond()).getY()) {
               msr.translate(0.0F, 0.0625F, 0.0F);
            } else if (!casingBc.isAlternate()) {
               msr.translate(0.0F, 0.25F, 0.0F);
            }
         }
      }

      if (normal == null) {
         axis = (Vec3)((TrackShape)state.getValue(TrackBlock.SHAPE)).getAxes().get(0);
         diff = axis.scale(direction.getStep()).normalize();
         normal = ((ITrackBlock)state.getBlock()).getUpNormal(world, pos, state);
      }

      if (state.getBlock() instanceof TrackBlock track && isPhantomTrack(track.getMaterial()) && !PhantomSpriteManager.isVisible()) {
         return null;
      } else {
         if (bezierPoint == null
            && state.getBlock() instanceof TrackBlock trackBlock
            && trackBlock.getMaterial().trackType == CRTrackMaterials.CRTrackType.MONORAIL) {
            msr.translate(0.0F, 0.875F, 0.0F);
         } else if (bezierPoint == null && world.getBlockEntity(pos) instanceof TrackBlockEntity trackTE && state.getBlock() instanceof TrackBlock trackBlock) {
            IHasTrackCasing casingTE = (IHasTrackCasing)trackTE;
            TrackShape shape = (TrackShape)state.getValue(TrackBlock.SHAPE);
            if (casingTE.getTrackCasing() != null) {
               CRBlockPartials.TrackCasingSpec spec = CRBlockPartials.TRACK_CASINGS.get(shape);
               TrackType trackType = trackBlock.getMaterial().trackType;
               if (spec != null) {
                  msr.translate(
                     spec.getXShift(trackType), (spec.getTopSurfacePixelHeight(trackType, casingTE.isAlternate()) - 2) / 16.0F, spec.getZShift(trackType)
                  );
               }
            }
         }

         Vec3 angles = TrackRenderer.getModelAngles(normal, diff);
         ((PoseTransformStack)((PoseTransformStack)((PoseTransformStack)msr.center()).rotateY((float)angles.y)).rotateX((float)angles.x)).uncenter();
         if (axis != null) {
            msr.translate(0.0F, axis.y != 0.0 ? 0.4375F : 0.0F, axis.y != 0.0 ? direction.getStep() * 2.5F / 16.0F : 0.0F);
         } else {
            msr.translate(0.0F, 0.25F, 0.0F);
            if (direction == AxisDirection.NEGATIVE) {
               msr.rotateCentered((float) Math.PI, Direction.UP);
            }
         }

         if (bezierPoint == null && world.getBlockEntity(pos) instanceof TrackBlockEntity trackTE && trackTE.isTilted()) {
            double yOffset = 0.0;

            for (BezierConnection bc : trackTE.getConnections().values()) {
               yOffset += ((Vec3)bc.starts.getFirst()).y - pos.getY();
            }

            ((PoseTransformStack)((PoseTransformStack)((PoseTransformStack)msr.center())
                     .rotateXDegrees((float)(-direction.getStep() * (Double)trackTE.tilt.smoothingAngle.get())))
                  .uncenter())
               .translate(0.0, yOffset / 2.0, 0.0);
         }

         return model;
      }
   }

   public static boolean overlayWillOverlap(TrackTargetingBehaviour<? extends TrackEdgePoint> target) {
      try {
         TrackGraphLocation graphLocation = target.determineGraphLocation();
         TrackEdge edge = (TrackEdge)graphLocation.graph
            .getConnectionsFrom(graphLocation.graph.locateNode((TrackNodeLocation)graphLocation.edge.getFirst()))
            .get(graphLocation.graph.locateNode((TrackNodeLocation)graphLocation.edge.getSecond()));

         for (TrackEdgePoint edgePoint : edge.getEdgeData().getPoints()) {
            try {
               if (Math.abs(
                        edgePoint.getLocationOn(edge) - (target.getEdgePoint() != null ? target.getEdgePoint().getLocationOn(edge) : graphLocation.position)
                     )
                     < 0.75
                  && edgePoint != target.getEdgePoint()
                  && !edgePoint.getId().equals(target.getEdgePoint().getId())) {
                  return true;
               }
            } catch (Exception var6) {
            }
         }
      } catch (Exception var7) {
      }

      return false;
   }

   private static boolean isPhantomTrack(TrackMaterial material) {
      return material == CRTrackMaterials.PHANTOM || material == CRTrackMaterials.WIDE_GAUGE_PHANTOM || material == CRTrackMaterials.NARROW_GAUGE_PHANTOM;
   }
}

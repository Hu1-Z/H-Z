package com.railwayteam.railways.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.railwayteam.railways.content.custom_tracks.casing.CasingRenderUtils;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.mixin_interfaces.IMonorailBezier;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.util.client.ClientTextUtils;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackRenderer;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TrackRenderer.class, remap = false)
public class MixinTrackRenderer {
   @Inject(
      method = "renderSafe(Lcom/simibubi/create/content/trains/track/TrackBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
      ),
      remap = true
   )
   private void renderCasing(TrackBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay, CallbackInfo ci) {
      if (te instanceof IHasTrackCasing casing) {
         Block casingBlock = casing.getTrackCasing();
         if (casingBlock != null) {
            TrackShape shape = (TrackShape)te.getBlockState().getValue(TrackBlock.SHAPE);
            if (CRBlockPartials.TRACK_CASINGS.containsKey(shape)) {
               ms.pushPose();
               if (te.isTilted()) {
                  double angle = (Double)te.tilt.smoothingAngle.get();
                  switch ((TrackShape)te.getBlockState().getValue(TrackBlock.SHAPE)) {
                     case ZO:
                        TransformStack.of(ms).rotateXDegrees((float)(-angle));
                        break;
                     case XO:
                        TransformStack.of(ms).rotateZDegrees((float)angle);
                  }
               }

               TrackType trackType = null;
               if (te.getBlockState().getBlock() instanceof TrackBlock trackBlock) {
                  trackType = trackBlock.getMaterial().trackType;
               }

               CRBlockPartials.TrackCasingSpec spec = CRBlockPartials.TRACK_CASINGS.get(shape);
               if (casing.isAlternate()) {
                  spec = spec.getNonNullAltSpec(trackType);
               } else {
                  spec = spec.getFor(trackType);
               }

               CRBlockPartials.ModelTransform transform = spec.transform;
               PartialModel texturedPartial = CasingRenderUtils.reTexture(spec.model, casingBlock);
               ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(
                                 CasingRenderUtils.reTexture(spec.model, casingBlock), casingBlock.defaultBlockState()
                              )
                              .rotateX(transform.rx()))
                           .rotateY(transform.ry()))
                        .rotateZ(transform.rz()))
                     .translate(transform.x(), transform.y(), transform.z()))
                  .light(light)
                  .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

               for (CRBlockPartials.ModelTransform additionalTransform : spec.additionalTransforms) {
                  ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(
                                    texturedPartial, casingBlock.defaultBlockState()
                                 )
                                 .rotateX(additionalTransform.rx()))
                              .rotateY(additionalTransform.ry()))
                           .rotateZ(additionalTransform.rz()))
                        .translate(additionalTransform.x(), additionalTransform.y(), additionalTransform.z()))
                     .light(light)
                     .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
               }

               ms.popPose();
            } else {
               ClientTextUtils.renderDebugText(ms, buffer, light, 1.0, true, "No casing for shape " + shape);
            }
         }
      }
   }

   @Inject(method = "renderBezierTurn", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", remap = true), remap = false)
   private static void renderCurveCasings(Level level, BezierConnection bc, PoseStack ms, VertexConsumer vb, CallbackInfo ci) {
      Block casingBlock = ((IHasTrackCasing)bc).getTrackCasing();
      if (casingBlock != null) {
         CasingRenderUtils.renderBezierCasings(
            ms, level, CasingRenderUtils.reTexture(CRBlockPartials.TRACK_CASING_FLAT_THICK, casingBlock), casingBlock.defaultBlockState(), vb, bc
         );
      }
   }

   @Inject(
      method = "renderBezierTurn",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/track/TrackRenderer;renderGirder(Lnet/minecraft/world/level/Level;Lcom/simibubi/create/content/trains/track/BezierConnection;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/core/BlockPos;)V",
         shift = Shift.AFTER,
         remap = true
      ),
      cancellable = true
   )
   private static void renderMonorailMaybe(Level level, BezierConnection bc, PoseStack ms, VertexConsumer vb, CallbackInfo ci) {
      if (bc.getMaterial().trackType == CRTrackMaterials.CRTrackType.MONORAIL) {
         railways$renderActualMonorail(level, bc, ms, vb, (BlockPos)bc.bePositions.getFirst());
         ms.popPose();
         ci.cancel();
      }
   }

   @Unique
   private static void railways$renderActualMonorail(Level level, BezierConnection bc, PoseStack ms, VertexConsumer vb, BlockPos tePosition) {
      BlockState air = Blocks.AIR.defaultBlockState();
      IMonorailBezier.MonorailAngles[] monorails = ((IMonorailBezier)bc).getBakedMonorails();

      for (int i = 1; i < monorails.length; i++) {
         IMonorailBezier.MonorailAngles segment = monorails[i];
         int light = LevelRenderer.getLightColor(level, segment.lightPosition.offset(tePosition));
         Pose beamTransform = segment.beam;
         ((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(CRBlockPartials.MONORAIL_SEGMENT_MIDDLE, air).mulPose(beamTransform.pose()))
               .mulNormal(beamTransform.normal()))
            .light(light)
            .renderInto(ms, vb);

         for (boolean top : Iterate.trueAndFalse) {
            Pose beamCapTransform = (Pose)segment.beamCaps.get(top);
            ((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(top ? CRBlockPartials.MONORAIL_SEGMENT_TOP : CRBlockPartials.MONORAIL_SEGMENT_BOTTOM, air)
                     .mulPose(beamCapTransform.pose()))
                  .mulNormal(beamCapTransform.normal()))
               .light(light)
               .renderInto(ms, vb);
         }
      }
   }
}

package com.railwayteam.railways.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.railwayteam.railways.content.custom_tracks.casing.CasingRenderUtils;
import com.railwayteam.railways.mixin_interfaces.IGetBezierConnection;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackVisual;
import com.simibubi.create.content.trains.track.BezierConnection.SegmentAngles;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import dev.engine_room.flywheel.lib.visual.AbstractVisual;
import java.util.ArrayList;
import java.util.List;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TrackVisual.class, remap = false)
public abstract class MixinTrackVisual extends AbstractVisual implements IGetBezierConnection {
   @Shadow
   protected TrackBlockEntity blockEntity;
   @Shadow
   protected BlockPos pos;
   @Shadow
   protected BlockPos visualPos;
   @Unique
   @Nullable
   private BezierConnection bezierConnection = null;
   @Unique
   private final List<Pair<TransformedInstance, BlockPos>> casingData = new ArrayList<>();

   protected MixinTrackVisual(VisualizationContext ctx, Level level, float partialTick) {
      super(ctx, level, partialTick);
   }

   @Shadow
   public abstract void _delete();

   @Unique
   private static void railways$updateLightOnInstance(FlatLit instance, Level level, BlockPos pos) {
      int packedLight = LevelRenderer.getLightColor(level, pos);
      instance.light(packedLight).handle().setChanged();
   }

   @Nullable
   @Override
   public BezierConnection getBezierConnection() {
      return this.bezierConnection;
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onCtor(VisualizationContext context, TrackBlockEntity track, float partialTick, CallbackInfo ci) {
      this.railways$makeCasingData(true);
   }

   @Inject(method = "createInstance", at = @At("HEAD"))
   private void preCreateInstance(BezierConnection bc, CallbackInfoReturnable<?> cir) {
      this.bezierConnection = bc;
   }

   @Inject(method = "update", at = @At(value = "RETURN", ordinal = 0))
   private void updateWithoutConnections(CallbackInfo ci) {
      this._delete();
      this.railways$makeCasingData(false);
   }

   @Inject(method = "update", at = @At(value = "RETURN", ordinal = 1))
   private void updateWithConnections(CallbackInfo ci) {
      this.railways$makeCasingData(true);
   }

   @Inject(method = "_delete", at = @At("HEAD"))
   private void railways$_delete(CallbackInfo ci) {
      this.casingData.forEach(data -> ((TransformedInstance)data.getFirst()).delete());
      this.casingData.clear();
   }

   @Unique
   private void railways$makeCasingData(boolean connections) {
      PoseStack ms = new PoseStack();
      ((PoseTransformStack)TransformStack.of(ms).translate(this.visualPos)).nudge((int)this.pos.asLong());
      if (this.blockEntity instanceof IHasTrackCasing casing) {
         BlockState var30 = this.blockEntity.getBlockState();
         Block casingBlock = casing.getTrackCasing();
         if (casingBlock != null) {
            TrackShape shape = (TrackShape)var30.getValue(TrackBlock.SHAPE);
            if (CRBlockPartials.TRACK_CASINGS.containsKey(shape)) {
               ms.pushPose();
               if (this.blockEntity.isTilted()) {
                  double angle = (Double)this.blockEntity.tilt.smoothingAngle.get();
                  switch ((TrackShape)var30.getValue(TrackBlock.SHAPE)) {
                     case ZO:
                        TransformStack.of(ms).rotateXDegrees((float)(-angle));
                        break;
                     case XO:
                        TransformStack.of(ms).rotateZDegrees((float)angle);
                  }
               }

               TrackType trackType = null;
               if (var30.getBlock() instanceof TrackBlock trackBlock) {
                  trackType = trackBlock.getMaterial().trackType;
               }

               CRBlockPartials.TrackCasingSpec spec = CRBlockPartials.TRACK_CASINGS.get(shape);
               if (casing.isAlternate()) {
                  spec = spec.getNonNullAltSpec(trackType);
               } else {
                  spec = spec.getFor(trackType);
               }

               PartialModel rawCasingModel = spec.model;
               CRBlockPartials.ModelTransform transform = spec.transform;
               TransformedInstance casingInstance = CasingRenderUtils.makeCasingInstance(rawCasingModel, casingBlock, this.instancerProvider());
               casingInstance.setTransform(ms)
                  .rotateX(transform.rx())
                  .rotateY(transform.ry())
                  .rotateZ(transform.rz())
                  .translate(transform.x(), transform.y(), transform.z());
               railways$updateLightOnInstance(casingInstance, this.level, this.pos);
               this.casingData.add(Pair.of(casingInstance, this.pos));

               for (CRBlockPartials.ModelTransform additionalTransform : spec.additionalTransforms) {
                  TransformedInstance additionalInstance = CasingRenderUtils.makeCasingInstance(rawCasingModel, casingBlock, this.instancerProvider());
                  additionalInstance.setTransform(ms)
                     .rotateX(additionalTransform.rx())
                     .rotateY(additionalTransform.ry())
                     .rotateZ(additionalTransform.rz())
                     .translate(additionalTransform.x(), additionalTransform.y(), additionalTransform.z());
                  railways$updateLightOnInstance(additionalInstance, this.level, this.pos);
                  this.casingData
                     .add(
                        Pair.of(
                           additionalInstance,
                           this.pos.offset(Mth.floor(additionalTransform.x()), Mth.floor(additionalTransform.y()), Mth.floor(additionalTransform.z()))
                        )
                     );
               }

               ms.popPose();
            }
         }

         if (connections) {
            for (BezierConnection bc : this.blockEntity.getConnections().values()) {
               if (bc.isPrimary()) {
                  casingBlock = ((IHasTrackCasing)bc).getTrackCasing();
                  if (casingBlock != null) {
                     int heightDiff = Math.abs(((BlockPos)bc.bePositions.get(false)).getY() - ((BlockPos)bc.bePositions.get(true)).getY());
                     double shiftDown = ((IHasTrackCasing)bc).isAlternate() && heightDiff > 0 ? -0.25 : 0.0;
                     if (heightDiff / bc.getLength() <= 0.13333333333333333) {
                        for (Vec3 pos : CasingRenderUtils.casingPositions(bc)) {
                           TransformedInstance casingInstance = CasingRenderUtils.makeCasingInstance(
                              heightDiff == 0 ? CRBlockPartials.TRACK_CASING_FLAT : CRBlockPartials.TRACK_CASING_FLAT_THICK,
                              casingBlock,
                              this.instancerProvider()
                           );
                           ((TransformedInstance)((TransformedInstance)casingInstance.setTransform(ms).translate(0.0, shiftDown, 0.0))
                                 .translate(pos.x, pos.y, pos.z))
                              .scale(1.001F);
                           BlockPos relativePos = BlockPos.containing(this.pos.getX() + pos.x, this.pos.getY() + pos.y, this.pos.getZ() + pos.z);
                           railways$updateLightOnInstance(casingInstance, this.level, relativePos);
                           this.casingData.add(Pair.of(casingInstance, relativePos));
                        }
                     } else {
                        SegmentAngles segment = bc.getBakedSegments();
                        int len = segment.tieTransform.length;

                        for (int i = 1; i < len; i++) {
                           if (i % 2 != 0) {
                              Pose tiePose = segment.tieTransform[i];
                              BlockPos lightPos = segment.lightPosition[i];
                              TransformedInstance casingInstance = CasingRenderUtils.makeCasingInstance(
                                 heightDiff == 0 ? CRBlockPartials.TRACK_CASING_FLAT : CRBlockPartials.TRACK_CASING_FLAT_THICK,
                                 casingBlock,
                                 this.instancerProvider()
                              );
                              ((TransformedInstance)casingInstance.setTransform(ms)
                                    .mul(tiePose)
                                    .translate(0.0F, i % 4 * 0.001F, 0.0F)
                                    .translate(0.0, shiftDown, 0.0))
                                 .scale(1.001F);
                              BlockPos relativePos = new BlockPos(
                                 this.pos.getX() + lightPos.getX(), this.pos.getY() + lightPos.getY(), this.pos.getZ() + lightPos.getZ()
                              );
                              railways$updateLightOnInstance(casingInstance, this.level, relativePos);
                              this.casingData.add(Pair.of(casingInstance, relativePos));
                              TrackType trackType = bc.getMaterial().trackType;
                              if (trackType != CRTrackMaterials.CRTrackType.WIDE_GAUGE) {
                                 for (boolean first : Iterate.trueAndFalse) {
                                    Pose transform = (Pose)segment.railTransforms[i].get(first);
                                    TransformedInstance casingInstance2 = CasingRenderUtils.makeCasingInstance(
                                       heightDiff == 0 ? CRBlockPartials.TRACK_CASING_FLAT : CRBlockPartials.TRACK_CASING_FLAT_THICK,
                                       casingBlock,
                                       this.instancerProvider()
                                    );
                                    casingInstance2.setTransform(ms)
                                       .mul(transform)
                                       .translate(0.0F, i % 4 * 0.001F, 0.0F)
                                       .translate(-0.5 + (trackType == CRTrackMaterials.CRTrackType.NARROW_GAUGE ? (first ? 0.5 : -0.5) : 0.0), shiftDown, 0.0);
                                    BlockPos relativePos2 = new BlockPos(
                                       this.pos.getX() + lightPos.getX(), this.pos.getY() + lightPos.getY(), this.pos.getZ() + lightPos.getZ()
                                    );
                                    railways$updateLightOnInstance(casingInstance2, this.level, relativePos2);
                                    this.casingData.add(Pair.of(casingInstance2, relativePos2));
                                 }
                              } else {
                                 for (boolean first : Iterate.trueAndFalse) {
                                    for (boolean inner : Iterate.trueAndFalse) {
                                       Pose transform = (Pose)segment.railTransforms[i].get(first);
                                       TransformedInstance casingInstance2 = CasingRenderUtils.makeCasingInstance(
                                          heightDiff == 0 ? CRBlockPartials.TRACK_CASING_FLAT : CRBlockPartials.TRACK_CASING_FLAT_THICK,
                                          casingBlock,
                                          this.instancerProvider()
                                       );
                                       casingInstance2.setTransform(ms)
                                          .mul(transform)
                                          .translate(0.0F, i % 4 * 0.001F, 0.0F)
                                          .translate((first ? -0.953125 : -0.03125) + (inner ? 0 : (first ? 1 : -1)), shiftDown, 0.0);
                                       BlockPos relativePos2 = new BlockPos(
                                          this.pos.getX() + lightPos.getX(), this.pos.getY() + lightPos.getY(), this.pos.getZ() + lightPos.getZ()
                                       );
                                       railways$updateLightOnInstance(casingInstance2, this.level, relativePos2);
                                       this.casingData.add(Pair.of(casingInstance2, relativePos2));
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}

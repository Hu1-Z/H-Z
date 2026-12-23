package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.content.custom_tracks.phantom.PhantomSpriteManager;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TrackBlock.class)
public class MixinTrackBlockClient {
   @Inject(
      method = "prepareTrackOverlay",
      at = @At(
         value = "INVOKE_ASSIGN",
         target = "Ldev/engine_room/flywheel/lib/transform/Affine;translate(FFF)Ldev/engine_room/flywheel/lib/transform/Translate;",
         ordinal = 0
      ),
      remap = false
   )
   private <Self extends Affine<Self>> void bezierShiftTrackOverlay(
      Affine<Self> affine,
      BlockGetter world,
      BlockPos pos,
      BlockState state,
      BezierTrackPointLocation bezierPoint,
      AxisDirection direction,
      RenderedTrackOverlayType type,
      CallbackInfoReturnable<PartialModel> cir,
      @Local BezierConnection bc
   ) {
      IHasTrackCasing casingBc = (IHasTrackCasing)bc;
      if (bc.getMaterial().trackType == CRTrackMaterials.CRTrackType.MONORAIL) {
         affine.translate(0.0F, 0.875F, 0.0F);
      } else {
         if (casingBc.getTrackCasing() != null) {
            if (((BlockPos)bc.bePositions.getFirst()).getY() == ((BlockPos)bc.bePositions.getSecond()).getY()) {
               affine.translate(0.0F, 0.0625F, 0.0F);
            } else if (!casingBc.isAlternate()) {
               affine.translate(0.0F, 0.25F, 0.0F);
            }
         }
      }
   }

   @Inject(
      method = "prepareTrackOverlay",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/track/TrackRenderer;getModelAngles(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;",
         remap = true
      ),
      remap = false
   )
   private <Self extends Affine<Self>> void blockShiftTrackOverlay(
      Affine<Self> affine,
      BlockGetter world,
      BlockPos pos,
      BlockState state,
      BezierTrackPointLocation bezierPoint,
      AxisDirection direction,
      RenderedTrackOverlayType type,
      CallbackInfoReturnable<PartialModel> cir
   ) {
      if (bezierPoint == null
         && state.getBlock() instanceof TrackBlock trackBlock
         && trackBlock.getMaterial().trackType == CRTrackMaterials.CRTrackType.MONORAIL) {
         affine.translate(0.0F, 0.875F, 0.0F);
      } else {
         if (bezierPoint == null && world.getBlockEntity(pos) instanceof TrackBlockEntity trackTE && state.getBlock() instanceof TrackBlock trackBlock) {
            IHasTrackCasing casingTE = (IHasTrackCasing)trackTE;
            TrackShape shape = (TrackShape)state.getValue(TrackBlock.SHAPE);
            if (casingTE.getTrackCasing() != null) {
               CRBlockPartials.TrackCasingSpec spec = CRBlockPartials.TRACK_CASINGS.get(shape);
               TrackType trackType = trackBlock.getMaterial().trackType;
               if (spec != null) {
                  affine.translate(
                     spec.getXShift(trackType), (spec.getTopSurfacePixelHeight(trackType, casingTE.isAlternate()) - 2) / 16.0F, spec.getZShift(trackType)
                  );
               }
            }
         }
      }
   }

   @Inject(method = "prepareTrackOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;floor(D)I"), cancellable = true)
   private <Self extends Affine<Self>> void skipInvisiblePhantoms(
      Affine<Self> affine,
      BlockGetter world,
      BlockPos pos,
      BlockState state,
      BezierTrackPointLocation bezierPoint,
      AxisDirection direction,
      RenderedTrackOverlayType type,
      CallbackInfoReturnable<PartialModel> cir,
      @Local BezierConnection bc
   ) {
      if ((
            bc.getMaterial() == CRTrackMaterials.PHANTOM
               || bc.getMaterial() == CRTrackMaterials.WIDE_GAUGE_PHANTOM
               || bc.getMaterial() == CRTrackMaterials.NARROW_GAUGE_PHANTOM
         )
         && !PhantomSpriteManager.isVisible()) {
         cir.setReturnValue(null);
      }
   }
}

package com.railwayteam.railways.content.custom_tracks.phantom;

import com.railwayteam.railways.content.custom_tracks.NoCollisionCustomTrackBlock;
import com.railwayteam.railways.content.custom_tracks.TransparentSegmentTrackBlock;
import com.railwayteam.railways.registry.CRShapes;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class PhantomNarrowGaugeTrackBlock extends TrackBlock implements TransparentSegmentTrackBlock {
   public PhantomNarrowGaugeTrackBlock(Properties properties, TrackMaterial material) {
      super(properties, material);
   }

   public VoxelShape getShape(BlockState state, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return this.getFullShape(state);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter pLevel, BlockPos pPos) {
      return this.getFullShape(state);
   }

   private VoxelShape getFullShape(BlockState state) {
      switch ((TrackShape)state.getValue(SHAPE)) {
         case AE:
            return CRShapes.NARROW_TRACK_ASC.get(Direction.EAST);
         case AW:
            return CRShapes.NARROW_TRACK_ASC.get(Direction.WEST);
         case AN:
            return CRShapes.NARROW_TRACK_ASC.get(Direction.NORTH);
         case AS:
            return CRShapes.NARROW_TRACK_ASC.get(Direction.SOUTH);
         case CR_D:
            return CRShapes.NARROW_TRACK_CROSS_DIAG;
         case CR_NDX:
            return CRShapes.NARROW_TRACK_CROSS_ORTHO_DIAG.get(Direction.SOUTH);
         case CR_NDZ:
            return CRShapes.NARROW_TRACK_CROSS_DIAG_ORTHO.get(Direction.SOUTH);
         case CR_O:
            return CRShapes.NARROW_TRACK_CROSS;
         case CR_PDX:
            return CRShapes.NARROW_TRACK_CROSS_DIAG_ORTHO.get(Direction.EAST);
         case CR_PDZ:
            return CRShapes.NARROW_TRACK_CROSS_ORTHO_DIAG.get(Direction.EAST);
         case ND:
            return CRShapes.NARROW_TRACK_DIAG.get(Direction.SOUTH);
         case PD:
            return CRShapes.NARROW_TRACK_DIAG.get(Direction.EAST);
         case XO:
            return CRShapes.NARROW_TRACK_ORTHO.get(Direction.EAST);
         case ZO:
            return CRShapes.NARROW_TRACK_ORTHO.get(Direction.SOUTH);
         case TE:
            return CRShapes.NARROW_TRACK_ORTHO_LONG.get(Direction.EAST);
         case TW:
            return CRShapes.NARROW_TRACK_ORTHO_LONG.get(Direction.WEST);
         case TS:
            return CRShapes.NARROW_TRACK_ORTHO_LONG.get(Direction.SOUTH);
         case TN:
            return CRShapes.NARROW_TRACK_ORTHO_LONG.get(Direction.NORTH);
         default:
            return AllShapes.TRACK_FALLBACK;
      }
   }

   public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return CRTrackMaterials.getBaseFromNarrow(this.getMaterial()).getBlock() instanceof NoCollisionCustomTrackBlock noCollisionBlock
         ? noCollisionBlock.getCollisionShape(pState, pLevel, pPos, pContext)
         : super.getCollisionShape(pState, pLevel, pPos, pContext);
   }

   @OnlyIn(Dist.CLIENT)
   public <Self extends Affine<Self>> PartialModel prepareTrackOverlay(
      Affine<Self> affine,
      BlockGetter world,
      BlockPos pos,
      BlockState state,
      BezierTrackPointLocation bezierPoint,
      AxisDirection direction,
      RenderedTrackOverlayType type
   ) {
      if (bezierPoint == null && !PhantomSpriteManager.isVisible()) {
         affine.scale(0.0F);
         return null;
      } else {
         return super.prepareTrackOverlay(affine, world, pos, state, bezierPoint, direction, type);
      }
   }
}

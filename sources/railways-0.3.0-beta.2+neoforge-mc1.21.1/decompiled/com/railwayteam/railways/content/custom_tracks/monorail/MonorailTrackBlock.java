package com.railwayteam.railways.content.custom_tracks.monorail;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.bogey_menu.handler.BogeyMenuHandlerServer;
import com.railwayteam.railways.content.custom_bogeys.special.monobogey.AbstractMonoBogeyBlock;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.railwayteam.railways.registry.CRShapes;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraphHelper;
import com.simibubi.create.content.trains.graph.TrackGraphLocation;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackPropagator;
import com.simibubi.create.content.trains.track.TrackShape;
import com.tterrag.registrate.util.entry.BlockEntry;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import java.util.Objects;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

public class MonorailTrackBlock extends TrackBlock {
   public MonorailTrackBlock(Properties properties, TrackMaterial material) {
      super(properties, material);
   }

   public BlockState getBogeyAnchor(BlockGetter world, BlockPos pos, BlockState state) {
      BlockEntry<? extends AbstractMonoBogeyBlock<?>> block = CRBlocks.MONO_BOGEY;
      if (BogeyMenuHandlerServer.getCurrentPlayer() != null) {
         Pair<BogeyStyle, BogeySize> styleData = BogeyMenuHandlerServer.getStyle(BogeyMenuHandlerServer.getCurrentPlayer());
         if (styleData.getFirst() == CRBogeyStyles.INVISIBLE || styleData.getFirst() == CRBogeyStyles.INVISIBLE_MONOBOGEY) {
            block = CRBlocks.INVISIBLE_MONO_BOGEY;
         }
      }

      return (BlockState)block.getDefaultState().setValue(BlockStateProperties.HORIZONTAL_AXIS, state.getValue(SHAPE) == TrackShape.XO ? Axis.X : Axis.Z);
   }

   public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return switch ((TrackShape)pState.getValue(SHAPE)) {
         case AE, AW, AN, AS -> Shapes.empty();
         default -> CRShapes.MONORAIL_COLLISION;
      };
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
            return CRShapes.MONORAIL_TRACK_ASC.get(Direction.EAST);
         case AW:
            return CRShapes.MONORAIL_TRACK_ASC.get(Direction.WEST);
         case AN:
            return CRShapes.MONORAIL_TRACK_ASC.get(Direction.NORTH);
         case AS:
            return CRShapes.MONORAIL_TRACK_ASC.get(Direction.SOUTH);
         case CR_D:
            return CRShapes.MONORAIL_TRACK_CROSS_DIAG;
         case CR_NDX:
            return CRShapes.MONORAIL_TRACK_CROSS_ORTHO_DIAG.get(Direction.SOUTH);
         case CR_NDZ:
            return CRShapes.MONORAIL_TRACK_CROSS_DIAG_ORTHO.get(Direction.SOUTH);
         case CR_O:
            return CRShapes.MONORAIL_TRACK_CROSS;
         case CR_PDX:
            return CRShapes.MONORAIL_TRACK_CROSS_DIAG_ORTHO.get(Direction.EAST);
         case CR_PDZ:
            return CRShapes.MONORAIL_TRACK_CROSS_ORTHO_DIAG.get(Direction.EAST);
         case ND:
            return CRShapes.MONORAIL_TRACK_DIAG.get(Direction.SOUTH);
         case PD:
            return CRShapes.MONORAIL_TRACK_DIAG.get(Direction.EAST);
         case XO:
            return CRShapes.MONORAIL_TRACK_ORTHO.get(Direction.EAST);
         case ZO:
            return CRShapes.MONORAIL_TRACK_ORTHO.get(Direction.SOUTH);
         case TE:
            return CRShapes.MONORAIL_TRACK_ORTHO_LONG.get(Direction.EAST);
         case TW:
            return CRShapes.MONORAIL_TRACK_ORTHO_LONG.get(Direction.WEST);
         case TS:
            return CRShapes.MONORAIL_TRACK_ORTHO_LONG.get(Direction.SOUTH);
         case TN:
            return CRShapes.MONORAIL_TRACK_ORTHO_LONG.get(Direction.NORTH);
         default:
            return CRShapes.MONORAIL_TRACK_FALLBACK;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public PartialModel prepareAssemblyOverlay(BlockGetter world, BlockPos pos, BlockState state, Direction direction, PoseStack ms) {
      ((PoseTransformStack)TransformStack.of(ms).rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(direction)), Direction.UP)).translateY(0.875F);
      return CRBlockPartials.MONORAIL_TRACK_ASSEMBLING_OVERLAY;
   }

   public void randomTick(BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
      if (state.hasProperty(SHAPE)) {
         TrackGraphLocation location = TrackGraphHelper.getGraphLocationAt(
            level, pos, AxisDirection.POSITIVE, (Vec3)((TrackShape)state.getValue(SHAPE)).getAxes().get(0)
         );
         if (location != null) {
            Couple<TrackNode> nodes = location.edge.map(e -> location.graph.locateNode(e));
            if (!nodes.either(Objects::isNull)) {
               TrackEdge edge = location.graph.getConnection(nodes);
               if (edge != null) {
                  if (edge.getTrackMaterial() != this.getMaterial()) {
                     TrackPropagator.onRailAdded(level, pos, state);
                  }
               }
            }
         }
      }
   }

   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      ItemInteractionResult result = super.useItemOn(stack, state, world, pos, player, hand, hit);
      if (result.consumesAction()) {
         return result;
      } else if (!world.isClientSide && AllItems.BRASS_HAND.isIn(stack)) {
         TrackPropagator.onRailAdded(world, pos, state);
         return ItemInteractionResult.sidedSuccess(false);
      } else {
         return result;
      }
   }
}

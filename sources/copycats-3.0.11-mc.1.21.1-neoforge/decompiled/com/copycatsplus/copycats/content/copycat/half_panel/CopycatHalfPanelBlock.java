package com.copycatsplus.copycats.content.copycat.half_panel;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.CCShapes;
import com.copycatsplus.copycats.foundation.copycat.CCWaterloggedCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.IStateType;
import com.copycatsplus.copycats.utility.BlockUtils;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripItem;
import com.simibubi.create.foundation.placement.PoleHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;
import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatHalfPanelBlock extends CCWaterloggedCopycatBlock implements IStateType {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final DirectionProperty OFFSET = DirectionProperty.create("offset", Plane.HORIZONTAL);
   private static final int placementHelperId = PlacementHelpers.register(new CopycatHalfPanelBlock.PlacementHelper());

   public CopycatHalfPanelBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(OFFSET, Direction.NORTH));
   }

   @Override
   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return InteractionUtils.sequentialItem(
         () -> InteractionUtils.usePlacementHelper(placementHelperId, stack, state, level, pos, player, hand, hitResult),
         () -> super.useItemOn(stack, state, level, pos, player, hand, hitResult)
      );
   }

   public boolean isPathfindable(@NotNull BlockState pState, @NotNull PathComputationType pType) {
      return false;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState stateForPlacement = super.getStateForPlacement(context);
      if (stateForPlacement == null) {
         return null;
      }

      Direction facing = context.getClickedFace().getOpposite();
      double offset1;
      double offset2;
      switch (facing.getAxis()) {
         case X:
            offset1 = context.getClickLocation().y - context.getClickedPos().getY();
            offset2 = context.getClickLocation().z - context.getClickedPos().getZ();
            break;
         case Y:
            offset1 = context.getClickLocation().x - context.getClickedPos().getX();
            offset2 = context.getClickLocation().z - context.getClickedPos().getZ();
            break;
         case Z:
            offset1 = context.getClickLocation().x - context.getClickedPos().getX();
            offset2 = context.getClickLocation().y - context.getClickedPos().getY();
            break;
         default:
            offset1 = 0.0;
            offset2 = 0.0;
      }

      Direction offset;
      if (Math.abs(offset1 - 0.5) > Math.abs(offset2 - 0.5)) {
         offset = Direction.fromAxisAndDirection(Axis.X, offset1 > 0.5 ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE);
      } else {
         offset = Direction.fromAxisAndDirection(Axis.Z, offset2 > 0.5 ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE);
      }

      return (BlockState)((BlockState)stateForPlacement.setValue(FACING, facing)).setValue(OFFSET, offset);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder.add(new Property[]{FACING, OFFSET}));
   }

   @NotNull
   public VoxelShape getShape(BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
      return CCShapes.HALF_PANEL.get(pState.getValue(FACING)).get(pState.getValue(OFFSET)).toShape();
   }

   public boolean supportsExternalFaceHiding(BlockState state) {
      return true;
   }

   public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      return ICopycatBlock.hidesNeighborFace(level, pos, state, neighborState, dir);
   }

   @Override
   public BlockState transform(BlockState state, StructureTransform transform) {
      Direction facing = (Direction)state.getValue(FACING);
      Direction offset = (Direction)state.getValue(OFFSET);
      Vec3i offsetNormal = transform.applyWithoutOffset(new BlockPos(getOffsetFacing(facing, offset).getNormal()));
      Direction newFacing = BlockUtils.transformFacing(transform, facing);
      Vec3i facingNormal = newFacing.getNormal();
      if (offsetNormal.getY() != 0) {
         if (offsetNormal.getX() == 0 && facingNormal.getX() != 0) {
            offsetNormal = new Vec3i(offsetNormal.getY(), offsetNormal.getX(), offsetNormal.getZ());
         } else {
            offsetNormal = new Vec3i(offsetNormal.getX(), offsetNormal.getZ(), offsetNormal.getY());
         }
      }

      return (BlockState)((BlockState)state.setValue(FACING, newFacing))
         .setValue(OFFSET, (Direction)Objects.requireNonNull(Direction.fromDelta(offsetNormal.getX(), offsetNormal.getY(), offsetNormal.getZ())));
   }

   public static Direction getOffsetFacing(Direction facing, Direction offset) {
      if (offset.getAxis().isVertical()) {
         throw new IllegalArgumentException("offset must be a horizontal direction.");
      }

      Vec3i facingNormal = facing.getNormal();
      Vec3i offsetNormal = offset.getNormal();
      if (facingNormal.getX() != 0 && offsetNormal.getX() != 0) {
         offsetNormal = new Vec3i(offsetNormal.getY(), offsetNormal.getX(), offsetNormal.getZ());
      }

      if (facingNormal.getZ() != 0 && offsetNormal.getZ() != 0) {
         offsetNormal = new Vec3i(offsetNormal.getX(), offsetNormal.getZ(), offsetNormal.getY());
      }

      return Objects.requireNonNull(Direction.fromDelta(offsetNormal.getX(), offsetNormal.getY(), offsetNormal.getZ()));
   }

   public static Axis getOffsetAxis(Direction facing, Direction offset) {
      Direction offsetFacing = getOffsetFacing(facing, offset);
      if (facing.getAxis().isVertical()) {
         return offsetFacing.getClockWise().getAxis();
      } else {
         return offsetFacing.getAxis().isVertical() ? facing.getClockWise().getAxis() : Axis.Y;
      }
   }

   @MethodsReturnNonnullByDefault
   private static class PlacementHelper extends PoleHelper<Direction> {
      private PlacementHelper() {
         super(
            CCBlocks.COPYCAT_HALF_PANEL::has,
            state -> CopycatHalfPanelBlock.getOffsetAxis(
               (Direction)state.getValue(CopycatHalfPanelBlock.FACING), (Direction)state.getValue(CopycatHalfPanelBlock.OFFSET)
            ),
            CopycatHalfPanelBlock.FACING
         );
      }

      public Predicate<ItemStack> getItemPredicate() {
         return i -> i.getItem() instanceof BlockItem && ((BlockItem)i.getItem()).getBlock() instanceof CopycatHalfPanelBlock;
      }

      public PlacementOffset getOffset(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray) {
         for (Direction dir : IPlacementHelper.orderedByDistance(pos, ray.getLocation(), dirx -> dirx.getAxis() == this.axisFunction.apply(state))) {
            int range = (Integer)AllConfigs.server().equipment.placementAssistRange.get();
            if (player != null) {
               AttributeInstance reach = InteractionUtils.getPlayerReach(player);
               if (reach != null && reach.hasModifier(ExtendoGripItem.singleRangeAttributeModifier.id())) {
                  range += 4;
               }
            }

            int poles = this.attachedPoles(world, pos, dir);
            if (poles < range) {
               BlockPos newPos = pos.relative(dir, poles + 1);
               BlockState newState = world.getBlockState(newPos);
               if (newState.canBeReplaced()) {
                  return PlacementOffset.success(
                     newPos,
                     bState -> (BlockState)((BlockState)bState.setValue(this.property, (Direction)state.getValue(this.property)))
                        .setValue(CopycatHalfPanelBlock.OFFSET, (Direction)state.getValue(CopycatHalfPanelBlock.OFFSET))
                  );
               }
            }
         }

         return PlacementOffset.fail();
      }
   }
}

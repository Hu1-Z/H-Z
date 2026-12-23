package net.geforcemods.securitycraft.blocks.reinforced;

import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ReinforcedStairsBlock extends BaseReinforcedBlock implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
   public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape AABB_SLAB_TOP = Block.box(0.0, 8.0, 0.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape AABB_SLAB_BOTTOM = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   protected static final VoxelShape NWD_CORNER = Block.box(0.0, 0.0, 0.0, 8.0, 8.0, 8.0);
   protected static final VoxelShape SWD_CORNER = Block.box(0.0, 0.0, 8.0, 8.0, 8.0, 16.0);
   protected static final VoxelShape NWU_CORNER = Block.box(0.0, 8.0, 0.0, 8.0, 16.0, 8.0);
   protected static final VoxelShape SWU_CORNER = Block.box(0.0, 8.0, 8.0, 8.0, 16.0, 16.0);
   protected static final VoxelShape NED_CORNER = Block.box(8.0, 0.0, 0.0, 16.0, 8.0, 8.0);
   protected static final VoxelShape SED_CORNER = Block.box(8.0, 0.0, 8.0, 16.0, 8.0, 16.0);
   protected static final VoxelShape NEU_CORNER = Block.box(8.0, 8.0, 0.0, 16.0, 16.0, 8.0);
   protected static final VoxelShape SEU_CORNER = Block.box(8.0, 8.0, 8.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape[] SLAB_TOP_SHAPES = makeShapes(AABB_SLAB_TOP, NWD_CORNER, NED_CORNER, SWD_CORNER, SED_CORNER);
   protected static final VoxelShape[] SLAB_BOTTOM_SHAPES = makeShapes(AABB_SLAB_BOTTOM, NWU_CORNER, NEU_CORNER, SWU_CORNER, SEU_CORNER);
   private static final int[] SHAPE_BY_STATE = new int[]{12, 5, 3, 10, 14, 13, 7, 11, 13, 7, 11, 14, 8, 4, 1, 2, 4, 1, 2, 8};

   public ReinforcedStairsBlock(Properties properties, Block vB) {
      this(properties, () -> vB);
   }

   public ReinforcedStairsBlock(Properties properties, Supplier<? extends Block> vB) {
      super(properties, vB);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(HALF, Half.BOTTOM))
               .setValue(SHAPE, StairsShape.STRAIGHT))
            .setValue(WATERLOGGED, false)
      );
   }

   private static VoxelShape[] makeShapes(VoxelShape slabShape, VoxelShape nwCorner, VoxelShape neCorner, VoxelShape swCorner, VoxelShape seCorner) {
      return IntStream.range(0, 16).mapToObj(shape -> combineShapes(shape, slabShape, nwCorner, neCorner, swCorner, seCorner)).toArray(VoxelShape[]::new);
   }

   private static VoxelShape combineShapes(
      int bitfield, VoxelShape slabShape, VoxelShape nwCorner, VoxelShape neCorner, VoxelShape swCorner, VoxelShape seCorner
   ) {
      VoxelShape shape = slabShape;
      if ((bitfield & 1) != 0) {
         shape = Shapes.or(slabShape, nwCorner);
      }

      if ((bitfield & 2) != 0) {
         shape = Shapes.or(shape, neCorner);
      }

      if ((bitfield & 4) != 0) {
         shape = Shapes.or(shape, swCorner);
      }

      if ((bitfield & 8) != 0) {
         shape = Shapes.or(shape, seCorner);
      }

      return shape;
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return (state.getValue(HALF) == Half.TOP ? SLAB_TOP_SHAPES : SLAB_BOTTOM_SHAPES)[SHAPE_BY_STATE[this.getShapeIndex(state)]];
   }

   private int getShapeIndex(BlockState state) {
      return ((StairsShape)state.getValue(SHAPE)).ordinal() * 4 + ((Direction)state.getValue(FACING)).get2DDataValue();
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction dir = ctx.getClickedFace();
      BlockPos pos = ctx.getClickedPos();
      FluidState fluidState = ctx.getLevel().getFluidState(pos);
      BlockState state = (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection()))
            .setValue(HALF, dir == Direction.DOWN || dir != Direction.UP && !(ctx.getClickLocation().y - pos.getY() <= 0.5) ? Half.TOP : Half.BOTTOM))
         .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
      return (BlockState)state.setValue(SHAPE, getShapeProperty(state, ctx.getLevel(), pos));
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return facing.getAxis().isHorizontal()
         ? (BlockState)state.setValue(SHAPE, getShapeProperty(state, level, currentPos))
         : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   private static StairsShape getShapeProperty(BlockState state, BlockGetter level, BlockPos pos) {
      Direction dir = (Direction)state.getValue(FACING);
      BlockState offsetState = level.getBlockState(pos.relative(dir));
      if (isBlockStairs(offsetState) && state.getValue(HALF) == offsetState.getValue(HALF)) {
         Direction offsetDir = (Direction)offsetState.getValue(FACING);
         if (offsetDir.getAxis() != ((Direction)state.getValue(FACING)).getAxis() && isDifferentStairs(state, level, pos, offsetDir.getOpposite())) {
            if (offsetDir == dir.getCounterClockWise()) {
               return StairsShape.OUTER_LEFT;
            }

            return StairsShape.OUTER_RIGHT;
         }
      }

      BlockState offsetOppositeState = level.getBlockState(pos.relative(dir.getOpposite()));
      if (isBlockStairs(offsetOppositeState) && state.getValue(HALF) == offsetOppositeState.getValue(HALF)) {
         Direction offsetOppositeDir = (Direction)offsetOppositeState.getValue(FACING);
         if (offsetOppositeDir.getAxis() != ((Direction)state.getValue(FACING)).getAxis() && isDifferentStairs(state, level, pos, offsetOppositeDir)) {
            if (offsetOppositeDir == dir.getCounterClockWise()) {
               return StairsShape.INNER_LEFT;
            }

            return StairsShape.INNER_RIGHT;
         }
      }

      return StairsShape.STRAIGHT;
   }

   private static boolean isDifferentStairs(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
      BlockState offsetState = level.getBlockState(pos.relative(face));
      return !isBlockStairs(offsetState) || offsetState.getValue(FACING) != state.getValue(FACING) || offsetState.getValue(HALF) != state.getValue(HALF);
   }

   public static boolean isBlockStairs(BlockState state) {
      return state.getBlock() instanceof ReinforcedStairsBlock || state.getBlock() instanceof StairBlock;
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      Direction direction = (Direction)state.getValue(FACING);
      StairsShape shape = (StairsShape)state.getValue(SHAPE);
      switch (mirror) {
         case LEFT_RIGHT:
            if (direction.getAxis() == Axis.Z) {
               return switch (shape) {
                  case INNER_LEFT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_RIGHT);
                  case INNER_RIGHT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_LEFT);
                  case OUTER_LEFT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_RIGHT);
                  case OUTER_RIGHT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_LEFT);
                  default -> state.rotate(Rotation.CLOCKWISE_180);
               };
            }
            break;
         case FRONT_BACK:
            if (direction.getAxis() == Axis.X) {
               return switch (shape) {
                  case INNER_LEFT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_LEFT);
                  case INNER_RIGHT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_RIGHT);
                  case OUTER_LEFT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_RIGHT);
                  case OUTER_RIGHT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_LEFT);
                  case STRAIGHT -> state.rotate(Rotation.CLOCKWISE_180);
                  default -> throw new MatchException(null, null);
               };
            }
      }

      return super.mirror(state, mirror);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, HALF, SHAPE, WATERLOGGED});
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }
}

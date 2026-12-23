package net.luckystudio.cozyhome.block.custom.counters;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.SinkCounterBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CounterBlock extends Block implements ConnectingBlock {
   public static final MapCodec<CounterBlock> CODEC = simpleCodec(CounterBlock::new);
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
   public static final VoxelShape COUNTER_TOP = Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
   public static final VoxelShape NORTH_EAST_INNER = Shapes.or(Block.box(0.0, 0.0, 0.0, 14.0, 12.0, 16.0), new VoxelShape[0]);
   public static final VoxelShape NORTH_WEST_INNER = Shapes.or(Block.box(2.0, 0.0, 0.0, 16.0, 12.0, 16.0), new VoxelShape[0]);
   public static final VoxelShape SOUTH_EAST_INNER = Shapes.or(Block.box(2.0, 0.0, 0.0, 16.0, 12.0, 16.0), new VoxelShape[0]);
   public static final VoxelShape SOUTH_WEST_INNER = Shapes.or(Block.box(0.0, 0.0, 0.0, 14.0, 12.0, 16.0), new VoxelShape[0]);
   public static final VoxelShape NORTH_EAST_OUTER = Shapes.or(Block.box(2.0, 0.0, 0.0, 16.0, 12.0, 14.0), new VoxelShape[0]);
   public static final VoxelShape NORTH_WEST_OUTER = Shapes.or(Block.box(0.0, 0.0, 0.0, 14.0, 12.0, 14.0), new VoxelShape[0]);
   public static final VoxelShape SOUTH_EAST_OUTER = Shapes.or(Block.box(2.0, 0.0, 2.0, 16.0, 12.0, 16.0), new VoxelShape[0]);
   public static final VoxelShape SOUTH_WEST_OUTER = Shapes.or(Block.box(0.0, 0.0, 2.0, 14.0, 12.0, 16.0), new VoxelShape[0]);
   public static final VoxelShape NORTH_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 14.0));
   public static final VoxelShape NORTH_INNER_LEFT = Shapes.or(COUNTER_TOP, NORTH_EAST_INNER);
   public static final VoxelShape NORTH_INNER_RIGHT = Shapes.or(COUNTER_TOP, NORTH_WEST_INNER);
   public static final VoxelShape NORTH_OUTER_LEFT = Shapes.or(COUNTER_TOP, NORTH_WEST_OUTER);
   public static final VoxelShape NORTH_OUTER_RIGHT = Shapes.or(COUNTER_TOP, NORTH_EAST_OUTER);
   public static final VoxelShape EAST_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(2.0, 0.0, 0.0, 16.0, 12.0, 16.0));
   public static final VoxelShape EAST_INNER_LEFT = Shapes.or(COUNTER_TOP, NORTH_WEST_INNER);
   public static final VoxelShape EAST_INNER_RIGHT = Shapes.or(COUNTER_TOP, SOUTH_EAST_INNER);
   public static final VoxelShape EAST_OUTER_LEFT = Shapes.or(COUNTER_TOP, NORTH_EAST_OUTER);
   public static final VoxelShape EAST_OUTER_RIGHT = Shapes.or(COUNTER_TOP, SOUTH_EAST_OUTER);
   public static final VoxelShape SOUTH_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(0.0, 0.0, 2.0, 16.0, 12.0, 16.0));
   public static final VoxelShape SOUTH_INNER_LEFT = Shapes.or(COUNTER_TOP, SOUTH_EAST_INNER);
   public static final VoxelShape SOUTH_INNER_RIGHT = Shapes.or(COUNTER_TOP, SOUTH_WEST_INNER);
   public static final VoxelShape SOUTH_OUTER_LEFT = Shapes.or(COUNTER_TOP, SOUTH_EAST_OUTER);
   public static final VoxelShape SOUTH_OUTER_RIGHT = Shapes.or(COUNTER_TOP, SOUTH_WEST_OUTER);
   public static final VoxelShape WEST_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(0.0, 0.0, 0.0, 14.0, 12.0, 16.0));
   public static final VoxelShape WEST_INNER_LEFT = Shapes.or(COUNTER_TOP, SOUTH_WEST_INNER);
   public static final VoxelShape WEST_INNER_RIGHT = Shapes.or(COUNTER_TOP, NORTH_EAST_INNER);
   public static final VoxelShape WEST_OUTER_LEFT = Shapes.or(COUNTER_TOP, SOUTH_WEST_OUTER);
   public static final VoxelShape WEST_OUTER_RIGHT = Shapes.or(COUNTER_TOP, NORTH_WEST_OUTER);

   public CounterBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(SHAPE, StairsShape.STRAIGHT)
      );
   }

   public MapCodec<? extends CounterBlock> codec() {
      return CODEC;
   }

   protected int getLightBlock(BlockState state, BlockGetter world, BlockPos pos) {
      return super.getLightBlock(state, world, pos);
   }

   protected boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   protected float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos) {
      return super.getShadeBrightness(state, world, pos);
   }

   private VoxelShape getShape(BlockState state) {
      Direction direction = (Direction)state.getValue(FACING);
      StairsShape shape = (StairsShape)state.getValue(SHAPE);

      return switch (direction) {
         case NORTH -> {
            switch (shape) {
               case STRAIGHT:
                  yield NORTH_STRAIGHT;
               case INNER_LEFT:
                  yield NORTH_INNER_LEFT;
               case INNER_RIGHT:
                  yield NORTH_INNER_RIGHT;
               case OUTER_LEFT:
                  yield NORTH_OUTER_LEFT;
               case OUTER_RIGHT:
                  yield NORTH_OUTER_RIGHT;
               default:
                  throw new MatchException(null, null);
            }
         }
         case EAST -> {
            switch (shape) {
               case STRAIGHT:
                  yield EAST_STRAIGHT;
               case INNER_LEFT:
                  yield EAST_INNER_LEFT;
               case INNER_RIGHT:
                  yield EAST_INNER_RIGHT;
               case OUTER_LEFT:
                  yield EAST_OUTER_LEFT;
               case OUTER_RIGHT:
                  yield EAST_OUTER_RIGHT;
               default:
                  throw new MatchException(null, null);
            }
         }
         case SOUTH -> {
            switch (shape) {
               case STRAIGHT:
                  yield SOUTH_STRAIGHT;
               case INNER_LEFT:
                  yield SOUTH_INNER_LEFT;
               case INNER_RIGHT:
                  yield SOUTH_INNER_RIGHT;
               case OUTER_LEFT:
                  yield SOUTH_OUTER_LEFT;
               case OUTER_RIGHT:
                  yield SOUTH_OUTER_RIGHT;
               default:
                  throw new MatchException(null, null);
            }
         }
         case WEST -> {
            switch (shape) {
               case STRAIGHT:
                  yield WEST_STRAIGHT;
               case INNER_LEFT:
                  yield WEST_INNER_LEFT;
               case INNER_RIGHT:
                  yield WEST_INNER_RIGHT;
               case OUTER_LEFT:
                  yield WEST_OUTER_LEFT;
               case OUTER_RIGHT:
                  yield WEST_OUTER_RIGHT;
               default:
                  throw new MatchException(null, null);
            }
         }
         default -> throw new IllegalStateException("Unexpected value: " + FACING);
      };
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.getShape(state);
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.getShape(state);
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockPos blockPos = ctx.getClickedPos();
      BlockState blockState = (BlockState)this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
      return (BlockState)blockState.setValue(SHAPE, ModProperties.setStairShapeNoFlip(blockState, ctx.getLevel(), blockPos));
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      return direction.getAxis().isHorizontal()
         ? (BlockState)state.setValue(SHAPE, ModProperties.setStairShapeNoFlip(state, world, pos))
         : super.updateShape(state, direction, neighborState, world, pos, neighborPos);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, SHAPE});
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @Override
   public boolean isMatchingBlock(BlockState targetState) {
      return targetState.getBlock() instanceof CounterBlock
         || targetState.getBlock() instanceof StorageCounterBlock
         || targetState.getBlock() instanceof SinkCounterBlock;
   }
}

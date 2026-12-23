package net.luckystudio.cozyhome.block.custom.drawers;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.HorizontalLinearConnectionBlock;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class DeskBlock extends Block implements SimpleWaterloggedBlock, ConnectingBlock {
   public static final MapCodec<DeskBlock> CODEC = simpleCodec(DeskBlock::new);
   public static final EnumProperty<HorizontalLinearConnectionBlock> HORIZONTAL_CONNECTION = ModProperties.HORIZONTAL_CONNECTION;
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final VoxelShape DESK_TOP = Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
   public static final VoxelShape DESK_BODY = Block.box(1.0, 4.0, 1.0, 15.0, 12.0, 15.0);
   public static final VoxelShape NORTH_WEST_LEG_PIECE = Block.box(1.0, 0.0, 1.0, 4.0, 4.0, 4.0);
   public static final VoxelShape SOUTH_EAST_LEG_PIECE = Block.box(12.0, 0.0, 12.0, 15.0, 4.0, 15.0);
   public static final VoxelShape SOUTH_WEST_LEG_PIECE = Block.box(1.0, 0.0, 12.0, 4.0, 4.0, 15.0);
   public static final VoxelShape NORTH_EAST_LEG_PIECE = Block.box(12.0, 0.0, 1.0, 15.0, 4.0, 4.0);

   public DeskBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(HORIZONTAL_CONNECTION, HorizontalLinearConnectionBlock.SINGLE))
               .setValue(FACING, Direction.NORTH))
            .setValue(WATERLOGGED, Boolean.FALSE)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{HORIZONTAL_CONNECTION, FACING, WATERLOGGED});
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.getShape(state);
   }

   private VoxelShape getShape(BlockState state) {
      Direction direction = (Direction)state.getValue(FACING);
      HorizontalLinearConnectionBlock horz = (HorizontalLinearConnectionBlock)state.getValue(HORIZONTAL_CONNECTION);
      VoxelShape shape = Shapes.or(DESK_TOP, DESK_BODY);
      shape = Shapes.join(shape, Block.box(x1(direction, horz), 0.0, z1(direction, horz), x2(direction, horz), 12.0, z2(direction, horz)), BooleanOp.ONLY_FIRST);

      return switch (horz) {
         case SINGLE -> Shapes.or(shape, new VoxelShape[]{NORTH_EAST_LEG_PIECE, NORTH_WEST_LEG_PIECE, SOUTH_EAST_LEG_PIECE, SOUTH_WEST_LEG_PIECE});
         case LEFT -> {
            switch (direction) {
               case NORTH:
                  yield Shapes.or(shape, new VoxelShape[]{NORTH_WEST_LEG_PIECE, SOUTH_WEST_LEG_PIECE});
               case SOUTH:
                  yield Shapes.or(shape, new VoxelShape[]{NORTH_EAST_LEG_PIECE, SOUTH_EAST_LEG_PIECE});
               case WEST:
                  yield Shapes.or(shape, new VoxelShape[]{SOUTH_EAST_LEG_PIECE, SOUTH_WEST_LEG_PIECE});
               default:
                  yield Shapes.or(shape, new VoxelShape[]{NORTH_EAST_LEG_PIECE, NORTH_WEST_LEG_PIECE});
            }
         }
         case RIGHT -> {
            switch (direction) {
               case NORTH:
                  yield Shapes.or(shape, new VoxelShape[]{NORTH_EAST_LEG_PIECE, SOUTH_EAST_LEG_PIECE});
               case SOUTH:
                  yield Shapes.or(shape, new VoxelShape[]{NORTH_WEST_LEG_PIECE, SOUTH_WEST_LEG_PIECE});
               case WEST:
                  yield Shapes.or(shape, new VoxelShape[]{NORTH_WEST_LEG_PIECE, NORTH_EAST_LEG_PIECE});
               default:
                  yield Shapes.or(shape, new VoxelShape[]{SOUTH_WEST_LEG_PIECE, SOUTH_EAST_LEG_PIECE});
            }
         }
         case MIDDLE -> shape;
      };
   }

   private static int x1(Direction direction, HorizontalLinearConnectionBlock horz) {
      return switch (direction) {
         case NORTH -> {
            switch (horz) {
               case RIGHT:
               case MIDDLE:
                  yield 0;
               default:
                  yield 4;
            }
         }
         case SOUTH -> {
            switch (horz) {
               case LEFT:
               case MIDDLE:
                  yield 0;
               default:
                  yield 4;
            }
         }
         case WEST -> 4;
         default -> 0;
      };
   }

   private static int z1(Direction direction, HorizontalLinearConnectionBlock horz) {
      return switch (direction) {
         case NORTH -> 4;
         default -> 0;
         case WEST -> {
            switch (horz) {
               case LEFT:
               case MIDDLE:
                  yield 0;
               default:
                  yield 4;
            }
         }
         case EAST -> {
            switch (horz) {
               case RIGHT:
               case MIDDLE:
                  yield 0;
                  break;
               default:
                  yield 4;
            }
         }
      };
   }

   private static int x2(Direction direction, HorizontalLinearConnectionBlock horz) {
      return switch (direction) {
         case NORTH -> {
            switch (horz) {
               case LEFT:
               case MIDDLE:
                  yield 16;
               default:
                  yield 12;
            }
         }
         case SOUTH -> {
            switch (horz) {
               case RIGHT:
               case MIDDLE:
                  yield 16;
               default:
                  yield 12;
            }
         }
         default -> 16;
         case EAST -> 12;
      };
   }

   private static int z2(Direction direction, HorizontalLinearConnectionBlock horz) {
      return switch (direction) {
         case SOUTH -> 12;
         case WEST -> {
            switch (horz) {
               case RIGHT:
               case MIDDLE:
                  yield 16;
               default:
                  yield 12;
            }
         }
         case EAST -> {
            switch (horz) {
               case LEFT:
               case MIDDLE:
                  yield 16;
               default:
                  yield 12;
            }
         }
         default -> 16;
      };
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
      boolean bl = fluidState.getType() == Fluids.WATER;
      BlockState defaultState = (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection())).setValue(WATERLOGGED, bl);
      return (BlockState)defaultState.setValue(
         HORIZONTAL_CONNECTION, HorizontalLinearConnectionBlock.setHorizontalConnection(defaultState, ctx.getLevel(), ctx.getClickedPos())
      );
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return (BlockState)state.setValue(HORIZONTAL_CONNECTION, HorizontalLinearConnectionBlock.setHorizontalConnection(state, world, pos));
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   @Override
   public boolean isMatchingBlock(BlockState targetState) {
      return targetState.getBlock() instanceof DrawerBlock || targetState.getBlock() instanceof DeskBlock;
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}

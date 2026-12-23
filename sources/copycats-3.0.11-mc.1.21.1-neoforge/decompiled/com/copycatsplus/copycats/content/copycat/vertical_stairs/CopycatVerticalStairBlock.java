package com.copycatsplus.copycats.content.copycat.vertical_stairs;

import com.copycatsplus.copycats.CCBlockStateProperties;
import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.CCShapes;
import com.copycatsplus.copycats.content.copycat.stairs.CopycatStairsBlock;
import com.copycatsplus.copycats.foundation.copycat.CCWaterloggedCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICustomCTBlocking;
import com.copycatsplus.copycats.foundation.copycat.IStateType;
import com.copycatsplus.copycats.utility.BlockUtils;
import com.simibubi.create.content.contraptions.StructureTransform;
import java.util.Optional;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.data.Iterate;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatVerticalStairBlock extends CCWaterloggedCopycatBlock implements ICustomCTBlocking, IStateType {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final EnumProperty<CCBlockStateProperties.Side> SIDE = CCBlockStateProperties.SIDE;
   public static final EnumProperty<CCBlockStateProperties.VerticalStairShape> SHAPE = CCBlockStateProperties.VERTICAL_STAIR_SHAPE;

   public CopycatVerticalStairBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(SIDE, CCBlockStateProperties.Side.LEFT))
            .setValue(SHAPE, CCBlockStateProperties.VerticalStairShape.STRAIGHT)
      );
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder.add(new Property[]{FACING, SIDE, SHAPE}));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos blockPos = context.getClickedPos();
      Direction facing = context.getHorizontalDirection();
      CCBlockStateProperties.Side side = context.getClickLocation().get(facing.getClockWise().getAxis())
               - context.getClickedPos().get(facing.getClockWise().getAxis())
            > 0.5
         ? CCBlockStateProperties.Side.RIGHT
         : CCBlockStateProperties.Side.LEFT;
      if (facing.getCounterClockWise().getAxisDirection() == AxisDirection.POSITIVE) {
         side = side.getOpposite();
      }

      BlockState blockState = (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facing)).setValue(SIDE, side);
      return this.withWater((BlockState)blockState.setValue(SHAPE, getStairsShape(blockState, context.getLevel(), blockPos)), context);
   }

   @NotNull
   public VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
      Direction facing = (Direction)state.getValue(FACING);
      CCBlockStateProperties.Side side = (CCBlockStateProperties.Side)state.getValue(SIDE);
      CCBlockStateProperties.VerticalStairShape shape = (CCBlockStateProperties.VerticalStairShape)state.getValue(SHAPE);
      return CCShapes.VERTICAL_STAIR.get(facing).get(side).get(shape).toShape();
   }

   @Override
   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      BlockState newState = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
      return direction.getAxis() != ((Direction)newState.getValue(FACING)).getAxis()
         ? (BlockState)newState.setValue(SHAPE, getStairsShape(newState, level, pos))
         : newState;
   }

   public boolean useShapeForLightOcclusion(@NotNull BlockState pState) {
      return true;
   }

   private static CCBlockStateProperties.VerticalStairShape getStairsShape(BlockState state, BlockGetter level, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      boolean side = ((CCBlockStateProperties.Side)state.getValue(SIDE)).isRight();
      Direction verticalDirection = null;
      Boolean horizontalConnection = null;
      boolean down = canConnect(state, level, pos, Direction.DOWN);
      boolean downParity = getVerticalParity(state, level, pos, Direction.DOWN);
      if (down && side == downParity) {
         verticalDirection = Direction.DOWN;
      } else {
         boolean up = canConnect(state, level, pos, Direction.UP);
         boolean upParity = getVerticalParity(state, level, pos, Direction.UP);
         if (up && side == upParity) {
            verticalDirection = Direction.UP;
         }
      }

      boolean left = canConnect(state, level, pos, facing.getCounterClockWise());
      boolean leftParity = getHorizontalParity(state, level, pos, facing.getCounterClockWise());
      if (left) {
         horizontalConnection = false;
         if (verticalDirection == null) {
            verticalDirection = leftParity == side ? Direction.DOWN : Direction.UP;
         }
      } else {
         boolean right = canConnect(state, level, pos, facing.getClockWise());
         boolean rightParity = getHorizontalParity(state, level, pos, facing.getClockWise());
         if (right) {
            horizontalConnection = true;
            if (verticalDirection == null) {
               verticalDirection = rightParity == side ? Direction.DOWN : Direction.UP;
            }
         }
      }

      if (horizontalConnection == null) {
         return CCBlockStateProperties.VerticalStairShape.STRAIGHT;
      }

      if (!horizontalConnection) {
         if (verticalDirection == Direction.DOWN) {
            return side ? CCBlockStateProperties.VerticalStairShape.INNER_TOP : CCBlockStateProperties.VerticalStairShape.OUTER_BOTTOM;
         } else {
            return side ? CCBlockStateProperties.VerticalStairShape.INNER_BOTTOM : CCBlockStateProperties.VerticalStairShape.OUTER_TOP;
         }
      } else if (verticalDirection == Direction.DOWN) {
         return side ? CCBlockStateProperties.VerticalStairShape.OUTER_BOTTOM : CCBlockStateProperties.VerticalStairShape.INNER_TOP;
      } else {
         return side ? CCBlockStateProperties.VerticalStairShape.OUTER_TOP : CCBlockStateProperties.VerticalStairShape.INNER_BOTTOM;
      }
   }

   private static boolean getVerticalParity(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
      BlockState blockState = level.getBlockState(pos.relative(face));
      return !(blockState.getBlock() instanceof CopycatVerticalStairBlock) ? false : ((CCBlockStateProperties.Side)blockState.getValue(SIDE)).isRight();
   }

   private static boolean getHorizontalParity(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
      BlockState blockState = level.getBlockState(pos.relative(face));
      if (!isStairs(blockState)) {
         return false;
      } else {
         return blockState.getBlock() instanceof CopycatVerticalStairBlock
            ? ((Direction)state.getValue(FACING)).getCounterClockWise()
               == face
               == ((CCBlockStateProperties.Side)state.getValue(SIDE)).isRight()
               == ((CCBlockStateProperties.Side)blockState.getValue(SIDE)).isRight()
            : blockState.getValue(StairBlock.HALF) == Half.TOP;
      }
   }

   private static boolean canConnect(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
      BlockState blockState = level.getBlockState(pos.relative(face));
      if (!isStairs(blockState)) {
         return false;
      } else if (face.getAxis().isVertical() && !(blockState.getBlock() instanceof CopycatVerticalStairBlock)) {
         return false;
      } else {
         Direction selfFacing = (Direction)state.getValue(FACING);
         Direction otherFacing = (Direction)blockState.getValue(FACING);
         if (selfFacing == otherFacing.getOpposite()) {
            return false;
         } else {
            return selfFacing == otherFacing && face.getAxis() != selfFacing.getAxis() ? true : selfFacing == otherFacing;
         }
      }
   }

   public static boolean isStairs(BlockState state) {
      return state.getBlock() instanceof StairBlock || state.getBlock() instanceof CopycatVerticalStairBlock;
   }

   @Override
   public BlockState transform(BlockState state, StructureTransform transform) {
      if (transform.mirror != null && transform.mirror != Mirror.NONE) {
         Axis mirrorAxis = null;

         for (Axis axis : Iterate.axes) {
            if (transform.mirror.rotation().inverts(axis)) {
               mirrorAxis = axis;
               break;
            }
         }

         if (mirrorAxis != null && !mirrorAxis.isVertical()) {
            Direction facing = (Direction)state.getValue(FACING);
            if (facing.getAxis() != mirrorAxis) {
               state = (BlockState)state.cycle(SIDE);
            } else {
               state = (BlockState)((BlockState)state.setValue(FACING, facing.getOpposite())).cycle(SIDE);
            }
         }
      }

      if (transform.rotationAxis != null) {
         if (transform.rotationAxis == Axis.Y) {
            state = (BlockState)state.setValue(FACING, transform.rotateFacing((Direction)state.getValue(FACING)));
         } else {
            Direction facing = (Direction)state.getValue(FACING);
            CCBlockStateProperties.Side side = (CCBlockStateProperties.Side)state.getValue(SIDE);
            if (facing.getAxis() != transform.rotationAxis) {
               if (side == CCBlockStateProperties.Side.LEFT) {
                  state = (BlockState)((BlockState)state.setValue(FACING, facing.getCounterClockWise())).cycle(SIDE);
               } else {
                  state = (BlockState)((BlockState)state.setValue(FACING, facing.getClockWise())).cycle(SIDE);
               }
            }

            facing = (Direction)state.getValue(FACING);
            side = (CCBlockStateProperties.Side)state.getValue(SIDE);
            if (transform.rotation == Rotation.CLOCKWISE_180) {
               state = (BlockState)state.cycle(SIDE);
            } else if (transform.rotation != Rotation.NONE) {
               Direction offset = transform.rotateFacing(side.isRight() ? facing.getClockWise() : facing.getCounterClockWise());
               state = (BlockState)BlockUtils.tryCopyProperties(state, CCBlocks.COPYCAT_STAIRS.getDefaultState())
                  .setValue(StairBlock.HALF, offset == Direction.DOWN ? Half.BOTTOM : Half.TOP);
            }
         }
      }

      return state;
   }

   @Override
   public Optional<Boolean> isCTBlocked(BlockAndTintGetter reader, BlockState state, BlockPos pos, BlockPos connectingPos, BlockPos blockingPos, Direction face) {
      return !getFaceShape(state, face).canConnect() ? Optional.of(false) : Optional.empty();
   }

   @Override
   public Optional<Boolean> blockCTTowards(BlockAndTintGetter reader, BlockState state, BlockPos pos, BlockPos ctPos, BlockPos connectingPos, Direction face) {
      CopycatStairsBlock.FaceShape sideShape = getFaceShape(state, face);
      Direction facing = (Direction)state.getValue(FACING);
      if (!sideShape.canConnect()) {
         return Optional.of(false);
      }

      BlockState connectingState = reader.getBlockState(connectingPos);
      if (connectingState.is(this)) {
         if (sideShape.equals(getFaceShape(connectingState, face.getOpposite()))) {
            return Optional.of(true);
         }
      } else if (sideShape.isFull()) {
         BlockState ctState = reader.getBlockState(ctPos);
         if (ctPos.get(facing.getAxis()) == pos.get(facing.getAxis())
            || !isStairs(ctState)
            || ctState.getOptionalValue(SIDE).orElse(null) != state.getOptionalValue(SIDE).orElse(null)
            || ctState.getOptionalValue(StairBlock.HALF).orElse(null) != state.getOptionalValue(StairBlock.HALF).orElse(null)) {
            return Optional.of(true);
         }
      }

      return Optional.empty();
   }

   private static AxisDirection directionOf(int value) {
      return value >= 0 ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE;
   }

   public boolean supportsExternalFaceHiding(BlockState state) {
      return true;
   }

   public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      return ICopycatBlock.hidesNeighborFace(level, pos, state, neighborState, dir);
   }

   public static CopycatStairsBlock.FaceShape getFaceShape(BlockState state, Direction face) {
      if (!(state.getBlock() instanceof CopycatVerticalStairBlock)) {
         return CopycatStairsBlock.getFaceShape(state, face);
      }

      boolean right = ((CCBlockStateProperties.Side)state.getValue(SIDE)).isRight();
      Direction facing = (Direction)state.getValue(FACING);
      CCBlockStateProperties.VerticalStairShape shape = (CCBlockStateProperties.VerticalStairShape)state.getValue(SHAPE);
      if (face == facing) {
         return new CopycatStairsBlock.FaceShape().fillAll();
      }

      CopycatStairsBlock.FaceShape faceShape = new CopycatStairsBlock.FaceShape();
      switch (shape) {
         case STRAIGHT:
            if (face == facing.getOpposite()) {
               return right ? faceShape.fillRight(facing) : faceShape.fillLeft(facing);
            } else if (face == facing.getCounterClockWise()) {
               return !right ? faceShape.fillAll() : faceShape.fillLeft(facing);
            } else {
               if (face == facing.getClockWise()) {
                  return right ? faceShape.fillAll() : faceShape.fillRight(facing);
               }

               faceShape.fillTop();
               if (right) {
                  faceShape.fillPositive();
               } else {
                  faceShape.fillNegative();
               }

               return faceShape.rotate(facing.toYRot());
            }
         case INNER_BOTTOM:
            if (face == facing.getOpposite()) {
               faceShape.fillBottom();
               if (right) {
                  faceShape.fillRight(facing);
               } else {
                  faceShape.fillLeft(facing);
               }

               return faceShape;
            } else if (face == facing.getCounterClockWise()) {
               return !right ? faceShape.fillAll() : faceShape.fillLeft(facing).fillBottom();
            } else if (face == facing.getClockWise()) {
               return right ? faceShape.fillAll() : faceShape.fillRight(facing).fillBottom();
            } else {
               if (face == Direction.DOWN) {
                  return faceShape.fillAll();
               }

               faceShape.fillTop();
               if (right) {
                  faceShape.fillPositive();
               } else {
                  faceShape.fillNegative();
               }

               return faceShape.rotate(facing.toYRot());
            }
         case INNER_TOP:
            if (face == facing.getOpposite()) {
               faceShape.fillTop();
               if (right) {
                  faceShape.fillRight(facing);
               } else {
                  faceShape.fillLeft(facing);
               }

               return faceShape;
            } else if (face == facing.getCounterClockWise()) {
               return !right ? faceShape.fillAll() : faceShape.fillLeft(facing).fillTop();
            } else if (face == facing.getClockWise()) {
               return right ? faceShape.fillAll() : faceShape.fillRight(facing).fillTop();
            } else {
               if (face == Direction.UP) {
                  return faceShape.fillAll();
               }

               faceShape.fillTop();
               if (right) {
                  faceShape.fillPositive();
               } else {
                  faceShape.fillNegative();
               }

               return faceShape.rotate(facing.toYRot());
            }
         case OUTER_BOTTOM:
            if (face == facing.getOpposite()) {
               return faceShape.fillBottom(right ? facing.getCounterClockWise().getAxisDirection() : facing.getClockWise().getAxisDirection());
            } else if (face == facing.getCounterClockWise()) {
               return !right ? faceShape.fillLeft(facing).fillBottom() : faceShape.fillLeft(facing);
            } else if (face == facing.getClockWise()) {
               return right ? faceShape.fillRight(facing).fillBottom() : faceShape.fillRight(facing);
            } else {
               if (face == Direction.UP) {
                  return faceShape.fillTop().rotate(facing.toYRot());
               }

               faceShape.fillTop();
               if (right) {
                  faceShape.fillPositive();
               } else {
                  faceShape.fillNegative();
               }

               return faceShape.rotate(facing.toYRot());
            }
         case OUTER_TOP:
            if (face == facing.getOpposite()) {
               return faceShape.fillTop(right ? facing.getCounterClockWise().getAxisDirection() : facing.getClockWise().getAxisDirection());
            } else if (face == facing.getCounterClockWise()) {
               return !right ? faceShape.fillLeft(facing).fillTop() : faceShape.fillLeft(facing);
            } else if (face == facing.getClockWise()) {
               return right ? faceShape.fillRight(facing).fillTop() : faceShape.fillRight(facing);
            } else {
               if (face == Direction.DOWN) {
                  return faceShape.fillTop().rotate(facing.toYRot());
               }

               faceShape.fillTop();
               if (right) {
                  faceShape.fillPositive();
               } else {
                  faceShape.fillNegative();
               }

               return faceShape.rotate(facing.toYRot());
            }
         default:
            return faceShape;
      }
   }
}

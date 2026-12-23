package com.github.talrey.createdeco.blocks;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SupportWedgeBlock extends Block implements IWrenchable, SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final IntegerProperty ORIENTATION = IntegerProperty.create("orientation", 1, 4);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape NORTH_1_AABB = Shapes.or(Block.box(5.0, 8.0, 14.0, 11.0, 14.0, 16.0), Block.box(5.0, 14.0, 8.0, 11.0, 16.0, 16.0));
   protected static final VoxelShape SOUTH_1_AABB = Shapes.or(Block.box(5.0, 8.0, 0.0, 11.0, 14.0, 2.0), Block.box(5.0, 14.0, 0.0, 11.0, 16.0, 8.0));
   protected static final VoxelShape EAST_1_AABB = Shapes.or(Block.box(0.0, 8.0, 5.0, 2.0, 14.0, 11.0), Block.box(0.0, 14.0, 5.0, 8.0, 16.0, 11.0));
   protected static final VoxelShape WEST_1_AABB = Shapes.or(Block.box(14.0, 8.0, 5.0, 16.0, 14.0, 11.0), Block.box(8.0, 14.0, 5.0, 16.0, 16.0, 11.0));
   protected static final VoxelShape NORTH_2_AABB = Shapes.or(Block.box(8.0, 5.0, 14.0, 14.0, 11.0, 16.0), Block.box(14.0, 5.0, 8.0, 16.0, 11.0, 16.0));
   protected static final VoxelShape SOUTH_2_AABB = Shapes.or(Block.box(8.0, 5.0, 0.0, 14.0, 11.0, 2.0), Block.box(14.0, 5.0, 0.0, 16.0, 11.0, 8.0));
   protected static final VoxelShape EAST_2_AABB = Shapes.or(Block.box(0.0, 5.0, 8.0, 2.0, 11.0, 14.0), Block.box(0.0, 5.0, 14.0, 8.0, 11.0, 16.0));
   protected static final VoxelShape WEST_2_AABB = Shapes.or(Block.box(14.0, 5.0, 8.0, 16.0, 11.0, 14.0), Block.box(8.0, 5.0, 14.0, 16.0, 11.0, 16.0));
   protected static final VoxelShape NORTH_3_AABB = Shapes.or(Block.box(5.0, 2.0, 14.0, 11.0, 8.0, 16.0), Block.box(5.0, 0.0, 8.0, 11.0, 2.0, 16.0));
   protected static final VoxelShape SOUTH_3_AABB = Shapes.or(Block.box(5.0, 2.0, 0.0, 11.0, 8.0, 2.0), Block.box(5.0, 0.0, 0.0, 11.0, 2.0, 8.0));
   protected static final VoxelShape EAST_3_AABB = Shapes.or(Block.box(0.0, 2.0, 5.0, 2.0, 8.0, 11.0), Block.box(0.0, 0.0, 5.0, 8.0, 2.0, 11.0));
   protected static final VoxelShape WEST_3_AABB = Shapes.or(Block.box(14.0, 2.0, 5.0, 16.0, 8.0, 11.0), Block.box(8.0, 0.0, 5.0, 16.0, 2.0, 11.0));
   protected static final VoxelShape NORTH_4_AABB = Shapes.or(Block.box(2.0, 5.0, 14.0, 8.0, 11.0, 16.0), Block.box(0.0, 5.0, 8.0, 2.0, 11.0, 16.0));
   protected static final VoxelShape SOUTH_4_AABB = Shapes.or(Block.box(2.0, 5.0, 0.0, 8.0, 11.0, 2.0), Block.box(0.0, 5.0, 0.0, 2.0, 11.0, 8.0));
   protected static final VoxelShape EAST_4_AABB = Shapes.or(Block.box(0.0, 5.0, 2.0, 2.0, 11.0, 8.0), Block.box(0.0, 5.0, 0.0, 8.0, 11.0, 2.0));
   protected static final VoxelShape WEST_4_AABB = Shapes.or(Block.box(14.0, 5.0, 2.0, 16.0, 11.0, 8.0), Block.box(8.0, 5.0, 0.0, 16.0, 11.0, 2.0));

   public SupportWedgeBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(ORIENTATION, 1))
            .setValue(WATERLOGGED, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{WATERLOGGED, FACING, ORIENTATION});
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      if (state.getValue(FACING) == Direction.NORTH) {
         return switch (state.getValue(ORIENTATION)) {
            case 2 -> NORTH_2_AABB;
            case 3 -> NORTH_3_AABB;
            case 4 -> NORTH_4_AABB;
            default -> NORTH_1_AABB;
         };
      } else if (state.getValue(FACING) == Direction.SOUTH) {
         return switch (state.getValue(ORIENTATION)) {
            case 2 -> SOUTH_2_AABB;
            case 3 -> SOUTH_3_AABB;
            case 4 -> SOUTH_4_AABB;
            default -> SOUTH_1_AABB;
         };
      } else if (state.getValue(FACING) == Direction.EAST) {
         return switch (state.getValue(ORIENTATION)) {
            case 2 -> EAST_2_AABB;
            case 3 -> EAST_3_AABB;
            case 4 -> EAST_4_AABB;
            default -> EAST_1_AABB;
         };
      } else if (state.getValue(FACING) == Direction.WEST) {
         return switch (state.getValue(ORIENTATION)) {
            case 2 -> WEST_2_AABB;
            case 3 -> WEST_3_AABB;
            case 4 -> WEST_4_AABB;
            default -> WEST_1_AABB;
         };
      } else {
         return NORTH_1_AABB;
      }
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      if (!context.replacingClickedOnBlock()) {
         BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite()));
         if (blockState.is(this) && blockState.getValue(FACING) == context.getClickedFace()) {
            return null;
         }
      }

      BlockState blockState = this.defaultBlockState();
      LevelReader levelReader = context.getLevel();
      BlockPos blockPos = context.getClickedPos();
      FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
      Direction[] var6 = context.getNearestLookingDirections();

      for (Direction direction : var6) {
         if (direction.getAxis().isHorizontal()) {
            int location = 1;
            double xPos = context.getClickLocation().x - blockPos.getX() - 0.5;
            double yPos = context.getClickLocation().y - blockPos.getY() - 0.5;
            double zPos = context.getClickLocation().z - blockPos.getZ() - 0.5;
            if (context.getClickedFace() == Direction.NORTH || context.getClickedFace() == Direction.SOUTH) {
               boolean bottomleft = xPos < -yPos;
               boolean topleft = xPos < yPos;
               if (!bottomleft && topleft) {
                  location = 1;
               }

               if (!bottomleft && !topleft) {
                  location = 2;
               }

               if (bottomleft && !topleft) {
                  location = 3;
               }

               if (bottomleft && topleft) {
                  location = 4;
               }
            }

            if (context.getClickedFace() == Direction.EAST || context.getClickedFace() == Direction.WEST) {
               boolean bottomleft = zPos < -yPos;
               boolean topleft = zPos < yPos;
               if (!bottomleft && topleft) {
                  location = 1;
               }

               if (!bottomleft && !topleft) {
                  location = 2;
               }

               if (bottomleft && !topleft) {
                  location = 3;
               }

               if (bottomleft && topleft) {
                  location = 4;
               }
            }

            if (context.getClickedFace() == Direction.UP) {
               location = 3;
            }

            blockState = (BlockState)((BlockState)blockState.setValue(FACING, direction.getOpposite())).setValue(ORIENTATION, location);
            if (blockState.canSurvive(levelReader, blockPos)) {
               return (BlockState)blockState.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
            }
         }
      }

      return null;
   }

   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }
}

package com.concorddeco.block;

import java.util.Map;
import javax.annotation.Nullable;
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
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VerticalStairBlock extends Block implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final Map<Direction, VoxelShape> SHAPES = BuildingShapes.byFacing(
      new AABB(0.0, 0.0, 0.0, 8.0, 16.0, 8.0), new AABB(0.0, 0.0, 8.0, 16.0, 16.0, 16.0)
   );

   public VerticalStairBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, WATERLOGGED});
   }

   public static Direction facingTowards(double x, double z) {
      if (x >= 0.0) {
         return z >= 0.0 ? Direction.EAST : Direction.NORTH;
      } else {
         return z >= 0.0 ? Direction.SOUTH : Direction.WEST;
      }
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos pos = context.getClickedPos();
      Vec3 toward = context.getPlayer() != null
         ? context.getPlayer().position().subtract(Vec3.atCenterOf(pos))
         : Vec3.atLowerCornerOf(context.getHorizontalDirection().getOpposite().getNormal());
      return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facingTowards(toward.x, toward.z)))
         .setValue(WATERLOGGED, context.getLevel().getFluidState(pos).getType() == Fluids.WATER);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPES.get(state.getValue(FACING));
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      Direction facing = (Direction)state.getValue(FACING);
      Direction other = facing.getClockWise();
      Direction a = mirror.mirror(facing);
      Direction b = mirror.mirror(other);
      Vec3 corner = Vec3.atLowerCornerOf(a.getNormal()).add(Vec3.atLowerCornerOf(b.getNormal()));
      return (BlockState)state.setValue(FACING, facingTowards(corner.x, corner.z));
   }
}

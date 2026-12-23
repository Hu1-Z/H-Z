package com.concorddeco.block;

import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VerticalSlabBlock extends Block implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty DOUBLE = BooleanProperty.create("double");
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final Map<Direction, VoxelShape> SHAPES = BuildingShapes.byFacing(new AABB(0.0, 0.0, 0.0, 16.0, 16.0, 8.0));

   public VerticalSlabBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(DOUBLE, false))
            .setValue(WATERLOGGED, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, DOUBLE, WATERLOGGED});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos pos = context.getClickedPos();
      BlockState existing = context.getLevel().getBlockState(pos);
      return existing.is(this)
         ? (BlockState)((BlockState)existing.setValue(DOUBLE, true)).setValue(WATERLOGGED, false)
         : (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, sideFor(context)))
            .setValue(WATERLOGGED, context.getLevel().getFluidState(pos).getType() == Fluids.WATER);
   }

   private static Direction sideFor(BlockPlaceContext context) {
      Direction face = context.getClickedFace();
      if (face.getAxis().isHorizontal()) {
         return face.getOpposite();
      } else {
         Vec3 hit = context.getClickLocation().subtract(Vec3.atCenterOf(context.getClickedPos()));
         if (Math.abs(hit.x) < 0.001 && Math.abs(hit.z) < 0.001) {
            return context.getHorizontalDirection();
         } else {
            return Math.abs(hit.x) > Math.abs(hit.z) ? (hit.x > 0.0 ? Direction.EAST : Direction.WEST) : (hit.z > 0.0 ? Direction.SOUTH : Direction.NORTH);
         }
      }
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return !state.getValue(DOUBLE) && context.getItemInHand().is(this.asItem())
         ? !context.replacingClickedOnBlock() || context.getClickedFace() == ((Direction)state.getValue(FACING)).getOpposite()
         : false;
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
      return !(Boolean)state.getValue(DOUBLE) && super.canPlaceLiquid(player, level, pos, state, fluid);
   }

   public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
      return !(Boolean)state.getValue(DOUBLE) && super.placeLiquid(level, pos, state, fluid);
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return state.getValue(DOUBLE) ? Shapes.block() : SHAPES.get(state.getValue(FACING));
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return !(Boolean)state.getValue(DOUBLE);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return type == PathComputationType.WATER && state.getFluidState().is(Fluids.WATER);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}

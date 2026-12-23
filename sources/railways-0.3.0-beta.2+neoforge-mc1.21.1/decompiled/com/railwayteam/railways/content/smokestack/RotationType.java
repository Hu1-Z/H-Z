package com.railwayteam.railways.content.smokestack;

import com.railwayteam.railways.util.ShapeWrapper;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface RotationType {
   RotationType NONE = new RotationType() {
      @Override
      public BlockState makeDefaultState(BlockState state) {
         return state;
      }

      @Override
      public void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      }

      @Override
      public BlockState getStateForPlacement(BlockPlaceContext context, BlockState state) {
         return state;
      }

      @Override
      public BlockState rotate(BlockState state, Rotation rot) {
         return state;
      }

      @Override
      public BlockState mirror(BlockState state, Mirror mirror) {
         return state;
      }

      @Override
      public BlockState cloneRotation(BlockState state, BlockState rotationSource) {
         return state;
      }

      @Override
      public VoxelShape getShape(BlockState state, ShapeWrapper shape) {
         return shape.get();
      }

      @Override
      public int getModelYRot(BlockState state) {
         return 0;
      }

      @Override
      public String toString() {
         return "RotationType.NONE";
      }
   };
   RotationType AXIS = new RotationType() {
      private static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

      @Override
      public BlockState makeDefaultState(BlockState state) {
         return (BlockState)state.setValue(AXIS, Axis.X);
      }

      @Override
      public void createBlockStateDefinition(Builder<Block, BlockState> builder) {
         builder.add(new Property[]{AXIS});
      }

      @Override
      public BlockState getStateForPlacement(BlockPlaceContext context, BlockState state) {
         Axis axis = context.getHorizontalDirection().getAxis();
         return axis.isHorizontal() ? (BlockState)state.setValue(AXIS, axis) : state;
      }

      @Override
      public BlockState rotate(BlockState state, Rotation rot) {
         return RotatedPillarBlock.rotatePillar(state, rot);
      }

      @Override
      public BlockState mirror(BlockState state, Mirror mirror) {
         return state;
      }

      @Override
      public BlockState cloneRotation(BlockState state, BlockState rotationSource) {
         return (BlockState)state.setValue(AXIS, (Axis)rotationSource.getValue(AXIS));
      }

      @Override
      public VoxelShape getShape(BlockState state, ShapeWrapper shape) {
         return shape.get((Axis)state.getValue(AXIS));
      }

      @Override
      public int getModelYRot(BlockState state) {
         return state.getValue(AXIS) == Axis.X ? 90 : 0;
      }

      @Override
      public String toString() {
         return "RotationType.AXIS";
      }
   };
   RotationType FACING = new RotationType() {
      private static final DirectionProperty HORIZONTAL_FACING = BlockStateProperties.HORIZONTAL_FACING;

      @Override
      public BlockState makeDefaultState(BlockState state) {
         return (BlockState)state.setValue(HORIZONTAL_FACING, Direction.NORTH);
      }

      @Override
      public void createBlockStateDefinition(Builder<Block, BlockState> builder) {
         builder.add(new Property[]{HORIZONTAL_FACING});
      }

      @Override
      public BlockState getStateForPlacement(BlockPlaceContext context, BlockState state) {
         return (BlockState)state.setValue(HORIZONTAL_FACING, context.getHorizontalDirection());
      }

      @Override
      public BlockState rotate(BlockState state, Rotation rot) {
         return (BlockState)state.setValue(HORIZONTAL_FACING, rot.rotate((Direction)state.getValue(HORIZONTAL_FACING)));
      }

      @Override
      public BlockState mirror(BlockState state, Mirror mirror) {
         return this.rotate(state, mirror.getRotation((Direction)state.getValue(HORIZONTAL_FACING)));
      }

      @Override
      public BlockState cloneRotation(BlockState state, BlockState rotationSource) {
         return (BlockState)state.setValue(HORIZONTAL_FACING, (Direction)rotationSource.getValue(HORIZONTAL_FACING));
      }

      @Override
      public VoxelShape getShape(BlockState state, ShapeWrapper shape) {
         return shape.get((Direction)state.getValue(HORIZONTAL_FACING));
      }

      @Override
      public int getModelYRot(BlockState state) {
         return ((int)((Direction)state.getValue(HORIZONTAL_FACING)).toYRot() + 180) % 360;
      }

      @Override
      public String toString() {
         return "RotationType.FACING";
      }
   };

   BlockState makeDefaultState(BlockState var1);

   void createBlockStateDefinition(Builder<Block, BlockState> var1);

   @Nullable
   BlockState getStateForPlacement(BlockPlaceContext var1, BlockState var2);

   BlockState rotate(BlockState var1, Rotation var2);

   BlockState mirror(BlockState var1, Mirror var2);

   BlockState cloneRotation(BlockState var1, BlockState var2);

   VoxelShape getShape(BlockState var1, ShapeWrapper var2);

   int getModelYRot(BlockState var1);
}

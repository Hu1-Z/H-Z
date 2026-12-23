package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class KitchenCabinetryBlock extends FurnitureHorizontalBlock implements IKitchenCabinetry {
   public static final EnumProperty<KitchenCabinetryBlock.Shape> SHAPE = EnumProperty.create("shape", KitchenCabinetryBlock.Shape.class);

   public KitchenCabinetryBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH))
            .setValue(SHAPE, KitchenCabinetryBlock.Shape.DEFAULT)
      );
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape topShape = Block.box(0.0, 13.0, 0.0, 16.0, 16.0, 16.0);
      VoxelShape baseShape = Block.box(2.0, 0.0, 2.0, 16.0, 13.0, 14.0);
      VoxelShape baseLeftShape = Block.box(2.0, 0.0, 0.0, 16.0, 13.0, 2.0);
      VoxelShape baseRightShape = Block.box(2.0, 0.0, 14.0, 16.0, 13.0, 16.0);
      VoxelShape insideCornerLeftShape = Block.box(0.0, 0.0, 0.0, 2.0, 13.0, 14.0);
      VoxelShape insideCornerRightShape = Block.box(0.0, 0.0, 2.0, 2.0, 13.0, 16.0);
      Builder<BlockState, VoxelShape> builder = new Builder();
      UnmodifiableIterator var9 = states.iterator();

      while (var9.hasNext()) {
         BlockState state = (BlockState)var9.next();
         Direction direction = (Direction)state.getValue(DIRECTION);
         KitchenCabinetryBlock.Shape shape = (KitchenCabinetryBlock.Shape)state.getValue(SHAPE);
         List<VoxelShape> shapes = new ArrayList<>();
         shapes.add(topShape);
         shapes.add(VoxelShapeHelper.rotateHorizontally(baseShape, direction));
         if (shape != KitchenCabinetryBlock.Shape.OUTSIDE_CORNER_LEFT) {
            shapes.add(VoxelShapeHelper.rotateHorizontally(baseLeftShape, direction));
         }

         if (shape != KitchenCabinetryBlock.Shape.OUTSIDE_CORNER_RIGHT) {
            shapes.add(VoxelShapeHelper.rotateHorizontally(baseRightShape, direction));
         }
         VoxelShape cornerShape = switch (shape) {
            case INSIDE_CORNER_LEFT -> insideCornerLeftShape;
            case INSIDE_CORNER_RIGHT -> insideCornerRightShape;
            default -> Shapes.empty();
         };
         shapes.add(VoxelShapeHelper.rotateHorizontally(cornerShape, direction));
         builder.put(state, VoxelShapeHelper.combine(shapes));
      }

      return builder.build();
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state != null ? (BlockState)state.setValue(SHAPE, this.getShape(state, context.getLevel(), context.getClickedPos())) : null;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState newState, LevelAccessor level, BlockPos pos, BlockPos newPos) {
      return (BlockState)state.setValue(SHAPE, this.getShape(state, level, pos));
   }

   @Override
   protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{SHAPE});
   }

   public KitchenCabinetryBlock.Shape getShape(BlockState state, LevelAccessor level, BlockPos pos) {
      Direction facing = (Direction)state.getValue(DIRECTION);
      Direction front = this.getCabinetryDirection(level, pos, ((Direction)state.getValue(DIRECTION)).getOpposite());
      if (front != null) {
         if (front == facing.getClockWise()) {
            return KitchenCabinetryBlock.Shape.INSIDE_CORNER_RIGHT;
         }

         if (front == facing.getCounterClockWise()) {
            return KitchenCabinetryBlock.Shape.INSIDE_CORNER_LEFT;
         }
      }

      Direction behind = this.getCabinetryDirection(level, pos, (Direction)state.getValue(DIRECTION));
      if (behind != null) {
         if (behind == facing.getClockWise()) {
            return KitchenCabinetryBlock.Shape.OUTSIDE_CORNER_LEFT;
         }

         if (behind == facing.getCounterClockWise()) {
            return KitchenCabinetryBlock.Shape.OUTSIDE_CORNER_RIGHT;
         }
      }

      return KitchenCabinetryBlock.Shape.DEFAULT;
   }

   public Direction getCabinetryDirection(LevelAccessor level, BlockPos pos, Direction side) {
      BlockState relativeState = level.getBlockState(pos.relative(side));
      return relativeState.getBlock() instanceof IKitchenCabinetry cabinetry ? cabinetry.getDirection(relativeState) : null;
   }

   @Override
   public Direction getDirection(BlockState state) {
      return (Direction)state.getValue(DIRECTION);
   }

   public enum Shape implements StringRepresentable {
      DEFAULT("default"),
      INSIDE_CORNER_LEFT("inside_corner_left"),
      INSIDE_CORNER_RIGHT("inside_corner_right"),
      OUTSIDE_CORNER_LEFT("outside_corner_left"),
      OUTSIDE_CORNER_RIGHT("outside_corner_right");

      private final String name;

      Shape(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }
   }
}

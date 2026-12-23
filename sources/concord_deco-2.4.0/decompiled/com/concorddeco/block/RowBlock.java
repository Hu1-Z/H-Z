package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import com.concorddeco.shape.DecoShape;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RowBlock extends DecoStructureBlock {
   public static final EnumProperty<RowBlock.Join> JOIN = EnumProperty.create("join", RowBlock.Join.class);
   private final Map<RowBlock.Join, DecoShape> shapes = new EnumMap<>(RowBlock.Join.class);

   public RowBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
      if (this.shape.cellCount() <= 1 && !definition.isScattered() && !definition.isStackable() && !definition.isAnimated() && definition.parts().isEmpty()) {
         Map<String, DecoShape> byModel = new HashMap<>();
         byModel.put(modelPath(definition, RowBlock.Join.NONE), this.shape);

         for (RowBlock.Join join : RowBlock.Join.values()) {
            DecoShape shape = byModel.computeIfAbsent(modelPath(definition, join), DecoShape::ofBlockModel);
            if (shape.cellCount() > 1) {
               throw new IllegalStateException(
                  definition.name() + ": " + modelPath(definition, join) + " reaches into the next block; every model of a row block must fit in one cell"
               );
            }

            this.shapes.put(join, shape);
         }

         this.registerDefaultState((BlockState)this.defaultBlockState().setValue(JOIN, RowBlock.Join.NONE));
      } else {
         throw new IllegalStateException(definition.name() + ": a block that joins into rows must be one plain block model that fits in one cell");
      }
   }

   public static String modelPath(DecoBlock definition, RowBlock.Join join) {
      String suffix = join == RowBlock.Join.NONE ? "" : "_" + (join.isCorner() ? "corner" : join.getSerializedName());
      return "block/" + definition.path() + suffix;
   }

   public static Direction modelFacing(BlockState state) {
      Direction facing = (Direction)state.getValue(FACING);
      RowBlock.Join join = (RowBlock.Join)state.getValue(JOIN);
      if (!join.isCorner()) {
         return facing;
      }

      for (Direction turned : Plane.HORIZONTAL) {
         if (join.opens(facing, right(turned)) && join.opens(facing, turned.getOpposite())) {
            return turned;
         }
      }

      throw new IllegalStateException("no turn of the corner model opens to the sides of " + state);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{JOIN});
   }

   private static Direction left(Direction facing) {
      return facing.getClockWise();
   }

   private static Direction right(Direction facing) {
      return facing.getCounterClockWise();
   }

   private boolean reaches(BlockState neighbour, Direction toward) {
      if (!neighbour.is(this)) {
         return false;
      }

      Direction facing = (Direction)neighbour.getValue(FACING);
      RowBlock.Join join = (RowBlock.Join)neighbour.getValue(JOIN);
      return join.isCorner() ? join.opens(facing, toward) : toward.getAxis() != facing.getAxis();
   }

   private boolean reachedFrom(BlockGetter level, BlockPos pos, Direction side) {
      return this.reaches(level.getBlockState(pos.relative(side)), side.getOpposite());
   }

   private BlockState joined(BlockState state, BlockGetter level, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      boolean onLeft = this.reachedFrom(level, pos, left(facing));
      boolean onRight = this.reachedFrom(level, pos, right(facing));
      if (onLeft != onRight) {
         boolean front = this.reachedFrom(level, pos, facing);
         boolean back = this.reachedFrom(level, pos, facing.getOpposite());
         if (front != back) {
            return (BlockState)state.setValue(JOIN, RowBlock.Join.corner(onLeft, front));
         }
      }

      return (BlockState)state.setValue(JOIN, RowBlock.Join.of(onLeft, onRight));
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state == null ? null : this.joined(state, context.getLevel(), context.getClickedPos());
   }

   @Override
   public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
      BlockState updated = super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
      return updated.is(this) && direction.getAxis().isHorizontal() ? this.joined(updated, level, pos) : updated;
   }

   @Override
   public BlockState mirror(BlockState state, Mirror mirror) {
      BlockState mirrored = super.mirror(state, mirror);
      return mirror == Mirror.NONE ? mirrored : (BlockState)mirrored.setValue(JOIN, ((RowBlock.Join)state.getValue(JOIN)).swapped());
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.shapes.get(state.getValue(JOIN)).shape(modelFacing(state), 0);
   }

   public enum Join implements StringRepresentable {
      NONE(false, false, false, false),
      LEFT(true, false, false, false),
      RIGHT(false, true, false, false),
      BOTH(true, true, false, false),
      LEFT_FRONT(true, false, true, false),
      LEFT_BACK(true, false, false, true),
      RIGHT_FRONT(false, true, true, false),
      RIGHT_BACK(false, true, false, true);

      private final boolean left;
      private final boolean right;
      private final boolean front;
      private final boolean back;

      Join(boolean left, boolean right, boolean front, boolean back) {
         this.left = left;
         this.right = right;
         this.front = front;
         this.back = back;
      }

      public static RowBlock.Join of(boolean left, boolean right) {
         return left ? (right ? BOTH : LEFT) : (right ? RIGHT : NONE);
      }

      public static RowBlock.Join corner(boolean left, boolean front) {
         return left ? (front ? LEFT_FRONT : LEFT_BACK) : (front ? RIGHT_FRONT : RIGHT_BACK);
      }

      public boolean isCorner() {
         return this.front || this.back;
      }

      public boolean opens(Direction facing, Direction side) {
         return this.left && side == RowBlock.left(facing)
            || this.right && side == RowBlock.right(facing)
            || this.front && side == facing
            || this.back && side == facing.getOpposite();
      }

      public RowBlock.Join swapped() {
         return switch (this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            default -> this;
            case LEFT_FRONT -> RIGHT_FRONT;
            case LEFT_BACK -> RIGHT_BACK;
            case RIGHT_FRONT -> LEFT_FRONT;
            case RIGHT_BACK -> LEFT_BACK;
         };
      }

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}

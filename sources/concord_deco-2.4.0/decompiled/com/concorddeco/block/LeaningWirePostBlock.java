package com.concorddeco.block;

import com.concorddeco.wire.Wire;
import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LeaningWirePostBlock extends WirePostBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final double LENGTH = 16.0;
   public static final double RISE = 16.0 / Math.sqrt(2.0);
   private static final double FOOT = 8.0 - RISE / 2.0;
   public static final double STRUT = 0.625;
   private static final double STRUT_FOOT = FOOT + RISE - 8.0;
   private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

   public LeaningWirePostBlock(Properties properties, double width) {
      super(properties, width);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
      double half = width / 2.0;

      for (Direction facing : Plane.HORIZONTAL) {
         Direction lean = facing.getOpposite();
         VoxelShape shape = Shapes.empty();

         for (int y = 0; y < Math.ceil(RISE); y += 2) {
            double along = FOOT + y + 1.0 - 8.0;
            double cx = 8.0 + lean.getStepX() * along;
            double cz = 8.0 + lean.getStepZ() * along;
            double reachX = lean.getStepX() == 0 ? half : half * Math.sqrt(2.0);
            double reachZ = lean.getStepZ() == 0 ? half : half * Math.sqrt(2.0);
            shape = Shapes.or(
               shape,
               Block.box(
                  Math.max(0.0, cx - reachX),
                  y,
                  Math.max(0.0, cz - reachZ),
                  Math.min(16.0, cx + reachX),
                  Math.min(RISE + half, y + 2.0),
                  Math.min(16.0, cz + reachZ)
               )
            );
         }

         double strutReach = half * 0.625 * Math.sqrt(2.0);

         for (int y = 0; y < Math.ceil(RISE / 2.0); y += 2) {
            double along = STRUT_FOOT - (y + 1.0);
            double cx = 8.0 + lean.getStepX() * along;
            double cz = 8.0 + lean.getStepZ() * along;
            double reachX = lean.getStepX() == 0 ? half * 0.625 : strutReach;
            double reachZ = lean.getStepZ() == 0 ? half * 0.625 : strutReach;
            shape = Shapes.or(
               shape, Block.box(Math.max(0.0, cx - reachX), y, Math.max(0.0, cz - reachZ), Math.min(16.0, cx + reachX), y + 2.0, Math.min(16.0, cz + reachZ))
            );
         }

         this.shapes.put(facing, shape.optimize());
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   @Override
   public Vec3 axis(BlockState state, float tie) {
      Direction lean = ((Direction)state.getValue(FACING)).getOpposite();
      double up = Math.min(Wire.height(tie), RISE / 16.0);
      double out = (FOOT - 8.0) / 16.0 + up;
      return new Vec3(0.5 + lean.getStepX() * out, up, 0.5 + lean.getStepZ() * out);
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.shapes.get(state.getValue(FACING));
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}

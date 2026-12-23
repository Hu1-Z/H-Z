package com.concorddeco.block;

import com.concorddeco.shape.DecoShape;
import com.concorddeco.wire.Wire;
import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.Mth;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WireStakeBlock extends WirePostBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final float FORK = 0.3125F;
   public static final float HORN_LOW = 0.3125F;
   public static final float HORN_HIGH = 0.75F;
   private static final double STUB_TOP = 0.28125;
   private static final double HORN_Z = 8.1213;
   private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

   public WireStakeBlock(Properties properties, DecoShape shape) {
      super(properties, 4.0);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));

      for (Direction facing : Plane.HORIZONTAL) {
         VoxelShape all = Shapes.empty();

         for (AABB box : shape.boxes(facing)) {
            all = Shapes.joinUnoptimized(all, Shapes.create(box), BooleanOp.OR);
         }

         this.shapes.put(facing, all.optimize());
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
      WireStakeBlock.Horn horn = WireStakeBlock.Horn.values()[Wire.spot(tie)];
      if (horn == WireStakeBlock.Horn.FORK) {
         return new Vec3(0.5, 0.3125, 0.5);
      }

      double height = Mth.clamp(Wire.height(tie), 0.3125F, 0.75F);
      double out = (8.0 - (8.1213 - height * 16.0)) / 16.0;
      Direction toward = horn == WireStakeBlock.Horn.FRONT ? (Direction)state.getValue(FACING) : ((Direction)state.getValue(FACING)).getOpposite();
      return new Vec3(0.5 + toward.getStepX() * out, height, 0.5 + toward.getStepZ() * out);
   }

   @Override
   public float tieAt(BlockState state, Vec3 local) {
      if (local.y <= 0.28125) {
         return Wire.tie(0.3125F, WireStakeBlock.Horn.FORK.ordinal());
      }

      Direction facing = (Direction)state.getValue(FACING);
      double ahead = (local.x - 0.5) * facing.getStepX() + (local.z - 0.5) * facing.getStepZ();
      float height = Mth.clamp(Wire.tieHeight(local.y), 0.3125F, 0.75F);
      return Wire.tie(height, (ahead >= 0.0 ? WireStakeBlock.Horn.FRONT : WireStakeBlock.Horn.BACK).ordinal());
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

   public enum Horn {
      FORK,
      FRONT,
      BACK;
   }
}

package com.cookiecraftmods.mdm.block;

import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class PixelHorizontalFurnitureBlock extends TransparentHorizontalFurnitureBlock implements MulticellFurniture {
   public static final EnumProperty<Axis> PLACEMENT_AXIS = EnumProperty.create("placement_axis", Axis.class);
   public static final IntegerProperty PIXEL_U = IntegerProperty.create("pixel_u", 0, 16);
   public static final IntegerProperty PIXEL_V = IntegerProperty.create("pixel_v", 0, 16);

   protected PixelHorizontalFurnitureBlock(Properties properties) {
      super(properties.dynamicShape().pushReaction(FurnitureFootprint.IMMOVABLE));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(PLACEMENT_AXIS, Axis.Y)).setValue(PIXEL_U, 8)).setValue(PIXEL_V, 8)
      );
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{PLACEMENT_AXIS, PIXEL_U, PIXEL_V});
   }

   public static Vec3 modelOffset(BlockState state) {
      double u = ((Integer)state.getValue(PIXEL_U) - 8) / 16.0;
      double v = ((Integer)state.getValue(PIXEL_V) - 8) / 16.0;

      return switch ((Axis)state.getValue(PLACEMENT_AXIS)) {
         case X -> new Vec3(0.0, u, v);
         case Y -> new Vec3(u, 0.0, v);
         case Z -> new Vec3(u, v, 0.0);
         default -> throw new MatchException(null, null);
      };
   }

   public static BlockState snapToSurface(BlockState state, Axis axis, double x, double y, double z) {
      double u = axis == Axis.X ? y : x;
      double v = axis == Axis.Z ? y : z;
      return (BlockState)((BlockState)((BlockState)state.setValue(PLACEMENT_AXIS, axis)).setValue(PIXEL_U, snap(u))).setValue(PIXEL_V, snap(v));
   }

   private static int snap(double coordinate) {
      return (int)Math.max(0L, Math.min(16L, Math.round(coordinate * 16.0) + 8L));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
      if (!PrecisePlacement.isPlanning() && context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
         Vec3 hit = context.getClickLocation();
         BlockPos pos = context.getClickedPos();
         state = snapToSurface(state, context.getClickedFace().getAxis(), hit.x - pos.getX() - 0.5, hit.y - pos.getY() - 0.5, hit.z - pos.getZ() - 0.5);
      }

      return FurnitureFootprint.placement(state, context);
   }

   protected abstract VoxelShape getUnshiftedShape(BlockState var1);

   @Override
   public VoxelShape getFurnitureShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Vec3 offset = modelOffset(state);
      return this.getUnshiftedShape(state).move(offset.x, offset.y, offset.z);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return FurnitureFootprint.localShape(this.getFurnitureShape(state, level, pos, context), BlockPos.ZERO);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getShape(state, level, pos, context);
   }

   @Override
   public BlockState rotate(BlockState state, Rotation rotation) {
      Vec3 offset = modelOffset(state);
      Axis axis = (Axis)state.getValue(PLACEMENT_AXIS);
      if (axis != Axis.Y && (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90)) {
         axis = axis == Axis.X ? Axis.Z : Axis.X;
      }
      Vec3 rotated = switch (rotation) {
         case NONE -> offset;
         case CLOCKWISE_90 -> new Vec3(-offset.z, offset.y, offset.x);
         case CLOCKWISE_180 -> new Vec3(-offset.x, offset.y, -offset.z);
         case COUNTERCLOCKWISE_90 -> new Vec3(offset.z, offset.y, -offset.x);
         default -> throw new MatchException(null, null);
      };
      return snapToSurface(super.rotate(state, rotation), axis, rotated.x, rotated.y, rotated.z);
   }

   @Override
   public BlockState mirror(BlockState state, Mirror mirror) {
      Vec3 offset = modelOffset(state);
      return snapToSurface(
         (BlockState)state.setValue(FACING, mirror.mirror((Direction)state.getValue(FACING))),
         (Axis)state.getValue(PLACEMENT_AXIS),
         mirror == Mirror.FRONT_BACK ? -offset.x : offset.x,
         offset.y,
         mirror == Mirror.LEFT_RIGHT ? -offset.z : offset.z
      );
   }
}

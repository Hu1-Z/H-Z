package com.raiiiden.doomsday_decoration.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class DecoBlockBase extends Block {
   protected final boolean facing;
   protected final ShapeProvider shape;
   protected final boolean transparent;
   protected final int light;

   protected DecoBlockBase(Properties props, boolean facing, ShapeProvider shape, boolean transparent, int light) {
      super(props);
      this.facing = facing;
      this.shape = shape;
      this.transparent = transparent;
      this.light = light;
   }

   private Direction shapeFacing(BlockState state) {
      return this.facing ? (Direction)state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.shape == null ? super.getShape(state, world, pos, context) : this.shape.get(this.shapeFacing(state));
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.transparent ? Shapes.empty() : super.getVisualShape(state, world, pos, context);
   }

   public int getLightBlock(BlockState state, BlockGetter world, BlockPos pos) {
      return this.light >= 0 ? this.light : super.getLightBlock(state, world, pos);
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
      return this.transparent ? state.getFluidState().isEmpty() : super.propagatesSkylightDown(state, reader, pos);
   }
}

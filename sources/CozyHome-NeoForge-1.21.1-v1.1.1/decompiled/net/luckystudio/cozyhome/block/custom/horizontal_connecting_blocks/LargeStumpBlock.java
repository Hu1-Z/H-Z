package net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LargeStumpBlock extends AbstractHorizontalConnectingBlock implements ConnectingBlock {
   public static final MapCodec<LargeStumpBlock> CODEC = simpleCodec(LargeStumpBlock::new);
   public static final VoxelShape TOP = Block.box(0.0, 10.0, 0.0, 16.0, 16.0, 16.0);

   public MapCodec<LargeStumpBlock> codec() {
      return CODEC;
   }

   public LargeStumpBlock(Properties settings) {
      super(settings);
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      VoxelShape shape = TOP;
      shape = Shapes.or(
         shape,
         Block.box(
            state.getValue(WEST) ? 0.0 : 4.0,
            0.0,
            state.getValue(NORTH) ? 0.0 : 4.0,
            state.getValue(EAST) ? 16.0 : 12.0,
            10.0,
            state.getValue(SOUTH) ? 16.0 : 12.0
         )
      );
      if (!(Boolean)state.getValue(NORTH_EAST)) {
         shape = Shapes.joinUnoptimized(shape, Block.box(12.0, 0.0, 0.0, 16.0, 10.0, 4.0), BooleanOp.ONLY_FIRST);
      }

      if (!(Boolean)state.getValue(NORTH_WEST)) {
         shape = Shapes.joinUnoptimized(shape, Block.box(0.0, 0.0, 0.0, 4.0, 10.0, 4.0), BooleanOp.ONLY_FIRST);
      }

      if (!(Boolean)state.getValue(SOUTH_EAST)) {
         shape = Shapes.joinUnoptimized(shape, Block.box(12.0, 0.0, 12.0, 16.0, 10.0, 16.0), BooleanOp.ONLY_FIRST);
      }

      if (!(Boolean)state.getValue(SOUTH_WEST)) {
         shape = Shapes.joinUnoptimized(shape, Block.box(0.0, 0.0, 12.0, 4.0, 10.0, 16.0), BooleanOp.ONLY_FIRST);
      }

      return shape;
   }

   @Override
   public boolean isMatchingBlock(BlockState targetState) {
      return targetState.getBlock() instanceof LargeStumpBlock;
   }
}

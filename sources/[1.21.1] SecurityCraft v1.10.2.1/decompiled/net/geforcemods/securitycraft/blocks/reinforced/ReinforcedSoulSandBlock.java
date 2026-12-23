package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.enums.BubbleColumnDirection;

public class ReinforcedSoulSandBlock extends BaseReinforcedBlock {
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);

   public ReinforcedSoulSandBlock(Properties properties, Block vanillaBlock) {
      super(properties, vanillaBlock);
   }

   public BubbleColumnDirection getBubbleColumnDirection(BlockState state) {
      return BubbleColumnDirection.UPWARD;
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter reader, BlockPos pos) {
      return Shapes.block();
   }

   protected VoxelShape getVisualShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context) {
      return Shapes.block();
   }

   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      BubbleColumnBlock.updateColumn(level, pos.above(), state);
   }

   protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if (facing == Direction.UP && facingState.is(Blocks.WATER)) {
         level.scheduleTick(currentPos, this, 20);
      }

      return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
      level.scheduleTick(pos, this, 20);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
      return 0.2F;
   }
}

package net.mehvahdjukaar.supplementaries.common.block;

import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public interface IRopeConnection {
   static boolean isSupportingCeiling(BlockPos pos, LevelReader world) {
      return isSupportingCeiling(world.getBlockState(pos), pos, world);
   }

   static boolean canConnectDown(BlockState downState) {
      Block b = downState.getBlock();
      return b instanceof IRopeConnection ropeConnection
         ? ropeConnection.canSideAcceptConnection(downState, Direction.UP)
         : downState.is(ModTags.ROPE_HANG_TAG)
            || downState.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
               && downState.getValue(FaceAttachedHorizontalDirectionalBlock.FACE) == AttachFace.CEILING
            || b instanceof ChainBlock && downState.getValue(BlockStateProperties.AXIS) == Axis.Y
            || downState.hasProperty(BlockStateProperties.HANGING) && (Boolean)downState.getValue(BlockStateProperties.HANGING);
   }

   static boolean isSupportingCeiling(BlockState upState, BlockPos pos, LevelReader world) {
      Block block = upState.getBlock();
      if (block instanceof IRopeConnection ropeConnection) {
         return ropeConnection.canSideAcceptConnection(upState, Direction.DOWN);
      } else {
         return block instanceof MovingPistonBlock
            ? true
            : Block.canSupportCenter(world, pos, Direction.DOWN) && upState.isSolid() || upState.is(ModTags.ROPE_SUPPORT_TAG);
      }
   }

   default boolean shouldConnectToFace(BlockState thisState, BlockState facingState, BlockPos facingPos, Direction dir, LevelReader world) {
      if (!this.canSideAcceptConnection(thisState, dir)) {
         return false;
      }

      switch (dir) {
         case UP:
            return isSupportingCeiling(facingState, facingPos, world);
         case DOWN:
            return isSupportingCeiling(facingPos.above(2), world) || canConnectDown(facingState);
         default:
            if (CommonConfigs.Functional.ROPE_UNRESTRICTED.get() && facingState.isFaceSturdy(world, facingPos, dir.getOpposite())) {
               return true;
            } else {
               return facingState.getBlock() instanceof IRopeConnection otherRope ? otherRope.canSideAcceptConnection(facingState, dir.getOpposite()) : false;
            }
      }
   }

   boolean canSideAcceptConnection(BlockState var1, Direction var2);

   boolean hasConnection(Direction var1, BlockState var2);

   BlockState setConnection(Direction var1, BlockState var2, boolean var3);

   default boolean hasMiddleKnot(BlockState state) {
      boolean up = this.hasConnection(Direction.UP, state);
      boolean down = this.hasConnection(Direction.DOWN, state);
      boolean north = this.hasConnection(Direction.NORTH, state);
      boolean east = this.hasConnection(Direction.EAST, state);
      boolean south = this.hasConnection(Direction.SOUTH, state);
      boolean west = this.hasConnection(Direction.WEST, state);
      return (!up || !down || north || south || east || west)
         && (up || down || !north || !south || east || west)
         && (up || down || north || south || !east || !west);
   }

   default boolean shouldConnectToDir(BlockState thisState, BlockPos currentPos, LevelReader world, Direction dir) {
      if (dir.getAxis().isHorizontal() && !CommonConfigs.Functional.ROPE_HORIZONTAL.get()) {
         return false;
      }

      BlockPos facingPos = currentPos.relative(dir);
      return this.shouldConnectToFace(thisState, world.getBlockState(facingPos), facingPos, dir, world);
   }

   default BlockState withConnections(BlockState state, BlockPos pos, LevelReader world) {
      for (Direction dir : Direction.values()) {
         state = this.setConnection(dir, state, this.shouldConnectToDir(state, pos, world, dir));
      }

      return (BlockState)state.setValue(ModBlockProperties.KNOT, this.hasMiddleKnot(state));
   }

   default BlockState updateConnection(BlockState state, Direction facing, BlockPos currentPos, LevelReader world) {
      if (facing == Direction.UP) {
         state = this.setConnection(Direction.DOWN, state, this.shouldConnectToDir(state, currentPos, world, Direction.DOWN));
      }

      state = this.setConnection(facing, state, this.shouldConnectToDir(state, currentPos, world, facing));
      return (BlockState)state.setValue(ModBlockProperties.KNOT, this.hasMiddleKnot(state));
   }
}

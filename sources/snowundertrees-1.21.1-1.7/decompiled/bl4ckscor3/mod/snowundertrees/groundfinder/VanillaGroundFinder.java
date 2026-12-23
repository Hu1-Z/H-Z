package bl4ckscor3.mod.snowundertrees.groundfinder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class VanillaGroundFinder implements GroundFinder {
   @Override
   public BlockPos findGround(WorldGenLevel level, MutableBlockPos pos) {
      pos.setY(pos.getY() - 1);

      BlockState state;
      for (state = level.getBlockState(pos); this.shouldContinueLookingForGround(state); state = level.getBlockState(pos)) {
         int newY = pos.getY() - 1;
         if (newY < level.getMinBuildHeight()) {
            return null;
         }

         pos.setY(newY);
      }

      if (!this.isVegetation(state)) {
         pos.setY(pos.getY() + 1);
      }

      return pos;
   }

   public boolean isLog(BlockState state) {
      return state.is(BlockTags.LOGS);
   }

   public boolean shouldContinueLookingForGround(BlockState state) {
      return state.isAir() || state.is(BlockTags.LEAVES) || this.isLog(state);
   }

   public boolean isVegetation(BlockState state) {
      return state.is(BlockTags.FLOWERS)
         || state.getBlock() == Blocks.BROWN_MUSHROOM
         || state.getBlock() == Blocks.RED_MUSHROOM
         || state.getBlock() == Blocks.SWEET_BERRY_BUSH;
   }
}

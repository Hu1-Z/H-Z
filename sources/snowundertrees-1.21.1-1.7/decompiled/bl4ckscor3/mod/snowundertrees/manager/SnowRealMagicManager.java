package bl4ckscor3.mod.snowundertrees.manager;

import bl4ckscor3.mod.snowundertrees.SnowUnderTrees;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import snownee.snow.Hooks;
import snownee.snow.SnowCommonConfig;
import snownee.snow.block.SnowVariant;

public class SnowRealMagicManager implements SnowManager {
   @Override
   public boolean placeSnow(WorldGenLevel level, BlockPos pos) {
      return SnowUnderTrees.canSnow(level, pos) ? Hooks.convert(level, pos, level.getBlockState(pos), 1, 2, SnowCommonConfig.placeSnowOnBlockNaturally) : false;
   }

   @Override
   public boolean canBeReplaced(BlockState state) {
      return state.canBeReplaced() || Hooks.canContainState(state);
   }

   @Override
   public boolean isSnow(WorldGenLevel level, BlockPos pos) {
      Block block = level.getBlockState(pos).getBlock();
      return block == Blocks.SNOW || block instanceof SnowVariant;
   }

   @Override
   public BlockState getStateAfterMelting(BlockState stateNow, WorldGenLevel level, BlockPos pos) {
      if (SnowCommonConfig.snowNeverMelt) {
         return stateNow;
      } else {
         return stateNow.getBlock() instanceof SnowVariant snowVariant ? snowVariant.srm$getRaw(stateNow, level, pos) : Blocks.AIR.defaultBlockState();
      }
   }
}

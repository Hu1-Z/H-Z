package fi.dy.masa.malilib.util.game;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class PlacementUtils {
   public static boolean isReplaceable(Level world, BlockPos pos, boolean checkMaterial) {
      BlockState state = world.getBlockState(pos);
      return state.canSurvive(world, pos) || checkMaterial && state.canBeReplaced();
   }
}

package bl4ckscor3.mod.snowundertrees.groundfinder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.WorldGenLevel;

public interface GroundFinder {
   BlockPos findGround(WorldGenLevel var1, MutableBlockPos var2);
}

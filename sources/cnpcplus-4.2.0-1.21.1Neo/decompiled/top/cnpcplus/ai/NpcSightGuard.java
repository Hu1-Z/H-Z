package top.cnpcplus.ai;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

public final class NpcSightGuard {
   private NpcSightGuard() {
   }

   public static boolean isFinite(Vec3 point) {
      return Double.isFinite(point.x) && Double.isFinite(point.y) && Double.isFinite(point.z);
   }

   public static boolean canTrace(Vec3 from, Vec3 to, Predicate<BlockPos> isLoaded) {
      return isFinite(from) && isFinite(to) && !(from.distanceToSqr(to) > 16384.0)
         ? (Boolean)BlockGetter.traverseBlocks(from, to, isLoaded, (loaded, pos) -> loaded.test(pos) ? null : Boolean.FALSE, loaded -> Boolean.TRUE)
         : false;
   }
}

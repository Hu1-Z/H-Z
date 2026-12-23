package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PistonAttemptsTracker {
   private static final Map<ServerLevel, Map<BlockPos, PistonAttemptsTracker.Attempt>> SERVER_ATTEMPTS = new WeakHashMap<>();
   private static final Map<BlockPos, PistonAttemptsTracker.ClientCooperation> CLIENT_COOPERATORS_BY_PISTON = new HashMap<>();

   public static void markAttempting(ServerLevel level, BlockPos pos, Direction direction, boolean extending) {
      long now = level.getGameTime();
      Map<BlockPos, PistonAttemptsTracker.Attempt> attempts = SERVER_ATTEMPTS.computeIfAbsent(level, l -> new HashMap<>());
      attempts.values().removeIf(a -> !a.isFresh(now));
      attempts.put(pos.immutable(), new PistonAttemptsTracker.Attempt(direction, extending, now));
   }

   public static Set<BlockPos> getCooperators(ServerLevel level, BlockPos pistonPos, Direction direction, boolean extending) {
      Set<BlockPos> cooperators = new HashSet<>();
      Map<BlockPos, PistonAttemptsTracker.Attempt> attempts = SERVER_ATTEMPTS.get(level);
      if (attempts == null) {
         return cooperators;
      }

      long now = level.getGameTime();

      for (Entry<BlockPos, PistonAttemptsTracker.Attempt> entry : attempts.entrySet()) {
         PistonAttemptsTracker.Attempt attempt = entry.getValue();
         BlockPos candidate = entry.getKey();
         if (attempt.isFresh(now)
            && attempt.direction() == direction
            && attempt.extending() == extending
            && canReachSameStructure(candidate, pistonPos, direction.getAxis())
            && isStillAboutToMove(level, candidate, direction, extending)) {
            cooperators.add(candidate);
         }
      }

      return cooperators;
   }

   public static void onClientCooperatorsReceived(Level level, BlockPos pos, Set<BlockPos> cooperators) {
      long now = level.getGameTime();
      CLIENT_COOPERATORS_BY_PISTON.values().removeIf(c -> now - c.receivedTick() > 1L);
      CLIENT_COOPERATORS_BY_PISTON.put(pos, new PistonAttemptsTracker.ClientCooperation(cooperators, now));
   }

   @Nullable
   public static Set<BlockPos> takeClientCooperators(Level level, BlockPos pos) {
      PistonAttemptsTracker.ClientCooperation pending = CLIENT_COOPERATORS_BY_PISTON.remove(pos);
      return pending != null && level.getGameTime() - pending.receivedTick() <= 1L ? pending.cooperators() : null;
   }

   private static boolean isStillAboutToMove(ServerLevel level, BlockPos pos, Direction direction, boolean extending) {
      if (!level.isLoaded(pos)) {
         return false;
      } else {
         BlockState state = level.getBlockState(pos);
         if (!(state.getBlock() instanceof PistonBaseBlock piston)) {
            return false;
         } else if (state.getValue(PistonBaseBlock.FACING) != direction) {
            return false;
         } else if ((Boolean)state.getValue(PistonBaseBlock.EXTENDED) == extending) {
            return false;
         } else {
            return extending || piston.isSticky && level.getBlockState(pos.relative(direction)).is(Blocks.PISTON_HEAD)
               ? piston.getNeighborSignal(level, pos, direction) == extending
               : false;
         }
      }
   }

   private static boolean canReachSameStructure(BlockPos candidate, BlockPos pistonPos, Axis pushAxis) {
      Vec3i delta = candidate.subtract(pistonPos);
      int distanceAlongPush = Math.abs(pushAxis.choose(delta.getX(), delta.getY(), delta.getZ()));
      if (distanceAlongPush >= 12) {
         return false;
      }

      int acrossX = pushAxis == Axis.X ? 0 : Math.abs(delta.getX());
      int acrossY = pushAxis == Axis.Y ? 0 : Math.abs(delta.getY());
      int acrossZ = pushAxis == Axis.Z ? 0 : Math.abs(delta.getZ());
      int distanceAcrossPush = Math.max(acrossX, Math.max(acrossY, acrossZ));
      return distanceAcrossPush > 0 && distanceAcrossPush <= 12;
   }

   private record Attempt(Direction direction, boolean extending, long tick) {
      private boolean isFresh(long now) {
         return now - this.tick() <= 1L;
      }
   }

   private record ClientCooperation(Set<BlockPos> cooperators, long receivedTick) {
   }
}

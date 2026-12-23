package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;

public class CooperationTable<A extends CooperationTable.Attempt> {
   private static final int MAX_AGE = 20;
   private final Map<Long, A> attempts = new ConcurrentHashMap<>();
   private final Map<Long, Long> movedTickByPos = new ConcurrentHashMap<>();

   public Map<Long, A> attempts() {
      return this.attempts;
   }

   public void markAttempting(BlockPos pos, A attempt) {
      this.removeStale(attempt.tick());
      this.attempts.put(pos.asLong(), attempt);
   }

   public Set<BlockPos> getCooperators(BlockPos primary, long currentTick, BiPredicate<BlockPos, A> isCooperator) {
      Set<BlockPos> cooperators = new HashSet<>();
      if (this.attempts.size() <= 1) {
         return cooperators;
      }

      for (Entry<Long, A> entry : this.attempts.entrySet()) {
         A attempt = entry.getValue();
         if (!attempt.isStale(currentTick)) {
            BlockPos candidate = BlockPos.of(entry.getKey());
            if (!candidate.equals(primary) && isCooperator.test(candidate, attempt)) {
               cooperators.add(candidate);
            }
         }
      }

      return cooperators;
   }

   public boolean wasMovedThisTick(BlockPos pos, long currentTick) {
      Long tick = this.movedTickByPos.get(pos.asLong());
      return tick != null && tick == currentTick;
   }

   public void markMoved(BlockPos pos, long tick) {
      this.removeStale(tick);
      this.movedTickByPos.put(pos.asLong(), tick);
   }

   private void removeStale(long currentTick) {
      this.attempts.entrySet().removeIf(e -> e.getValue().isStale(currentTick));
      this.movedTickByPos.entrySet().removeIf(e -> isStale(currentTick, e.getValue()));
   }

   private static boolean isStale(long currentTick, long tick) {
      return Math.abs(currentTick - tick) > 20L;
   }

   public interface Attempt {
      long tick();

      default boolean isStale(long currentTick) {
         return CooperationTable.isStale(currentTick, this.tick());
      }
   }
}

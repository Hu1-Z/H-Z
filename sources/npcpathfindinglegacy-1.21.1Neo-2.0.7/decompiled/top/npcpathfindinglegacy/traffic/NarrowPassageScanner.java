package top.npcpathfindinglegacy.traffic;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.ToIntFunction;
import top.npcpathfindinglegacy.pathfinding.GridPos;

public final class NarrowPassageScanner {
   private static final int[] DX = new int[]{1, -1, 0, 0};
   private static final int[] DZ = new int[]{0, 0, 1, -1};
   private static final int[] DY = new int[]{0, 1, -1};
   private final ArrayDeque<GridPos> pending = new ArrayDeque<>();
   private final Set<GridPos> seen = new HashSet<>();
   private final Set<GridPos> cells = new HashSet<>();

   public NarrowPassageScanner(GridPos seed) {
      this.pending.add(seed);
      this.seen.add(seed);
   }

   public static int classify(int exits, int diagonals) {
      return diagonals != 0 && (exits > 2 || diagonals > 1) ? 1 : 2;
   }

   public boolean advance(ToIntFunction<GridPos> sample, int budget) {
      while (budget-- > 0 && !this.pending.isEmpty()) {
         GridPos pos = this.pending.removeFirst();
         if (sample.applyAsInt(pos) == 2) {
            this.cells.add(pos);

            for (int d = 0; d < DX.length; d++) {
               for (int dy : DY) {
                  GridPos next = pos.offset(DX[d], dy, DZ[d]);
                  if (this.seen.add(next)) {
                     this.pending.addLast(next);
                  }
               }
            }
         }
      }

      return this.pending.isEmpty();
   }

   public Set<GridPos> cells() {
      return Set.copyOf(this.cells);
   }
}

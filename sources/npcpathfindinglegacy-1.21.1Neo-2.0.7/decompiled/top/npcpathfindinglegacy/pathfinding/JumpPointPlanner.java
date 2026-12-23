package top.npcpathfindinglegacy.pathfinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public final class JumpPointPlanner {
   private static final int[][] DIRECTIONS = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
   private final TerrainSnapshot terrain;
   private final int maxNodes;
   private final int tieSeed;
   private GridPos goal;
   private int expanded;

   public JumpPointPlanner(TerrainSnapshot terrain, int maxNodes) {
      this(terrain, maxNodes, 0);
   }

   public JumpPointPlanner(TerrainSnapshot terrain, int maxNodes, int tieSeed) {
      this.terrain = terrain;
      this.maxNodes = maxNodes;
      this.tieSeed = tieSeed;
   }

   public int expandedNodes() {
      return this.expanded;
   }

   public PlannedRoute search(GridPos start, GridPos target) {
      this.goal = target;
      this.expanded = 0;
      if (start.y() == this.goal.y() && this.open(start) && this.open(this.goal)) {
         PriorityQueue<JumpPointPlanner.Entry> queue = new PriorityQueue<>(
            Comparator.comparingDouble(JumpPointPlanner.Entry::f).thenComparingInt(entry -> RoutePlanner.tieOrder(entry.pos(), this.tieSeed))
         );
         Map<GridPos, Double> costs = new HashMap<>();
         Map<GridPos, GridPos> parents = new HashMap<>();
         costs.put(start, 0.0);
         queue.add(new JumpPointPlanner.Entry(start, 0.0, octile(start, this.goal)));

         while (!queue.isEmpty() && this.expanded < this.maxNodes) {
            if (Thread.currentThread().isInterrupted()) {
               return null;
            }

            JumpPointPlanner.Entry current = queue.poll();
            if (!(current.g() > costs.get(current.pos()) + 1.0E-9)) {
               if (current.pos().equals(this.goal)) {
                  return this.reconstruct(parents, current.g());
               }

               this.expanded++;

               for (int[] direction : this.directions(current.pos(), parents.get(current.pos()))) {
                  GridPos next = this.jump(current.pos(), direction[0], direction[1]);
                  if (next != null) {
                     double cost = current.g() + octile(current.pos(), next);
                     if (!(cost >= costs.getOrDefault(next, Double.POSITIVE_INFINITY))) {
                        costs.put(next, cost);
                        parents.put(next, current.pos());
                        queue.add(new JumpPointPlanner.Entry(next, cost, cost + octile(next, this.goal)));
                     }
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private boolean open(GridPos pos) {
      return this.terrain.standable(pos, false) && this.terrain.fullSupport(pos) && (this.terrain.flags(pos) & 12) == 0;
   }

   private boolean canMove(GridPos pos, int dx, int dz) {
      return this.open(pos.offset(dx, 0, dz)) && (dx == 0 || dz == 0 || this.open(pos.offset(dx, 0, 0)) && this.open(pos.offset(0, 0, dz)));
   }

   private List<int[]> forced(GridPos pos, int dx, int dz) {
      ArrayList<int[]> result = new ArrayList<>(2);

      for (int side : new int[]{-1, 1}) {
         if (dx != 0) {
            if (this.open(pos.offset(0, 0, side)) && !this.open(pos.offset(-dx, 0, side))) {
               result.add(new int[]{0, side});
            }
         } else if (this.open(pos.offset(side, 0, 0)) && !this.open(pos.offset(side, 0, -dz))) {
            result.add(new int[]{side, 0});
         }
      }

      return result;
   }

   private GridPos straight(GridPos pos, int dx, int dz) {
      while (this.canMove(pos, dx, dz)) {
         if (Thread.currentThread().isInterrupted()) {
            return null;
         }

         pos = pos.offset(dx, 0, dz);
         if (pos.equals(this.goal) || !this.forced(pos, dx, dz).isEmpty()) {
            return pos;
         }
      }

      return null;
   }

   private GridPos jump(GridPos pos, int dx, int dz) {
      if (dx != 0 && dz != 0) {
         while (this.canMove(pos, dx, dz)) {
            if (Thread.currentThread().isInterrupted()) {
               return null;
            }

            pos = pos.offset(dx, 0, dz);
            if (pos.equals(this.goal) || this.straight(pos, dx, 0) != null || this.straight(pos, 0, dz) != null) {
               return pos;
            }
         }

         return null;
      } else {
         return this.straight(pos, dx, dz);
      }
   }

   private List<int[]> directions(GridPos pos, GridPos parent) {
      if (parent == null) {
         return List.of(DIRECTIONS);
      }

      int dx = Integer.signum(pos.x() - parent.x());
      int dz = Integer.signum(pos.z() - parent.z());
      if (dx != 0 && dz != 0) {
         return List.of(new int[]{dx, 0}, new int[]{0, dz}, new int[]{dx, dz});
      }

      ArrayList<int[]> result = new ArrayList<>();
      result.add(new int[]{dx, dz});

      for (int[] side : this.forced(pos, dx, dz)) {
         result.add(side);
         result.add(new int[]{dx + side[0], dz + side[1]});
      }

      return result;
   }

   private PlannedRoute reconstruct(Map<GridPos, GridPos> parents, double cost) {
      ArrayList<GridPos> chain = new ArrayList<>();
      GridPos pos = this.goal;

      while (pos != null) {
         chain.add(pos);
         pos = parents.get(pos);
      }

      Collections.reverse(chain);
      ArrayList<PlannedRoute.Step> path = new ArrayList<>();
      path.add(new PlannedRoute.Step(chain.get(0), PlannedRoute.Action.WALK));

      for (int i = 1; i < chain.size(); i++) {
         GridPos posx = chain.get(i - 1);
         GridPos end = chain.get(i);
         int dx = Integer.signum(end.x() - posx.x());
         int dz = Integer.signum(end.z() - posx.z());

         while (!posx.equals(end)) {
            posx = posx.offset(dx, 0, dz);
            path.add(new PlannedRoute.Step(posx, PlannedRoute.Action.WALK));
         }
      }

      return new PlannedRoute(path, this.goal, true, cost);
   }

   private static double octile(GridPos a, GridPos b) {
      double x = Math.abs(a.x() - b.x());
      double z = Math.abs(a.z() - b.z());
      return Math.max(x, z) + (Math.sqrt(2.0) - 1.0) * Math.min(x, z);
   }

   private record Entry(GridPos pos, double g, double f) implements Comparable<JumpPointPlanner.Entry> {
      public int compareTo(JumpPointPlanner.Entry other) {
         return Double.compare(this.f, other.f);
      }
   }
}

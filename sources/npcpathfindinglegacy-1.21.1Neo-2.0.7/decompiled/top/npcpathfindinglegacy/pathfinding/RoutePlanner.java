package top.npcpathfindinglegacy.pathfinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public final class RoutePlanner {
   private final TerrainSnapshot terrain;
   private final RoutePlanner.Settings settings;
   private final Set<PlannedRoute.Edge> failedEdges;
   private final CombatTactics tactics;
   private final int tieSeed;

   public RoutePlanner(TerrainSnapshot terrain, RoutePlanner.Settings settings, Set<PlannedRoute.Edge> failedEdges) {
      this(terrain, settings, failedEdges, null);
   }

   public RoutePlanner(TerrainSnapshot terrain, RoutePlanner.Settings settings, Set<PlannedRoute.Edge> failedEdges, CombatTactics tactics) {
      this(terrain, settings, failedEdges, tactics, 0);
   }

   public RoutePlanner(TerrainSnapshot terrain, RoutePlanner.Settings settings, Set<PlannedRoute.Edge> failedEdges, CombatTactics tactics, int tieSeed) {
      this.terrain = terrain;
      this.settings = settings;
      this.failedEdges = Set.copyOf(failedEdges);
      this.tactics = settings.combatMode() ? tactics : null;
      this.tieSeed = tieSeed;
   }

   public PlannedRoute search(GridPos requestedStart, GridPos goal, int accuracy) {
      if (this.settings.mode() == 6) {
         PlannedRoute jps = new JumpPointPlanner(this.terrain, this.settings.maxNodes(), this.tieSeed).search(requestedStart, goal);
         if (jps != null) {
            return jps;
         }

         RoutePlanner.Settings fallback = new RoutePlanner.Settings(
            3, this.settings.walkTendency(), this.settings.jumpTendency(), this.settings.parkourGap(), this.settings.maxDrop(), this.settings.maxNodes()
         );
         return new RoutePlanner(this.terrain, fallback, this.failedEdges, null, this.tieSeed).search(requestedStart, goal, accuracy);
      } else {
         GridPos start = this.snapStart(requestedStart);
         if (start == null) {
            return null;
         }

         PriorityQueue<RoutePlanner.SearchNode> open = new PriorityQueue<>(
            Comparator.comparingDouble(RoutePlanner.SearchNode::f).thenComparingInt(node -> tieOrder(node.pos(), this.tieSeed))
         );
         Map<GridPos, RoutePlanner.SearchNode> known = new HashMap<>();
         PlannedRoute.Action firstAction = this.settings.wallMode() && !this.terrain.standable(start, false)
            ? PlannedRoute.Action.WALL
            : PlannedRoute.Action.WALK;
         RoutePlanner.SearchNode first = new RoutePlanner.SearchNode(start, null, firstAction, 0.0, this.heuristic(start, goal, accuracy));
         open.add(first);
         known.put(start, first);
         RoutePlanner.SearchNode best = first;
         double bestScore = this.partialScore(start, goal);
         int radius = Math.max(0, Math.min(4, accuracy));
         int maxDistance = start.manhattan(goal) + 32;
         int visited = 0;

         while (!open.isEmpty() && visited < this.settings.maxNodes()) {
            if (Thread.currentThread().isInterrupted()) {
               return null;
            }

            RoutePlanner.SearchNode current = open.poll();
            if (known.get(current.pos()) == current) {
               visited++;
               double score = this.partialScore(current.pos(), goal);
               if (score < bestScore || score == bestScore && current.g() < best.g()) {
                  best = current;
                  bestScore = score;
               }

               if (this.reachedGoal(current.pos(), goal, radius)) {
                  best = current;
                  break;
               }

               for (RoutePlanner.Move move : this.movesFrom(current.pos())) {
                  if (move.to().manhattan(goal) <= maxDistance && Math.abs(move.to().y() - start.y()) <= 24) {
                     double penalty = this.failedEdges.contains(new PlannedRoute.Edge(current.pos(), move.to())) ? 12.0 : 0.0;
                     double g = current.g() + move.cost() + penalty + (this.tactics == null ? 0.0 : this.tactics.proximityCost(move.to()));
                     RoutePlanner.SearchNode previous = known.get(move.to());
                     if (previous == null || !(previous.g() <= g + 1.0E-6)) {
                        RoutePlanner.SearchNode next = new RoutePlanner.SearchNode(
                           move.to(), current, move.action(), g, g + this.heuristic(move.to(), goal, radius)
                        );
                        known.put(next.pos(), next);
                        open.add(next);
                     }
                  }
               }
            }
         }

         boolean reached = this.reachedGoal(best.pos(), goal, radius);
         if (best != first
            && (
               reached
                  || !(bestScore >= this.partialScore(start, goal) - 0.75)
                     && start.manhattan(best.pos()) >= 2
                     && (this.settings.costAware() || goal.y() <= start.y() + 1 || best.pos().y() > start.y())
            )) {
            List<PlannedRoute.Step> steps = new ArrayList<>();

            for (RoutePlanner.SearchNode n = best; n != null; n = n.parent()) {
               steps.add(new PlannedRoute.Step(n.pos(), n.action()));
            }

            Collections.reverse(steps);
            PlannedRoute route = new PlannedRoute(steps, goal, reached, best.g());
            return this.settings.mode() == 5 ? ThetaPathSmoother.smooth(this.terrain, route) : route;
         } else {
            return null;
         }
      }
   }

   static int tieOrder(GridPos position, int seed) {
      if (seed == 0) {
         return 0;
      }

      int value = position.x() * 73244475 ^ position.z() * 295559667 ^ position.y() * 31 ^ seed;
      value ^= value >>> 16;
      value *= 73244475;
      return value ^ value >>> 16;
   }

   private GridPos snapStart(GridPos start) {
      if (this.occupiable(start)) {
         return start;
      }

      for (int distance = 1; distance <= 3; distance++) {
         GridPos down = start.offset(0, -distance, 0);
         if (this.occupiable(down)) {
            return down;
         }

         if (distance == 1 && this.occupiable(start.above())) {
            return start.above();
         }
      }

      return null;
   }

   private boolean occupiable(GridPos pos) {
      return this.terrain.standable(pos, !this.settings.wallMode()) || this.settings.wallMode() && this.terrain.wallSupported(pos);
   }

   private List<RoutePlanner.Move> movesFrom(GridPos from) {
      List<RoutePlanner.Move> moves = new ArrayList<>(24);
      boolean grounded = this.terrain.standable(from, !this.settings.wallMode());

      for (int[] d : TerrainSnapshot.HORIZONTAL) {
         GridPos side = from.offset(d[0], 0, d[1]);
         if (this.terrain.standable(side, !this.settings.wallMode())) {
            add(moves, side, PlannedRoute.Action.WALK, this.walkCost(1.0) + this.risk(side));
         } else if (this.settings.wallMode() && this.terrain.wallSupported(from) && this.terrain.wallSupported(side)) {
            add(moves, side, PlannedRoute.Action.WALL, 2.8 + this.terrain.exposure(side));
         }

         GridPos up = side.above();
         if (this.terrain.standable(up, !this.settings.wallMode()) && this.terrain.bodyClear(from.above())) {
            PlannedRoute.Action action = this.settings.wallMode() && this.terrain.wallDirection(from) >= 0
               ? PlannedRoute.Action.WALL
               : PlannedRoute.Action.STEP;
            if (grounded || action == PlannedRoute.Action.WALL) {
               add(moves, up, action, this.settings.costAware() ? 3.4 + this.risk(up) : this.jumpCost(1.6));
            }
         }

         this.addDrop(moves, from, side, grounded);
      }

      if (grounded) {
         this.addDiagonals(moves, from);
         if (this.settings.parkourEnabled() && (this.terrain.flags(from.below()) & 2) != 0 && (this.terrain.flags(from) & 8) == 0) {
            this.addParkour(moves, from);
         }
      }

      if (this.settings.wallMode() && this.terrain.wallSupported(from)) {
         if (this.terrain.wallSupported(from.above())) {
            add(moves, from.above(), PlannedRoute.Action.WALL, 3.4);
         }

         if (this.occupiable(from.below())) {
            add(moves, from.below(), PlannedRoute.Action.WALL, 2.8);
         }
      } else if (!this.settings.wallMode() && this.terrain.ladder(from)) {
         if (this.terrain.bodyClear(from.above()) && (this.terrain.ladder(from.above()) || this.terrain.standable(from.above(), true))) {
            add(moves, from.above(), PlannedRoute.Action.LADDER, this.settings.costAware() ? 2.4 : this.jumpCost(0.75));
         }

         if (this.terrain.standable(from.below(), true)) {
            add(moves, from.below(), PlannedRoute.Action.LADDER, this.settings.costAware() ? 1.8 : 0.8);
         }
      }

      return moves;
   }

   private void addDiagonals(List<RoutePlanner.Move> moves, GridPos from) {
      for (int dx : new int[]{-1, 1}) {
         for (int dz : new int[]{-1, 1}) {
            for (int dy = -1; dy <= 1; dy++) {
               if (!this.settings.costAware() || dy == 0) {
                  GridPos to = from.offset(dx, dy, dz);
                  int y = Math.max(from.y(), to.y());
                  if (this.terrain.standable(to, !this.settings.wallMode())
                     && this.terrain.bodyClear(new GridPos(from.x() + dx, y, from.z()))
                     && this.terrain.bodyClear(new GridPos(from.x(), y, from.z() + dz))
                     && this.terrain.standable(from.offset(dx, 0, 0), !this.settings.wallMode())
                     && this.terrain.standable(from.offset(0, 0, dz), !this.settings.wallMode())
                     && (dy <= 0 || this.terrain.bodyClear(from.above()))) {
                     add(
                        moves,
                        to,
                        dy > 0 ? PlannedRoute.Action.STEP : (dy < 0 ? PlannedRoute.Action.DROP : PlannedRoute.Action.WALK),
                        (dy == 0 ? this.walkCost(Math.sqrt(2.0)) : (this.settings.costAware() ? 2.8 : this.jumpCost(2.0))) + this.risk(to)
                     );
                  }
               }
            }
         }
      }
   }

   private void addDrop(List<RoutePlanner.Move> moves, GridPos from, GridPos side, boolean grounded) {
      if (grounded || this.settings.wallMode()) {
         int maxDrop = this.settings.costAware() ? Math.min(3, this.settings.maxDrop()) : this.settings.maxDrop();

         for (int drop = 1; drop <= maxDrop; drop++) {
            GridPos landing = side.offset(0, -drop, 0);
            if (!this.terrain.bodyClear(landing)) {
               return;
            }

            if (this.terrain.standable(landing, !this.settings.wallMode())) {
               for (int y = landing.y(); y <= from.y(); y++) {
                  if (!this.terrain.bodyClear(new GridPos(side.x(), y, side.z()))) {
                     return;
                  }
               }

               add(
                  moves,
                  landing,
                  PlannedRoute.Action.DROP,
                  this.settings.costAware() ? 1.5 + drop + drop * drop * 0.35 + this.risk(landing) : 0.65 + drop * 0.35
               );
               return;
            }
         }
      }
   }

   private void addParkour(List<RoutePlanner.Move> moves, GridPos from) {
      int maxForward = Math.min(6, this.settings.parkourGap() + 1);

      for (int dx = -maxForward; dx <= maxForward; dx++) {
         for (int dz = -maxForward; dz <= maxForward; dz++) {
            int distanceSquared = dx * dx + dz * dz;
            if (distanceSquared >= 2 && distanceSquared <= maxForward * maxForward) {
               double distance = Math.sqrt(distanceSquared);

               for (int rise = -Math.min(4, this.settings.maxDrop()); rise <= 1; rise++) {
                  GridPos to = from.offset(dx, rise, dz);
                  if (this.terrain.standable(to, false) && this.jumpClear(from, to, distance)) {
                     double cost = this.settings.combatMode()
                        ? Math.sqrt(to.distanceSquared(from)) + 0.6 + Math.max(0, -rise) * 0.5 + this.risk(to)
                        : this.jumpCost(0.55 + distance * 0.17 + Math.max(0, rise) * 0.18);
                     add(moves, to, PlannedRoute.Action.PARKOUR, cost);
                  }
               }
            }
         }
      }
   }

   private boolean jumpClear(GridPos from, GridPos to, double distance) {
      boolean gap = to.x() != from.x()
         && to.z() != from.z()
         && (
            !this.terrain.standable(from.offset(Integer.signum(to.x() - from.x()), 0, 0), false)
               || !this.terrain.standable(from.offset(0, 0, Integer.signum(to.z() - from.z())), false)
         );
      int samples = (int)Math.ceil(distance * 4.0);

      for (int step = 1; step < samples; step++) {
         double part = (double)step / samples;
         int x = (int)Math.floor(from.x() + 0.5 + (to.x() - from.x()) * part);
         int z = (int)Math.floor(from.z() + 0.5 + (to.z() - from.z()) * part);
         if (!this.terrain.standable(new GridPos(x, from.y(), z), false)) {
            gap = true;
            break;
         }
      }

      if (!gap) {
         return false;
      }

      double velocity = JumpTrajectoryPlanner.parkourVelocity(this.settings.jumpTendency(), to.y() - from.y());
      int ticks = JumpTrajectoryPlanner.estimateFlightTicks(from.y(), velocity, to.y());
      if (distance / ticks > 0.54) {
         return false;
      }

      double y = from.y();

      for (int tick = 1; tick <= ticks; tick++) {
         double previousY = y;
         y += velocity;
         if (tick == ticks) {
            y = Math.max(y, to.y());
         }

         for (int substep = 1; substep <= 4; substep++) {
            double part = substep / 4.0;
            double fraction = (tick - 1 + part) / ticks;
            if (!this.terrain
               .jumpBodyClear(
                  from.x() + 0.5 + (to.x() - from.x()) * fraction, previousY + (y - previousY) * part, from.z() + 0.5 + (to.z() - from.z()) * fraction
               )) {
               return false;
            }
         }

         velocity = (velocity - 0.08) * 0.98;
      }

      return true;
   }

   private static void add(List<RoutePlanner.Move> moves, GridPos to, PlannedRoute.Action action, double cost) {
      moves.add(new RoutePlanner.Move(to, action, cost));
   }

   private double walkCost(double base) {
      return this.settings.costAware() ? base : base * (1.12 - this.settings.walkTendency() * 0.0024);
   }

   private double jumpCost(double base) {
      return base * (1.35 - this.settings.jumpTendency() * 0.006);
   }

   private double risk(GridPos pos) {
      return this.settings.costAware() ? this.terrain.exposure(pos) : 0.0;
   }

   private double heuristic(GridPos pos, GridPos goal, int radius) {
      if (this.tactics != null && this.tactics.ranged()) {
         return this.tactics.heuristic(pos);
      }

      if (this.settings.costAware()) {
         return Math.max(0.0, Math.sqrt(pos.distanceSquared(goal)) - radius);
      }

      double dx = pos.x() - goal.x();
      double dz = pos.z() - goal.z();
      int dy = goal.y() - pos.y();
      return Math.sqrt(dx * dx + dz * dz) + (dy > 0 ? dy * 2.4 : -dy * 1.25);
   }

   private double partialScore(GridPos pos, GridPos goal) {
      if (this.tactics != null && this.tactics.ranged()) {
         return this.tactics.heuristic(pos) + (this.terrain.lineOfSight(pos, this.tactics.threat()) ? 0 : 2);
      }

      double dx = pos.x() - goal.x();
      double dz = pos.z() - goal.z();
      int dy = pos.y() - goal.y();
      return Math.sqrt(dx * dx + dz * dz) + (dy < 0 ? -dy * 8.5 : dy * 3.0);
   }

   private boolean reachedGoal(GridPos position, GridPos goal, int radius) {
      return this.tactics != null && this.tactics.ranged() ? this.tactics.accepts(this.terrain, position) : position.distanceSquared(goal) <= radius * radius;
   }

   private record Move(GridPos to, PlannedRoute.Action action, double cost) {
   }

   private record SearchNode(GridPos pos, RoutePlanner.SearchNode parent, PlannedRoute.Action action, double g, double f) {
   }

   public record Settings(int mode, int walkTendency, int jumpTendency, int parkourGap, int maxDrop, int maxNodes) {
      public boolean wallMode() {
         return this.mode == 2;
      }

      public boolean optimalMode() {
         return this.mode == 3;
      }

      public boolean combatMode() {
         return this.mode == 4;
      }

      public boolean costAware() {
         return this.mode >= 2;
      }

      public boolean parkourEnabled() {
         return (this.mode == 1 || this.mode == 4) && this.parkourGap > 0;
      }
   }
}

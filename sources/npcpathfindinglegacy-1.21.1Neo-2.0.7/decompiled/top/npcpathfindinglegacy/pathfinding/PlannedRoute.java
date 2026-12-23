package top.npcpathfindinglegacy.pathfinding;

import java.util.List;

public record PlannedRoute(List<PlannedRoute.Step> steps, GridPos target, boolean reached, double cost) {
   public PlannedRoute {
      steps = List.copyOf(steps);
   }

   public enum Action {
      WALK,
      STEP,
      DROP,
      PARKOUR,
      LADDER,
      WALL;
   }

   public record Edge(GridPos from, GridPos to) {
   }

   public record Step(GridPos position, PlannedRoute.Action action) {
   }
}

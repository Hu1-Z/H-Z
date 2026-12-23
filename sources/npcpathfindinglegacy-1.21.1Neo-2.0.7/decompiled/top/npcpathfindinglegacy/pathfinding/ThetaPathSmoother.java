package top.npcpathfindinglegacy.pathfinding;

import java.util.ArrayList;
import java.util.List;

public final class ThetaPathSmoother {
   private ThetaPathSmoother() {
   }

   public static PlannedRoute smooth(TerrainSnapshot terrain, PlannedRoute route) {
      if (route != null && route.steps().size() >= 3) {
         List<PlannedRoute.Step> original = route.steps();
         ArrayList<PlannedRoute.Step> result = new ArrayList<>();
         int current = 0;
         result.add(original.get(0));

         while (current < original.size() - 1) {
            int farthest = current + 1;

            for (int next = current + 2;
               next < original.size() && original.get(next - 1).action() == PlannedRoute.Action.WALK && original.get(next).action() == PlannedRoute.Action.WALK;
               next++
            ) {
               if (terrain.groundLineClear(original.get(current).position(), original.get(next).position())) {
                  farthest = next;
               }
            }

            result.add(original.get(farthest));
            current = farthest;
         }

         return new PlannedRoute(result, route.target(), route.reached(), route.cost());
      } else {
         return route;
      }
   }
}

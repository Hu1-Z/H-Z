package top.npcpathfindinglegacy.tactics.group;

import top.npcpathfindinglegacy.tactics.Decision;
import top.npcpathfindinglegacy.tactics.TacticalContext;
import top.npcpathfindinglegacy.tactics.WeaponRole;

public final class Formation {
   public static Formation.Shape choose(TacticalContext c) {
      if (c.narrow()) {
         return Formation.Shape.COLUMN;
      } else if (c.health() < 0.4 || c.leaderHealth() < 0.5) {
         return Formation.Shape.BOX;
      } else if (c.rough()) {
         return Formation.Shape.STAGGERED_COLUMN;
      } else {
         return c.visible() && c.distance() < 10.0 && c.role().ranged() ? Formation.Shape.LINE : Formation.Shape.WEDGE;
      }
   }

   public static double[] offset(Formation.Shape shape, int slot) {
      if (slot == 0) {
         return new double[]{0.0, 0.0};
      }

      int rank = (slot + 1) / 2;
      double side = (slot & 1) == 1 ? -1.0 : 1.0;

      return switch (shape) {
         case WEDGE -> new double[]{rank * 1.7, side * rank * 1.8};
         case LINE -> new double[]{0.0, side * rank * 2.0};
         case COLUMN -> new double[]{slot * 2, 0.0};
         case BOX -> new double[]{((slot - 1) / 4 + 1) * 2 * ((slot - 1) % 4 < 2 ? 1 : -1), side * 2.0};
         case STAGGERED_COLUMN -> new double[]{slot * 1.8, side * 0.9};
      };
   }

   public static double[] position(double anchorX, double anchorZ, double awayX, double awayZ, Formation.Shape shape, int slot, double spacing) {
      double[] offset = offset(shape, slot);
      double scale = spacing / 2.0;
      return new double[]{anchorX + (awayX * offset[0] - awayZ * offset[1]) * scale, anchorZ + (awayZ * offset[0] + awayX * offset[1]) * scale};
   }

   public static int[] assign(double[] x, double[] z, int leader, Formation.Shape shape, double awayX, double awayZ, double spacing) {
      int[] order = new int[x.length];
      boolean[] used = new boolean[x.length];
      order[0] = leader;
      used[leader] = true;

      for (int slot = 1; slot < order.length; slot++) {
         double[] point = position(x[leader], z[leader], awayX, awayZ, shape, slot, spacing);
         int best = -1;
         double distance = Double.POSITIVE_INFINITY;

         for (int member = 0; member < x.length; member++) {
            if (!used[member]) {
               double dx = x[member] - point[0];
               double dz = z[member] - point[1];
               double score = dx * dx + dz * dz;
               if (score < distance) {
                  best = member;
                  distance = score;
               }
            }
         }

         order[slot] = best;
         used[best] = true;
      }

      return order;
   }

   public static Decision decide(TacticalContext c) {
      double[] offset = offset(choose(c), c.slot());
      return new Decision(c.preferredRange() + offset[0], offset[1], 0.9, false, true);
   }

   public static double leaderScore(double health, WeaponRole role, double distanceToCenter, boolean hurt) {
      return health * 5.0
         + (role == WeaponRole.HYBRID ? 1.0 : (role == WeaponRole.MELEE ? 0.5 : 0.0))
         - Math.min(8.0, distanceToCenter) * 0.08
         - (hurt ? 0.8 : 0.0);
   }

   public enum Shape {
      WEDGE,
      LINE,
      COLUMN,
      BOX,
      STAGGERED_COLUMN;
   }
}

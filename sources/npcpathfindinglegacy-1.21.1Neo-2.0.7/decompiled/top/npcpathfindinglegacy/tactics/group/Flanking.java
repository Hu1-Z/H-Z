package top.npcpathfindinglegacy.tactics.group;

import top.npcpathfindinglegacy.tactics.Decision;
import top.npcpathfindinglegacy.tactics.TacticalContext;

public final class Flanking {
   public static Decision decide(TacticalContext c) {
      if (c.slot() < Math.max(1, c.members() / 3)) {
         return new Decision(c.preferredRange(), 0.0, 1.0, false, true);
      } else {
         return c.distance() <= 5.0
            ? new Decision(c.preferredRange(), c.side() * c.attackLateral(2.0), 1.3, false, true)
            : new Decision(-2.0, Math.min(10, 4 + c.slot()), 1.2, false, true);
      }
   }
}

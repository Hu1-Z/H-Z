package top.npcpathfindinglegacy.tactics.group;

import top.npcpathfindinglegacy.tactics.Decision;
import top.npcpathfindinglegacy.tactics.TacticalContext;

public final class PincerMovement {
   public static Decision decide(TacticalContext c) {
      return c.distance() <= 5.0
         ? new Decision(c.preferredRange(), c.side() * c.attackLateral(2.0), 1.25, false, true)
         : new Decision(-3.0, c.side() * Math.min(10, 5 + c.slot() / 2), 1.25, false, true);
   }
}

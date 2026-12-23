package top.npcpathfindinglegacy.tactics.individual;

import top.npcpathfindinglegacy.tactics.Decision;
import top.npcpathfindinglegacy.tactics.TacticalContext;

public final class Ambush {
   public static Decision decide(TacticalContext c) {
      return !(c.distance() < 4.0) && !c.recentHurt()
         ? Decision.cover(false)
         : new Decision(c.preferredRange(), c.side() * c.attackLateral(2.0), 1.35, false, true);
   }
}

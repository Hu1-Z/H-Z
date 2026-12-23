package top.npcpathfindinglegacy.tactics.group;

import top.npcpathfindinglegacy.tactics.Decision;
import top.npcpathfindinglegacy.tactics.TacticalContext;

public final class Ambush {
   public static Decision decide(TacticalContext c) {
      return !(c.distance() <= 4.0) && !c.recentHurt()
         ? Decision.cover(false)
         : new Decision(c.preferredRange(), c.side() * c.attackLateral(3.0), 1.3, false, true);
   }
}

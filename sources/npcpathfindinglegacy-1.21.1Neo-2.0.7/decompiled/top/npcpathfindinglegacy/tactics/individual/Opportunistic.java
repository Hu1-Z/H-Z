package top.npcpathfindinglegacy.tactics.individual;

import top.npcpathfindinglegacy.tactics.Decision;
import top.npcpathfindinglegacy.tactics.TacticalContext;

public final class Opportunistic {
   public static Decision decide(TacticalContext c) {
      return !(c.enemyHealth() < 0.4) && c.enemyFocused()
         ? Decision.cover(false)
         : new Decision(c.preferredRange(), c.side() * c.attackLateral(3.0), 1.3, false, true);
   }
}

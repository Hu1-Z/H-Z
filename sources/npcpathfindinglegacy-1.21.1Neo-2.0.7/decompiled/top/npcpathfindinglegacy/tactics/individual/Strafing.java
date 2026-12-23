package top.npcpathfindinglegacy.tactics.individual;

import top.npcpathfindinglegacy.tactics.Decision;
import top.npcpathfindinglegacy.tactics.TacticalContext;

public final class Strafing {
   public static Decision decide(TacticalContext c) {
      return new Decision(c.preferredRange(), c.side() * c.attackLateral(4.0), 1.15, false, true);
   }
}

package top.npcpathfindinglegacy.tactics.individual;

import top.npcpathfindinglegacy.tactics.Decision;
import top.npcpathfindinglegacy.tactics.TacticalContext;

public final class HitAndRun {
   public static Decision decide(TacticalContext c) {
      return c.attackPhase()
         ? new Decision(c.preferredRange(), 0.0, 1.35, false, true)
         : new Decision(c.preferredRange() + 7.0, c.side() * 3.0, 1.4, false, !c.melee());
   }
}

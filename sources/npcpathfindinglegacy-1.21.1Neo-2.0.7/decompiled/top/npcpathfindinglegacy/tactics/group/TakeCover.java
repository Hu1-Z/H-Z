package top.npcpathfindinglegacy.tactics.group;

import top.npcpathfindinglegacy.tactics.Decision;
import top.npcpathfindinglegacy.tactics.TacticalContext;

public final class TakeCover {
   public static Decision decide(TacticalContext c) {
      return !c.role().ranged() && c.health() > 0.65 && c.distance() < 3.0 ? Decision.advance(1.1) : Decision.cover(false);
   }
}

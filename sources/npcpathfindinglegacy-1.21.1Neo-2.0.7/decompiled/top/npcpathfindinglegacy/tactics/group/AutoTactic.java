package top.npcpathfindinglegacy.tactics.group;

import top.npcpathfindinglegacy.tactics.TacticType;
import top.npcpathfindinglegacy.tactics.TacticalContext;

public final class AutoTactic {
   public static TacticType choose(TacticalContext c) {
      if (c.health() < 0.25 || c.leaderHealth() < 0.25) {
         return TacticType.RETREAT;
      } else if (c.recentHurt() && c.health() < 0.55) {
         return TacticType.COVER;
      } else if (!c.visible() && c.distance() < 12.0) {
         return TacticType.GROUP_AMBUSH;
      } else if (c.narrow() || c.rough()) {
         return TacticType.FORMATION;
      } else if (c.members() >= 4 && c.distance() > 9.0) {
         return TacticType.PINCER;
      } else if (c.members() >= 2 && c.enemyFocused()) {
         return TacticType.FLANKING;
      } else {
         return c.role().ranged() && c.distance() < c.preferredRange() + 3.0 ? TacticType.SKIRMISH : TacticType.ADVANCE;
      }
   }
}

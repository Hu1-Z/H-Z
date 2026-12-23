package top.npcpathfindinglegacy.tactics;

import top.npcpathfindinglegacy.tactics.group.Advance;
import top.npcpathfindinglegacy.tactics.group.Ambush;
import top.npcpathfindinglegacy.tactics.group.AutoTactic;
import top.npcpathfindinglegacy.tactics.group.Flanking;
import top.npcpathfindinglegacy.tactics.group.Formation;
import top.npcpathfindinglegacy.tactics.group.PincerMovement;
import top.npcpathfindinglegacy.tactics.group.Retreat;
import top.npcpathfindinglegacy.tactics.group.Skirmish;
import top.npcpathfindinglegacy.tactics.group.TakeCover;
import top.npcpathfindinglegacy.tactics.individual.Aggressive;
import top.npcpathfindinglegacy.tactics.individual.Berserker;
import top.npcpathfindinglegacy.tactics.individual.Counterattack;
import top.npcpathfindinglegacy.tactics.individual.Evasive;
import top.npcpathfindinglegacy.tactics.individual.HitAndRun;
import top.npcpathfindinglegacy.tactics.individual.Kiting;
import top.npcpathfindinglegacy.tactics.individual.Opportunistic;
import top.npcpathfindinglegacy.tactics.individual.OpportunisticRetreat;
import top.npcpathfindinglegacy.tactics.individual.Strafing;

public final class TacticDecisions {
   private TacticDecisions() {
   }

   public static Decision decide(TacticType type, TacticalContext context) {
      return switch (type) {
         case FLANKING -> Flanking.decide(context);
         case PINCER -> PincerMovement.decide(context);
         case COVER -> TakeCover.decide(context);
         case GROUP_AMBUSH -> Ambush.decide(context);
         case RETREAT -> Retreat.decide(context);
         case ADVANCE -> Advance.decide(context);
         case SKIRMISH -> Skirmish.decide(context);
         case FORMATION -> Formation.decide(context);
         case AUTO -> decide(AutoTactic.choose(context), context);
         case AGGRESSIVE -> Aggressive.decide(context);
         case EVASIVE -> Evasive.decide(context);
         case KITING -> Kiting.decide(context);
         case HIT_AND_RUN -> HitAndRun.decide(context);
         case BERSERKER -> Berserker.decide(context);
         case OPPORTUNISTIC -> Opportunistic.decide(context);
         case COUNTERATTACK -> Counterattack.decide(context);
         case AMBUSH -> top.npcpathfindinglegacy.tactics.individual.Ambush.decide(context);
         case STRAFING -> Strafing.decide(context);
         case CONDITIONAL_RETREAT -> OpportunisticRetreat.decide(context);
         case ASSAULT -> Decision.advance(1.3);
         case NONE -> new Decision(0.0, 0.0, 1.0, false, true);
      };
   }
}

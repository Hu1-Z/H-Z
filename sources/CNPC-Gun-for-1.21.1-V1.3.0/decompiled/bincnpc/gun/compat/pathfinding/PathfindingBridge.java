package bincnpc.gun.compat.pathfinding;

import bincnpc.gun.common.combat.CombatContext;
import bincnpc.gun.common.combat.MovementState;
import top.npcpathfindinglegacy.pathfinding.IDataAIPathfinding;
import top.npcpathfindinglegacy.pathfinding.INpcPathfindingEntity;

public final class PathfindingBridge {
   private PathfindingBridge() {
   }

   public static void prepare(CombatContext ctx, boolean use) {
      if (ctx.npc.ais instanceof IDataAIPathfinding settings && ctx.npc instanceof INpcPathfindingEntity npc) {
         MovementState var6 = ctx.runtime.movement;
         if (use && ctx.npc.ais.movementType == 0) {
            if (var6.priorNavigationMode < 0) {
               var6.priorNavigationMode = settings.npcpathfindinglegacy$getMode();
            }

            if (settings.npcpathfindinglegacy$getMode() != 1) {
               settings.npcpathfindinglegacy$setMode(1);
            }

            npc.npcpathfindinglegacy$refreshNavigationMode();
         } else if (var6.priorNavigationMode >= 0) {
            npc.npcpathfindinglegacy$clearEnhancedState();
            settings.npcpathfindinglegacy$setMode(var6.priorNavigationMode);
            var6.priorNavigationMode = -1;
            npc.npcpathfindinglegacy$refreshNavigationMode();
         }
      }
   }
}

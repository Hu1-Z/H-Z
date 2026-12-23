package top.npcpathfindinglegacy.script;

import net.minecraft.server.level.ServerLevel;
import noppes.npcs.api.entity.ICustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import top.npcpathfindinglegacy.pathfinding.IDataAIPathfinding;
import top.npcpathfindinglegacy.pathfinding.INpcPathfindingEntity;
import top.npcpathfindinglegacy.tactics.ITacticsData;
import top.npcpathfindinglegacy.tactics.TacticsRuntime;

public final class NpcPathfindingAPI {
   public final int PATH_VANILLA = 0;
   public final int PATH_ENHANCED = 1;
   public final int PATH_WALL = 2;
   public final int PATH_OPTIMAL = 3;
   public final int PATH_COMBAT = 4;
   public final int PATH_THETA = 5;
   public final int PATH_JPS = 6;
   public final int PATH_SEGMENTED = 7;
   public final int TACTIC_ASSAULT = 0;
   public final int TACTIC_FLANKING = 1;
   public final int TACTIC_PINCER = 2;
   public final int TACTIC_COVER = 3;
   public final int TACTIC_GROUP_AMBUSH = 4;
   public final int TACTIC_RETREAT = 5;
   public final int TACTIC_ADVANCE = 6;
   public final int TACTIC_SKIRMISH = 7;
   public final int TACTIC_FORMATION = 8;
   public final int TACTIC_AUTO = 9;
   public final int TACTIC_AGGRESSIVE = 10;
   public final int TACTIC_EVASIVE = 11;
   public final int TACTIC_KITING = 12;
   public final int TACTIC_HIT_AND_RUN = 13;
   public final int TACTIC_BERSERKER = 14;
   public final int TACTIC_OPPORTUNISTIC = 15;
   public final int TACTIC_COUNTERATTACK = 16;
   public final int TACTIC_AMBUSH = 17;
   public final int TACTIC_STRAFING = 18;
   public final int TACTIC_CONDITIONAL_RETREAT = 19;
   public final int TACTIC_NONE = 20;

   public int getPathfindingMode(ICustomNpc<?> npc) {
      return ((IDataAIPathfinding)entity(npc).ais).npcpathfindinglegacy$getMode();
   }

   public void setPathfindingMode(ICustomNpc<?> npc, int mode) {
      if (mode >= 0 && mode <= 7) {
         EntityNPCInterface entity = entity(npc);
         IDataAIPathfinding data = (IDataAIPathfinding)entity.ais;
         if (data.npcpathfindinglegacy$getMode() != mode) {
            entity.getNavigation().stop();
            data.npcpathfindinglegacy$setMode(mode);
         }
      } else {
         throw new IllegalArgumentException("Pathfinding mode must be 0..7: " + mode);
      }
   }

   public int getTacticVariant(ICustomNpc<?> npc) {
      return ((ITacticsData)entity(npc).ais).npcpathfindinglegacy$getTactic();
   }

   public void setTacticVariant(ICustomNpc<?> npc, int tactic) {
      if (tactic >= 0 && tactic <= 20) {
         EntityNPCInterface entity = entity(npc);
         ITacticsData data = (ITacticsData)entity.ais;
         if (data.npcpathfindinglegacy$getTactic() != tactic) {
            entity.getNavigation().stop();
            TacticsRuntime.removed(entity);
            data.npcpathfindinglegacy$setTactic(tactic);
            ((INpcPathfindingEntity)entity).npcpathfindinglegacy$requestAiRefresh();
         }
      } else {
         throw new IllegalArgumentException("Tactic variant must be 0..20: " + tactic);
      }
   }

   private static EntityNPCInterface entity(ICustomNpc<?> npc) {
      if (!(npc != null && npc.getMCEntity() instanceof EntityNPCInterface entity)) {
         throw new IllegalArgumentException("Expected a CustomNPC wrapper such as event.npc");
      } else if (!(entity.level() instanceof ServerLevel level && level.getServer().isSameThread())) {
         throw new IllegalStateException("NpcPathfinding API must run on the server thread");
      } else if (entity.isRemoved()) {
         throw new IllegalStateException("Cannot access a removed NPC");
      } else if (entity.ais instanceof IDataAIPathfinding && entity.ais instanceof ITacticsData && entity instanceof INpcPathfindingEntity) {
         return entity;
      } else {
         throw new IllegalStateException("NPC Pathfinding mixins are not available for this NPC");
      }
   }
}

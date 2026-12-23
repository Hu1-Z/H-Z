package bin.cnpcplus.corpse;

import bin.cnpcplus.config.CnpcPlusConfig;
import noppes.npcs.entity.EntityNPCInterface;

public final class CorpseHitbox {
   private CorpseHitbox() {
   }

   public static boolean isRestingCorpse(EntityNPCInterface npc) {
      if (npc == null) {
         return false;
      } else if (!(Boolean)CnpcPlusConfig.CORPSE_NO_COLLISION.get()) {
         return false;
      } else {
         return !npc.isKilled() ? false : npc.ais != null && npc.ais.returnToStart;
      }
   }
}

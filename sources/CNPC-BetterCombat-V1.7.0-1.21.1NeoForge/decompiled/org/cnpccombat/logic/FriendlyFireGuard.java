package org.cnpccombat.logic;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.entity.EntityNPCInterface;
import org.cnpccombat.config.CnpcCombatConfig;

public final class FriendlyFireGuard {
   private FriendlyFireGuard() {
   }

   public static boolean canDamage(LivingEntity attacker, LivingEntity target) {
      if (!CnpcCombatConfig.disableFriendlyFire()) {
         return true;
      } else if (!(attacker instanceof EntityNPCInterface npcAttacker)) {
         return attacker instanceof Player player && target instanceof EntityNPCInterface npcTarget ? !npcTarget.faction.isFriendlyToPlayer(player) : true;
      } else if (target instanceof Player player) {
         return !npcAttacker.faction.isFriendlyToPlayer(player);
      } else {
         return !(target instanceof EntityNPCInterface npcTarget)
            ? true
            : npcAttacker.faction.id != npcTarget.faction.id && npcAttacker.faction.hostileToFaction(npcTarget.faction.id);
      }
   }
}

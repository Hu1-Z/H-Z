package top.cnpcplus.quest;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class TeamKillShare {
   private static int currentVictimId = -1;
   private static final Set<UUID> HANDLED = new HashSet<>();

   private TeamKillShare() {
   }

   public static void begin(LivingEntity victim) {
      if (victim != null) {
         currentVictimId = victim.getId();
         HANDLED.clear();
      }
   }

   public static void markHandled(LivingEntity victim, Player player) {
      if (victim != null && player != null) {
         if (victim.getId() == currentVictimId) {
            HANDLED.add(player.getUUID());
         }
      }
   }

   public static boolean alreadyHandled(LivingEntity victim, Player player) {
      if (victim != null && player != null) {
         return victim.getId() != currentVictimId ? false : HANDLED.contains(player.getUUID());
      } else {
         return false;
      }
   }
}

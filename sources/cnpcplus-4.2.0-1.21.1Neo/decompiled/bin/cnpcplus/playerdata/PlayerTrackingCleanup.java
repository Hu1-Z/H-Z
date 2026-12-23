package bin.cnpcplus.playerdata;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import noppes.npcs.entity.EntityNPCInterface;

public final class PlayerTrackingCleanup {
   private PlayerTrackingCleanup() {
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (player.getServer() != null) {
            int id = player.getId();
            double r = 3.0E7;

            for (ServerLevel level : player.getServer().getAllLevels()) {
               AABB box = new AABB(-r, level.getMinBuildHeight(), -r, r, level.getMaxBuildHeight(), r);

               for (EntityNPCInterface npc : level.getEntitiesOfClass(EntityNPCInterface.class, box, e -> true)) {
                  npc.tracking.remove(id);
               }
            }
         }
      }
   }
}

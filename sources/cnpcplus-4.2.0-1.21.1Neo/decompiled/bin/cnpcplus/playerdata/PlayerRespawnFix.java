package bin.cnpcplus.playerdata;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;

public final class PlayerRespawnFix {
   private PlayerRespawnFix() {
   }

   @SubscribeEvent
   public static void onPlayerClone(Clone event) {
      if (!event.getEntity().level().isClientSide) {
         if (event.isWasDeath()) {
            ServerPlayer oldPlayer = (ServerPlayer)event.getOriginal();

            try {
               PlayerDataStore.get(oldPlayer).save(false);
            } catch (Exception var3) {
            }
         }
      }
   }
}

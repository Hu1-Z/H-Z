package bin.cnpcplus.playerdata;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;

public final class PlayerDataLifecycle {
   private PlayerDataLifecycle() {
   }

   @SubscribeEvent
   public static void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
      Player player = event.getEntity();
      if (player != null && !player.level().isClientSide) {
         PlayerDataStore.unload(player);
      }
   }
}

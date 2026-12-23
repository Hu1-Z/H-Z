package top.cnpcplus.anvil.client;

import java.util.List;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;

@EventBusSubscriber(modid = "cnpcplus", value = Dist.CLIENT)
public final class AnvilClientLifecycle {
   private AnvilClientLifecycle() {
   }

   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      AnvilClientData.set(List.of());
   }
}

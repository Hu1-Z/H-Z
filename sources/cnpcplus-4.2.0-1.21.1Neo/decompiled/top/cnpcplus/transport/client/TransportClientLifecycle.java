package top.cnpcplus.transport.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;

@EventBusSubscriber(modid = "cnpcplus", value = Dist.CLIENT)
public final class TransportClientLifecycle {
   private TransportClientLifecycle() {
   }

   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      TransportClientCache.clear();
   }
}

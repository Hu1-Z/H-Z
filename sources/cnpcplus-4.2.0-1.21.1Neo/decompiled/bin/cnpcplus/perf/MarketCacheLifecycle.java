package bin.cnpcplus.perf;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid = "cnpcplus")
public final class MarketCacheLifecycle {
   private MarketCacheLifecycle() {
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      MarketCache.clear();
      MassBlockScanState.clear();
   }
}

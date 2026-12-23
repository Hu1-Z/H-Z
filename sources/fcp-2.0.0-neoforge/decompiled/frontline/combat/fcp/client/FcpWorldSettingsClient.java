package frontline.combat.fcp.client;

import frontline.combat.fcp.FcpWorldSettings;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class FcpWorldSettingsClient {
   private FcpWorldSettingsClient() {
   }

   @SubscribeEvent
   public static void onLoggingOut(LoggingOut event) {
      FcpWorldSettings.acceptFromServer(FcpWorldSettings.Snapshot.DEFAULT);
   }
}

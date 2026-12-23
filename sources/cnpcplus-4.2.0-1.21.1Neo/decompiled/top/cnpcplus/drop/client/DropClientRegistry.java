package top.cnpcplus.drop.client;

import java.util.List;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;

@EventBusSubscriber(modid = "cnpcplus", bus = Bus.GAME, value = Dist.CLIENT)
public class DropClientRegistry {
   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      DropClientData.set(List.of());
   }
}

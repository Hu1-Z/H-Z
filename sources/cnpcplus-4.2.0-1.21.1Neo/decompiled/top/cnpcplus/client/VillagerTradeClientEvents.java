package top.cnpcplus.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import top.cnpcplus.villagertrade.EditMode;
import top.cnpcplus.villagertrade.TradeDataStore;

@EventBusSubscriber(modid = "cnpcplus", value = Dist.CLIENT)
public final class VillagerTradeClientEvents {
   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      TradeDataStore.clearClientCache();
      EditMode.active = false;
   }
}

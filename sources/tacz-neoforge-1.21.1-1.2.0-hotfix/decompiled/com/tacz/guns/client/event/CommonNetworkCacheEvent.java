package com.tacz.guns.client.event;

import com.tacz.guns.client.resource.ClientIndexManager;
import com.tacz.guns.network.message.ServerMessageSyncGunPack;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.network.CommonNetworkCache;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;

@EventBusSubscriber(value = Dist.CLIENT, modid = "tacz")
public class CommonNetworkCacheEvent {
   @SubscribeEvent
   public static void onClientPlayerLoggingIn(LoggingIn event) {
      ServerMessageSyncGunPack.clearPendingSync();
      if (!event.getConnection().isMemoryConnection()) {
         CommonAssetsManager.clearInstance();
         CommonNetworkCache.INSTANCE.clear();
         ClientIndexManager.clear();
      }
   }

   @SubscribeEvent
   public static void onClientPlayerLoggingOut(LoggingOut event) {
      ServerMessageSyncGunPack.clearPendingSync();
   }
}

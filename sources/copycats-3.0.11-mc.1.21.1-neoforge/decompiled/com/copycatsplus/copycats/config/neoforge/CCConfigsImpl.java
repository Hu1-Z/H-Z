package com.copycatsplus.copycats.config.neoforge;

import com.copycatsplus.copycats.config.CCConfigs;
import com.copycatsplus.copycats.config.CClient;
import com.copycatsplus.copycats.config.CCommon;
import com.copycatsplus.copycats.config.CServer;
import java.util.Map.Entry;
import net.createmod.catnip.config.ConfigBase;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.fml.event.config.ModConfigEvent.Reloading;

@EventBusSubscriber(modid = "copycats", bus = Bus.MOD)
public class CCConfigsImpl extends CCConfigs {
   @SubscribeEvent
   public static void onLoad(Loading event) {
      for (ConfigBase config : CONFIGS.values()) {
         if (config.specification == event.getConfig().getSpec()) {
            config.onLoad();
         }
      }
   }

   @SubscribeEvent
   public static void onReload(Reloading event) {
      for (ConfigBase config : CONFIGS.values()) {
         if (config.specification == event.getConfig().getSpec()) {
            config.onReload();
         }
      }
   }

   public static void register() {
      ModLoadingContext context = ModLoadingContext.get();
      client = register(CClient::new, Type.CLIENT);
      common = register(CCommon::new, Type.COMMON);
      server = register(CServer::new, Type.SERVER);

      for (Entry<Type, ConfigBase> pair : CONFIGS.entrySet()) {
         context.getActiveContainer().registerConfig(pair.getKey(), pair.getValue().specification);
      }
   }
}

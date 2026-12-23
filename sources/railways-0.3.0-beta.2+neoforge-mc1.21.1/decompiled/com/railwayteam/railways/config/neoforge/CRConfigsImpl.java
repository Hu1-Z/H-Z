package com.railwayteam.railways.config.neoforge;

import com.railwayteam.railways.config.CRConfigs;
import java.util.Map.Entry;
import net.createmod.catnip.config.ConfigBase;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.fml.event.config.ModConfigEvent.Reloading;

@EventBusSubscriber(bus = Bus.MOD)
public class CRConfigsImpl {
   public static void register(ModContainer container) {
      CRConfigs.registerCommon();

      for (Entry<Type, ConfigBase> pair : CRConfigs.CONFIGS.entrySet()) {
         container.registerConfig(pair.getKey(), pair.getValue().specification);
      }
   }

   @SubscribeEvent
   public static void onLoad(Loading event) {
      for (ConfigBase config : CRConfigs.CONFIGS.values()) {
         if (config.specification == event.getConfig().getSpec()) {
            config.onLoad();
         }
      }
   }

   @SubscribeEvent
   public static void onReload(Reloading event) {
      for (ConfigBase config : CRConfigs.CONFIGS.values()) {
         if (config.specification == event.getConfig().getSpec()) {
            config.onReload();
         }
      }
   }
}

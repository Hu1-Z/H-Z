package com.tacz.guns.event;

import com.tacz.guns.config.CommonConfig;
import com.tacz.guns.config.util.AmmoBlockConfigRead;
import com.tacz.guns.config.util.GunPegboardItemConfigRead;
import com.tacz.guns.config.util.HeadShotAABBConfigRead;
import com.tacz.guns.config.util.InteractKeyConfigRead;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.fml.event.config.ModConfigEvent.Reloading;

@EventBusSubscriber(bus = Bus.MOD)
public class LoadingConfigEvent {
   private static final String CONFIG_NAME = "tacz-server.toml";

   @SubscribeEvent
   public static void onLoadingConfig(Loading event) {
      if (event.getConfig().getSpec() == CommonConfig.COMMON_CONFIG_SPEC) {
         AmmoBlockConfigRead.init();
      }

      String fileName = event.getConfig().getFileName();
      if ("tacz-server.toml".equals(fileName)) {
         HeadShotAABBConfigRead.init();
         InteractKeyConfigRead.init();
         GunPegboardItemConfigRead.init();
      }
   }

   @SubscribeEvent
   public static void onReloadingConfig(Reloading event) {
      if (event.getConfig().getSpec() == CommonConfig.COMMON_CONFIG_SPEC) {
         AmmoBlockConfigRead.init();
      }

      String fileName = event.getConfig().getFileName();
      if ("tacz-server.toml".equals(fileName)) {
         HeadShotAABBConfigRead.init();
         InteractKeyConfigRead.init();
         GunPegboardItemConfigRead.init();
      }
   }
}

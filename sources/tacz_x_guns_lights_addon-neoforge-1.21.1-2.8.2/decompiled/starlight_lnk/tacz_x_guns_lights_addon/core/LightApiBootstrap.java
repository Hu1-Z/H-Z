package starlight_lnk.tacz_x_guns_lights_addon.core;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import starlight_lnk.tacz_x_guns_lights_addon.api.GunsLightsAPI;
import starlight_lnk.tacz_x_guns_lights_addon.internal.LightManager;

public final class LightApiBootstrap {
   private static final Logger LOGGER = LogUtils.getLogger();

   private LightApiBootstrap() {
   }

   public static synchronized void init() {
      if (GunsLightsAPI.isReady()) {
         LOGGER.debug("[GunLights] LightApiBootstrap.init() called twice — ignored");
      } else {
         GunsLightsAPI.bootstrap(LightManager.get());
         LOGGER.info("[GunLights] GunsLightsAPI initialized.");
      }
   }

   public static boolean isInitialized() {
      return GunsLightsAPI.isReady();
   }
}

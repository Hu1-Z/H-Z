package net.kreezcraft.mobsunscreen.platform;

import java.util.ServiceLoader;
import net.kreezcraft.mobsunscreen.MobSunscreenMod;
import net.kreezcraft.mobsunscreen.platform.services.IPlatformHelper;

public class Services {
   public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

   public static <T> T load(Class<T> clazz) {
      T loadedService = ServiceLoader.load(clazz).findFirst().orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
      MobSunscreenMod.LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
      return loadedService;
   }
}

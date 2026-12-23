package net.karto.mc2.mc2_interactivefoliage;

import com.github.razorplay01.sway.registry.SwayRegistry;
import net.karto.mc2.mc2_interactivefoliage.platform.Platform;
import net.karto.mc2.mc2_interactivefoliage.platform.neoforge.NeoforgePlatform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModTemplate {
   public static final String MOD_ID = "mc2_interactivefoliage";
   public static final String MOD_VERSION = "2.2.1";
   public static final String MOD_FRIENDLY_NAME = "MC2 - Interactive Foliage";
   public static final Logger LOGGER = LoggerFactory.getLogger("mc2_interactivefoliage");
   private static final Platform PLATFORM = createPlatformInstance();

   public static void onInitialize() {
      LOGGER.info("Initializing {} on {}", "mc2_interactivefoliage", xplat().loader());
      LOGGER.debug("{}: { version: {}; friendly_name: {} }", new Object[]{"mc2_interactivefoliage", "2.2.1", "MC2 - Interactive Foliage"});
      SwayRegistry.initialize();
   }

   public static void onRegistriesReady() {
      ModCompatRegistry.initialize();
      SwayRemovals.initialize();
   }

   public static void onInitializeClient() {
      LOGGER.info("Initializing {} Client on {}", "mc2_interactivefoliage", xplat().loader());
      LOGGER.debug("{}: { version: {}; friendly_name: {} }", new Object[]{"mc2_interactivefoliage", "2.2.1", "MC2 - Interactive Foliage"});
   }

   public static Platform xplat() {
      return PLATFORM;
   }

   private static Platform createPlatformInstance() {
      return new NeoforgePlatform();
   }
}

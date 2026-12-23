package com.github.razorplay01.sway;

import com.github.razorplay01.sway.config.SwayConfig;
import com.github.razorplay01.sway.platform.Platform;
import com.github.razorplay01.sway.platform.neoforge.NeoforgePlatform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModTemplate {
   public static final String MOD_ID = "sway";
   public static final String MOD_VERSION = "2.4.5";
   public static final String MOD_FRIENDLY_NAME = "SWAY";
   public static final Logger LOGGER = LoggerFactory.getLogger("sway");
   private static final Platform PLATFORM = createPlatformInstance();

   public static void onInitialize() {
      LOGGER.info("Initializing {} on {}", "sway", xplat().loader());
      LOGGER.debug("{}: { version: {}; friendly_name: {} }", new Object[]{"sway", "2.4.5", "SWAY"});
      SwayConfig.load();
   }

   public static void onInitializeClient() {
      LOGGER.info("Initializing Sway Client...");
   }

   public static Platform xplat() {
      return PLATFORM;
   }

   private static Platform createPlatformInstance() {
      return new NeoforgePlatform();
   }
}

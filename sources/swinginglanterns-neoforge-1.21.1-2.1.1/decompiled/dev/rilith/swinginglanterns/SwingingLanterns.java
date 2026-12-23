package dev.rilith.swinginglanterns;

import com.mojang.logging.LogUtils;
import dev.rilith.swinginglanterns.config.ConfigReadme;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.LanternOverrideConfig;
import dev.rilith.swinginglanterns.config.RaycastIgnoreConfig;
import dev.rilith.swinginglanterns.util.StateFacts;
import org.slf4j.Logger;

public final class SwingingLanterns {
   public static final String MOD_ID = "swinginglanterns";
   public static final Logger LOGGER = LogUtils.getLogger();
   public static LanternConfig CONFIG;
   public static LanternOverrideConfig LANTERN_OVERRIDE_CONFIG;
   public static RaycastIgnoreConfig RAYCAST_IGNORE_CONFIG;
   public static boolean DEDICATED_SERVER;

   private SwingingLanterns() {
   }

   public static void init(boolean isClient, boolean dedicatedServer) {
      DEDICATED_SERVER = dedicatedServer;
      CONFIG = LanternConfig.load();
      LANTERN_OVERRIDE_CONFIG = LanternOverrideConfig.load();
      StateFacts.invalidate();
      if (isClient) {
         RAYCAST_IGNORE_CONFIG = RaycastIgnoreConfig.load();
         ConfigReadme.ensurePresent();
      } else {
         RAYCAST_IGNORE_CONFIG = null;
         RaycastIgnoreConfig.removeIfPresent();
         ConfigReadme.removeIfPresent();
      }
   }
}

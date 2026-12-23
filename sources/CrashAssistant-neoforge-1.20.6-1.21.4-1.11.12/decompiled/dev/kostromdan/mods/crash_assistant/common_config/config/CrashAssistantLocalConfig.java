package dev.kostromdan.mods.crash_assistant.common_config.config;

import crash_assistant_relocated_libs.jexl3.annotations.NoJexl;
import crash_assistant_relocated_libs.nightconfig.core.file.FileConfig;
import crash_assistant_relocated_libs.nightconfig.json.JsonFormat;
import dev.kostromdan.mods.crash_assistant.common_config.loading_utils.JarInJarHelper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CrashAssistantLocalConfig {
   private static final FileConfig config;
   private static final Path CONFIG_PATH = Paths.get("local", "crash_assistant", "local_config.json");

   @NoJexl
   public static void load() {
      try {
         config.load();
      } catch (Exception e) {
         JarInJarHelper.LOGGER.error("Failed to load local_config.json... Resetting.", e);
         config.clear();
      }
   }

   @NoJexl
   public static void save() {
      config.save();
   }

   public static boolean getBoolean(String key) {
      return config.<Boolean>get(key);
   }

   public static Object get(String key) {
      return config.get(key);
   }

   public static void set(String key, Object value) {
      config.set(key, value);
      save();
   }

   @NoJexl
   public static void clearAll() {
      config.clear();
      save();
   }

   static {
      try {
         Files.createDirectories(CONFIG_PATH.getParent());
      } catch (Exception var1) {
      }

      config = FileConfig.builder(CONFIG_PATH, JsonFormat.fancyInstance()).build();
      load();
   }
}

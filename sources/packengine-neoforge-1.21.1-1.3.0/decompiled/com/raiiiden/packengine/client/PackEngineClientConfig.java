package com.raiiiden.packengine.client;

import com.mojang.logging.LogUtils;
import com.raiiiden.packengine.platform.Platform;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.slf4j.Logger;

public final class PackEngineClientConfig {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String FILE = "packengine-client.properties";
   private static boolean loaded;
   private static boolean hitstop = true;
   private static int hitstopMs = 70;
   private static boolean cameraKick = true;

   private PackEngineClientConfig() {
   }

   public static boolean hitstop() {
      load();
      return hitstop;
   }

   public static int hitstopMs() {
      load();
      return hitstopMs;
   }

   public static boolean cameraKick() {
      load();
      return cameraKick;
   }

   public static void load() {
      if (!loaded) {
         loadNow();
      }
   }

   private static synchronized void loadNow() {
      if (!loaded) {
         loaded = true;
         Path file = Platform.get().gameDir().resolve("config").resolve("packengine-client.properties");
         Properties props = new Properties();
         if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
               props.load(reader);
            } catch (IOException e) {
               LOGGER.warn("PackEngine: could not read {}, using defaults", file, e);
            }
         }

         hitstop = bool(props, "hitstop", hitstop);
         hitstopMs = Math.max(0, Math.min(500, integer(props, "hitstop_ms", hitstopMs)));
         cameraKick = bool(props, "camera_kick", cameraKick);
         if (!Files.isRegularFile(file)) {
            write(file);
         }
      }
   }

   private static void write(Path file) {
      try {
         Files.createDirectories(file.getParent());

         try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("# PackEngine client settings. Restart the game after changing them.\n");
            writer.write("\n# Freeze your own weapon animation for a moment when a melee hit lands.\n");
            writer.write("hitstop=" + hitstop + "\n");
            writer.write("# How long the freeze lasts, in milliseconds (0 to 500).\n");
            writer.write("hitstop_ms=" + hitstopMs + "\n");
            writer.write("\n# Let weapon packs nudge your view when a hit lands (their camera_kick).\n");
            writer.write("camera_kick=" + cameraKick + "\n");
         }
      } catch (IOException e) {
         LOGGER.warn("PackEngine: could not write {}", file, e);
      }
   }

   private static boolean bool(Properties props, String key, boolean fallback) {
      String value = props.getProperty(key);
      if (value == null) {
         return fallback;
      } else {
         value = value.trim();
         if (value.equalsIgnoreCase("true")) {
            return true;
         } else {
            return value.equalsIgnoreCase("false") ? false : fallback;
         }
      }
   }

   private static int integer(Properties props, String key, int fallback) {
      String value = props.getProperty(key);
      if (value == null) {
         return fallback;
      }

      try {
         return Integer.parseInt(value.trim());
      } catch (NumberFormatException e) {
         return fallback;
      }
   }
}

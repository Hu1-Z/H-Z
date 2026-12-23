package com.railwayteam.railways.util.client;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.config.CRConfigs;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class ShutdownWatchdog {
   private static final long TIMEOUT_SECONDS = Long.getLong("railways.shutdownWatchdogSeconds", 8L);

   private ShutdownWatchdog() {
   }

   public static void arm() {
      if (TIMEOUT_SECONDS > 0L) {
         String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
         if (os.contains("linux")) {
            if (Files.exists(Path.of("/proc/driver/nvidia/version"))) {
               Runtime.getRuntime().addShutdownHook(new Thread(ShutdownWatchdog::onShutdown, "Railways NVIDIA shutdown watchdog"));
               Railways.LOGGER.info("[watchdog] armed (pid={}, timeout={}s)", ProcessHandle.current().pid(), TIMEOUT_SECONDS);
            }
         }
      }
   }

   private static void onShutdown() {
      if (!(Boolean)CRConfigs.client().nvidiaShutdownWatchdog.get()) {
         Railways.LOGGER.info("[watchdog] disabled via config; not force-killing");
      } else {
         long pid = ProcessHandle.current().pid();
         Railways.LOGGER.info("[watchdog] shutdown started; force-killing pid {} if still alive in {}s", pid, TIMEOUT_SECONDS);

         try {
            String readStart = "awk '{print $22}' /proc/" + pid + "/stat 2>/dev/null";
            String script = "S=$(" + readStart + "); sleep " + TIMEOUT_SECONDS + "; [ -n \"$S\" ] && [ \"$S\" = \"$(" + readStart + ")\" ] && kill -9 " + pid;
            new ProcessBuilder("sh", "-c", script).start();
         } catch (Exception e) {
            Railways.LOGGER.error("[watchdog] failed to spawn external killer", e);
         }
      }
   }
}

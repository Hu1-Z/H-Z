package dev.kostromdan.mods.crash_assistant.common_config.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

public class ProcessHandleMacOSImpl extends ProcessHandleUnixAbstractImpl {
   private static final DateTimeFormatter PS_LSTART = DateTimeFormatter.ofPattern("EEE MMM d HH:mm:ss yyyy", Locale.ENGLISH);
   private static final ZoneId LOCAL_ZONE = ZoneId.systemDefault();

   @Override
   public Optional<String> getCurrentProcessCommand() {
      return this.getExecutablePath(this.getCurrentProcessId());
   }

   @Override
   public long getCurrentProcessStartTime() {
      return this.getProcessStartTime(this.getCurrentProcessId());
   }

   @Override
   public long getProcessStartTime(long pid) {
      try {
         if (!this.isProcessAlive(pid)) {
            return -1L;
         } else {
            String lstart = execAndReadFirst("ps", "-p", String.valueOf(pid), "-o", "lstart=");
            if (lstart != null && !lstart.trim().isEmpty()) {
               LocalDateTime ldt = LocalDateTime.parse(lstart.trim(), PS_LSTART);
               return ldt.atZone(LOCAL_ZONE).toInstant().toEpochMilli();
            } else {
               return 0L;
            }
         }
      } catch (Throwable ignored) {
         return 0L;
      }
   }

   private Optional<String> getExecutablePath(long pid) {
      try {
         Process p = new ProcessBuilder("lsof", "-p", String.valueOf(pid), "-a", "-d", "txt", "-Fn").redirectErrorStream(true).start();

         try {
            String line;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
               while ((line = br.readLine()) != null) {
                  if (line.startsWith("n") && line.length() > 1) {
                     return Optional.of(line.substring(1));
                  }
               }
            }
         } finally {
            p.destroy();
         }
      } catch (Throwable var30) {
      }

      String javaHome = System.getProperty("java.home");
      if (javaHome != null && !javaHome.isEmpty()) {
         Path cmd = Paths.get(javaHome, "bin", "java");
         if (Files.isExecutable(cmd)) {
            return Optional.of(cmd.toString());
         }
      }

      return Optional.empty();
   }
}

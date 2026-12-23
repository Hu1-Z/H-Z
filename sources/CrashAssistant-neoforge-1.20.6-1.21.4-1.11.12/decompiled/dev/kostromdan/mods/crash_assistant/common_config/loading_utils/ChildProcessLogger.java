package dev.kostromdan.mods.crash_assistant.common_config.loading_utils;

import dev.kostromdan.mods.crash_assistant.common_config.utils.ProcessHelper;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Timer;
import java.util.TimerTask;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChildProcessLogger extends Thread {
   private final InputStream is;
   private final ChildProcessLogger.Level logLevel;
   public ChildProcessLogger anotherChildProcessLogger;
   private static Process crashAssistantAppProcess;
   private static final Logger LOGGER = LogManager.getLogger("ChildProcessLogger");

   public ChildProcessLogger(InputStream is, ChildProcessLogger.Level logLevel) {
      this.setDaemon(true);
      this.setName("CrashAssistantApp process logger");
      this.is = is;
      this.logLevel = logLevel;
   }

   @Override
   public void run() {
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(this.is))) {
         while (!Thread.currentThread().isInterrupted()) {
            boolean readerReady;
            synchronized (ChildProcessLogger.class) {
               readerReady = reader.ready();
               if (!readerReady && !crashAssistantAppProcess.isAlive()) {
                  if (this.anotherChildProcessLogger.isInterrupted()) {
                     if (crashAssistantAppProcess.exitValue() != 0) {
                        LOGGER.error(
                           "CrashAssistantApp failed to start with exit code: "
                              + crashAssistantAppProcess.exitValue()
                              + "\nCrash Assistant won't work.\nThis won't cause any issues to the main game process, just Crash Assistant won't popup after crash.\nPlease report to https://github.com/KostromDan/Crash-Assistant/issues"
                        );
                     } else {
                        LOGGER.info("CrashAssistantApp process successfully started.");
                     }

                     return;
                  }

                  this.interrupt();
                  return;
               }
            }

            if (!readerReady) {
               Thread.sleep(50L);
            } else {
               String line = reader.readLine();
               if (line == null) {
                  return;
               }

               if (this.logLevel == ChildProcessLogger.Level.INFO) {
                  LOGGER.info(line);
               } else {
                  LOGGER.error(line);
               }
            }
         }

         return;
      } catch (IOException e) {
         LOGGER.error("Error while reading CrashAssistantApp process stream:", e);
      } catch (InterruptedException var23) {
      }
   }

   public static void captureOutput(Process p) {
      crashAssistantAppProcess = p;
      final ChildProcessLogger err = new ChildProcessLogger(p.getErrorStream(), ChildProcessLogger.Level.ERROR);
      final ChildProcessLogger out = new ChildProcessLogger(p.getInputStream(), ChildProcessLogger.Level.INFO);
      err.anotherChildProcessLogger = out;
      out.anotherChildProcessLogger = err;
      err.start();
      out.start();
      new Timer().schedule(new TimerTask() {
         @Override
         public void run() {
            err.interrupt();
            out.interrupt();
            Path startingErrorPtah = Paths.get("logs", "crash_assistant", "app_start_error.txt");
            if (startingErrorPtah.toFile().exists() && startingErrorPtah.toFile().lastModified() >= ProcessHelper.getCurrentProcessStartTime()) {
               try {
                  ChildProcessLogger.LOGGER.error(new String(Files.readAllBytes(startingErrorPtah), StandardCharsets.UTF_8));
               } catch (IOException e) {
                  throw new RuntimeException(e);
               }
            }
         }
      }, 3000L);
   }

   public enum Level {
      INFO,
      ERROR;
   }
}

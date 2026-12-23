package com.euphoriapatches.euphoria_patcher.logging;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.config.ConfigHandler;
import com.euphoriapatches.euphoria_patcher.integration.sodium.SodiumConsole;
import com.euphoriapatches.euphoria_patcher.util.mod.ClipboardManager;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import com.euphoriapatches.shadow.org.apache.commons.io.FileUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EuphoriaLogger {
   private static Logger logger;
   private static boolean log4jAvailable = true;
   public static final String ERROR_LOG_FILE_NAME = "_0EUPHORIA_PATCHES_ERROR_LOGS.txt";
   private final Path errorLogFilePath = EuphoriaPatcher.shaderpacks.resolve("_0EUPHORIA_PATCHES_ERROR_LOGS.txt");
   private boolean isSodiumInstalled;
   private boolean shouldCreateErrorLog = true;
   private boolean sodiumHeaderShown = false;
   private final List<String> errorMessages = new ArrayList<>();
   private int lastProcessedErrorCount = 0;
   private boolean hasErrors = false;
   private Timer errorShaderTimer = null;
   private boolean errorShaderScheduled = false;
   private static final int ERROR_COLLECTION_DELAY_MS = 4000;
   private final Object errorCollectionLock = new Object();
   private String lastErrorURL = null;
   private final boolean doErrorClipboardCopy;
   private boolean errorURLAlreadyCopied = false;
   private static final int SPAM_PROTECTION_QUEUE_SIZE = 100;
   private final LogMessageQueue logMessageQueue = new LogMessageQueue(100);

   public EuphoriaLogger() {
      this.isSodiumInstalled = false;
      this.doErrorClipboardCopy = ModLoaderSpecifics.isInstance("Fabric")
         || ModLoaderSpecifics.isInstance("NeoForge")
         || ModLoaderSpecifics.isInstance("Forge");
   }

   public void checkAndSetupSodiumLogging() {
      this.isSodiumInstalled = SodiumConsole.isSodiumAvailable();
      if (this.isSodiumInstalled) {
         debugLog("[EuphoriaLogger] Sodium found, using Sodium logging!");
      }
   }

   public void log(int messageLevel, int messageFadeTimer, String message) {
      if (!this.shouldSuppressMessage(message)) {
         String loggingMessage = "EuphoriaPatcher: " + message;
         if (messageLevel == -1) {
            loggingMessage = "\n \n" + loggingMessage + "\n\n ";
         }

         if (this.isSodiumInstalled && messageFadeTimer > 0) {
            String sodiumMessage = this.sodiumHeaderShown ? message : "EuphoriaPatcher: " + message;
            if (messageLevel == -1) {
               sodiumMessage = "\n \n" + sodiumMessage + "\n\n ";
            }

            SodiumConsole.logMessage(messageLevel, messageFadeTimer, sodiumMessage);
            this.sodiumHeaderShown = true;
         }

         switch (messageLevel) {
            case 0:
            case 1:
               if (log4jAvailable && logger != null) {
                  logger.info(loggingMessage);
               } else {
                  System.out.println("[INFO] " + loggingMessage);
               }
               break;
            case 2:
               if (log4jAvailable && logger != null) {
                  logger.warn(loggingMessage);
               } else {
                  System.out.println("[WARN] " + loggingMessage);
               }

               if (messageFadeTimer > 0) {
                  this.appendToErrorLogFile("[WARNING] " + loggingMessage);
                  this.collectErrorMessage(loggingMessage);
               }
               break;
            case 3:
               if (log4jAvailable && logger != null) {
                  logger.error(loggingMessage);
               } else {
                  System.err.println("[ERROR] " + loggingMessage);
               }

               if (messageFadeTimer > 0) {
                  this.appendToErrorLogFile("[ERROR] " + loggingMessage);
                  this.collectErrorMessage(loggingMessage);
                  if (this.doErrorClipboardCopy) {
                     String url = this.extractURL(message);
                     if (url != null) {
                        synchronized (this.errorCollectionLock) {
                           this.errorURLAlreadyCopied = false;
                           this.lastErrorURL = url;
                           debugLog("[EuphoriaLogger] Stored error URL for clipboard: " + this.lastErrorURL);
                        }
                     }
                  }
               }
               break;
            default:
               System.out.println(loggingMessage);
         }

         if (message.contains("Have fun developing Euphoria Patches!") || message.contains("Thank you for using Euphoria Patches - SpacEagle17")) {
            this.deleteErrorLogFile();
         }
      }
   }

   public void log(int messageLevel, String message) {
      int[] fadeTimers = new int[]{0, 4, 8, 16};
      int messageFadeTimer = messageLevel >= 0 && messageLevel < fadeTimers.length ? fadeTimers[messageLevel] : 0;
      this.log(messageLevel, messageFadeTimer, message);
   }

   private boolean shouldSuppressMessage(String message) {
      LogMessage logMessage = new LogMessage(message);
      int count = this.logMessageQueue.getOccurrenceCount(logMessage);
      if (count == -1) {
         this.logMessageQueue.add(logMessage);
         return false;
      } else {
         return count > 3;
      }
   }

   private void collectErrorMessage(String message) {
      synchronized (this.errorCollectionLock) {
         this.errorMessages.add(message);
         this.hasErrors = true;
         debugLog("[EuphoriaLogger] Collected error #" + this.errorMessages.size() + ": " + message);
         debugLog("[EuphoriaLogger] lastProcessedErrorCount = " + this.lastProcessedErrorCount);
         if (this.errorMessages.size() == 1) {
            debugLog("[EuphoriaLogger] First error, scheduling initial generation");
            this.scheduleErrorShaderGeneration();
         } else if (this.errorMessages.size() >= 10 && this.errorMessages.size() - this.lastProcessedErrorCount >= 5) {
            debugLog("[EuphoriaLogger] Many errors collected, generating immediately");
            this.cancelScheduledErrorShader();
            ErrorShaderGenerator.generateErrorShader(this.errorMessages);
            this.lastProcessedErrorCount = this.errorMessages.size();
            this.scheduleErrorShaderGeneration();
         } else if (!this.errorShaderScheduled && this.errorMessages.size() > this.lastProcessedErrorCount) {
            debugLog("[EuphoriaLogger] New errors detected and no timer active, scheduling update");
            this.scheduleErrorShaderGeneration();
         }
      }
   }

   private void scheduleErrorShaderGeneration() {
      synchronized (this.errorCollectionLock) {
         if (this.errorShaderScheduled) {
            debugLog("[EuphoriaLogger] Timer already scheduled, skipping");
         } else {
            this.cancelScheduledErrorShader();
            this.errorShaderTimer = new Timer("ErrorShaderTimer", true);
            this.errorShaderTimer
               .schedule(
                  new TimerTask() {
                     @Override
                     public void run() {
                        synchronized (EuphoriaLogger.this.errorCollectionLock) {
                           EuphoriaLogger.debugLog(
                              "[EuphoriaLogger] Timer firing: messages="
                                 + EuphoriaLogger.this.errorMessages.size()
                                 + ", lastProcessed="
                                 + EuphoriaLogger.this.lastProcessedErrorCount
                           );
                           if (EuphoriaLogger.this.hasErrors && EuphoriaLogger.this.errorMessages.size() > EuphoriaLogger.this.lastProcessedErrorCount) {
                              EuphoriaLogger.debugLog("[EuphoriaLogger] Generating shader with " + EuphoriaLogger.this.errorMessages.size() + " messages");
                              ErrorShaderGenerator.generateErrorShader(EuphoriaLogger.this.errorMessages);
                              EuphoriaLogger.this.lastProcessedErrorCount = EuphoriaLogger.this.errorMessages.size();
                           }

                           if (EuphoriaLogger.this.doErrorClipboardCopy
                              && EuphoriaLogger.this.lastErrorURL != null
                              && !EuphoriaLogger.this.errorURLAlreadyCopied) {
                              EuphoriaLogger.debugLog("[EuphoriaLogger] Handing error URL to ClipboardManager: " + EuphoriaLogger.this.lastErrorURL);
                              ClipboardManager.schedule(EuphoriaLogger.this.lastErrorURL);
                              EuphoriaLogger.this.errorURLAlreadyCopied = true;
                           }

                           EuphoriaLogger.this.errorShaderScheduled = false;
                           EuphoriaLogger.this.scheduleErrorShaderGeneration();
                        }
                     }
                  },
                  4000L
               );
            this.errorShaderScheduled = true;
            debugLog("[EuphoriaLogger] Scheduled error shader generation in 4 seconds");
         }
      }
   }

   private void cancelScheduledErrorShader() {
      if (this.errorShaderTimer != null) {
         this.errorShaderTimer.cancel();
         this.errorShaderTimer = null;
         this.errorShaderScheduled = false;
      }
   }

   public void checkErrorLogFileAndAddSeparator() {
      if (this.shouldCreateErrorLog) {
         try {
            if (Files.exists(this.errorLogFilePath)) {
               String separator = "\n--------------------------------------\nRestart happened\n--------------------------------------\n";
               Files.write(this.errorLogFilePath, separator.getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
               this.log(0, "Added restart separator to error log file");
            }
         } catch (IOException e) {
            this.log(0, "Failed to add restart separator to error log file: " + e.getMessage());
         }
      }
   }

   private void appendToErrorLogFile(String message) {
      if (this.shouldCreateErrorLog) {
         try {
            if (!Files.exists(this.errorLogFilePath.getParent())) {
               Files.createDirectories(this.errorLogFilePath.getParent());
            }

            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(new Date());
            String logEntry = timestamp + " " + message + System.lineSeparator();
            StandardOpenOption option = Files.exists(this.errorLogFilePath) ? StandardOpenOption.APPEND : StandardOpenOption.CREATE;
            Files.write(this.errorLogFilePath, logEntry.getBytes(StandardCharsets.UTF_8), option);
         } catch (IOException e) {
            this.log(0, "Failed to write to error log file: " + e.getMessage());
         }
      }
   }

   private void deleteErrorLogFile() {
      synchronized (this.errorCollectionLock) {
         try {
            if (Files.exists(this.errorLogFilePath)) {
               Files.delete(this.errorLogFilePath);
               this.log(0, "Deleted error log file as shader was successfully installed");
               this.shouldCreateErrorLog = false;
            }

            Path errorShaderPath = EuphoriaPatcher.shaderpacks.resolve("_0EuphoriaPatches_ErrorShader");
            if (Files.exists(errorShaderPath)) {
               FileUtils.deleteDirectory(errorShaderPath.toFile());
               this.log(0, "Deleted error shader as installation was successful");
            }

            this.errorMessages.clear();
            this.hasErrors = false;
            this.lastProcessedErrorCount = 0;
            this.cancelScheduledErrorShader();
         } catch (IOException e) {
            this.log(0, "Failed to delete error log file: " + e.getMessage());
         }
      }
   }

   public static void debugLog(String message) {
      if (ConfigHandler.doDebugLogging) {
         EuphoriaPatcher.log(0, message);
      }
   }

   public static String getStackTrace(Exception e) {
      StringBuilder sb = new StringBuilder();
      sb.append(e.getClass().getName()).append(": ").append(e.getMessage()).append("\n");

      for (StackTraceElement element : e.getStackTrace()) {
         sb.append("  at ").append(element.toString()).append("\n");
      }

      return sb.toString();
   }

   private String extractURL(String message) {
      String[] words = message.split("\\s+");

      for (String word : words) {
         if (word.startsWith("http://") || word.startsWith("https://")) {
            String url = word.replaceAll("[,;:.)!]+$", "");
            debugLog("[EuphoriaLogger] Extracted URL from error message: " + url);
            return url;
         }
      }

      return null;
   }

   static {
      try {
         logger = LogManager.getLogger("euphoria_patcher");
      } catch (NoClassDefFoundError | Exception e) {
         log4jAvailable = false;
         System.out.println("[EuphoriaLogger] Log4j not available, using System.out fallback");
      }
   }
}

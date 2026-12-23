package org.admany.quantified.core.common.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.Locale;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;

public final class QuantifiedLogging {
   private static final String LOGGER_NAMESPACE = "org.admany.quantified";
   private static final Pattern CONSOLE_PATTERN = Pattern.compile("(?m)^\\s*\"logToConsole\"\\s*:\\s*(true|false)\\s*,?\\s*$", 2);
   private static final Pattern LEVEL_PATTERN = Pattern.compile("(?m)^\\s*\"logLevel\"\\s*:\\s*\"([^\"]+)\"\\s*,?\\s*$", 2);

   private QuantifiedLogging() {
   }

   public static void configure(Logger bootstrapLogger, MultithreadingConfig.Config config) {
      boolean enabled = config == null || config.logToConsole;
      String level = config == null ? "INFO" : config.logLevel;
      apply(bootstrapLogger, enabled, level);
   }

   public static void configureFromFile(Path configRoot) {
      if (configRoot != null) {
         Path[] candidates = new Path[]{
            configRoot.resolve("QuantifiedAPI").resolve("quantified_config.json"),
            configRoot.resolve("quantified").resolve("quantified_config.json"),
            configRoot.getParent() == null ? null : configRoot.getParent().resolve("QuantifiedAPI").resolve("quantified_config.json")
         };

         for (Path candidate : candidates) {
            if (candidate != null && Files.isRegularFile(candidate)) {
               try {
                  String text = Files.readString(candidate, StandardCharsets.UTF_8);
                  Matcher console = CONSOLE_PATTERN.matcher(text);
                  Matcher level = LEVEL_PATTERN.matcher(text);
                  boolean enabled = !console.find() || Boolean.parseBoolean(console.group(1));
                  String configuredLevel = level.find() ? level.group(1) : "INFO";
                  apply(null, enabled, configuredLevel);
               } catch (IOException var11) {
               }

               return;
            }
         }
      }
   }

   private static void apply(Logger bootstrapLogger, boolean enabled, String configuredLevel) {
      String levelName = normalize(configuredLevel);
      Level julLevel = julLevel(levelName, enabled);
      configureJul(julLevel);
      configureLog4j(enabled ? levelName : "OFF");
      if (bootstrapLogger != null && bootstrapLogger.isDebugEnabled()) {
         bootstrapLogger.debug("Quantified logging set to {} ({})", enabled ? "on" : "off", levelName);
      }
   }

   private static String normalize(String configuredLevel) {
      if (configuredLevel == null) {
         return "INFO";
      }

      return switch (configuredLevel.trim().toUpperCase(Locale.ROOT)) {
         case "TRACE" -> "TRACE";
         case "DEBUG" -> "DEBUG";
         case "WARN", "WARNING" -> "WARN";
         case "ERROR" -> "ERROR";
         default -> "INFO";
      };
   }

   private static Level julLevel(String levelName, boolean enabled) {
      if (!enabled) {
         return Level.OFF;
      }

      return switch (levelName) {
         case "TRACE" -> Level.FINEST;
         case "DEBUG" -> Level.FINE;
         case "WARN" -> Level.WARNING;
         case "ERROR" -> Level.SEVERE;
         default -> Level.INFO;
      };
   }

   private static void configureJul(Level level) {
      java.util.logging.Logger namespace = java.util.logging.Logger.getLogger("org.admany.quantified");
      namespace.setLevel(level);
      Enumeration<String> names = LogManager.getLogManager().getLoggerNames();

      while (names.hasMoreElements()) {
         String name = names.nextElement();
         if (name != null && (name.equals("org.admany.quantified") || name.startsWith("org.admany.quantified."))) {
            java.util.logging.Logger logger = java.util.logging.Logger.getLogger(name);
            logger.setLevel(level);

            for (Handler handler : logger.getHandlers()) {
               handler.setLevel(level);
            }
         }
      }
   }

   private static void configureLog4j(String levelName) {
      try {
         Class<?> configurator = Class.forName("org.apache.logging.log4j.core.config.Configurator");
         Class<?> levelClass = Class.forName("org.apache.logging.log4j.Level");
         Object level = levelClass.getField(levelName).get(null);
         configurator.getMethod("setLevel", String.class, levelClass).invoke(null, "org.admany.quantified", level);
      } catch (Throwable var4) {
      }
   }
}

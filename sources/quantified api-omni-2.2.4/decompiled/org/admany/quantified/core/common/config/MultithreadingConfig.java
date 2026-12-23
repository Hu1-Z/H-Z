package org.admany.quantified.core.common.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.admany.quantified.api.compute.GpuBackendPreference;
import org.admany.quantified.core.common.util.QuantifiedPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MultithreadingConfig {
   public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public static MultithreadingConfig.Config CONFIG;
   public static Logger LOGGER;
   private static final MultithreadingConfig.ConfigSchema CONFIG_SCHEMA = buildConfigSchema();

   public static boolean isDedicatedServerEnv() {
      try {
         Class<?> fmlEnv = Class.forName("net.minecraftforge.fml.loading.FMLEnvironment");
         Field distField = fmlEnv.getField("dist");
         Object dist = distField.get(null);
         Class<?> distCls = Class.forName("net.minecraftforge.api.distmarker.Dist");
         Object dedicated = resolveEnum(distCls, "DEDICATED_SERVER");
         if (dist != null && dist.equals(dedicated)) {
            return true;
         }
      } catch (Throwable var6) {
      }

      try {
         Class<?> hooks = Class.forName("net.minecraftforge.server.ServerLifecycleHooks");
         Object server = hooks.getMethod("getCurrentServer").invoke(null);
         if (server != null) {
            Boolean single = (Boolean)server.getClass().getMethod("isSingleplayer").invoke(server);
            return !single;
         }
      } catch (Throwable var5) {
      }

      return false;
   }

   public static boolean isGpuAccelerationEnabled() {
      return CONFIG == null || CONFIG.enableGpuAcceleration;
   }

   public static MultithreadingConfig.Config loadOrCreateConfig(Logger logger) {
      Path configPath = QuantifiedPaths.getConfigFile();
      String path = configPath.toString();
      Path legacyConfigPath = null;
      Path legacyRootConfigPath = null;
      String legacyPath = "";

      try {
         Class<?> paths = Class.forName("net.minecraftforge.fml.loading.FMLPaths");
         Object cfg = paths.getField("CONFIGDIR").get(null);
         Path cfgPath = null;
         if (cfg instanceof Path) {
            cfgPath = (Path)cfg;
         } else {
            try {
               cfgPath = (Path)cfg.getClass().getMethod("get").invoke(cfg);
            } catch (Throwable var24) {
            }
         }

         if (cfgPath != null) {
            legacyPath = cfgPath.resolve("quantified.json").toString();
            legacyConfigPath = cfgPath.resolve("quantified").resolve("quantified_config.json");
         }

         Object game = paths.getField("GAMEDIR").get(null);
         Path gamePath = null;
         if (game instanceof Path) {
            gamePath = (Path)game;
         } else {
            try {
               gamePath = (Path)game.getClass().getMethod("get").invoke(game);
            } catch (Throwable var23) {
            }
         }

         if (gamePath != null) {
            legacyRootConfigPath = gamePath.resolve("QuantifiedAPI").resolve("quantified_config.json");
         }
      } catch (Throwable var25) {
      }

      boolean physIsServer = false;

      try {
         Class<?> fmlEnv = Class.forName("net.minecraftforge.fml.loading.FMLEnvironment");
         Field distField = fmlEnv.getField("dist");
         Object dist = distField.get(null);
         Class<?> distCls = Class.forName("net.minecraftforge.api.distmarker.Dist");
         Object dedicated = resolveEnum(distCls, "DEDICATED_SERVER");
         physIsServer = dist != null && dist.equals(dedicated);
      } catch (Throwable ignored) {
         physIsServer = false;
      }

      boolean detectedServer = isDedicatedServerEnv();
      if (!detectedServer) {
      }

      Logger log = logger != null ? logger : LoggerFactory.getLogger(MultithreadingConfig.class);
      if (!physIsServer && detectedServer) {
         log.warn("Physical side is CLIENT but detected server environment - config may have unexpected defaults");
      }

      try {
         QuantifiedPaths.migrateLegacyConfig(legacyConfigPath);
         QuantifiedPaths.migrateLegacyConfig(legacyRootConfigPath);
         File configFile = configPath.toFile();
         if (configFile.exists()) {
            try (FileReader reader = new FileReader(configFile)) {
               StringBuilder content = new StringBuilder();
               char[] buffer = new char[1024];

               int bytesRead;
               while ((bytesRead = reader.read(buffer)) != -1) {
                  content.append(buffer, 0, bytesRead);
               }

               String contentStr = content.toString();
               if (contentStr.startsWith("/*")) {
                  int headerEnd = contentStr.indexOf("*/");
                  if (headerEnd != -1) {
                     contentStr = contentStr.substring(headerEnd + 2).trim();
                     if (contentStr.startsWith("\n")) {
                        contentStr = contentStr.substring(1);
                     }
                  }
               }

               StringBuilder cleanJson = new StringBuilder();
               String[] lines = contentStr.split("\n");

               for (String line : lines) {
                  String trimmed = line.trim();
                  if (!trimmed.startsWith("//") && !trimmed.isEmpty()) {
                     cleanJson.append(line).append("\n");
                  }
               }

               contentStr = cleanJson.toString().trim();
               JsonObject jsonData = (JsonObject)GSON.fromJson(contentStr, JsonObject.class);
               if (jsonData != null) {
                  boolean boxedFirst = looksLikeBoxedConfig(jsonData);
                  CONFIG = boxedFirst ? parseBoxedConfig(jsonData) : parseFlatConfig(jsonData);
                  if (CONFIG != null) {
                     validateAndSetDefaults(CONFIG, detectedServer);
                     log.info("Loaded " + (boxedFirst ? "boxed" : "flat") + " configuration from " + path);
                     logGpuConfiguration(log);
                     return CONFIG;
                  }

                  CONFIG = boxedFirst ? parseFlatConfig(jsonData) : parseBoxedConfig(jsonData);
                  if (CONFIG != null) {
                     validateAndSetDefaults(CONFIG, detectedServer);
                     log.info("Loaded " + (boxedFirst ? "flat" : "boxed") + " configuration from " + path);
                     logGpuConfiguration(log);
                     return CONFIG;
                  }
               }
            } catch (Exception e) {
               log.error("Failed to load config from " + path + ", creating backup and using defaults", e);
               backupConfigFile(path);
            }
         }

         migrateLegacyConfigIfNeeded(legacyPath, path);
         CONFIG = new MultithreadingConfig.Config();
         validateAndSetDefaults(CONFIG, detectedServer);
         writePrettyJsonConfig(CONFIG);
         log.info("Created new configuration file at " + path);
      } catch (Exception e) {
         log.error("Failed to load/create config, using defaults", e);
         CONFIG = new MultithreadingConfig.Config();
         validateAndSetDefaults(CONFIG, detectedServer);
      }

      log.info(
         "Final config loaded: developerDashboard="
            + CONFIG.developerDashboard
            + ", developerMode="
            + CONFIG.developerMode
            + ", port="
            + CONFIG.developerDashboardPort
            + ", host="
            + CONFIG.developerDashboardHost
      );
      logGpuConfiguration(log);
      return CONFIG;
   }

   private static void logGpuConfiguration(Logger log) {
      MultithreadingConfig.Config config = CONFIG;
      if (config != null) {
         log.info(
            "Quantified GPU config: enabled="
               + config.enableGpuAcceleration
               + ", preferredBackend="
               + config.preferredGpuBackend
               + ", vulkanDevice="
               + config.vulkanDeviceId
               + ", openclDevice="
               + config.openclDeviceId
               + ", forceOpenCL="
               + config.openclForced
         );
      }
   }

   private static void validateAndSetDefaults(MultithreadingConfig.Config config, boolean isServer) {
      if (isServer && config.developerStressTest) {
         config.developerStressTest = false;
      }

      config.metricsExportPath = normalizeLegacyPath(config.metricsExportPath, "metrics/");
      config.debugLogFile = normalizeLegacyPath(config.debugLogFile, "debug.log");
   }

   private static void migrateLegacyConfigIfNeeded(String legacyPath, String newPath) {
      try {
         File legacyFile = new File(legacyPath);
         if (legacyFile.exists() && !QuantifiedPaths.getConfigFile().toFile().exists()) {
            LOGGER.info("Migrating legacy config from " + legacyPath + " to " + newPath);

            try (FileReader reader = new FileReader(legacyFile)) {
               JsonObject legacyData = (JsonObject)GSON.fromJson(reader, JsonObject.class);
               if (legacyData != null) {
                  MultithreadingConfig.Config newConfig = new MultithreadingConfig.Config();
                  if (legacyData.has("cacheMaxSize")) {
                     if (legacyData.has("enableNetworking")) {
                        newConfig.enableNetworking = legacyData.get("enableNetworking").getAsBoolean();
                     }

                     if (legacyData.has("developerMode")) {
                        newConfig.developerMode = legacyData.get("developerMode").getAsBoolean();
                     }

                     if (legacyData.has("developerDashboard")) {
                        newConfig.developerDashboard = legacyData.get("developerDashboard").getAsBoolean();
                     }

                     if (legacyData.has("developerDashboardPort")) {
                        newConfig.developerDashboardPort = legacyData.get("developerDashboardPort").getAsInt();
                     }

                     if (legacyData.has("developerDashboardHost")) {
                        newConfig.developerDashboardHost = legacyData.get("developerDashboardHost").getAsString();
                     }

                     if (legacyData.has("developerDashboardHttps")) {
                        newConfig.developerDashboardHttps = legacyData.get("developerDashboardHttps").getAsBoolean();
                     }

                     if (legacyData.has("developerDashboardAuth")) {
                        newConfig.developerDashboardAuth = legacyData.get("developerDashboardAuth").getAsBoolean();
                     }

                     if (legacyData.has("developerDashboardUsername")) {
                        newConfig.developerDashboardUsername = legacyData.get("developerDashboardUsername").getAsString();
                     }

                     if (legacyData.has("developerDashboardPassword")) {
                        newConfig.developerDashboardPassword = legacyData.get("developerDashboardPassword").getAsString();
                     }

                     if (legacyData.has("developerStressProfile")) {
                        newConfig.developerStressProfile = legacyData.get("developerStressProfile").getAsString();
                     }

                     if (legacyData.has("enableGpuAcceleration")) {
                        newConfig.enableGpuAcceleration = legacyData.get("enableGpuAcceleration").getAsBoolean();
                     }

                     if (legacyData.has("preferredGpuBackend")) {
                        newConfig.preferredGpuBackend = legacyData.get("preferredGpuBackend").getAsString();
                     }

                     if (legacyData.has("openclForced")) {
                        newConfig.openclForced = legacyData.get("openclForced").getAsBoolean();
                     }

                     if (legacyData.has("vulkanDeviceId")) {
                        newConfig.vulkanDeviceId = legacyData.get("vulkanDeviceId").getAsString();
                     }

                     if (legacyData.has("openclDeviceId")) {
                        newConfig.openclDeviceId = legacyData.get("openclDeviceId").getAsString();
                     }
                  } else {
                     if (legacyData.has("networking") && legacyData.get("networking").isJsonObject()) {
                        JsonObject networking = legacyData.get("networking").getAsJsonObject();
                        if (networking.has("enableNetworking")) {
                           newConfig.enableNetworking = networking.get("enableNetworking").getAsBoolean();
                        }
                     }

                     if (legacyData.has("developerFeatures") && legacyData.get("developerFeatures").isJsonObject()) {
                        JsonObject devFeatures = legacyData.get("developerFeatures").getAsJsonObject();
                        if (devFeatures.has("developerMode")) {
                           newConfig.developerMode = devFeatures.get("developerMode").getAsBoolean();
                        }
                     }

                     if (legacyData.has("developerDashboard") && legacyData.get("developerDashboard").isJsonObject()) {
                        JsonObject dashboard = legacyData.get("developerDashboard").getAsJsonObject();
                        if (dashboard.has("developerDashboard")) {
                           newConfig.developerDashboard = dashboard.get("developerDashboard").getAsBoolean();
                        }

                        if (dashboard.has("developerDashboardPort")) {
                           newConfig.developerDashboardPort = dashboard.get("developerDashboardPort").getAsInt();
                        }

                        if (dashboard.has("developerDashboardHost")) {
                           newConfig.developerDashboardHost = dashboard.get("developerDashboardHost").getAsString();
                        }

                        if (dashboard.has("developerDashboardHttps")) {
                           newConfig.developerDashboardHttps = dashboard.get("developerDashboardHttps").getAsBoolean();
                        }

                        if (dashboard.has("developerDashboardAuth")) {
                           newConfig.developerDashboardAuth = dashboard.get("developerDashboardAuth").getAsBoolean();
                        }

                        if (dashboard.has("developerDashboardUsername")) {
                           newConfig.developerDashboardUsername = dashboard.get("developerDashboardUsername").getAsString();
                        }

                        if (dashboard.has("developerDashboardPassword")) {
                           newConfig.developerDashboardPassword = dashboard.get("developerDashboardPassword").getAsString();
                        }
                     }

                     if (legacyData.has("stressTesting") && legacyData.get("stressTesting").isJsonObject()) {
                        JsonObject stress = legacyData.get("stressTesting").getAsJsonObject();
                        if (stress.has("developerStressProfile")) {
                           newConfig.developerStressProfile = stress.get("developerStressProfile").getAsString();
                        }
                     }

                     if (legacyData.has("gpu") && legacyData.get("gpu").isJsonObject()) {
                        JsonObject gpu = legacyData.get("gpu").getAsJsonObject();
                        if (gpu.has("enableGpuAcceleration")) {
                           newConfig.enableGpuAcceleration = gpu.get("enableGpuAcceleration").getAsBoolean();
                        }

                        if (gpu.has("preferredGpuBackend")) {
                           newConfig.preferredGpuBackend = gpu.get("preferredGpuBackend").getAsString();
                        }

                        if (gpu.has("openclForced")) {
                           newConfig.openclForced = gpu.get("openclForced").getAsBoolean();
                        }

                        if (gpu.has("vulkanDeviceId")) {
                           newConfig.vulkanDeviceId = gpu.get("vulkanDeviceId").getAsString();
                        }

                        if (gpu.has("openclDeviceId")) {
                           newConfig.openclDeviceId = gpu.get("openclDeviceId").getAsString();
                        }
                     }
                  }

                  writePrettyJsonConfig(newConfig);
                  File backupFile = new File(legacyPath + ".backup");

                  try (
                     FileInputStream fis = new FileInputStream(legacyFile);
                     FileOutputStream fos = new FileOutputStream(backupFile);
                  ) {
                     fis.transferTo(fos);
                  }

                  LOGGER.info("Legacy config backed up to " + backupFile.getPath());
               }
            } catch (Exception e) {
               LOGGER.error("Failed to migrate legacy config", e);
            }
         }
      } catch (Exception e) {
         LOGGER.error("Error during config migration", e);
      }
   }

   private static String normalizeLegacyPath(String value, String defaultSuffix) {
      String defaultPath = "config/QuantifiedAPI/" + defaultSuffix;
      if (value != null && !value.isBlank()) {
         String normalized = value.replace('\\', '/');
         if (normalized.startsWith("config/quantified/")) {
            return "config/QuantifiedAPI/" + normalized.substring("config/quantified/".length());
         } else {
            return normalized.startsWith("config/quantified") ? "config/QuantifiedAPI" + normalized.substring("config/quantified".length()) : value;
         }
      } else {
         return defaultPath;
      }
   }

   public static void writePrettyJsonConfig(MultithreadingConfig.Config config) {
      String path = QuantifiedPaths.getConfigFile().toString();
      File configFile = new File(path);
      File parentDir = configFile.getParentFile();
      if (parentDir != null && !parentDir.exists()) {
         parentDir.mkdirs();
      }

      MultithreadingConfig.ConfigSchema schema = CONFIG_SCHEMA;
      Map<String, String> comments = schema.comments();
      LinkedHashMap<String, String[]> groups = schema.groups();

      try (PrintWriter w = new PrintWriter(new FileWriter(path))) {
         w.println("/*");
         w.println("==============================================");
         w.println("|      Quantified API - Configuration        |");
         w.println("|      Author: Admany                        |");
         w.println("|      All Rights Reserved                   |");
         w.println("==============================================");
         w.println("|  This config file auto-updates itself if   |");
         w.println("|  there are config changes. You do NOT need |");
         w.println("|  to delete it for new features or updates! |");
         w.println("==============================================");
         w.println("*/");
         w.println();
         w.println("{");
         w.println("  \"_comment\": \"Edit this file to configure Quantified API. For documentation, visit: https://github.com/Admany/Quantified-API\",");
         w.println();
         Field[] fields = MultithreadingConfig.Config.class.getFields();
         Map<String, Object> mergedMap = new LinkedHashMap<>();

         for (Field field : fields) {
            mergedMap.put(field.getName(), field.get(config));
         }

         List<String> jsonFieldLines = new ArrayList<>();
         List<String> outputLines = new ArrayList<>();

         for (String group : groups.keySet()) {
            outputLines.add("");
            outputLines.add(String.format("  // === %s ===", group));

            for (String name : groups.get(group)) {
               if (mergedMap.containsKey(name)) {
                  Object value = mergedMap.get(name);
                  String comment = comments.get(name);
                  if (comment != null) {
                     outputLines.add(String.format("  // %s", comment));
                  }

                  String valueStr = GSON.toJson(value);
                  String jsonLine = String.format("  \"%s\": %s", name, valueStr);
                  outputLines.add(jsonLine);
                  jsonFieldLines.add(jsonLine);
               }
            }
         }

         String experimentalLine = "  \"_experimental\": \"Some features are experimental. Use with caution!\"";
         outputLines.add("");
         outputLines.add(experimentalLine);
         jsonFieldLines.add(experimentalLine);
         int jsonFieldIdx = 0;
         int jsonFieldCount = jsonFieldLines.size();
         Set<String> jsonFieldSet = new HashSet<>(jsonFieldLines);

         for (String line : outputLines) {
            if (jsonFieldSet.contains(line)) {
               if (++jsonFieldIdx < jsonFieldCount) {
                  w.println(line + ",");
               } else {
                  w.println(line);
               }
            } else {
               w.println(line);
            }
         }

         w.println("}");
      } catch (Exception e) {
         LOGGER.error("Failed to write pretty config (ADM style)", e);

         try (FileWriter writer = new FileWriter(configFile)) {
            GSON.toJson(config, writer);
         } catch (Exception ex) {
            LOGGER.error("Failed to write fallback config", ex);
         }
      }
   }

   public static void backupConfigFile(String path) {
      try {
         File configFile = new File(path);
         if (configFile.exists()) {
            File backupFile = new File(path + ".backup");

            try (
               FileInputStream fis = new FileInputStream(configFile);
               FileOutputStream fos = new FileOutputStream(backupFile);
            ) {
               fis.transferTo(fos);
            }

            LOGGER.info("Config file backed up to " + backupFile.getPath());
         }
      } catch (Exception e) {
         LOGGER.error("Failed to backup config file", e);
      }
   }

   public static void initializeGlobals(Logger logger) {
      LOGGER = logger;
      CONFIG = loadOrCreateConfig(logger);
      QuantifiedLogging.configure(logger, CONFIG);
   }

   private static boolean looksLikeBoxedConfig(JsonObject jsonData) {
      if (jsonData == null) {
         return false;
      }

      String[] groupKeys = new String[]{
         "general",
         "networking",
         "gpu",
         "taskProcessing",
         "developerFeatures",
         "developerDashboard",
         "stressTesting",
         "monitoring",
         "security",
         "debug",
         "fixes",
         "experimental",
         "parallel"
      };

      for (String key : groupKeys) {
         if (jsonData.has(key) && jsonData.get(key).isJsonObject()) {
            return true;
         }
      }

      return false;
   }

   private static MultithreadingConfig.Config parseFlatConfig(JsonObject jsonData) {
      MultithreadingConfig.Config config = new MultithreadingConfig.Config();

      try {
         config.logToConsole = extractBoxedBoolean(jsonData, "logToConsole", config.logToConsole);
         config.logLevel = extractBoxedString(jsonData, "logLevel", config.logLevel);
         parseParallelConfig(jsonData, config);
         config.enableNetworking = extractBoxedBoolean(jsonData, "enableNetworking", config.enableNetworking);
         config.networkTimeoutMs = extractBoxedInt(jsonData, "networkTimeoutMs", config.networkTimeoutMs);
         config.enableGpuAcceleration = extractBoxedBoolean(jsonData, "enableGpuAcceleration", config.enableGpuAcceleration);
         config.preferredGpuBackend = extractBoxedString(jsonData, "preferredGpuBackend", config.preferredGpuBackend);
         config.openclForced = extractBoxedBoolean(jsonData, "openclForced", config.openclForced);
         config.gpuDebugLogging = extractBoxedBoolean(jsonData, "gpuDebugLogging", config.gpuDebugLogging);
         config.vulkanDeviceId = extractBoxedString(jsonData, "vulkanDeviceId", config.vulkanDeviceId);
         config.openclDeviceId = extractBoxedString(jsonData, "openclDeviceId", config.openclDeviceId);
         config.taskQueueSize = extractBoxedInt(jsonData, "taskQueueSize", config.taskQueueSize);
         config.taskTimeoutMs = extractBoxedLong(jsonData, "taskTimeoutMs", config.taskTimeoutMs);
         config.developerMode = extractBoxedBoolean(jsonData, "developerMode", config.developerMode);
         config.developerTimeline = extractBoxedBoolean(jsonData, "developerTimeline", config.developerTimeline);
         config.developerReplay = extractBoxedBoolean(jsonData, "developerReplay", config.developerReplay);
         config.developerAutoHints = extractBoxedBoolean(jsonData, "developerAutoHints", config.developerAutoHints);
         config.developerStressTest = extractBoxedBoolean(jsonData, "developerStressTest", config.developerStressTest);
         config.developerModSpotlight = extractBoxedBoolean(jsonData, "developerModSpotlight", config.developerModSpotlight);
         config.developerDashboard = extractBoxedBoolean(jsonData, "developerDashboard", config.developerDashboard);
         config.developerDashboardPort = extractBoxedInt(jsonData, "developerDashboardPort", config.developerDashboardPort);
         config.developerDashboardHost = extractBoxedString(jsonData, "developerDashboardHost", config.developerDashboardHost);
         config.developerDashboardHttps = extractBoxedBoolean(jsonData, "developerDashboardHttps", config.developerDashboardHttps);
         config.developerDashboardAuth = extractBoxedBoolean(jsonData, "developerDashboardAuth", config.developerDashboardAuth);
         config.developerDashboardUsername = extractBoxedString(jsonData, "developerDashboardUsername", config.developerDashboardUsername);
         config.developerDashboardPassword = extractBoxedString(jsonData, "developerDashboardPassword", config.developerDashboardPassword);
         config.developerDashboardKeystorePath = extractBoxedString(jsonData, "developerDashboardKeystorePath", config.developerDashboardKeystorePath);
         config.developerDashboardKeystorePassword = extractBoxedString(
            jsonData, "developerDashboardKeystorePassword", config.developerDashboardKeystorePassword
         );
         config.dashboardSessionTimeoutMinutes = extractBoxedInt(jsonData, "dashboardSessionTimeoutMinutes", config.dashboardSessionTimeoutMinutes);
         config.developerStressProfile = extractBoxedString(jsonData, "developerStressProfile", config.developerStressProfile);
         config.stressTestCpuChunkMs = extractBoxedInt(jsonData, "stressTestCpuChunkMs", config.stressTestCpuChunkMs);
         config.enableMetrics = extractBoxedBoolean(jsonData, "enableMetrics", config.enableMetrics);
         config.metricsIntervalSeconds = extractBoxedInt(jsonData, "metricsIntervalSeconds", config.metricsIntervalSeconds);
         config.exportMetricsToFile = extractBoxedBoolean(jsonData, "exportMetricsToFile", config.exportMetricsToFile);
         config.metricsExportPath = extractBoxedString(jsonData, "metricsExportPath", config.metricsExportPath);
         config.maxMetricsHistoryHours = extractBoxedInt(jsonData, "maxMetricsHistoryHours", config.maxMetricsHistoryHours);
         config.enableSecurityChecks = extractBoxedBoolean(jsonData, "enableSecurityChecks", config.enableSecurityChecks);
         config.validateTaskInputs = extractBoxedBoolean(jsonData, "validateTaskInputs", config.validateTaskInputs);
         config.sandboxExternalCalls = extractBoxedBoolean(jsonData, "sandboxExternalCalls", config.sandboxExternalCalls);
         config.enableGcHints = extractBoxedBoolean(jsonData, "enableGcHints", config.enableGcHints);
         config.debug = extractBoxedBoolean(jsonData, "debug", config.debug);
         config.debugShowTimings = extractBoxedBoolean(jsonData, "debugShowTimings", config.debugShowTimings);
         config.debugShowThreading = extractBoxedBoolean(jsonData, "debugShowThreading", config.debugShowThreading);
         config.debugSaveToFile = extractBoxedBoolean(jsonData, "debugSaveToFile", config.debugSaveToFile);
         config.debugLogFile = extractBoxedString(jsonData, "debugLogFile", config.debugLogFile);
         config.debugMaxLogSizeMb = extractBoxedInt(jsonData, "debugMaxLogSizeMb", config.debugMaxLogSizeMb);
         config.enableExperimentalFeatures = extractBoxedBoolean(jsonData, "enableExperimentalFeatures", config.enableExperimentalFeatures);
         return config;
      } catch (Exception e) {
         LOGGER.error("Failed to parse flat ADM-style config format", e);
         return null;
      }
   }

   private static MultithreadingConfig.Config parseBoxedConfig(JsonObject jsonData) {
      MultithreadingConfig.Config config = new MultithreadingConfig.Config();

      try {
         parseParallelConfig(jsonData, config);
         if (jsonData.has("parallel") && jsonData.get("parallel").isJsonObject()) {
            parseParallelConfig(jsonData.getAsJsonObject("parallel"), config);
         }

         if (jsonData.has("general") && jsonData.get("general").isJsonObject()) {
            JsonObject general = jsonData.get("general").getAsJsonObject();
            config.logToConsole = extractBoxedBoolean(general, "logToConsole", config.logToConsole);
            config.logLevel = extractBoxedString(general, "logLevel", config.logLevel);
         }

         if (jsonData.has("networking") && jsonData.get("networking").isJsonObject()) {
            JsonObject networking = jsonData.get("networking").getAsJsonObject();
            config.enableNetworking = extractBoxedBoolean(networking, "enableNetworking", config.enableNetworking);
            config.networkTimeoutMs = extractBoxedInt(networking, "networkTimeoutMs", config.networkTimeoutMs);
         }

         if (jsonData.has("gpu") && jsonData.get("gpu").isJsonObject()) {
            JsonObject gpu = jsonData.get("gpu").getAsJsonObject();
            config.enableGpuAcceleration = extractBoxedBoolean(gpu, "enableGpuAcceleration", config.enableGpuAcceleration);
            config.preferredGpuBackend = extractBoxedString(gpu, "preferredGpuBackend", config.preferredGpuBackend);
            config.openclForced = extractBoxedBoolean(gpu, "openclForced", config.openclForced);
            config.gpuDebugLogging = extractBoxedBoolean(gpu, "gpuDebugLogging", config.gpuDebugLogging);
            config.vulkanDeviceId = extractBoxedString(gpu, "vulkanDeviceId", config.vulkanDeviceId);
            config.openclDeviceId = extractBoxedString(gpu, "openclDeviceId", config.openclDeviceId);
         }

         if (jsonData.has("taskProcessing") && jsonData.get("taskProcessing").isJsonObject()) {
            JsonObject taskProcessing = jsonData.get("taskProcessing").getAsJsonObject();
            config.taskQueueSize = extractBoxedInt(taskProcessing, "taskQueueSize", config.taskQueueSize);
            config.taskTimeoutMs = extractBoxedLong(taskProcessing, "taskTimeoutMs", config.taskTimeoutMs);
         }

         if (jsonData.has("developerFeatures") && jsonData.get("developerFeatures").isJsonObject()) {
            JsonObject developerFeatures = jsonData.get("developerFeatures").getAsJsonObject();
            config.developerMode = extractBoxedBoolean(developerFeatures, "developerMode", config.developerMode);
            config.developerTimeline = extractBoxedBoolean(developerFeatures, "developerTimeline", config.developerTimeline);
            config.developerReplay = extractBoxedBoolean(developerFeatures, "developerReplay", config.developerReplay);
            config.developerAutoHints = extractBoxedBoolean(developerFeatures, "developerAutoHints", config.developerAutoHints);
            config.developerStressTest = extractBoxedBoolean(developerFeatures, "developerStressTest", config.developerStressTest);
            config.developerModSpotlight = extractBoxedBoolean(developerFeatures, "developerModSpotlight", config.developerModSpotlight);
         }

         if (jsonData.has("developerDashboard") && jsonData.get("developerDashboard").isJsonObject()) {
            JsonObject developerDashboard = jsonData.get("developerDashboard").getAsJsonObject();
            config.developerDashboard = extractBoxedBoolean(developerDashboard, "developerDashboard", config.developerDashboard);
            config.developerDashboardPort = extractBoxedInt(developerDashboard, "developerDashboardPort", config.developerDashboardPort);
            config.developerDashboardHost = extractBoxedString(developerDashboard, "developerDashboardHost", config.developerDashboardHost);
            config.developerDashboardHttps = extractBoxedBoolean(developerDashboard, "developerDashboardHttps", config.developerDashboardHttps);
            config.developerDashboardAuth = extractBoxedBoolean(developerDashboard, "developerDashboardAuth", config.developerDashboardAuth);
            config.developerDashboardUsername = extractBoxedString(developerDashboard, "developerDashboardUsername", config.developerDashboardUsername);
            config.developerDashboardPassword = extractBoxedString(developerDashboard, "developerDashboardPassword", config.developerDashboardPassword);
            config.developerDashboardKeystorePath = extractBoxedString(
               developerDashboard, "developerDashboardKeystorePath", config.developerDashboardKeystorePath
            );
            config.developerDashboardKeystorePassword = extractBoxedString(
               developerDashboard, "developerDashboardKeystorePassword", config.developerDashboardKeystorePassword
            );
            config.dashboardSessionTimeoutMinutes = extractBoxedInt(developerDashboard, "dashboardSessionTimeoutMinutes", config.dashboardSessionTimeoutMinutes);
         }

         if (jsonData.has("stressTesting") && jsonData.get("stressTesting").isJsonObject()) {
            JsonObject stressTesting = jsonData.get("stressTesting").getAsJsonObject();
            config.developerStressProfile = extractBoxedString(stressTesting, "developerStressProfile", config.developerStressProfile);
            config.stressTestCpuChunkMs = extractBoxedInt(stressTesting, "stressTestCpuChunkMs", config.stressTestCpuChunkMs);
         }

         if (jsonData.has("monitoring") && jsonData.get("monitoring").isJsonObject()) {
            JsonObject monitoring = jsonData.get("monitoring").getAsJsonObject();
            config.enableMetrics = extractBoxedBoolean(monitoring, "enableMetrics", config.enableMetrics);
            config.metricsIntervalSeconds = extractBoxedInt(monitoring, "metricsIntervalSeconds", config.metricsIntervalSeconds);
            config.exportMetricsToFile = extractBoxedBoolean(monitoring, "exportMetricsToFile", config.exportMetricsToFile);
            config.metricsExportPath = extractBoxedString(monitoring, "metricsExportPath", config.metricsExportPath);
            config.maxMetricsHistoryHours = extractBoxedInt(monitoring, "maxMetricsHistoryHours", config.maxMetricsHistoryHours);
         }

         if (jsonData.has("security") && jsonData.get("security").isJsonObject()) {
            JsonObject security = jsonData.get("security").getAsJsonObject();
            config.enableSecurityChecks = extractBoxedBoolean(security, "enableSecurityChecks", config.enableSecurityChecks);
            config.validateTaskInputs = extractBoxedBoolean(security, "validateTaskInputs", config.validateTaskInputs);
            config.sandboxExternalCalls = extractBoxedBoolean(security, "sandboxExternalCalls", config.sandboxExternalCalls);
         }

         if (jsonData.has("debug") && jsonData.get("debug").isJsonObject()) {
            JsonObject debug = jsonData.get("debug").getAsJsonObject();
            config.debug = extractBoxedBoolean(debug, "debug", config.debug);
            config.debugShowTimings = extractBoxedBoolean(debug, "debugShowTimings", config.debugShowTimings);
            config.debugShowThreading = extractBoxedBoolean(debug, "debugShowThreading", config.debugShowThreading);
            config.debugSaveToFile = extractBoxedBoolean(debug, "debugSaveToFile", config.debugSaveToFile);
            config.debugLogFile = extractBoxedString(debug, "debugLogFile", config.debugLogFile);
            config.debugMaxLogSizeMb = extractBoxedInt(debug, "debugMaxLogSizeMb", config.debugMaxLogSizeMb);
         }

         if (jsonData.has("fixes") && jsonData.get("fixes").isJsonObject()) {
            JsonObject fixes = jsonData.get("fixes").getAsJsonObject();
            config.enableGcHints = extractBoxedBoolean(fixes, "enableGcHints", config.enableGcHints);
         }

         if (jsonData.has("experimental") && jsonData.get("experimental").isJsonObject()) {
            JsonObject experimental = jsonData.get("experimental").getAsJsonObject();
            config.enableExperimentalFeatures = extractBoxedBoolean(experimental, "enableExperimentalFeatures", config.enableExperimentalFeatures);
            config.experimentalAsyncBatching = extractBoxedBoolean(experimental, "experimentalAsyncBatching", config.experimentalAsyncBatching);
            config.experimentalMemoryPooling = extractBoxedBoolean(experimental, "experimentalMemoryPooling", config.experimentalMemoryPooling);
            config.experimentalPredictiveScaling = extractBoxedBoolean(experimental, "experimentalPredictiveScaling", config.experimentalPredictiveScaling);
         }

         return config;
      } catch (Exception e) {
         LOGGER.error("Failed to parse boxed config format", e);
         return null;
      }
   }

   private static void parseParallelConfig(JsonObject jsonData, MultithreadingConfig.Config config) {
      config.parallelMaxThreads = extractBoxedInt(jsonData, "parallelMaxThreads", config.parallelMaxThreads);
      config.parallelQueueLimit = extractBoxedInt(jsonData, "parallelQueueLimit", config.parallelQueueLimit);
      config.parallelMaxSlicesPerMod = extractBoxedInt(jsonData, "parallelMaxSlicesPerMod", config.parallelMaxSlicesPerMod);
      config.parallelFailurePolicy = extractBoxedString(jsonData, "parallelFailurePolicy", config.parallelFailurePolicy);
   }

   private static String extractBoxedString(JsonObject parent, String key, String defaultValue) {
      if (parent.has(key)) {
         JsonElement element = parent.get(key);
         if (element.isJsonObject()) {
            JsonObject box = element.getAsJsonObject();
            if (box.has("value")) {
               return box.get("value").getAsString();
            }
         } else if (element.isJsonPrimitive()) {
            return element.getAsString();
         }
      }

      return defaultValue;
   }

   private static boolean extractBoxedBoolean(JsonObject parent, String key, boolean defaultValue) {
      if (parent.has(key)) {
         JsonElement element = parent.get(key);
         if (element.isJsonObject()) {
            JsonObject box = element.getAsJsonObject();
            if (box.has("value")) {
               return box.get("value").getAsBoolean();
            }
         } else if (element.isJsonPrimitive()) {
            return element.getAsBoolean();
         }
      }

      return defaultValue;
   }

   private static int extractBoxedInt(JsonObject parent, String key, int defaultValue) {
      if (parent.has(key)) {
         JsonElement element = parent.get(key);
         if (element.isJsonObject()) {
            JsonObject box = element.getAsJsonObject();
            if (box.has("value")) {
               return box.get("value").getAsInt();
            }
         } else if (element.isJsonPrimitive()) {
            return element.getAsInt();
         }
      }

      return defaultValue;
   }

   private static long extractBoxedLong(JsonObject parent, String key, long defaultValue) {
      if (parent.has(key)) {
         JsonElement element = parent.get(key);
         if (element.isJsonObject()) {
            JsonObject box = element.getAsJsonObject();
            if (box.has("value")) {
               return box.get("value").getAsLong();
            }
         } else if (element.isJsonPrimitive()) {
            return element.getAsLong();
         }
      }

      return defaultValue;
   }

   public static MultithreadingConfig.ConfigLayout configLayout() {
      Map<String, String> commentsCopy = new LinkedHashMap<>(CONFIG_SCHEMA.comments());
      Map<String, String> labelsCopy = new LinkedHashMap<>(CONFIG_SCHEMA.displayNames());
      LinkedHashMap<String, String[]> groupsCopy = new LinkedHashMap<>();
      CONFIG_SCHEMA.groups().forEach((key, value) -> groupsCopy.put(key, (String[])value.clone()));
      return new MultithreadingConfig.ConfigLayout(
         Collections.unmodifiableMap(commentsCopy), Collections.unmodifiableMap(groupsCopy), Collections.unmodifiableMap(labelsCopy)
      );
   }

   private static MultithreadingConfig.ConfigSchema buildConfigSchema() {
      Map<String, String> comments = new LinkedHashMap<>();
      Map<String, String> labels = new LinkedHashMap<>();
      describeField(
         comments, labels, "logToConsole", "Console Logging", "Write Quantified API activity into the Minecraft log / console so you can follow along."
      );
      describeField(comments, labels, "logLevel", "Log Level", "Choose how chatty the logger should be (TRACE, DEBUG, INFO, WARN, ERROR).");
      describeField(comments, labels, "enableNetworking", "Networking Support", "Allow the API to talk to remote services or other mods.");
      describeField(comments, labels, "networkTimeoutMs", "Network Timeout", "How long to wait (in ms) before a network request is considered dead.");
      describeField(comments, labels, "enableGpuAcceleration", "GPU Acceleration", "Let Quantified push compatible workloads onto the GPU whenever possible.");
      describeField(
         comments,
         labels,
         "preferredGpuBackend",
         "Preferred GPU Backend",
         "Choose how Quantified routes generic GPU work: Vulkan-first, OpenCL-first, strict backend requirements, or CPU-only."
      );
      describeField(comments, labels, "openclForced", "Force OpenCL", "Always route compute through OpenCL even when the CPU would normally be chosen.");
      describeField(
         comments, labels, "gpuDebugLogging", "GPU Debug Logging", "Emit detailed OpenCL/GPU traces to help troubleshoot rendering or compute issues."
      );
      describeField(
         comments, labels, "vulkanDeviceId", "Vulkan Device", "Select which Vulkan device to use. Use auto to let Quantified pick the best Vulkan compute GPU."
      );
      describeField(comments, labels, "openclDeviceId", "OpenCL Device", "Select which OpenCL device to use. Use auto to let Quantified pick the fastest GPU.");
      describeField(comments, labels, "parallelMaxThreads", "Parallel Threads", "Upper bound for threads dedicated to the parallel compute pool.");
      describeField(comments, labels, "parallelQueueLimit", "Parallel Queue Limit", "Maximum number of queued parallel slices across all mods.");
      describeField(comments, labels, "parallelMaxSlicesPerMod", "Parallel Slices Per Mod", "Per-mod ceiling for simultaneously running slices.");
      describeField(
         comments, labels, "parallelFailurePolicy", "Parallel Failure Policy", "Default failure policy for parallel batches (FAIL_FAST or BEST_EFFORT)."
      );
      describeField(comments, labels, "taskQueueSize", "Task Queue Size", "Maximum number of queued tasks before new ones are rejected.");
      describeField(comments, labels, "taskTimeoutMs", "Task Timeout", "Upper limit (in ms) for how long a single task may run.");
      describeField(comments, labels, "developerMode", "Developer Mode", "Unlock developer-only UI elements and tooling.");
      describeField(
         comments, labels, "developerTimeline", "Timeline Capture", "Record execution timeline samples so you can scrub through performance history."
      );
      describeField(comments, labels, "developerReplay", "Replay Recorder", "Keep telemetry frames so you can replay them later for diagnostics.");
      describeField(comments, labels, "developerStressTest", "Stress Tester", "Expose the stress test harness that hammers the scheduler.");
      describeField(comments, labels, "developerModSpotlight", "Mod Spotlight", "Highlight verbose or busy mods directly in diagnostics.");
      describeField(comments, labels, "developerDashboard", "Web Dashboard", "Serve the browser-based dashboard for realtime control.");
      describeField(comments, labels, "developerDashboardPort", "Dashboard Port", "TCP port that the dashboard server binds to.");
      describeField(comments, labels, "developerDashboardHost", "Dashboard Host", "Interface/IP address the dashboard listens on (127.0.0.1 keeps it local).");
      describeField(comments, labels, "developerDashboardHttps", "Dashboard HTTPS", "Serve the dashboard over HTTPS using your supplied keystore.");
      describeField(comments, labels, "developerDashboardAuth", "Dashboard Login", "Require credentials before anyone can access the dashboard.");
      describeField(comments, labels, "developerDashboardUsername", "Dashboard Username", "Username used to authenticate when dashboard login is enabled.");
      describeField(comments, labels, "developerDashboardPassword", "Dashboard Password", "Password paired with the username above.");
      describeField(comments, labels, "developerDashboardKeystorePath", "Dashboard Keystore", "Path to the JKS/PKCS12 keystore used to enable HTTPS.");
      describeField(comments, labels, "developerDashboardKeystorePassword", "Keystore Password", "Password required to unlock the HTTPS keystore.");
      describeField(
         comments, labels, "dashboardSessionTimeoutMinutes", "Dashboard Session Timeout", "Idle minutes before an authenticated dashboard session expires."
      );
      describeField(comments, labels, "developerStressProfile", "Stress Profile", "Preset used whenever the stress tester spins up.");
      describeField(comments, labels, "stressTestCpuChunkMs", "CPU Chunk Duration", "How long each CPU stress pass should run (milliseconds).");
      describeField(comments, labels, "enableMetrics", "Metrics Collection", "Track runtime metrics so you can review history later.");
      describeField(comments, labels, "metricsIntervalSeconds", "Metrics Interval", "Seconds between automatic metric samples.");
      describeField(comments, labels, "exportMetricsToFile", "Export Metrics", "Write collected metrics to JSON files on disk.");
      describeField(comments, labels, "metricsExportPath", "Metrics Folder", "Where exported metric files should be saved.");
      describeField(comments, labels, "maxMetricsHistoryHours", "Metrics History", "How many hours of metrics the game should remember.");
      describeField(comments, labels, "enableSecurityChecks", "Security Checks", "Run extra validation to avoid unsafe or malicious workloads.");
      describeField(comments, labels, "validateTaskInputs", "Validate Task Inputs", "Double-check each task payload before it runs.");
      describeField(comments, labels, "sandboxExternalCalls", "Sandbox External Calls", "Wrap risky system or process calls in a safer sandbox.");
      describeField(comments, labels, "enableGcHints", "GC Hints", "Log JVM garbage-collection hints to help with tuning.");
      describeField(comments, labels, "debug", "Debug Logging", "Enable verbose debug logging globally.");
      describeField(comments, labels, "debugShowTimings", "Show Timings", "Dump timing breakdowns for core operations.");
      describeField(comments, labels, "debugShowThreading", "Show Threading", "Log thread creation/destruction details.");
      describeField(comments, labels, "debugSaveToFile", "Debug File Output", "Mirror debug output to disk.");
      describeField(comments, labels, "debugLogFile", "Debug Log File", "Path to the debug log file.");
      describeField(comments, labels, "debugMaxLogSizeMb", "Debug Log Size", "Max size (in MB) before the debug log rolls.");
      describeField(comments, labels, "enableExperimentalFeatures", "Experimental Features", "Unlock bleeding-edge features that may change or break.");
      LinkedHashMap<String, String[]> groups = new LinkedHashMap<>();
      groups.put("General Settings", new String[]{"logToConsole", "logLevel"});
      groups.put("Networking Configuration", new String[]{"enableNetworking", "networkTimeoutMs"});
      groups.put(
         "GPU / Compute", new String[]{"enableGpuAcceleration", "preferredGpuBackend", "vulkanDeviceId", "openclDeviceId", "openclForced", "gpuDebugLogging"}
      );
      groups.put("Parallel Execution", new String[]{"parallelMaxThreads", "parallelQueueLimit", "parallelMaxSlicesPerMod", "parallelFailurePolicy"});
      groups.put("Task Processing", new String[]{"taskQueueSize", "taskTimeoutMs"});
      groups.put("Developer Features", new String[]{"developerMode", "developerTimeline", "developerReplay", "developerStressTest", "developerModSpotlight"});
      groups.put(
         "Developer Dashboard",
         new String[]{
            "developerDashboard",
            "developerDashboardPort",
            "developerDashboardHost",
            "developerDashboardHttps",
            "developerDashboardAuth",
            "developerDashboardUsername",
            "developerDashboardPassword",
            "developerDashboardKeystorePath",
            "developerDashboardKeystorePassword",
            "dashboardSessionTimeoutMinutes"
         }
      );
      groups.put("Stress Testing", new String[]{"developerStressProfile", "stressTestCpuChunkMs"});
      groups.put(
         "Monitoring & Metrics", new String[]{"enableMetrics", "metricsIntervalSeconds", "exportMetricsToFile", "metricsExportPath", "maxMetricsHistoryHours"}
      );
      groups.put("Security & Safety", new String[]{"enableSecurityChecks", "validateTaskInputs", "sandboxExternalCalls"});
      groups.put("Fixes", new String[]{"enableGcHints"});
      groups.put("Debug Settings", new String[]{"debug", "debugShowTimings", "debugShowThreading", "debugSaveToFile", "debugLogFile", "debugMaxLogSizeMb"});
      groups.put("Experimental Features", new String[]{"enableExperimentalFeatures"});
      return new MultithreadingConfig.ConfigSchema(Collections.unmodifiableMap(comments), groups, Collections.unmodifiableMap(labels));
   }

   private static void describeField(Map<String, String> comments, Map<String, String> labels, String key, String label, String description) {
      comments.put(key, description);
      labels.put(key, label);
   }

   private static Object resolveEnum(Class<?> type, String name) {
      return type != null && type.isEnum() && name != null ? Enum.valueOf(type, name) : null;
   }

   public static class Config {
      public boolean logToConsole = true;
      public String logLevel = "INFO";
      public int parallelMaxThreads = Math.max(4, Runtime.getRuntime().availableProcessors() * 2);
      public int parallelQueueLimit = 4096;
      public int parallelMaxSlicesPerMod = 4096;
      public String parallelFailurePolicy = "FAIL_FAST";
      public boolean enableNetworking = true;
      public int networkTimeoutMs = 30000;
      public boolean enableGpuAcceleration = true;
      public String preferredGpuBackend = GpuBackendPreference.VULKAN_PREFERRED.name();
      public boolean openclForced = false;
      public boolean gpuDebugLogging = false;
      public String vulkanDeviceId = "auto";
      public String openclDeviceId = "auto";
      public int taskQueueSize = 1000;
      public long taskTimeoutMs = 60000L;
      public boolean developerMode = true;
      public boolean developerTimeline = true;
      public boolean developerReplay = true;
      public boolean developerAutoHints = true;
      public boolean developerStressTest = false;
      public boolean developerModSpotlight = true;
      public boolean developerDashboard = false;
      public int developerDashboardPort = 8765;
      public String developerDashboardHost = "127.0.0.1";
      public boolean developerDashboardHttps = false;
      public boolean developerDashboardAuth = false;
      public String developerDashboardUsername = "";
      public String developerDashboardPassword = "";
      public String developerDashboardKeystorePath = "";
      public String developerDashboardKeystorePassword = "";
      public int dashboardSessionTimeoutMinutes = 30;
      public String developerStressProfile = "cpu_heavy";
      public int stressTestCpuChunkMs = 50;
      public boolean enableMetrics = true;
      public int metricsIntervalSeconds = 30;
      public boolean exportMetricsToFile = false;
      public String metricsExportPath = "config/QuantifiedAPI/metrics/";
      public int maxMetricsHistoryHours = 24;
      public boolean enableSecurityChecks = true;
      public boolean validateTaskInputs = true;
      public boolean sandboxExternalCalls = true;
      public boolean enableGcHints = true;
      public boolean debug = false;
      public boolean debugShowTimings = false;
      public boolean debugShowThreading = false;
      public boolean debugSaveToFile = false;
      public String debugLogFile = "config/QuantifiedAPI/debug.log";
      public int debugMaxLogSizeMb = 10;
      public boolean enableExperimentalFeatures = false;
      public boolean experimentalAsyncBatching = false;
      public boolean experimentalMemoryPooling = false;
      public boolean experimentalPredictiveScaling = false;
   }

   public record ConfigLayout(Map<String, String> comments, Map<String, String[]> groups, Map<String, String> displayNames) {
   }

   private record ConfigSchema(Map<String, String> comments, LinkedHashMap<String, String[]> groups, Map<String, String> displayNames) {
   }
}

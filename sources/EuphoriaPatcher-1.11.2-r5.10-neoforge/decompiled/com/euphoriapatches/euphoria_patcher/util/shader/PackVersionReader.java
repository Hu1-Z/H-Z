package com.euphoriapatches.euphoria_patcher.util.shader;

import com.euphoriapatches.euphoria_patcher.io.ArchiveOperations;
import com.euphoriapatches.euphoria_patcher.io.FileOperations;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PackVersionReader {
   private static final String PACK_JSON_LOCATION = "shaders/pack.json";
   private static final Pattern VERSION_PATTERN = Pattern.compile("\"version\"\\s*:\\s*\"([^\"]+)\"");
   private static final Map<Path, Optional<String>> versionCache = new ConcurrentHashMap<>();

   private PackVersionReader() {
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[PackVersionReader] " + message);
   }

   public static String readVersion(Path shaderPath) {
      if (shaderPath == null) {
         debugLog("readVersion called with null path, returning null");
         return null;
      }

      Optional<String> cached = versionCache.get(shaderPath);
      if (cached != null) {
         debugLog("Version cache hit for " + shaderPath.getFileName() + ": " + cached.orElse("null"));
         return cached.orElse(null);
      }

      String version = null;

      try {
         if (Files.isDirectory(shaderPath)) {
            Path packJsonPath = shaderPath.resolve("shaders/pack.json");
            if (Files.exists(packJsonPath)) {
               version = parseVersion(FileOperations.readFileAsString(packJsonPath));
               debugLog("Read version from directory " + shaderPath.getFileName() + ": " + version);
            } else {
               debugLog("pack.json not found at " + packJsonPath);
            }
         } else if (Files.isRegularFile(shaderPath) && shaderPath.toString().endsWith(".zip")) {
            String packJsonContent = ArchiveOperations.readFileFromZip(shaderPath, "shaders/pack.json");
            if (packJsonContent != null) {
               version = parseVersion(packJsonContent);
               debugLog("Read version from zip " + shaderPath.getFileName() + ": " + version);
            } else {
               debugLog("pack.json not found in zip " + shaderPath.getFileName());
            }
         }
      } catch (Exception e) {
         debugLog("Error reading version from pack.json: " + e.getMessage());
      }

      versionCache.put(shaderPath, Optional.ofNullable(version));
      return version;
   }

   static String parseVersion(String jsonContent) {
      if (jsonContent == null) {
         return null;
      }

      Matcher matcher = VERSION_PATTERN.matcher(jsonContent);
      return matcher.find() ? matcher.group(1) : null;
   }
}

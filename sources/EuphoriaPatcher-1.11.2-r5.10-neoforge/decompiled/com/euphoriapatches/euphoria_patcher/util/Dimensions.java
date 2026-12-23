package com.euphoriapatches.euphoria_patcher.util;

import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class Dimensions {
   public static final String SHADER_DIMENSION_PROPERTIES_LOCATION = "shaders/dimension.properties";
   private static final Pattern PREPROCESSOR_LINE = Pattern.compile("^\\s*#(if|ifdef|ifndef|elif|else|endif)\\b");
   private static final Map<String, String> CATEGORY_KEYS = new LinkedHashMap<>();
   private static final Map<String, String> dimensionCache = new HashMap<>();
   private static final Map<String, Boolean> dimensionInMappingsCache = new HashMap<>();

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[Dimensions] " + message);
   }

   public static String getCurrentDimension(String currentDimensionId) {
      if (currentDimensionId == null) {
         debugLog("Dimension ID is null, defaulting to 'overworld'");
         return "overworld";
      }

      if (dimensionCache.containsKey(currentDimensionId)) {
         String cached = dimensionCache.get(currentDimensionId);
         debugLog("Found dimension in cache: " + cached);
         return cached;
      }

      Path shaderpackPath = ShaderLoader.getCurrentShaderpackPath();
      if (shaderpackPath == null) {
         debugLog("No active shaderpack found");
      } else {
         debugLog("Active shaderpack: " + shaderpackPath.getFileName());
      }

      if (shaderpackPath != null) {
         Map<String, String> dimensionMappings = parseDimensionProperties(shaderpackPath);
         debugLog("Parsed " + dimensionMappings.size() + " dimension mappings from properties file");
         if (dimensionMappings.containsKey(currentDimensionId)) {
            String result = dimensionMappings.get(currentDimensionId);
            debugLog("Found mapping for current dimension: " + result);
            dimensionCache.put(currentDimensionId, result);
            return result;
         }

         debugLog("No specific mapping found for dimension: " + currentDimensionId);
      }

      String vanillaCategory = getVanillaDimensionCategory(currentDimensionId);
      if (vanillaCategory != null) {
         debugLog("Identified as vanilla " + vanillaCategory);
         dimensionCache.put(currentDimensionId, vanillaCategory);
         return vanillaCategory;
      } else {
         String result = sanitizeDimensionId(currentDimensionId);
         debugLog("No mapping found, returning sanitized dimension ID: " + result);
         dimensionCache.put(currentDimensionId, result);
         return result;
      }
   }

   public static boolean isCurrentDimensionInMappings(String currentDimensionId) {
      if (currentDimensionId == null) {
         return false;
      }

      if (dimensionInMappingsCache.containsKey(currentDimensionId)) {
         debugLog("Dimension in mappings cache hit for: " + currentDimensionId);
         return dimensionInMappingsCache.get(currentDimensionId);
      }

      if (getVanillaDimensionCategory(currentDimensionId) != null) {
         dimensionInMappingsCache.put(currentDimensionId, true);
         return true;
      }

      Path shaderpackPath = ShaderLoader.getCurrentShaderpackPath();
      boolean isInMappings;
      if (shaderpackPath != null) {
         Map<String, String> dimensionMappings = parseDimensionProperties(shaderpackPath);
         isInMappings = dimensionMappings.containsKey(currentDimensionId);
      } else {
         isInMappings = false;
      }

      dimensionInMappingsCache.put(currentDimensionId, isInMappings);
      return isInMappings;
   }

   private static String sanitizeDimensionId(String dimensionId) {
      return dimensionId.replaceAll("[^a-zA-Z0-9_]", "_");
   }

   private static String getVanillaDimensionCategory(String dimensionId) {
      if (dimensionId == null) {
         return null;
      }

      switch (dimensionId) {
         case "minecraft:overworld":
            return "overworld";
         case "minecraft:the_nether":
            return "nether";
         case "minecraft:the_end":
            return "end";
         default:
            return null;
      }
   }

   static Map<String, String> parseDimensionProperties(Path shaderPackPath) {
      Map<String, String> dimensionMap = new HashMap<>();
      if (shaderPackPath == null) {
         debugLog("Shader pack path is null");
         return dimensionMap;
      }

      if (shaderPackPath.toString().endsWith(".zip")) {
         debugLog("Reading from ZIP file: " + shaderPackPath.getFileName());

         try {
            ZipFile zipFile = new ZipFile(shaderPackPath.toFile());

            Map var17;
            label83: {
               Map var5;
               try {
                  ZipEntry entry = zipFile.getEntry("shaders/dimension.properties");
                  if (entry == null) {
                     debugLog("dimension.properties not found in ZIP");
                     var17 = dimensionMap;
                     break label83;
                  }

                  BufferedReader reader = new BufferedReader(new InputStreamReader(zipFile.getInputStream(entry), StandardCharsets.UTF_8));

                  try {
                     var5 = parseDimensionPropertiesFromReader(reader);
                  } catch (Throwable var10) {
                     try {
                        reader.close();
                     } catch (Throwable var9) {
                        var10.addSuppressed(var9);
                     }

                     throw var10;
                  }

                  reader.close();
               } catch (Throwable var12) {
                  try {
                     zipFile.close();
                  } catch (Throwable var8) {
                     var12.addSuppressed(var8);
                  }

                  throw var12;
               }

               zipFile.close();
               return var5;
            }

            zipFile.close();
            return var17;
         } catch (IOException e) {
            debugLog("Error reading dimension.properties from ZIP: " + e.getMessage());
         }
      } else {
         Path propertiesFile = shaderPackPath.resolve("shaders/dimension.properties");
         if (Files.exists(propertiesFile)) {
            try {
               BufferedReader reader = Files.newBufferedReader(propertiesFile, StandardCharsets.UTF_8);

               Map var18;
               try {
                  var18 = parseDimensionPropertiesFromReader(reader);
               } catch (Throwable var11) {
                  if (reader != null) {
                     try {
                        reader.close();
                     } catch (Throwable var7) {
                        var11.addSuppressed(var7);
                     }
                  }

                  throw var11;
               }

               if (reader != null) {
                  reader.close();
               }

               return var18;
            } catch (IOException e) {
               debugLog("Error reading dimension.properties from directory: " + e.getMessage());
            }
         } else {
            debugLog("dimension.properties file not found at path: " + propertiesFile);
         }
      }

      return dimensionMap;
   }

   static Map<String, String> parseDimensionPropertiesFromReader(BufferedReader reader) throws IOException {
      Map<String, String> dimensionMap = new HashMap<>();
      StringBuilder segment = new StringBuilder();

      String line;
      while ((line = reader.readLine()) != null) {
         if (PREPROCESSOR_LINE.matcher(line).find()) {
            loadSegment(segment.toString(), dimensionMap);
            segment.setLength(0);
         } else {
            segment.append(line).append('\n');
         }
      }

      loadSegment(segment.toString(), dimensionMap);
      return dimensionMap;
   }

   private static void loadSegment(String segment, Map<String, String> dimensionMap) throws IOException {
      Properties properties = new Properties();
      properties.load(new StringReader(segment));

      for (Entry<String, String> entry : CATEGORY_KEYS.entrySet()) {
         String value = properties.getProperty(entry.getKey());
         if (value != null) {
            addDimensionsToMap(value, entry.getValue(), dimensionMap);
         }
      }
   }

   private static void addDimensionsToMap(String dimensionsLine, String targetCategory, Map<String, String> dimensionMap) {
      String[] parts = dimensionsLine.split("\\s+");

      for (String part : parts) {
         if (!part.trim().isEmpty() && !part.equals("\\") && !part.equals("*")) {
            dimensionMap.put(part, targetCategory);
         }
      }
   }

   static {
      CATEGORY_KEYS.put("dimension.world0", "overworld");
      CATEGORY_KEYS.put("dimension.world-1", "nether");
      CATEGORY_KEYS.put("dimension.world1", "end");
   }
}

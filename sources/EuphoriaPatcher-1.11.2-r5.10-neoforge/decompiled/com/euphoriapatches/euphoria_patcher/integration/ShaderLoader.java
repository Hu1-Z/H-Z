package com.euphoriapatches.euphoria_patcher.integration;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.VersionComparator;
import com.euphoriapatches.euphoria_patcher.util.mod.ModChecker;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import com.euphoriapatches.euphoria_patcher.util.mod.ModsDirectory;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class ShaderLoader {
   public static final String IRIS = "iris";
   public static final String OCULUS = "oculus";
   public static final String OPTIFINE = "optifine";
   public static final String ANGELICA = "angelica";
   public static final String NEOCULUS = "neoculus";
   public static final String UNKNOWN = "unknown";
   private static final Pattern MINECRAFT_VERSION = Pattern.compile("\\d+\\.\\d+(?:\\.\\d+)?");
   private static final Pattern IRIS_MC_AFTER_PLUS_FILE = Pattern.compile("\\+mc(\\d+(?:\\.\\d+)+)");
   private static final Pattern IRIS_MC_FIRST_FILE = Pattern.compile("^iris-mc(\\d+(?:\\.\\d+)+)-");
   private static final Pattern IRIS_FILE_VERSION = Pattern.compile("^iris-(?:[a-z]+-|mc\\d+(?:\\.\\d+)+-)?(\\d+\\.\\d+\\.\\d+)");
   private static File cachedShaderFile = null;
   private static boolean shaderFileSearched = false;
   private static String cachedShaderLoader = null;
   private static String cachedMCVersion = null;
   private static Integer cachedShaderLoaderVersion = null;
   private static Path shaderLoaderConfigPath = null;
   private static final Map<String, Path> shaderpackPathCache = new HashMap<>();
   private static Path cachedCurrentShaderpackPath = null;
   private static long lastConfigModifiedTime = 0L;

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderLoader] " + message);
   }

   public static boolean isShaderLoaderRunning() {
      debugLog("Iris is running: " + DefineHelper.isShaderLoaderRunning);
      return DefineHelper.isShaderLoaderRunning;
   }

   private static String detectShaderLoaderByFilename(File shaderFile) {
      debugLog("Attempting shader loader detection via filename (fallback method)");
      if (shaderFile == null) {
         debugLog("No shader file provided for filename detection");
         return "unknown";
      } else {
         String fileName = shaderFile.getName().toLowerCase(Locale.ROOT);
         debugLog("Analyzing file name: " + fileName);
         if (fileName.startsWith("iris")) {
            debugLog("Detected IRIS via filename");
            return "iris";
         } else if (fileName.startsWith("oculus") || fileName.startsWith("mekalus") || fileName.startsWith("emberlens")) {
            debugLog(
               "Detected OCULUS via filename"
                  + (fileName.startsWith("mekalus") ? " (Mekalus fork)" : (fileName.startsWith("emberlens") ? " (Emberlens fork)" : ""))
            );
            return "oculus";
         } else if (fileName.startsWith("optifine")) {
            debugLog("Detected OPTIFINE via filename");
            return "optifine";
         } else if (fileName.startsWith("angelica")) {
            debugLog("Detected ANGELICA via filename");
            return "angelica";
         } else if (fileName.startsWith("neoculus")) {
            debugLog("Detected NEOCULUS via filename");
            return "neoculus";
         } else {
            debugLog("Could not determine shader loader type from filename");
            return "unknown";
         }
      }
   }

   static boolean isShaderLoaderFileName(String fileName) {
      fileName = fileName.toLowerCase(Locale.ROOT);
      return fileName.startsWith("iris")
            && (fileName.contains("fabric") || fileName.contains("neoforge") || fileName.contains("+mc") || fileName.startsWith("iris-mc"))
         || fileName.startsWith("oculus-mc")
         || fileName.startsWith("mekalus-mc")
         || fileName.startsWith("emberlens-mc")
         || fileName.startsWith("optifine_")
         || fileName.startsWith("neoculus-mc")
         || fileName.startsWith("angelica");
   }

   private static File findShaderLoaderFile() {
      if (shaderFileSearched) {
         debugLog("Using cached shader file result: " + (cachedShaderFile != null ? cachedShaderFile.getName() : "null"));
         return cachedShaderFile;
      }

      debugLog("Searching for shader loader file in mods directory");

      try {
         File modsFolder = ModsDirectory.get().toFile();
         File[] modFiles = modsFolder.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".jar"));
         if (modFiles != null) {
            debugLog("Found " + modFiles.length + " JAR files in mods directory");

            for (File modFile : modFiles) {
               String fileName = modFile.getName().toLowerCase(Locale.ROOT);
               debugLog("Checking file: " + fileName);
               if (!fileName.contains("compat") && !fileName.contains("addon") && !fileName.contains("compatibility") && !fileName.contains("flywheel")) {
                  if (isShaderLoaderFileName(fileName)) {
                     cachedShaderFile = modFile;
                     shaderFileSearched = true;
                     debugLog("Found shader loader file: " + modFile.getName());
                     return cachedShaderFile;
                  }
               } else {
                  debugLog("Skipping compatibility/addon mod: " + fileName);
               }
            }
         }

         debugLog("No shader loader file found");
         shaderFileSearched = true;
         return null;
      } catch (Exception e) {
         EuphoriaPatcher.log(2, 0, "Error finding shader loader: " + e.getMessage());
         debugLog("Exception while searching for shader loader: " + e.getMessage());
         shaderFileSearched = true;
         return null;
      }
   }

   public static String getShaderLoader() {
      if (cachedShaderLoader != null) {
         debugLog("Using cached shader loader type: " + cachedShaderLoader);
         return cachedShaderLoader;
      } else {
         debugLog("Determining shader loader type");
         String detectedByClass = ModChecker.detectShaderLoaderByClass();
         if (detectedByClass != null) {
            cachedShaderLoader = detectedByClass;
            return cachedShaderLoader;
         } else {
            debugLog("Class-based detection failed, falling back to filename detection");
            File shaderFile = findShaderLoaderFile();
            if (shaderFile == null) {
               debugLog("No shader file found, returning UNKNOWN");
               EuphoriaPatcher.log(2, 0, "No shader loader mod was found");
               cachedShaderLoader = "unknown";
               return cachedShaderLoader;
            } else {
               cachedShaderLoader = detectShaderLoaderByFilename(shaderFile);
               return cachedShaderLoader;
            }
         }
      }
   }

   public static String getShaderLoaderMCVersion() {
      if (cachedMCVersion != null) {
         debugLog("Using cached MC version: " + cachedMCVersion);
         return cachedMCVersion;
      }

      debugLog("Extracting Minecraft version from shader loader filename");

      try {
         File shaderFile = findShaderLoaderFile();
         if (shaderFile == null) {
            debugLog("No shader file found, returning UNKNOWN version");
            cachedMCVersion = "unknown";
            return cachedMCVersion;
         }

         String fileName = shaderFile.getName();
         String lowerFileName = fileName.toLowerCase(Locale.ROOT);
         String extractedVersion = null;
         debugLog("Parsing version from filename: " + fileName);
         if (lowerFileName.startsWith("angelica")) {
            debugLog("Detected Angelica format - always for Minecraft 1.7.10");
            extractedVersion = "1.7.10";
            debugLog("Set version to 1.7.10 for Angelica");
         } else if (lowerFileName.startsWith("neoculus")) {
            debugLog("Detected NeOculus format - always for Minecraft 1.21.1");
            extractedVersion = "1.21.1";
            debugLog("Set version to 1.21.1 for NeOculus");
         } else if (lowerFileName.startsWith("optifine_")) {
            debugLog("Detected OptiFine format");
            String[] parts = fileName.split("_");
            if (parts.length >= 2) {
               extractedVersion = parts[1];
               debugLog("Extracted version: " + extractedVersion);
            }
         } else if (lowerFileName.startsWith("iris")) {
            debugLog("Detected Iris format");
            extractedVersion = extractIrisMinecraftVersion(fileName);
            debugLog("Extracted version: " + extractedVersion);
         } else if (lowerFileName.startsWith("oculus") || lowerFileName.startsWith("mekalus") || lowerFileName.startsWith("emberlens")) {
            debugLog("Detected Oculus-like format (" + lowerFileName + ")");
            int mcIndex = lowerFileName.indexOf("-mc");
            if (mcIndex != -1) {
               int dashAfterMc = fileName.indexOf(45, mcIndex + 3);
               if (dashAfterMc != -1) {
                  extractedVersion = fileName.substring(mcIndex + 3, dashAfterMc);
                  debugLog("Extracted version: " + extractedVersion);
               }
            }
         }

         if (extractedVersion != null) {
            if (isMinecraftVersion(extractedVersion)) {
               debugLog("Valid version format: " + extractedVersion);
               cachedMCVersion = extractedVersion;
               return cachedMCVersion;
            }

            debugLog("Invalid version format: " + extractedVersion);
            EuphoriaPatcher.log(1, 0, "Invalid version format detected: " + extractedVersion);
         } else {
            debugLog("Could not extract version from filename");
         }

         debugLog("Setting version to UNKNOWN");
         cachedMCVersion = "unknown";
         return cachedMCVersion;
      } catch (Exception e) {
         EuphoriaPatcher.log(2, 0, "Error extracting Minecraft version: " + e.getMessage());
         debugLog("Exception extracting Minecraft version: " + e.getMessage());
         cachedMCVersion = "unknown";
         return cachedMCVersion;
      }
   }

   public static boolean isMinecraftVersionAtLeast(String minVersion) {
      String currentVersion = getShaderLoaderMCVersion();
      if (minVersion != null && !"unknown".equals(currentVersion) && !"unknown".equals(minVersion)) {
         try {
            return VersionComparator.isNewerOrEqual(currentVersion, minVersion);
         } catch (NumberFormatException e) {
            EuphoriaPatcher.log(1, 0, "Error comparing versions: " + e.getMessage());
            return false;
         }
      } else {
         return false;
      }
   }

   static String extractIrisMinecraftVersion(String fileName) {
      String lowerFileName = fileName.toLowerCase(Locale.ROOT);
      Matcher matcher = IRIS_MC_AFTER_PLUS_FILE.matcher(lowerFileName);
      if (matcher.find()) {
         return matcher.group(1);
      }

      matcher = IRIS_MC_FIRST_FILE.matcher(lowerFileName);
      return matcher.find() ? matcher.group(1) : null;
   }

   static boolean isMinecraftVersion(String version) {
      return version != null && MINECRAFT_VERSION.matcher(version).matches();
   }

   static String extractIrisVersion(String fileName) {
      Matcher matcher = IRIS_FILE_VERSION.matcher(fileName.toLowerCase(Locale.ROOT));
      return matcher.find() ? matcher.group(1) : null;
   }

   public static int getShaderLoaderVersion() {
      if (cachedShaderLoaderVersion != null) {
         debugLog("Using cached shader loader version: " + cachedShaderLoaderVersion);
         return cachedShaderLoaderVersion;
      }

      debugLog("Extracting shader loader version from filename");

      try {
         File shaderFile = findShaderLoaderFile();
         if (shaderFile == null) {
            debugLog("No shader file found, returning 0");
            cachedShaderLoaderVersion = 0;
            return cachedShaderLoaderVersion;
         }

         String fileName = shaderFile.getName();
         String lowerFileName = fileName.toLowerCase(Locale.ROOT);
         String extractedVersion = null;
         debugLog("Parsing shader loader version from filename: " + fileName);
         if (lowerFileName.startsWith("iris")) {
            debugLog("Detected Iris format");
            extractedVersion = extractIrisVersion(fileName);
            debugLog("Extracted Iris version: " + extractedVersion);
         } else if (lowerFileName.startsWith("oculus") || lowerFileName.startsWith("mekalus") || lowerFileName.startsWith("emberlens")) {
            debugLog("Detected Oculus-like format (" + lowerFileName + ")");
            int lastDashIndex = fileName.lastIndexOf(45);
            int jarIndex = lowerFileName.indexOf(".jar");
            if (lastDashIndex != -1 && jarIndex != -1 && jarIndex > lastDashIndex) {
               String fullVersion = fileName.substring(lastDashIndex + 1, jarIndex);
               if (lowerFileName.startsWith("mekalus") && fullVersion.matches("\\d+\\.\\d+\\.\\d+\\.\\d+")) {
                  String[] versionParts = fullVersion.split("\\.");
                  extractedVersion = versionParts[0] + "." + versionParts[1] + "." + versionParts[2];
                  debugLog("Simplified Mekalus version from " + fullVersion + " to " + extractedVersion);
               } else {
                  extractedVersion = fullVersion;
               }

               debugLog("Extracted version: " + extractedVersion);
            }
         } else if (lowerFileName.startsWith("angelica")) {
            debugLog("Detected Angelica format");
            int angelicaIndex = lowerFileName.indexOf("angelica-");
            int betaIndex = lowerFileName.indexOf("-beta");
            if (angelicaIndex != -1 && betaIndex != -1 && betaIndex > angelicaIndex) {
               extractedVersion = fileName.substring(angelicaIndex + 9, betaIndex);
               debugLog("Extracted Angelica version: " + extractedVersion);
            }
         } else {
            if (lowerFileName.startsWith("optifine")) {
               debugLog("OptiFine detected - returning version 0 as specified");
               cachedShaderLoaderVersion = 0;
               return cachedShaderLoaderVersion;
            }

            if (lowerFileName.startsWith("neoculus")) {
               debugLog("Detected NeOculus format");
               int lastDashIndex = fileName.lastIndexOf(45);
               int jarIndex = lowerFileName.indexOf(".jar");
               if (lastDashIndex != -1 && jarIndex != -1 && jarIndex > lastDashIndex) {
                  extractedVersion = fileName.substring(lastDashIndex + 1, jarIndex);
                  debugLog("Extracted NeOculus version: " + extractedVersion);
               }
            }
         }

         if (extractedVersion != null) {
            try {
               int versionInt = VersionComparator.toPackedInt(extractedVersion);
               debugLog("Converted shader loader version to integer: " + versionInt);
               cachedShaderLoaderVersion = versionInt;
               return cachedShaderLoaderVersion;
            } catch (Exception e) {
               debugLog("Error converting shader loader version to int: " + e.getMessage());
            }
         } else {
            debugLog("Could not extract shader loader version from filename");
         }

         debugLog("Setting shader loader version to 0");
         cachedShaderLoaderVersion = 0;
         return cachedShaderLoaderVersion;
      } catch (Exception e) {
         EuphoriaPatcher.log(2, 0, "Error extracting shader loader version: " + e.getMessage());
         debugLog("Exception extracting shader loader version: " + e.getMessage());
         cachedShaderLoaderVersion = 0;
         return cachedShaderLoaderVersion;
      }
   }

   public static String[] getShaderLoaderVersionDefine() {
      int version = getShaderLoaderVersion();
      String shaderLoader = getShaderLoader();
      switch (shaderLoader) {
         case "iris":
            return new String[]{"EUPHORIA_PATCHES_IRIS_VERSION", String.valueOf(version)};
         case "oculus":
            return new String[]{"EUPHORIA_PATCHES_OCULUS_VERSION", String.valueOf(version)};
         case "angelica":
            return new String[]{"EUPHORIA_PATCHES_ANGELICA_VERSION", String.valueOf(version)};
         case "neoculus":
            return new String[]{"EUPHORIA_PATCHES_NEOCULUS_VERSION", String.valueOf(version)};
         default:
            return null;
      }
   }

   public static Path getShaderLoaderConfigPath() {
      if (shaderLoaderConfigPath != null && Files.exists(shaderLoaderConfigPath)) {
         debugLog("Using cached shader loader config path: " + shaderLoaderConfigPath);
         return shaderLoaderConfigPath;
      }

      String shaderLoader = getShaderLoader();
      switch (shaderLoader) {
         case "iris":
            Path configPathxxx = EuphoriaPatcher.configDirectory.resolve("iris.properties");
            if (Files.exists(configPathxxx)) {
               debugLog("Found Iris config at: " + configPathxxx);
               shaderLoaderConfigPath = configPathxxx;
               return shaderLoaderConfigPath;
            }
            break;
         case "oculus":
         case "neoculus":
            Path configPathxx = EuphoriaPatcher.configDirectory.resolve("oculus.properties");
            if (Files.exists(configPathxx)) {
               debugLog("Found" + (shaderLoader.equals("neoculus") ? " NeOculus" : " Oculus") + " config at: " + configPathxx);
               shaderLoaderConfigPath = configPathxx;
               return shaderLoaderConfigPath;
            }
            break;
         case "optifine":
            Path configPathx = ModLoaderSpecifics.gameDirectory().resolve("optionsshaders.txt");
            if (Files.exists(configPathx)) {
               debugLog("Found OptiFine config at: " + configPathx);
               shaderLoaderConfigPath = configPathx;
               return shaderLoaderConfigPath;
            }
            break;
         case "angelica":
            Path configPath = EuphoriaPatcher.configDirectory.resolve("shaders.properties");
            if (Files.exists(configPath)) {
               debugLog("Found Angelica config at: " + configPath);
               shaderLoaderConfigPath = configPath;
               return shaderLoaderConfigPath;
            }
            break;
         default:
            Path configPath = EuphoriaPatcher.configDirectory.resolve("iris.properties");
            if (Files.exists(configPath)) {
               shaderLoaderConfigPath = configPath;
               return shaderLoaderConfigPath;
            }

            configPath = EuphoriaPatcher.configDirectory.resolve("oculus.properties");
            if (Files.exists(configPath)) {
               shaderLoaderConfigPath = configPath;
               return shaderLoaderConfigPath;
            }

            configPath = ModLoaderSpecifics.gameDirectory().resolve("optionsshaders.txt");
            if (Files.exists(configPath)) {
               shaderLoaderConfigPath = configPath;
               return shaderLoaderConfigPath;
            }

            configPath = EuphoriaPatcher.configDirectory.resolve("shaders.properties");
            if (Files.exists(configPath)) {
               shaderLoaderConfigPath = configPath;
               return shaderLoaderConfigPath;
            }
      }

      debugLog("No shader loader config found");
      shaderLoaderConfigPath = null;
      return null;
   }

   public static Path getCurrentShaderpackPath() {
      if (shaderLoaderConfigPath == null) {
         getShaderLoaderConfigPath();
      }

      if (shaderLoaderConfigPath == null) {
         debugLog("No shader loader config path available");
         return null;
      }

      try {
         long currentModifiedTime = Files.getLastModifiedTime(shaderLoaderConfigPath).toMillis();
         if (cachedCurrentShaderpackPath != null && currentModifiedTime == lastConfigModifiedTime) {
            debugLog("Using cached current shaderpack path (config unchanged): " + cachedCurrentShaderpackPath);
            return cachedCurrentShaderpackPath;
         }

         lastConfigModifiedTime = currentModifiedTime;
      } catch (IOException e) {
         debugLog("Could not check config file modification time: " + e.getMessage());
      }

      try {
         BufferedReader reader = new BufferedReader(new FileReader(shaderLoaderConfigPath.toFile()));

         label97: {
            Path cachedPath;
            label96: {
               Path var14;
               label95: {
                  label94: {
                     try {
                        while (true) {
                           String line;
                           if ((line = reader.readLine()) == null) {
                              break label97;
                           }

                           if (line.startsWith("shaderPack=")) {
                              String shaderpackName = line.substring("shaderPack=".length()).trim();
                              if (shaderpackName.isEmpty() || shaderpackName.equalsIgnoreCase("OFF")) {
                                 cachedCurrentShaderpackPath = null;
                                 cachedPath = null;
                                 break label96;
                              }

                              if (shaderpackPathCache.containsKey(shaderpackName)) {
                                 cachedPath = shaderpackPathCache.get(shaderpackName);
                                 if (cachedPath != null && Files.exists(cachedPath)) {
                                    debugLog("Using cached shaderpack path for: " + shaderpackName + " from the HashMap");
                                    cachedCurrentShaderpackPath = cachedPath;
                                    var14 = cachedPath;
                                    break label95;
                                 }

                                 shaderpackPathCache.remove(shaderpackName);
                              }

                              try {
                                 cachedPath = findShaderpackByName(shaderpackName);
                                 shaderpackPathCache.put(shaderpackName, cachedPath);
                                 cachedCurrentShaderpackPath = cachedPath;
                                 var14 = cachedPath;
                                 break label94;
                              } catch (Exception e) {
                                 debugLog("Error finding shaderpack: " + e.getMessage());
                                 EuphoriaPatcher.log(2, 0, "Could not find shaderpack: " + shaderpackName + " - " + e.getMessage());
                                 cachedCurrentShaderpackPath = null;
                                 var14 = null;
                                 break;
                              }
                           }
                        }
                     } catch (Throwable var8) {
                        try {
                           reader.close();
                        } catch (Throwable var5) {
                           var8.addSuppressed(var5);
                        }

                        throw var8;
                     }

                     reader.close();
                     return var14;
                  }

                  reader.close();
                  return var14;
               }

               reader.close();
               return var14;
            }

            reader.close();
            return cachedPath;
         }

         reader.close();
      } catch (IOException e) {
         EuphoriaPatcher.log(3, 0, "Error reading shader loader config: " + e.getMessage());
      }

      cachedCurrentShaderpackPath = null;
      return null;
   }

   public static String getCurrentShaderpackName() {
      Path shaderpackPath = getCurrentShaderpackPath();
      return shaderpackPath != null ? shaderpackPath.getFileName().toString() : null;
   }

   private static Path findShaderpackByName(String shaderpackName) throws IOException {
      try {
         Path directPath = EuphoriaPatcher.shaderpacks.resolve(shaderpackName);
         if (Files.exists(directPath)) {
            debugLog("Found shader directly: " + directPath);
            return directPath;
         }
      } catch (InvalidPathException e) {
         debugLog("Invalid path characters in shader name: " + e.getMessage());
      }

      String unescapedName = shaderpackName;
      if (shaderpackName.contains("\\u")) {
         unescapedName = unescapeJavaString(shaderpackName);
         debugLog("Unescaped '" + shaderpackName + "' to '" + unescapedName + "'");

         try {
            Path directPath = EuphoriaPatcher.shaderpacks.resolve(unescapedName);
            if (Files.exists(directPath)) {
               debugLog("Found shader with unescaped name: " + directPath);
               return directPath;
            }
         } catch (InvalidPathException e) {
            debugLog("Invalid path after unescaping: " + e.getMessage());
         }
      }

      debugLog("Direct path resolution failed, trying directory scan");
      boolean isErrorShader = shaderpackName.contains("EuphoriaPatches") && shaderpackName.contains("Error") && shaderpackName.contains("Shader");
      String finalUnescapedName = unescapedName;
      Stream<Path> fileStream = Files.list(EuphoriaPatcher.shaderpacks);

      Path var6;
      try {
         Path result = fileStream.filter(x$0 -> Files.exists(x$0)).filter(path -> {
            String fileName = path.getFileName().toString();
            if (fileName.equals(shaderpackName)) {
               debugLog("Found exact shader match: " + fileName);
               return true;
            } else if (fileName.equals(finalUnescapedName)) {
               debugLog("Found shader match with unescaped name: " + fileName);
               return true;
            } else if (isErrorShader && fileName.contains("EuphoriaPatches") && fileName.contains("Error") && fileName.contains("Shader")) {
               debugLog("Found error shader: " + fileName);
               return true;
            } else {
               return false;
            }
         }).findFirst().orElse(null);
         if (result == null) {
            debugLog("No matching shader found in directory scan");
         }

         var6 = result;
      } catch (Throwable var10) {
         if (fileStream != null) {
            try {
               fileStream.close();
            } catch (Throwable var7) {
               var10.addSuppressed(var7);
            }
         }

         throw var10;
      }

      if (fileStream != null) {
         fileStream.close();
      }

      return var6;
   }

   private static String unescapeJavaString(String str) {
      if (str != null && str.contains("\\u")) {
         StringBuilder sb = new StringBuilder();
         int i = 0;

         while (i < str.length()) {
            if (i < str.length() - 5 && str.charAt(i) == '\\' && str.charAt(i + 1) == 'u') {
               try {
                  String hex = str.substring(i + 2, i + 6);
                  int codePoint = Integer.parseInt(hex, 16);
                  sb.append((char)codePoint);
                  i += 6;
               } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                  sb.append(str.charAt(i));
                  i++;
               }
            } else {
               sb.append(str.charAt(i));
               i++;
            }
         }

         return sb.toString();
      } else {
         return str;
      }
   }
}

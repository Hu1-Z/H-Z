package com.euphoriapatches.euphoria_patcher.features.shader_settings;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import com.euphoriapatches.euphoria_patcher.util.VersionComparator;
import com.euphoriapatches.euphoria_patcher.util.shader.ShaderVersionComparator;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateShaderConfig {
   private static final String EUPHORIA_IDENTIFIER_KEY = "AAA_THIS_IS_A_EUPHORIA_PATCHES_SETTINGS_FILE";
   private static final String VERSION_IDENTIFIER_PREFIX = "AAB_FOR_EUPHORIA_PATCHES_VERSION_";
   private static final String VERSION_IDENTIFIER_SUFFIX = "=true";
   private static final String EUPHORIA_IDENTIFIER = "AAA_THIS_IS_A_EUPHORIA_PATCHES_SETTINGS_FILE=true";
   private static final Pattern EUPHORIA_FILE_PATTERN = Pattern.compile("Comp\\d+(?:\\.\\d+)*[rdp]?\\d*EP_|.*(?:EuphoriaPatches|Euphoria-Patches)", 2);
   private static final String TEMP_FILE_SUFFIX = ".ep-tmp";

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[UpdateShaderConfig] " + message);
   }

   private static ShaderDetector getShaderDetector() {
      EuphoriaPatcher instance = EuphoriaPatcher.getInstance();
      return instance != null ? instance.getShaderDetector() : null;
   }

   private static String removeTxtSuffix(String fileName) {
      return fileName.endsWith(".txt") ? fileName.substring(0, fileName.length() - ".txt".length()) : fileName;
   }

   private static String getVersionIdentifier() {
      String version = "_1.11.2";
      version = version.substring(1);
      return createVersionIdentifier(version);
   }

   static String createVersionIdentifier(String version) {
      String formattedVersion = version.replace(".", "_");
      return "AAB_FOR_EUPHORIA_PATCHES_VERSION_" + formattedVersion + "=true";
   }

   static String extractVersionFromIdentifier(String line) {
      if (line.startsWith("AAB_FOR_EUPHORIA_PATCHES_VERSION_") && line.endsWith("=true")) {
         String versionPart = line.substring("AAB_FOR_EUPHORIA_PATCHES_VERSION_".length(), line.length() - "=true".length());
         return "_" + versionPart.replace("_", ".");
      } else {
         return null;
      }
   }

   public static void updateShaderTxtConfigFile(boolean styleUnbound, boolean styleReimagined) {
      List<String> targetStyles = new ArrayList<>();
      if (styleReimagined) {
         targetStyles.add("Reimagined");
      }

      if (styleUnbound) {
         targetStyles.add("Unbound");
      }

      if (targetStyles.isEmpty()) {
         targetStyles.add("Reimagined");
      }

      boolean perStyle = targetStyles.size() > 1;
      Map<String, Path> sourcesByStyle = new LinkedHashMap<>();

      for (String targetStyle : targetStyles) {
         Path sourceConfig = findSourceConfigForStyle(perStyle ? targetStyle : null);
         if (sourceConfig != null) {
            sourcesByStyle.put(targetStyle, sourceConfig);
         }
      }

      for (Entry<String, Path> entry : sourcesByStyle.entrySet()) {
         doConfigFileCopy(entry.getValue(), entry.getKey());
      }

      markAllEPSettingsFiles();
   }

   private static Path findSourceConfigForStyle(String style) {
      if (style != null) {
         Path styleSpecific = openStreamAndFindConfig(style);
         if (styleSpecific != null) {
            return styleSpecific;
         }

         debugLog("No " + style + "-specific config found, falling back to newest config of any style");
      }

      return openStreamAndFindConfig(null);
   }

   private static Path openStreamAndFindConfig(String styleFilter) {
      try {
         DirectoryStream<Path> textStream = Files.newDirectoryStream(EuphoriaPatcher.shaderpacks, UpdateShaderConfig::isConfigFile);

         Path var2;
         try {
            var2 = findShaderConfigFile(textStream, true, styleFilter);
         } catch (Throwable var5) {
            if (textStream != null) {
               try {
                  textStream.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (textStream != null) {
            textStream.close();
         }

         return var2;
      } catch (IOException e) {
         EuphoriaPatcher.log(3, 0, "Error reading shaderpacks directory: " + e.getMessage());
         return null;
      }
   }

   public static void markAllEPSettingsFiles() {
      try {
         ShaderDetector detector = getShaderDetector();
         Path currentShaderpack = ShaderLoader.getCurrentShaderpackPath();
         Path currentSettingsFile = currentShaderpack == null ? null : EuphoriaPatcher.shaderpacks.resolve(currentShaderpack.getFileName() + ".txt");
         boolean convertCurrentSettings = SettingsConverterUtil.shouldConvertSettings(currentShaderpack);
         DirectoryStream<Path> configStream = Files.newDirectoryStream(
            EuphoriaPatcher.shaderpacks, path -> Files.isRegularFile(path) && path.toString().endsWith(".txt")
         );

         try {
            for (Path configFile : configStream) {
               String fileName = configFile.getFileName().toString();
               if (EUPHORIA_FILE_PATTERN.matcher(fileName).find()) {
                  String versionIdentifier = getVersionIdentifierForShader(fileName, detector);
                  debugLog("Identified settings file: " + fileName + " (version identifier: " + (versionIdentifier != null ? versionIdentifier : "none") + ")");
                  addIdentifierToSettingsFile(configFile, versionIdentifier, convertCurrentSettings && configFile.equals(currentSettingsFile));
               }
            }
         } catch (Throwable var10) {
            if (configStream != null) {
               try {
                  configStream.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }
            }

            throw var10;
         }

         if (configStream != null) {
            configStream.close();
         }
      } catch (IOException e) {
         EuphoriaPatcher.log(2, 0, "Error marking settings files: " + e.getMessage());
      }
   }

   public static void markCurrentEPSettingsFile() {
      try {
         Path currentShaderpack = ShaderLoader.getCurrentShaderpackPath();
         if (currentShaderpack == null) {
            debugLog("No current shaderpack selected");
            return;
         }

         ShaderDetector detector = getShaderDetector();
         if (detector == null || !detector.isEuphoriaPatchesShader(currentShaderpack)) {
            debugLog("Current shaderpack is not an EP shader: " + currentShaderpack.getFileName());
            return;
         }

         String configFileName = currentShaderpack.getFileName() + ".txt";
         Path configFile = EuphoriaPatcher.shaderpacks.resolve(configFileName);
         if (!Files.isRegularFile(configFile)) {
            debugLog("Config file does not exist: " + configFileName);
            return;
         }

         debugLog("Marking current EP settings file: " + configFileName);
         addIdentifierToSettingsFile(
            configFile, getVersionIdentifierForShader(configFileName, detector), SettingsConverterUtil.shouldConvertSettings(currentShaderpack)
         );
      } catch (Exception e) {
         EuphoriaPatcher.log(2, 0, "Error marking current settings file: " + e.getMessage());
      }
   }

   private static String getVersionIdentifierForShader(String shaderName, ShaderDetector detector) {
      String baseShaderName = removeTxtSuffix(shaderName);
      String versionFromShader = readVersionFromShader(baseShaderName, detector);
      if (versionFromShader == null) {
         return shaderName.contains("_1.11.2") ? getVersionIdentifier() : null;
      } else {
         String currentVersion = "_1.11.2".substring(1);
         int comparison = VersionComparator.compareVersionStrings(versionFromShader, currentVersion);
         debugLog("Version check for " + baseShaderName + ": pack.json=" + versionFromShader + ", current=" + currentVersion + ", comparison=" + comparison);
         if (comparison >= 0) {
            String identifier = createVersionIdentifier(versionFromShader);
            debugLog("Will add version identifier: " + identifier);
            return identifier;
         } else {
            debugLog("Shader version is older than current version, not adding version identifier");
            return null;
         }
      }
   }

   private static String readVersionFromShader(String baseShaderName, ShaderDetector detector) {
      if (detector == null) {
         debugLog("ShaderDetector not available, falling back to filename check");
         return null;
      }

      Path shaderPath = EuphoriaPatcher.shaderpacks.resolve(baseShaderName);
      if (!Files.exists(shaderPath)) {
         debugLog("Could not find shader pack for: " + baseShaderName + ", falling back to filename check");
         return null;
      }

      String versionFromShader = detector.getEuphoriaPatchesVersionFromShader(shaderPath);
      if (versionFromShader == null) {
         debugLog("Could not read version from shader pack: " + baseShaderName + ", falling back to filename check");
      }

      return versionFromShader;
   }

   public static void addIdentifiersToSavedSettings(Path settingsFile, Properties settings) {
      try {
         String fileName = settingsFile.getFileName().toString();
         if (!fileName.endsWith(".txt")) {
            return;
         }

         if (hasOnlyIdentifiers(settings)) {
            settings.clear();
            debugLog("No settings left besides the identifiers, letting Iris delete: " + fileName);
            return;
         }

         ShaderDetector detector = getShaderDetector();
         if (detector == null || !detector.isEuphoriaPatchesShader(settingsFile.resolveSibling(removeTxtSuffix(fileName)))) {
            debugLog("Not adding identifiers to the saved settings, not an EP shader: " + fileName);
            return;
         }

         addIdentifiersToProperties(settings, getVersionIdentifierForShader(fileName, detector));
         debugLog("Added identifiers to the settings that Iris is about to save: " + fileName);
      } catch (Exception e) {
         EuphoriaPatcher.log(2, 0, "Error adding identifiers to the saved settings: " + e.getMessage());
      }
   }

   private static boolean isIdentifierKey(String key) {
      return key.equals("AAA_THIS_IS_A_EUPHORIA_PATCHES_SETTINGS_FILE") || key.startsWith("AAB_FOR_EUPHORIA_PATCHES_VERSION_");
   }

   static boolean hasOnlyIdentifiers(Properties settings) {
      for (String key : settings.stringPropertyNames()) {
         if (!isIdentifierKey(key)) {
            return false;
         }
      }

      return true;
   }

   static void addIdentifiersToProperties(Properties settings, String versionIdentifierToAdd) {
      String existingVersionIdentifier = null;

      for (String key : new ArrayList<>(settings.stringPropertyNames())) {
         if (key.startsWith("AAB_FOR_EUPHORIA_PATCHES_VERSION_")) {
            if ("true".equals(settings.getProperty(key))) {
               existingVersionIdentifier = higherVersionIdentifier(existingVersionIdentifier, key + "=true");
            }

            settings.remove(key);
         }
      }

      settings.setProperty("AAA_THIS_IS_A_EUPHORIA_PATCHES_SETTINGS_FILE", "true");
      String versionIdentifier = versionIdentifierToAdd != null ? versionIdentifierToAdd : existingVersionIdentifier;
      if (versionIdentifier != null) {
         settings.setProperty(versionIdentifier.substring(0, versionIdentifier.length() - "=true".length()), "true");
      }
   }

   static void addIdentifierToSettingsFile(Path configFile, String versionIdentifierToAdd, boolean allowSettingsConversion) {
      int attempt = 0;

      while (attempt < 3) {
         try {
            if (attempt > 0) {
               Thread.sleep(200 * attempt);
               EuphoriaPatcher.log(0, "Retry attempt " + attempt + " for file: " + configFile.getFileName());
            }

            debugLog("Starting to process file: " + configFile.getFileName());
            if (!Files.isWritable(configFile)) {
               debugLog("File is not writable: " + configFile.getFileName());
               return;
            }

            List<String> lines = Files.readAllLines(configFile, StandardCharsets.UTF_8);
            if (!hasSettingLines(lines)) {
               debugLog("File has no settings, leaving it alone: " + configFile.getFileName());
               return;
            }

            List<String> newLines = addIdentifiersToLines(configFile, lines, versionIdentifierToAdd, allowSettingsConversion);
            if (newLines == null) {
               return;
            }

            debugLog("About to write to file: " + configFile.getFileName());
            writeAtomically(configFile, newLines);
            debugLog("Updated identifiers in settings file: " + configFile.getFileName());
            return;
         } catch (IOException e) {
            if (attempt == 2) {
               EuphoriaPatcher.log(2, 0, "Error adding identifier to settings file " + configFile.getFileName() + ": " + e.getMessage());
            }

            attempt++;
         } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
         }
      }
   }

   private static List<String> addIdentifiersToLines(Path configFile, List<String> lines, String versionIdentifierToAdd, boolean allowSettingsConversion) {
      boolean settingsChanged = false;
      if (allowSettingsConversion) {
         List<String> convertedLines = ShaderSettingsConverter.convertLines(lines);
         settingsChanged = !lines.equals(convertedLines);
         lines = convertedLines;
         debugLog("Applied settings conversions to file: " + configFile.getFileName() + (settingsChanged ? " (changes applied)" : " (no changes needed)"));
      }

      boolean mainIdentifierExists = false;
      String existingVersionIdentifier = null;
      int versionIdentifierCount = 0;

      for (String line : lines) {
         String trimmed = line.trim();
         if (trimmed.equals("AAA_THIS_IS_A_EUPHORIA_PATCHES_SETTINGS_FILE=true")) {
            mainIdentifierExists = true;
         } else if (trimmed.startsWith("AAB_FOR_EUPHORIA_PATCHES_VERSION_") && trimmed.endsWith("=true")) {
            versionIdentifierCount++;
            existingVersionIdentifier = higherVersionIdentifier(existingVersionIdentifier, trimmed);
         }
      }

      boolean hasDuplicateVersionIdentifiers = versionIdentifierCount > 1;
      if (settingsChanged
         || !mainIdentifierExists
         || hasDuplicateVersionIdentifiers
         || versionIdentifierToAdd != null && (existingVersionIdentifier == null || !existingVersionIdentifier.equals(versionIdentifierToAdd))) {
         if (hasDuplicateVersionIdentifiers) {
            debugLog("Found duplicate version identifiers - will collapse to one marker for: " + configFile.getFileName());
         }

         List<String> newLines = new ArrayList<>();

         for (String line : lines) {
            if (line.trim().startsWith("#")) {
               newLines.add(line);
            }
         }

         newLines.add("AAA_THIS_IS_A_EUPHORIA_PATCHES_SETTINGS_FILE=true");
         if (versionIdentifierToAdd != null) {
            newLines.add(versionIdentifierToAdd);
         } else if (existingVersionIdentifier != null) {
            newLines.add(existingVersionIdentifier);
            debugLog("Preserved existing version identifier: " + existingVersionIdentifier);
         }

         for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("#")
               && !trimmed.equals("AAA_THIS_IS_A_EUPHORIA_PATCHES_SETTINGS_FILE=true")
               && (!trimmed.startsWith("AAB_FOR_EUPHORIA_PATCHES_VERSION_") || !trimmed.endsWith("=true"))) {
               newLines.add(line);
            }
         }

         return newLines;
      } else {
         debugLog((allowSettingsConversion ? "No settings changes needed and identifiers" : "Identifiers") + " are correct for: " + configFile.getFileName());
         return null;
      }
   }

   private static String higherVersionIdentifier(String current, String candidate) {
      if (current == null) {
         return candidate;
      }

      String currentVersion = extractVersionFromIdentifier(current);
      String candidateVersion = extractVersionFromIdentifier(candidate);
      return currentVersion != null
            && candidateVersion != null
            && VersionComparator.compareVersionsWithDev(candidateVersion.substring(1), currentVersion.substring(1)) > 0
         ? candidate
         : current;
   }

   private static boolean hasSettingLines(List<String> lines) throws IOException {
      Properties settings = new Properties();
      settings.load(new StringReader(String.join("\n", lines)));
      return !hasOnlyIdentifiers(settings);
   }

   private static void writeAtomically(Path configFile, List<String> newLines) throws IOException {
      Path tempFile = configFile.resolveSibling(configFile.getFileName() + ".ep-tmp");

      try {
         BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8);

         try {
            for (String line : newLines) {
               writer.write(line);
               writer.newLine();
            }
         } catch (Throwable var11) {
            if (writer != null) {
               try {
                  writer.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }
            }

            throw var11;
         }

         if (writer != null) {
            writer.close();
         }

         Files.move(tempFile, configFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } finally {
         Files.deleteIfExists(tempFile);
      }
   }

   private static void doConfigFileCopy(Path configFilePath, String style) {
      String newName = "Complementary" + style + "_r5.10" + " + " + "EuphoriaPatches" + "_1.11.2" + ".txt";

      try {
         Path newPath = configFilePath.resolveSibling(newName);
         if (Files.exists(newPath)) {
            debugLog("Target config file already exists, skipping copy: " + newName);
            EuphoriaPatcher.log(0, "Shader config file already up to date!");
            return;
         }

         if (configFilePath.equals(newPath)) {
            debugLog("Source config file already has the target name, skipping copy: " + newName);
            return;
         }

         Files.copy(configFilePath, newPath);
         addIdentifierToSettingsFile(newPath, getVersionIdentifier(), true);
         EuphoriaPatcher.log(0, "Successfully updated the " + style + " shader config file to the latest version!");
      } catch (IOException e) {
         EuphoriaPatcher.log(3, 0, "Could not rename the config file: " + e.getMessage());
      }
   }

   private static boolean isConfigFile(Path path) {
      return Files.isRegularFile(path) && path.getFileName().toString().endsWith(".txt");
   }

   private static Path findShaderConfigFile(DirectoryStream<Path> textStream, boolean searchOldEuphoriaConfigs, String styleFilter) {
      List<Path> euphoriaFiles = new ArrayList<>();
      List<Path> baseFiles = new ArrayList<>();
      List<Path> flaggedFiles = new ArrayList<>();

      for (Path potentialTextFile : textStream) {
         String name = potentialTextFile.getFileName().toString();
         if (name.endsWith(".txt")) {
            if (!name.contains("EuphoriaPatches") && !name.contains("EP_")) {
               String versionFromFile = getEuphoriaPatchesVersionFromFile(potentialTextFile);
               if (versionFromFile != null) {
                  flaggedFiles.add(potentialTextFile);
                  debugLog("Found flagged file: " + name + " with version " + versionFromFile);
               } else if (name.matches(".*Complementary.*(Reimagined|Unbound).*")) {
                  baseFiles.add(potentialTextFile);
                  debugLog("Found base file: " + name);
               } else {
                  debugLog("Skipping non-matching file: " + name);
               }
            } else {
               euphoriaFiles.add(potentialTextFile);
               debugLog("Found Euphoria named file: " + name);
            }
         }
      }

      if (styleFilter != null) {
         euphoriaFiles.removeIf(p -> !p.getFileName().toString().contains(styleFilter));
         baseFiles.removeIf(p -> !p.getFileName().toString().contains(styleFilter));
         if (!flaggedFiles.isEmpty()) {
            debugLog("Ignoring " + flaggedFiles.size() + " flagged file(s) - style cannot be determined from their name");
            flaggedFiles.clear();
         }
      }

      debugLog(
         "Found "
            + euphoriaFiles.size()
            + " Euphoria files, "
            + flaggedFiles.size()
            + " flagged files, and "
            + baseFiles.size()
            + " base files"
            + (styleFilter != null ? " (filtered to style: " + styleFilter + ")" : "")
      );
      if (!euphoriaFiles.isEmpty()) {
         debugLog("Sorting Euphoria files by version...");
         euphoriaFiles.sort(UpdateShaderConfig::compareConfigFiles);
         Path latestEuphoriaConfig = euphoriaFiles.get(euphoriaFiles.size() - 1);
         String latestName = latestEuphoriaConfig.getFileName().toString();
         if (!searchOldEuphoriaConfigs) {
            debugLog("Selected latest Euphoria config: " + latestName);
            return latestEuphoriaConfig;
         }

         if (!latestName.contains("_1.11.2") || latestName.contains("dev")) {
            debugLog("Selected old Euphoria config: " + latestName);
            return latestEuphoriaConfig;
         }
      }

      if (!flaggedFiles.isEmpty()) {
         debugLog("Sorting flagged files by embedded version...");
         flaggedFiles.sort(UpdateShaderConfig::compareConfigFiles);
         Path latestFlaggedFile = flaggedFiles.get(flaggedFiles.size() - 1);
         String latestName = latestFlaggedFile.getFileName().toString();
         debugLog("Selected flagged file: " + latestName + " with embedded version: " + getEuphoriaPatchesVersionFromFile(latestFlaggedFile));
         return latestFlaggedFile;
      } else if (!baseFiles.isEmpty()) {
         debugLog("No Euphoria files found, falling back to base files");
         baseFiles.sort(UpdateShaderConfig::compareConfigFiles);
         Path latestBaseFile = baseFiles.get(baseFiles.size() - 1);
         debugLog("Selected base file: " + latestBaseFile.getFileName());
         return latestBaseFile;
      } else {
         debugLog("No suitable config file found");
         return null;
      }
   }

   static String getEuphoriaPatchesVersionFromFile(Path file) {
      try {
         List<String> lines = Files.readAllLines(file);
         boolean foundMainIdentifier = false;
         String highestVersion = null;

         for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.equals("AAA_THIS_IS_A_EUPHORIA_PATCHES_SETTINGS_FILE=true")) {
               foundMainIdentifier = true;
               debugLog("Found main identifier in file: " + file.getFileName());
            } else if (trimmed.startsWith("AAB_FOR_EUPHORIA_PATCHES_VERSION_") && trimmed.endsWith("=true")) {
               String version = extractVersionFromIdentifier(trimmed);
               if (version != null) {
                  debugLog("Found version identifier in file: " + file.getFileName() + " - " + version);
                  if (highestVersion == null || VersionComparator.compareVersionsWithDev(version.substring(1), highestVersion.substring(1)) > 0) {
                     highestVersion = version;
                  }
               }
            }
         }

         if (!foundMainIdentifier) {
            debugLog("Main identifier not found in file: " + file.getFileName());
            return null;
         } else if (highestVersion != null) {
            debugLog("Using highest version identifier in file: " + file.getFileName() + " - " + highestVersion);
            return highestVersion;
         } else {
            debugLog("Found main identifier but no version in file: " + file.getFileName() + " - using default 1.0.0");
            return "_1.0.0";
         }
      } catch (IOException e) {
         EuphoriaPatcher.log(0, "Error reading file " + file.getFileName() + ": " + e.getMessage());
         return null;
      }
   }

   private static int compareConfigFiles(Path p1, Path p2) {
      int versionCompare = ShaderVersionComparator.compareConfigFileVersions(getConfigFileVersion(p1), getConfigFileVersion(p2));
      if (versionCompare != 0) {
         return versionCompare;
      }

      int timeCompare = Long.compare(getLastModifiedMillis(p1), getLastModifiedMillis(p2));
      if (timeCompare != 0) {
         debugLog("Versions equal for " + p1.getFileName() + " / " + p2.getFileName() + " - breaking tie by last modified time (" + timeCompare + ")");
      }

      return timeCompare;
   }

   private static long getLastModifiedMillis(Path path) {
      try {
         return Files.getLastModifiedTime(path).toMillis();
      } catch (IOException e) {
         debugLog("Could not read last modified time for " + path.getFileName() + ": " + e.getMessage());
         return 0L;
      }
   }

   private static String getConfigFileVersion(Path path) {
      String versionFromFile = getEuphoriaPatchesVersionFromFile(path);
      if (versionFromFile != null) {
         String result = versionFromFile.substring(1) + "|0";
         debugLog("Using embedded version for " + path.getFileName() + ": " + result);
         return result;
      }

      String name = path.getFileName().toString();
      Pattern euphoriaPattern = Pattern.compile(
         "(?:[a-zA-Z_]+)?[rdp]?(\\d+(?:\\.\\d+)*)(?:[rdp]\\d+)?(?: \\+ )?(?:EuphoriaPatches_|EP_)(\\d+(?:\\.\\d+)*(?:-dev\\d+)?)"
      );
      Matcher euphoriaMatcher = euphoriaPattern.matcher(name);
      if (euphoriaMatcher.find()) {
         String mainVersion = euphoriaMatcher.group(1);
         String patchVersion = euphoriaMatcher.group(2);
         if (patchVersion != null) {
            String result = patchVersion + "|" + mainVersion;
            debugLog("Extracted Euphoria version from filename " + name + ": " + result);
            return result;
         } else {
            debugLog("Found main version only in " + name + ": 0|" + mainVersion);
            return "0|" + mainVersion;
         }
      } else {
         Pattern basePattern = Pattern.compile(".*Complementary.*[_r]([\\d.]+).*");
         Matcher baseMatcher = basePattern.matcher(name);
         if (baseMatcher.find()) {
            String baseVersion = baseMatcher.group(1);
            String result = "0|" + baseVersion;
            debugLog("Extracted base version from filename " + name + ": " + result);
            return result;
         } else {
            debugLog("Could not extract any version from " + name + ", using default 0|0");
            return "0|0";
         }
      }
   }
}

package com.euphoriapatches.euphoria_patcher.services;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.io.ArchiveOperations;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.UserPersistentData;
import com.euphoriapatches.euphoria_patcher.util.VersionComparator;
import com.euphoriapatches.euphoria_patcher.util.shader.ShaderPropertyReader;
import com.euphoriapatches.shadow.org.apache.commons.io.FileUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;

public class ShaderNamingService {
   private final String brandName;
   private final String patchName;
   private final String version;
   private final String patchVersion;
   private final String commonLocation;
   private final String shaderMyFileLocation;
   private final Path shaderpacks;
   private final ShaderDetector shaderDetector;

   public ShaderNamingService(
      String brandName,
      String patchName,
      String version,
      String patchVersion,
      String commonLocation,
      String shaderMyFileLocation,
      Path shaderpacks,
      ShaderDetector shaderDetector
   ) {
      this.brandName = brandName;
      this.patchName = patchName;
      this.version = version;
      this.patchVersion = patchVersion;
      this.commonLocation = commonLocation;
      this.shaderMyFileLocation = shaderMyFileLocation;
      this.shaderpacks = shaderpacks;
      this.shaderDetector = shaderDetector;
   }

   public Path renameToCorrectShaderName(Path path) {
      try {
         String fileName = path.getFileName().toString();
         String style;
         if (fileName.contains("Unbound")) {
            style = "Unbound";
         } else if (fileName.contains("Reimagined")) {
            style = "Reimagined";
         } else {
            style = ShaderPropertyReader.detectStyleFromCommonFile(path, this.commonLocation);
            debugLog("Detected " + style + " style from common.glsl file");
         }

         String correctName = this.brandName + style + this.version;
         if (fileName.endsWith(".zip")) {
            correctName = correctName + ".zip";
         }

         if (fileName.equals(correctName)) {
            return path;
         } else {
            Path targetPath = path.resolveSibling(correctName);
            if (Files.exists(targetPath)) {
               debugLog("A file with the correct name already exists: " + targetPath.getFileName());
               return path;
            } else {
               Path renamedPath = Files.move(path, targetPath);
               this.log(0, "Renamed shader from \"" + fileName + "\" to \"" + correctName + "\"");
               return renamedPath;
            }
         }
      } catch (IOException e) {
         this.log(2, "Failed to rename shader: " + e.getMessage());
         return path;
      }
   }

   public void createAlternativeShaderNames(Path patchedShaderPath, boolean isAlreadyInstalled, String alternativeShaderNames) {
      debugLog("createAlternativeShaderNames called with isAlreadyInstalled: " + isAlreadyInstalled);
      String baseVersion = this.version.replace("_", "");
      String patchVersionClean = this.patchVersion.replace("_", "");
      String illegalChars = "[\\\\/:*?\"<>|]";
      String[] alternativeNames = alternativeShaderNames.isEmpty() ? new String[0] : alternativeShaderNames.split(",");
      Set<String> configuredAlternativeNames = new TreeSet<>();

      for (String name : alternativeNames) {
         String trimmedName = name.trim();
         if (!trimmedName.isEmpty()) {
            String finalName = trimmedName.replace("{baseVersion}", baseVersion).replace("{patchVersion}", patchVersionClean);
            if (finalName.matches(".*" + illegalChars + ".*")) {
               this.log(2, "Skipping alternative shader name with illegal characters: \"" + finalName + "\"");
            } else {
               configuredAlternativeNames.add(finalName);
               if (!UserPersistentData.hasKnownAlternativeShaderName(finalName)) {
                  debugLog("Alternative shader \"" + finalName + "\" has not been created before, creating it now.");
                  this.createShaderCopy(patchedShaderPath, finalName);
               } else {
                  Path targetPath = this.shaderpacks.resolve(finalName);
                  if (isAlreadyInstalled) {
                     if (Files.exists(targetPath)) {
                        try {
                           boolean isCorrupted = !this.shaderDetector.hasEuphoriaFile(targetPath);
                           if (isCorrupted) {
                              debugLog("Found corrupted alternative shader \"" + finalName + "\", regenerating...");
                              ArchiveOperations.deleteRecursively(targetPath);
                              this.createShaderCopy(patchedShaderPath, finalName);
                           } else {
                              UserPersistentData.rememberAlternativeShaderNames(finalName);
                              debugLog("Alternative shader \"" + finalName + "\" exists and is valid, skipping.");
                           }
                        } catch (IOException e) {
                           this.log(2, "Error verifying alternative shader \"" + finalName + "\": " + e.getMessage());
                        }
                     } else if (UserPersistentData.hasKnownAlternativeShaderName(finalName)) {
                        debugLog(
                           "Alternative shader \""
                              + finalName
                              + "\" was previously created but is now missing, assuming the user deleted it and skipping creation."
                        );
                     } else {
                        debugLog("Alternative shader \"" + finalName + "\" has not been created before, creating it now.");
                        this.createShaderCopy(patchedShaderPath, finalName);
                     }
                  } else {
                     this.createShaderCopy(patchedShaderPath, finalName);
                  }
               }
            }
         }
      }

      UserPersistentData.pruneAlternativeShaderNames(configuredAlternativeNames);
      if (configuredAlternativeNames.isEmpty()) {
         debugLog("No alternative shader names configured.");
      }
   }

   public void createShaderCopy(Path sourceShaderPath, String newName) {
      try {
         Path shaderpacks = sourceShaderPath.getParent();
         Path targetPath = shaderpacks.resolve(newName);
         if (Files.exists(targetPath)) {
            Path myFilePath = targetPath.resolve(this.shaderMyFileLocation);
            if (Files.exists(myFilePath)) {
               BufferedReader reader = Files.newBufferedReader(myFilePath);

               String firstLine;
               try {
                  firstLine = reader.readLine();
               } catch (Throwable var11) {
                  if (reader != null) {
                     try {
                        reader.close();
                     } catch (Throwable var10) {
                        var11.addSuppressed(var10);
                     }
                  }

                  throw var11;
               }

               if (reader != null) {
                  reader.close();
               }

               if (firstLine != null && firstLine.startsWith("// Euphoria Patches")) {
                  String fileVersion = firstLine.replace("// Euphoria Patches ", "").trim();
                  String expectedVersion = this.patchVersion.replace("_", "");
                  if (!VersionComparator.isNewerVersion(expectedVersion, fileVersion)) {
                     debugLog("Skipping creation of alternative shader name \"" + newName + "\" as it already exists with current version.");
                     return;
                  }

                  debugLog("Found outdated alternative shader \"" + newName + "\" (version " + fileVersion + "), updating to " + expectedVersion);
                  ArchiveOperations.deleteRecursively(targetPath);
               } else {
                  debugLog("Found existing shader with name \"" + newName + "\" but couldn't verify version, replacing it.");
                  ArchiveOperations.deleteRecursively(targetPath);
               }
            } else {
               debugLog("Found existing shader with name \"" + newName + "\" but it doesn't appear to be a valid Euphoria shader, replacing it.");
               ArchiveOperations.deleteRecursively(targetPath);
            }
         }

         this.log(0, "Creating alternative shader names from: " + sourceShaderPath.getFileName());
         debugLog("Creating alternative shader with name: \"" + newName + "\"");
         FileUtils.copyDirectory(sourceShaderPath.toFile(), targetPath.toFile());
         UserPersistentData.rememberAlternativeShaderNames(newName);
         this.log(0, "Successfully created alternative shader: \"" + newName + "\"");
      } catch (IOException e) {
         this.log(2, "Error creating alternative shader \"" + newName + "\": " + e.getMessage());
      }
   }

   private void log(int level, String message) {
      EuphoriaPatcher.log(level, message);
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderNamingService] " + message);
   }
}

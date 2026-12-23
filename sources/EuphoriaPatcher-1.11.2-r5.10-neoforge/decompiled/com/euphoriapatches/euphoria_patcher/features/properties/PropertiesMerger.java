package com.euphoriapatches.euphoria_patcher.features.properties;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class PropertiesMerger {
   public static boolean mergeProperties(Path propertiesDir, Path targetFile) {
      if (Files.exists(propertiesDir) && Files.isDirectory(propertiesDir)) {
         try {
            debugLog("Starting properties merge from: " + propertiesDir);
            List<Path> orderedFiles = collectOrderedPropertiesFiles(propertiesDir);
            if (orderedFiles.isEmpty()) {
               debugLog("No properties files found to merge");
               return false;
            } else {
               debugLog("Found " + orderedFiles.size() + " properties files to merge");
               mergeFilesIntoTarget(orderedFiles, targetFile, propertiesDir);
               debugLog("Successfully merged properties into: " + targetFile);
               return true;
            }
         } catch (IOException e) {
            debugLog("Error during properties merge: " + e.getMessage());
            debugLog(EuphoriaLogger.getStackTrace(e));
            return false;
         }
      } else {
         debugLog("Properties directory does not exist or is not a directory: " + propertiesDir);
         return false;
      }
   }

   private static List<Path> collectOrderedPropertiesFiles(Path propertiesDir) throws IOException {
      List<Path> orderedFiles = new ArrayList<>();

      for (PropertiesOrder.OrderEntry entry : PropertiesOrder.getMergeOrder()) {
         Path entryPath = propertiesDir.resolve(entry.getName());
         if (!Files.exists(entryPath)) {
            debugLog("Order entry not found, skipping: " + entry.getName());
         } else {
            collectFilesFromEntry(entryPath, entry, orderedFiles);
         }
      }

      return orderedFiles;
   }

   private static void collectFilesFromEntry(Path entryPath, PropertiesOrder.OrderEntry entry, List<Path> result) throws IOException {
      if (Files.isRegularFile(entryPath) && entryPath.toString().endsWith(".properties")) {
         result.add(entryPath);
         debugLog("Added file to merge order: " + entryPath.getFileName());
      } else if (Files.isDirectory(entryPath)) {
         if (entry.hasChildren()) {
            Set<String> processedNames = new HashSet<>();

            for (PropertiesOrder.OrderEntry child : entry.getChildren()) {
               String childName = child.getName();
               if (isPattern(childName)) {
                  List<Path> matchedPaths = findMatchingPaths(entryPath, childName);
                  if (!matchedPaths.isEmpty()) {
                     debugLog("Pattern '" + childName + "' matched " + matchedPaths.size() + " items");

                     for (Path matchedPath : matchedPaths) {
                        collectFilesFromEntry(matchedPath, child, result);
                        processedNames.add(matchedPath.getFileName().toString());
                     }
                  } else {
                     debugLog("Pattern '" + childName + "' matched no items");
                  }
               } else {
                  Path childPath = entryPath.resolve(childName);
                  if (Files.exists(childPath)) {
                     collectFilesFromEntry(childPath, child, result);
                     processedNames.add(childName);
                  }
               }
            }

            collectRemainingPropertiesFiles(entryPath, processedNames, result);
         } else {
            collectAllPropertiesFiles(entryPath, result);
         }
      }
   }

   private static boolean isPattern(String name) {
      return name.contains(".*")
         || name.contains(".+")
         || name.contains("[")
         || name.contains("]")
         || name.contains("^")
         || name.contains("$")
         || name.contains("|")
         || name.contains("?")
         || name.contains("{")
         || name.matches(".*\\\\[dDwWsS].*");
   }

   private static List<Path> findMatchingPaths(Path directory, String patternString) {
      List<Path> matches = new ArrayList<>();

      try {
         Pattern pattern = Pattern.compile(patternString);
         DirectoryStream<Path> stream = Files.newDirectoryStream(directory);

         try {
            for (Path path : stream) {
               String fileName = path.getFileName().toString();
               if (pattern.matcher(fileName).matches()) {
                  matches.add(path);
                  debugLog("Pattern '" + patternString + "' matched: " + fileName);
               }
            }
         } catch (Throwable var9) {
            if (stream != null) {
               try {
                  stream.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }
            }

            throw var9;
         }

         if (stream != null) {
            stream.close();
         }

         matches.sort(Comparator.comparing(Path::getFileName));
      } catch (Exception e) {
         debugLog("Error compiling pattern '" + patternString + "': " + e.getMessage());
      }

      return matches;
   }

   private static void collectRemainingPropertiesFiles(Path directory, Set<String> excludeNames, List<Path> result) throws IOException {
      List<Path> filesInDir = new ArrayList<>();
      List<Path> subDirs = new ArrayList<>();
      DirectoryStream<Path> stream = Files.newDirectoryStream(directory);

      try {
         for (Path path : stream) {
            String name = path.getFileName().toString();
            if (!excludeNames.contains(name)) {
               if (Files.isRegularFile(path) && name.endsWith(".properties")) {
                  filesInDir.add(path);
               } else if (Files.isDirectory(path)) {
                  subDirs.add(path);
               }
            }
         }
      } catch (Throwable var10) {
         if (stream != null) {
            try {
               stream.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }
         }

         throw var10;
      }

      if (stream != null) {
         stream.close();
      }

      filesInDir.sort(Comparator.comparing(Path::getFileName));
      subDirs.sort(Comparator.comparing(Path::getFileName));

      for (Path file : filesInDir) {
         result.add(file);
         debugLog("Added remaining file to merge order: " + file.getFileName());
      }

      for (Path subDir : subDirs) {
         collectAllPropertiesFiles(subDir, result);
      }
   }

   private static void collectAllPropertiesFiles(Path directory, List<Path> result) throws IOException {
      List<Path> filesInDir = new ArrayList<>();
      List<Path> subDirs = new ArrayList<>();
      DirectoryStream<Path> stream = Files.newDirectoryStream(directory);

      try {
         for (Path path : stream) {
            if (Files.isRegularFile(path) && path.toString().endsWith(".properties")) {
               filesInDir.add(path);
            } else if (Files.isDirectory(path)) {
               subDirs.add(path);
            }
         }
      } catch (Throwable var8) {
         if (stream != null) {
            try {
               stream.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (stream != null) {
         stream.close();
      }

      filesInDir.sort(Comparator.comparing(Path::getFileName));

      for (Path file : filesInDir) {
         result.add(file);
         debugLog("Added file to merge order: " + file.getFileName());
      }

      subDirs.sort(Comparator.comparing(Path::getFileName));

      for (Path subDir : subDirs) {
         collectAllPropertiesFiles(subDir, result);
      }
   }

   private static void mergeFilesIntoTarget(List<Path> sourceFiles, Path targetFile, Path propertiesDir) throws IOException {
      Files.createDirectories(targetFile.getParent());
      StringBuilder mergedContent = new StringBuilder();
      mergedContent.append("###############################################################################\n");
      mergedContent.append("# Auto-merged block.properties file\n");
      mergedContent.append("# Generated by Euphoria Patcher - Properties Merger\n");
      mergedContent.append("#\n");
      mergedContent.append("# This file is automatically generated from fragmented properties files.\n");
      mergedContent.append("# Do not edit this file directly - your changes will be overwritten!\n");
      mergedContent.append("# Edit the individual files in shaders/blockProperties/ instead.\n");
      mergedContent.append("# Enable the \"autoMergeBlockProperties\" option in the Euphoria Patches Mod's config to automatically merge on changes.\n");
      mergedContent.append("###############################################################################\n\n");

      for (Path sourceFile : sourceFiles) {
         Path relativePath = propertiesDir.relativize(sourceFile);
         mergedContent.append("\n");
         mergedContent.append("# ============================================================================\n");
         mergedContent.append("# Source: ").append(relativePath.toString().replace('\\', '/')).append("\n");
         mergedContent.append("# ============================================================================\n");
         String content = readFileContent(sourceFile);
         mergedContent.append(content);
         if (!content.endsWith("\n")) {
            mergedContent.append("\n");
         }
      }

      Files.write(targetFile, mergedContent.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
      debugLog("Merged " + sourceFiles.size() + " files into " + targetFile.getFileName());
   }

   private static String readFileContent(Path file) throws IOException {
      return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[PropertiesMerger] " + message);
   }
}

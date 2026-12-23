package com.euphoriapatches.euphoria_patcher.features;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.regex.Pattern;

public class ModifyPatchedShaderpacks {
   private static final Map<String, Pattern> patternCache = new ConcurrentHashMap<>();

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ModifyPatchedShaderpacks] " + message);
   }

   public static void modifyFiles(
      Path patchedFile, boolean styleUnbound, boolean styleReimagined, String targetPath, String fileExtension, String... regexAndReplacements
   ) throws IOException {
      debugLog("Starting to modify files in '" + patchedFile.getFileName() + "', target path: " + targetPath);
      if (regexAndReplacements.length % 2 != 0) {
         EuphoriaPatcher.log(2, 0, "Regex and replacement pairs must be provided");
      } else {
         processShaderPacks(patchedFile, styleUnbound, styleReimagined, shaderPack -> {
            try {
               if (Files.isRegularFile(shaderPack) && shaderPack.toString().endsWith(".zip")) {
                  debugLog("Skipping ZIP file modification (not supported): " + shaderPack.getFileName());
                  return;
               }

               processDirectoryShaderpack(shaderPack, targetPath, fileExtension, regexAndReplacements);
            } catch (IOException e) {
               EuphoriaPatcher.log(2, 0, "Error processing files in " + shaderPack.getFileName() + ": " + e.getMessage());
            }
         });
         debugLog("Finished modifying files for target path: " + targetPath);
      }
   }

   private static void processDirectoryShaderpack(Path shaderPack, String targetPath, String fileExtension, String... regexAndReplacements) throws IOException {
      Path resolvedPath = shaderPack.resolve(targetPath);
      debugLog("Processing in shader pack directory: " + shaderPack.getFileName());
      if (fileExtension != null && Files.isDirectory(resolvedPath)) {
         debugLog("Processing directory: " + resolvedPath + " with extension filter: " + fileExtension);
         DirectoryStream<Path> files = Files.newDirectoryStream(resolvedPath, "*" + fileExtension);

         try {
            for (Path file : files) {
               modifyFile(file, regexAndReplacements);
            }
         } catch (Throwable var10) {
            if (files != null) {
               try {
                  files.close();
               } catch (Throwable var8) {
                  var10.addSuppressed(var8);
               }
            }

            throw var10;
         }

         if (files != null) {
            files.close();
         }
      } else if (Files.exists(resolvedPath)) {
         debugLog("Processing single file: " + resolvedPath);

         try {
            modifyFile(resolvedPath, regexAndReplacements);
         } catch (IOException e) {
            debugLog("Error processing file: " + e.getMessage());
         }
      } else {
         debugLog("Target path not found: " + resolvedPath);
      }
   }

   private static void modifyFile(Path filePath, String... regexAndReplacements) throws IOException {
      debugLog("Modifying file: " + filePath.getFileName());
      if (Files.size(filePath) > 100000L) {
         debugLog("File size is larger than 100KB, using line-by-line modification for: " + filePath.getFileName());

         try {
            lineByLineModify(filePath, regexAndReplacements);
         } catch (IOException e) {
            debugLog("Error during line-by-line modification: " + e.getMessage());
         }
      } else {
         String content = new String(Files.readAllBytes(filePath), StandardCharsets.UTF_8);
         String modifiedContent = applyReplacements(content, regexAndReplacements);
         if (!modifiedContent.equals(content)) {
            Files.write(filePath, modifiedContent.getBytes(StandardCharsets.UTF_8));
         }
      }

      debugLog("Successfully modified file: " + filePath.getFileName());
   }

   private static void lineByLineModify(Path filePath, String... regexAndReplacements) throws IOException {
      List<String> lines = Files.readAllLines(filePath);
      boolean modified = false;
      List<Pattern> patterns = new ArrayList<>();
      boolean[] patternMatched = new boolean[regexAndReplacements.length / 2];
      int totalPatterns = regexAndReplacements.length / 2;
      int matchedPatterns = 0;

      for (int i = 0; i < regexAndReplacements.length; i += 2) {
         String regex = regexAndReplacements[i];
         patterns.add(patternCache.computeIfAbsent(regex, Pattern::compile));
      }

      for (int lineNum = 0; lineNum < lines.size(); lineNum++) {
         String line = lines.get(lineNum);

         for (int i = 0; i < patterns.size(); i++) {
            if (!patternMatched[i]) {
               Pattern pattern = patterns.get(i);
               String replacement = regexAndReplacements[i * 2 + 1];
               if (pattern.matcher(line).find()) {
                  String newLine = line.replaceAll(pattern.pattern(), replacement);
                  if (!newLine.equals(line)) {
                     lines.set(lineNum, newLine);
                     modified = true;
                     patternMatched[i] = true;
                     matchedPatterns++;
                     debugLog("Match found and replaced on line " + (lineNum + 1) + " for pattern: " + pattern.pattern());
                  }
               }
            }
         }

         if (matchedPatterns == totalPatterns) {
            debugLog("All " + totalPatterns + " patterns matched - exiting file scan early at line " + (lineNum + 1));
            break;
         }
      }

      if (modified) {
         Files.write(filePath, lines);
      }
   }

   private static void processShaderPacks(Path patchedFile, boolean styleUnbound, boolean styleReimagined, Consumer<Path> processor) {
      debugLog("Processing shader packs with styleUnbound=" + styleUnbound + ", styleReimagined=" + styleReimagined);
      List<Path> shaderPacks = getShaderPacks(patchedFile, styleUnbound, styleReimagined);
      debugLog("Found " + shaderPacks.size() + " shader packs to process");

      for (Path shaderPack : shaderPacks) {
         if (Files.exists(shaderPack)) {
            processor.accept(shaderPack);
         } else {
            debugLog("Shader pack not found: " + shaderPack);
         }
      }
   }

   private static String applyReplacements(String content, String... regexAndReplacements) {
      debugLog("Applying " + regexAndReplacements.length / 2 + " regex replacements");
      String modifiedContent = content;

      for (int i = 0; i < regexAndReplacements.length; i += 2) {
         String regex = regexAndReplacements[i];
         String replacement = regexAndReplacements[i + 1];
         debugLog("Applying regex: '" + regex + "' -> '" + replacement + "'");
         modifiedContent = modifiedContent.replaceAll(regex, replacement);
      }

      return modifiedContent;
   }

   private static List<Path> getShaderPacks(Path patchedFile, boolean styleUnbound, boolean styleReimagined) {
      debugLog("Getting shader packs from: " + patchedFile.getFileName());
      List<Path> shaderPacks = new ArrayList<>();
      shaderPacks.add(patchedFile);
      if (styleUnbound && styleReimagined) {
         Path otherStylePath = patchedFile.getFileName().toString().contains("Reimagined")
            ? patchedFile.resolveSibling(patchedFile.getFileName().toString().replace("Reimagined", "Unbound"))
            : patchedFile.resolveSibling(patchedFile.getFileName().toString().replace("Unbound", "Reimagined"));
         debugLog("Looking for other style at: " + otherStylePath.getFileName());
         if (Files.exists(otherStylePath)) {
            debugLog("Found other style shader pack: " + otherStylePath.getFileName());
            shaderPacks.add(otherStylePath);
         } else {
            debugLog("Other style shader pack not found: " + otherStylePath.getFileName());
         }
      }

      return shaderPacks;
   }
}

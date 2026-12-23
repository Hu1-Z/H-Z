package com.euphoriapatches.euphoria_patcher.logging;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.integration.iris.IrisReloadManager;
import com.euphoriapatches.shadow.org.apache.commons.io.FileUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ErrorShaderGenerator {
   public static final String ERROR_SHADER_FOLDER = "_0EuphoriaPatches_ErrorShader";
   private static final String ERROR_TEXTS_FILE = "shaders/errorTexts.glsl";
   private static final int MAX_LINE_LENGTH = 90;
   private static final Map<Character, String> CHAR_TO_GLSL = new HashMap<>();
   private static final int MAX_ERROR_MESSAGES = 30;

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ErrorShaderGenerator] " + message);
   }

   public static void generateErrorShader(List<String> errorMessages) {
      try {
         if (errorMessages.size() > 30) {
            debugLog("Too many errors (" + errorMessages.size() + "), limiting to first " + 30);
            errorMessages = new ArrayList<>(errorMessages.subList(0, 30));
            errorMessages.add("");
            errorMessages.add("... and " + (errorMessages.size() - 30) + " more errors (truncated to prevent overflow)");
         }

         debugLog("Generating error shader with " + errorMessages.size() + " messages");
         Path targetDir = EuphoriaPatcher.shaderpacks.resolve("_0EuphoriaPatches_ErrorShader");
         boolean isErrorShaderActive = isErrorShaderActive();
         debugLog("Error shader is " + (isErrorShaderActive ? "active" : "not active"));
         if (Files.exists(targetDir)) {
            debugLog("Error shader directory already exists, updating files");
         } else {
            debugLog("Creating new error shader directory");
            Files.createDirectories(targetDir);
            boolean copySuccess = copyErrorShaderFolder(targetDir);
            if (!copySuccess) {
               EuphoriaPatcher.log(2, "Failed to copy error shader folder");
               return;
            }
         }

         String glslErrorText = generateGLSLErrorText(errorMessages);
         Path errorTextsPath = targetDir.resolve("shaders/errorTexts.glsl");
         if (!Files.exists(errorTextsPath.getParent())) {
            Files.createDirectories(errorTextsPath.getParent());
         }

         Files.write(errorTextsPath, glslErrorText.getBytes(StandardCharsets.UTF_8));
         debugLog("Successfully updated errorTexts.glsl");
         if (isErrorShaderActive) {
            debugLog("Scheduling shader reload since error shader is active");
            scheduleShaderReload();
         }
      } catch (IOException e) {
         debugLog("Exception generating error shader: " + e.getMessage());
         EuphoriaPatcher.log(3, "Error generating error shader: " + e.getMessage());
      }
   }

   public static boolean isErrorShaderActive() {
      String shaderName = ShaderLoader.getCurrentShaderpackName();
      return shaderName == null ? false : shaderName.equals("_0EuphoriaPatches_ErrorShader");
   }

   private static void scheduleShaderReload() {
      debugLog("Scheduling shader reload for error shader updates");
      IrisReloadManager.findAndScheduleReload();
   }

   private static boolean copyErrorShaderFolder(Path targetDir) {
      try {
         String resourcePath = "_0EuphoriaPatches_ErrorShader";
         Path sourcePath = Paths.get("src/main/resources/" + resourcePath);
         if (Files.exists(sourcePath)) {
            FileUtils.copyDirectory(sourcePath.toFile(), targetDir.toFile());
            return true;
         }

         ClassLoader classLoader = ErrorShaderGenerator.class.getClassLoader();
         String[] filesToCopy = new String[]{
            "shaders/composite.fsh",
            "shaders/composite.vsh",
            "shaders/dh_terrain.fsh",
            "shaders/dh_terrain.vsh",
            "shaders/dh_water.fsh",
            "shaders/dh_water.vsh",
            "shaders/errorTexts.glsl",
            "shaders/euphoria_patches.png",
            "shaders/euphoria_patches.png.mcmeta",
            "shaders/gbuffers_armor_glint.fsh",
            "shaders/gbuffers_armor_glint.vsh",
            "shaders/gbuffers_basic.fsh",
            "shaders/gbuffers_basic.vsh",
            "shaders/gbuffers_beaconbeam.fsh",
            "shaders/gbuffers_beaconbeam.vsh",
            "shaders/gbuffers_clouds.fsh",
            "shaders/gbuffers_clouds.vsh",
            "shaders/gbuffers_entities.fsh",
            "shaders/gbuffers_entities.vsh",
            "shaders/gbuffers_hand.fsh",
            "shaders/gbuffers_hand.vsh",
            "shaders/gbuffers_skybasic.fsh",
            "shaders/gbuffers_skybasic.vsh",
            "shaders/gbuffers_skytextured.fsh",
            "shaders/gbuffers_skytextured.vsh",
            "shaders/gbuffers_terrain.fsh",
            "shaders/gbuffers_terrain.vsh",
            "shaders/gbuffers_textured.fsh",
            "shaders/gbuffers_textured.vsh",
            "shaders/gbuffers_weather.fsh",
            "shaders/gbuffers_weather.vsh",
            "shaders/pack.json",
            "shaders/shaders.properties",
            "shaders/textRenderer.glsl",
            "shaders/warning.png"
         };

         for (String file : filesToCopy) {
            InputStream is = classLoader.getResourceAsStream(resourcePath + "/" + file);
            if (is != null) {
               Path targetFile = targetDir.resolve(file);
               Files.createDirectories(targetFile.getParent());
               Files.copy(is, targetFile, StandardCopyOption.REPLACE_EXISTING);
               is.close();
            } else {
               debugLog("Could not find resource: " + resourcePath + "/" + file);
            }
         }

         return true;
      } catch (IOException e) {
         debugLog("Error copying error shader folder: " + e.getMessage());
         EuphoriaPatcher.log(2, "Error copying error shader folder: " + e.getMessage());
         return false;
      }
   }

   private static String generateGLSLErrorText(List<String> messages) {
      StringBuilder glsl = new StringBuilder();

      for (int i = 0; i < messages.size(); i++) {
         String message = messages.get(i);
         if (message.startsWith("EuphoriaPatcher: ")) {
            message = message.substring("EuphoriaPatcher: ".length());
         }

         if (message.trim().isEmpty()) {
            glsl.append("beginTextError(3, offset);\n");
            glsl.append("    printLine();\n");
            glsl.append("endText(textColor);\n");
            glsl.append("offset.y += 1;\n\n");
         } else {
            List<String> lines = splitTextIntoLines(message);
            glsl.append("beginTextError(3, offset);\n");

            for (int j = 0; j < lines.size(); j++) {
               String line = lines.get(j);
               String[] chars = convertTextToGLSLChars(line);
               glsl.append("    printString((").append(String.join(", ", chars)).append("));\n");
               if (j < lines.size() - 1) {
                  glsl.append("    printLine();\n");
               }
            }

            glsl.append("endText(textColor);\n\n");
            if (i < messages.size() - 1) {
               glsl.append("offset.y += ").append(lines.size()).append(";\n\n");
            }
         }
      }

      return glsl.toString();
   }

   private static List<String> splitTextIntoLines(String text) {
      List<String> lines = new ArrayList<>();
      if (text.length() <= 90) {
         lines.add(text);
         return lines;
      }

      String[] words = text.split(" ");
      StringBuilder currentLine = new StringBuilder();

      for (String word : words) {
         if (currentLine.length() + word.length() + 1 > 90) {
            lines.add(currentLine.toString());
            currentLine = new StringBuilder(word);
         } else {
            if (currentLine.length() > 0) {
               currentLine.append(" ");
            }

            currentLine.append(word);
         }
      }

      if (currentLine.length() > 0) {
         lines.add(currentLine.toString());
      }

      return lines;
   }

   private static String[] convertTextToGLSLChars(String text) {
      List<String> result = new ArrayList<>();

      for (char c : text.toCharArray()) {
         if ((c < 'a' || c > 'z') && (c < 'A' || c > 'Z')) {
            if (c >= '0' && c <= '9') {
               result.add("_" + c);
            } else if (CHAR_TO_GLSL.containsKey(c)) {
               result.add(CHAR_TO_GLSL.get(c));
            }
         } else {
            result.add("_" + c);
         }
      }

      return result.toArray(new String[0]);
   }

   static {
      CHAR_TO_GLSL.put(' ', "_space");
      CHAR_TO_GLSL.put('_', "_under");
      CHAR_TO_GLSL.put('"', "_quote");
      CHAR_TO_GLSL.put('!', "_exclm");
      CHAR_TO_GLSL.put('>', "_gt");
      CHAR_TO_GLSL.put('<', "_lt");
      CHAR_TO_GLSL.put('[', "_opsqr");
      CHAR_TO_GLSL.put(']', "_clsqr");
      CHAR_TO_GLSL.put('(', "_opprn");
      CHAR_TO_GLSL.put(')', "_clprn");
      CHAR_TO_GLSL.put('█', "_block");
      CHAR_TO_GLSL.put('©', "_copyr");
      CHAR_TO_GLSL.put('=', "_equal");
      CHAR_TO_GLSL.put('+', "_plus");
      CHAR_TO_GLSL.put('.', "_dot");
      CHAR_TO_GLSL.put('-', "_minus");
      CHAR_TO_GLSL.put(',', "_comma");
      CHAR_TO_GLSL.put(':', "_colon");
      CHAR_TO_GLSL.put('/', "_slash");
   }
}

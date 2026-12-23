package com.euphoriapatches.euphoria_patcher.features.shader_settings;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShaderSettingsConverter {
   private static final String SETTINGS_CONVERSIONS_FILE = "settingsConversions.txt";
   private static final Map<Pattern, String> conversionRules = new HashMap<>();
   private static boolean initialized = false;

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderSettingsConverter] " + message);
   }

   public static void initialize() {
      if (!initialized) {
         loadConversionRules();
         initialized = true;
      }
   }

   private static void loadConversionRules() {
      try {
         InputStream inputStream = ShaderSettingsConverter.class.getClassLoader().getResourceAsStream("settingsConversions.txt");

         label98: {
            try {
               if (inputStream == null) {
                  debugLog("Settings conversions file not found: settingsConversions.txt");
                  break label98;
               }

               BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

               try {
                  int lineNumber = 0;

                  String line;
                  while ((line = reader.readLine()) != null) {
                     lineNumber++;
                     line = line.trim();
                     if (!line.isEmpty() && !line.startsWith("#")) {
                        String[] parts = line.split("->", 2);
                        if (parts.length < 2) {
                           debugLog("Invalid conversion rule at line " + lineNumber + ": " + line);
                        } else {
                           String from = parts[0].trim();
                           String to = parts[1].trim();
                           if (from.contains("=*")) {
                              String settingName = from.substring(0, from.indexOf("="));
                              String toSettingName = to.substring(0, to.indexOf("="));
                              from = "^" + Pattern.quote(settingName) + "=(.*)$";
                              to = toSettingName + "=$1";
                           } else {
                              from = "^" + Pattern.quote(from) + "$";
                           }

                           Pattern pattern = Pattern.compile(from, 2);
                           conversionRules.put(pattern, to);
                           debugLog("Added conversion rule: " + from + " -> " + to);
                        }
                     }
                  }

                  debugLog("Loaded " + conversionRules.size() + " conversion rules");
               } catch (Throwable var11) {
                  try {
                     reader.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }

                  throw var11;
               }

               reader.close();
            } catch (Throwable var12) {
               if (inputStream != null) {
                  try {
                     inputStream.close();
                  } catch (Throwable var9) {
                     var12.addSuppressed(var9);
                  }
               }

               throw var12;
            }

            if (inputStream != null) {
               inputStream.close();
            }

            return;
         }

         if (inputStream != null) {
            inputStream.close();
         }

         return;
      } catch (IOException e) {
         EuphoriaPatcher.log(2, "Error loading settings conversion rules: " + e.getMessage());
      } catch (Exception e) {
         EuphoriaPatcher.log(2, "Unexpected error loading conversion rules: " + e.getMessage());
      }
   }

   public static String convertLine(String line) {
      if (!initialized) {
         initialize();
      }

      String trimmedLine = line.trim();
      if (!trimmedLine.isEmpty() && !trimmedLine.startsWith("#") && !trimmedLine.startsWith("//")) {
         for (Entry<Pattern, String> rule : conversionRules.entrySet()) {
            Matcher matcher = rule.getKey().matcher(trimmedLine);
            if (matcher.matches()) {
               String result = matcher.replaceAll(rule.getValue());
               debugLog("MATCH FOUND! Converted: '" + trimmedLine + "' -> '" + result + "'");
               return result;
            }
         }

         return line;
      } else {
         return line;
      }
   }

   public static List<String> convertLines(List<String> lines) {
      if (!initialized) {
         initialize();
      }

      debugLog("Starting conversion of " + lines.size() + " lines");
      int modifiedLines = 0;
      List<String> result = new ArrayList<>(lines.size());

      for (String line : lines) {
         String converted = convertLine(line);
         if (!converted.equals(line)) {
            modifiedLines++;
         }

         result.add(converted);
      }

      if (modifiedLines > 0) {
         debugLog("Conversion completed. Modified " + modifiedLines + " out of " + lines.size() + " lines");
      } else {
         debugLog("Conversion completed. No lines required modification");
      }

      return result;
   }
}

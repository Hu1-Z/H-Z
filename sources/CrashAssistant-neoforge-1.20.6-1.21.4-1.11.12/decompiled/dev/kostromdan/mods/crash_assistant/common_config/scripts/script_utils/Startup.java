package dev.kostromdan.mods.crash_assistant.common_config.scripts.script_utils;

import dev.kostromdan.mods.crash_assistant.common_config.loading_utils.JarInJarHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Startup extends ScriptUtils {
   private static final List<ScriptWarning> bootWarnings = Collections.synchronizedList(new ArrayList<>());
   private static final List<ScriptWarning> crashWarnings = Collections.synchronizedList(new ArrayList<>());
   private static volatile boolean shouldCrash = false;

   public static ScriptWarning addBootWarning(String message) {
      if (message != null && !message.trim().isEmpty()) {
         ScriptWarning warning = new ScriptWarning(message);
         bootWarnings.add(warning);
         return warning;
      } else {
         return new ScriptWarning(message);
      }
   }

   public static ScriptWarning addCrashWarning(String message) {
      if (message != null && !message.trim().isEmpty()) {
         ScriptWarning warning = new ScriptWarning(message);
         crashWarnings.add(warning);
         return warning;
      } else {
         return new ScriptWarning(message);
      }
   }

   public static void putCopiedResult(String id, String text) {
      GeneratedMessage.putAnalysisResult(id, text);
   }

   public static void putCopiedResult(String id, String text, int priority) {
      GeneratedMessage.putAnalysisResult(id, text, priority);
   }

   public static void removeCopiedResult(String id) {
      GeneratedMessage.removeAnalysisResult(id);
   }

   public static void markForCrash() {
      shouldCrash = true;
      JarInJarHelper.LOGGER.warn("Script {} marked game for crash!", new Object[]{getCurrentScriptName()});
      Logger.warn("Script {} marked game for crash!", getCurrentScriptName());
   }

   public static List<ScriptWarning> getBootWarnings() {
      return new ArrayList<>(bootWarnings);
   }

   public static boolean hasBootWarnings() {
      return !bootWarnings.isEmpty();
   }

   public static List<ScriptWarning> getCrashWarnings() {
      return new ArrayList<>(crashWarnings);
   }

   public static boolean isMarkedForCrash() {
      return shouldCrash;
   }
}

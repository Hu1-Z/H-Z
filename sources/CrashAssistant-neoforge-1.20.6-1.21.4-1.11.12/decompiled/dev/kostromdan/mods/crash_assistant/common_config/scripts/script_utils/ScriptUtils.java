package dev.kostromdan.mods.crash_assistant.common_config.scripts.script_utils;

import crash_assistant_relocated_libs.jexl3.annotations.NoJexl;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ScriptUtils {
   private static final Map<String, Object> GLOBAL_DATA = new ConcurrentHashMap<>();
   private static final Set<String> ALWAYS_RUN_SCRIPTS = ConcurrentHashMap.newKeySet();
   private static String currentScriptName;

   @NoJexl
   public static void setCurrentScriptName(String name) {
      currentScriptName = name;
   }

   @NoJexl
   public static String getCurrentScriptName() {
      return currentScriptName;
   }

   @NoJexl
   public static boolean isAlwaysRun(String scriptName) {
      return ALWAYS_RUN_SCRIPTS.contains(scriptName);
   }

   public static void markRunAlways() {
      if (currentScriptName != null) {
         ALWAYS_RUN_SCRIPTS.add(currentScriptName);
      }
   }

   public static void setGlobal(String key, Object value) {
      GLOBAL_DATA.put(key, value);
   }

   public static Object getGlobal(String key) {
      return GLOBAL_DATA.get(key);
   }
}

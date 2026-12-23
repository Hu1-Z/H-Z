package dev.kostromdan.mods.crash_assistant.common_config.utils;

public interface ClassExistenceChecker {
   static boolean classExists(String className) {
      try {
         Class.forName(className, false, ClassExistenceChecker.class.getClassLoader());
         return true;
      } catch (ClassNotFoundException ignored) {
         return false;
      }
   }
}

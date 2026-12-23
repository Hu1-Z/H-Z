package com.moulberry.axiom.i18n;

import java.util.IllegalFormatException;
import net.minecraft.class_2477;

public class AxiomI18n {
   private static volatile class_2477 language = class_2477.method_10517();

   private AxiomI18n() {
   }

   public static void setLanguage(class_2477 language) {
      AxiomI18n.language = language;
   }

   public static String get(String string) {
      return language.method_48307(string);
   }

   public static String getOrDefault(String string, String defaultValue) {
      return language.method_4679(string, defaultValue);
   }

   public static String get(String string, Object... objects) {
      String string2 = language.method_48307(string);

      try {
         return String.format(string2, objects);
      } catch (IllegalFormatException illegalFormatException) {
         return "Format error: " + string2;
      }
   }

   public static boolean exists(String string) {
      return language.method_4678(string);
   }
}

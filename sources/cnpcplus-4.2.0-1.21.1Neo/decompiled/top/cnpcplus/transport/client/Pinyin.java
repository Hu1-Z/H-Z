package top.cnpcplus.transport.client;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class Pinyin {
   private static final Map<Character, String> TABLE = new HashMap<>();
   private static boolean loaded;

   private Pinyin() {
   }

   public static String of(String value) {
      if (value != null && !value.isEmpty()) {
         ensureLoaded();
         StringBuilder builder = new StringBuilder(value.length());

         for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            String pinyin = TABLE.get(c);
            builder.append(pinyin != null ? pinyin : c);
         }

         return builder.toString();
      } else {
         return "";
      }
   }

   public static String normalizeQuery(String query) {
      return query == null ? "" : query.toLowerCase(Locale.ROOT).replace(" ", "");
   }

   public static boolean fuzzy(String query, String target) {
      if (query == null || query.isEmpty()) {
         return true;
      }

      if (target != null && !target.isEmpty()) {
         int index = 0;

         for (int i = 0; i < target.length() && index < query.length(); i++) {
            if (query.charAt(index) == target.charAt(i)) {
               index++;
            }
         }

         return index == query.length();
      } else {
         return false;
      }
   }

   private static void ensureLoaded() {
      if (!loaded) {
         loaded = true;

         try {
            label87: {
               try (InputStream stream = Pinyin.class.getResourceAsStream("/assets/cnpcplus/pinyin/hanzi.txt")) {
                  if (stream != null) {
                     String line;
                     try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                        while ((line = reader.readLine()) != null) {
                           if (line.length() >= 3 && line.charAt(1) == '\t') {
                              TABLE.put(line.charAt(0), line.substring(2));
                           }
                        }
                        break label87;
                     }
                  }
               }

               return;
            }
         } catch (Exception var8) {
         }
      }
   }
}

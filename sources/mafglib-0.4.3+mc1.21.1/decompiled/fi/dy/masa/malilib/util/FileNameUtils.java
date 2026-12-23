package fi.dy.masa.malilib.util;

import com.google.common.collect.ImmutableSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FileNameUtils {
   public static final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
   public static final ImmutableSet<Character> ILLEGAL_CHARACTERS = ImmutableSet.of(
      '/', '\n', '\r', '\t', '\u0000', '\f', new Character[]{'`', '?', '*', '\\', '<', '>', '|', '"', ':'}
   );
   public static final String REGEX_SANITIZE = "[\\\\/:*?\"<>|]|\\p{C}|\\p{M}";

   public static boolean doesFileNameContainIllegalCharacters(String filename) {
      for (int i = 0; i < filename.length(); i++) {
         char c = filename.charAt(i);
         if (ILLEGAL_CHARACTERS.contains(c)) {
            return true;
         }
      }

      return filename.contains("COM") || filename.contains("PRN");
   }

   public static String getDateTimeString() {
      return DATE_TIME_FORMAT.format(new Date(System.currentTimeMillis()));
   }

   public static String getFileNameExtension(String name) {
      int i = name.lastIndexOf(".");
      return i > 0 && name.length() > i + 1 ? name.substring(i + 1) : "";
   }

   public static String getFileNameWithoutExtension(String name) {
      int i = name.lastIndexOf(".");
      return i > 0 ? name.substring(0, i) : name;
   }

   public static String addExtensionIfNotExists(String name, String extension) {
      return name.endsWith(extension) ? name : name + extension;
   }

   public static String generateSimpleSafeFileName(String name) {
      boolean endsInUnderscore = name.length() >= 1 && name.charAt(name.length() - 1) == '_';
      String baseName = getFileNameWithoutExtension(name);
      String extension = getFileNameExtension(name);
      baseName = baseName.toLowerCase(Locale.US).replaceAll("[^a-z0-9_.-]", "_").replaceAll("__", "_");
      name = baseName;
      if (!org.apache.commons.lang3.StringUtils.isBlank(extension)) {
         extension = extension.toLowerCase(Locale.US).replaceAll("[^a-z0-9_.-]", "_").replaceAll("__", "_");
         name = name + "." + extension;
      }

      if (!endsInUnderscore && name.length() >= 2 && name.charAt(name.length() - 1) == '_') {
         name = name.substring(0, name.length() - 1);
      }

      return name;
   }

   public static String generateSimpleUnicodeSafeFileName(String fileIn) {
      return fileIn.replaceAll("[\\\\/:*?\"<>|]|\\p{C}|\\p{M}", "");
   }

   public static String generateSafeFileName(String name) {
      StringBuilder sb = new StringBuilder(name.length());

      for (int i = 0; i < name.length(); i++) {
         char c = name.charAt(i);
         if (!ILLEGAL_CHARACTERS.contains(c)) {
            sb.append(c);
         }
      }

      return sb.toString().replaceAll("COM", "").replaceAll("PRN", "");
   }
}

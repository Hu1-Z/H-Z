package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal;

import java.util.Locale;
import java.util.regex.Pattern;

public final class PackNames {
   private static final Pattern COPY_SUFFIX = Pattern.compile("(?i)(?:[\\s_-]+(?:\\(copy\\)|copy(?:[\\s_-]*\\d+)?|\\(\\d+\\)))+$");

   private PackNames() {
   }

   public static String stripZipExtension(String name) {
      return name.toLowerCase(Locale.ROOT).endsWith(".zip") ? name.substring(0, name.length() - 4) : name;
   }

   public static String cleanBaseName(String baseName) {
      String cleaned = COPY_SUFFIX.matcher(baseName).replaceAll("");
      return cleaned.replaceAll("\\s+", " ").trim();
   }

   public static void requireFolderName(String name) {
      if (name == null || name.isEmpty() || name.equals(".") || name.equals("..") || name.indexOf(47) >= 0 || name.indexOf(92) >= 0 || name.indexOf(0) >= 0) {
         throw new IllegalStateException("OutputNaming returned an unusable folder name: \"" + name + "\"");
      }
   }
}

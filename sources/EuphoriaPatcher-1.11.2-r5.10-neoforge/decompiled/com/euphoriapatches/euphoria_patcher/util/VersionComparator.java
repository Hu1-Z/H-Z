package com.euphoriapatches.euphoria_patcher.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VersionComparator {
   public static final Pattern PLAIN_VERSION = Pattern.compile("(\\d+)\\.(\\d+)\\.(\\d+)");

   public static int compareVersionStrings(String newVersion, String oldVersion) {
      String[] v1Parts = newVersion.split("\\.");
      String[] v2Parts = oldVersion.split("\\.");

      for (int i = 0; i < Math.min(v1Parts.length, v2Parts.length); i++) {
         int v1Part = Integer.parseInt(v1Parts[i]);
         int v2Part = Integer.parseInt(v2Parts[i]);
         if (v1Part != v2Part) {
            return v1Part - v2Part;
         }
      }

      return v1Parts.length - v2Parts.length;
   }

   public static boolean isNewerVersion(String newVersion, String oldVersion) {
      return compareVersionStrings(newVersion, oldVersion) > 0;
   }

   public static boolean isNewerOrEqual(String newVersion, String oldVersion) {
      return compareVersionStrings(newVersion, oldVersion) >= 0;
   }

   public static boolean isNewerOrEqual(int packedVersion, String oldVersion) {
      if (oldVersion != null && PLAIN_VERSION.matcher(oldVersion).matches()) {
         return packedVersion >= toPackedInt(oldVersion);
      } else {
         throw new IllegalArgumentException("Not a version of the format X.Y.Z: " + oldVersion);
      }
   }

   public static int toPackedInt(String version) {
      if (version == null) {
         return 0;
      }

      Matcher matcher = PLAIN_VERSION.matcher(version);
      return !matcher.matches()
         ? 0
         : Integer.parseInt(matcher.group(1)) * 10000 + Integer.parseInt(matcher.group(2)) * 100 + Integer.parseInt(matcher.group(3));
   }

   public static int[] parseVersionToIntArray(String version) {
      if (version == null) {
         return null;
      }

      String[] parts = version.split("\\.");
      int[] numbers = new int[parts.length];

      try {
         for (int i = 0; i < parts.length; i++) {
            numbers[i] = Integer.parseInt(parts[i]);
         }
      } catch (NumberFormatException e) {
         return null;
      }

      return numbers.length >= 2 ? numbers : null;
   }

   public static int compareVersionArrays(int[] v1, int[] v2) {
      int minLength = Math.min(v1.length, v2.length);

      for (int i = 0; i < minLength; i++) {
         if (v1[i] != v2[i]) {
            return v1[i] - v2[i];
         }
      }

      return v1.length - v2.length;
   }

   public static int compareVersionsWithDev(String p1, String p2) {
      String[] parts1 = p1.split("[.\\-]");
      String[] parts2 = p2.split("[.\\-]");
      int length = Math.max(parts1.length, parts2.length);

      for (int i = 0; i < length; i++) {
         String part1 = i < parts1.length ? parts1[i] : "0";
         String part2 = i < parts2.length ? parts2[i] : "0";
         boolean isP1Dev = part1.contains("dev");
         boolean isP2Dev = part2.contains("dev");
         if (isP1Dev && isP2Dev) {
            String[] devParts1 = part1.split("dev");
            String[] devParts2 = part2.split("dev");
            int mainCompare = Integer.compare(Integer.parseInt(devParts1[1]), Integer.parseInt(devParts2[1]));
            if (mainCompare != 0) {
               return mainCompare;
            }
         } else {
            if (isP1Dev) {
               return -1;
            }

            if (isP2Dev) {
               return 1;
            }

            int compare = Integer.compare(Integer.parseInt(part1), Integer.parseInt(part2));
            if (compare != 0) {
               return compare;
            }
         }
      }

      return 0;
   }
}

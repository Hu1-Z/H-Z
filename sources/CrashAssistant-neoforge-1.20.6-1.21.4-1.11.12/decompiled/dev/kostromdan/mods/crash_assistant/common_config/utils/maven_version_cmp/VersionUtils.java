package dev.kostromdan.mods.crash_assistant.common_config.utils.maven_version_cmp;

public final class VersionUtils {
   private VersionUtils() {
   }

   public static boolean isGreaterThanOrEqual(String version1, String version2) {
      ComparableVersion v1 = new ComparableVersion(version1);
      ComparableVersion v2 = new ComparableVersion(version2);
      return v1.compareTo(v2) >= 0;
   }

   public static boolean isLowerThanOrEqual(String version1, String version2) {
      ComparableVersion v1 = new ComparableVersion(version1);
      ComparableVersion v2 = new ComparableVersion(version2);
      return v1.compareTo(v2) <= 0;
   }

   public static boolean isLower(String version1, String version2) {
      ComparableVersion v1 = new ComparableVersion(version1);
      ComparableVersion v2 = new ComparableVersion(version2);
      return v1.compareTo(v2) < 0;
   }

   public static boolean isGreater(String version1, String version2) {
      ComparableVersion v1 = new ComparableVersion(version1);
      ComparableVersion v2 = new ComparableVersion(version2);
      return v1.compareTo(v2) > 0;
   }

   public static boolean isEqual(String version1, String version2) {
      ComparableVersion v1 = new ComparableVersion(version1);
      ComparableVersion v2 = new ComparableVersion(version2);
      return v1.compareTo(v2) == 0;
   }

   public static boolean inRange(String version, String minVersion, String maxVersion) {
      ComparableVersion v = new ComparableVersion(version);
      ComparableVersion min = new ComparableVersion(minVersion);
      ComparableVersion max = new ComparableVersion(maxVersion);
      return v.compareTo(min) >= 0 && v.compareTo(max) <= 0;
   }
}

package com.euphoriapatches.euphoria_patcher.util.shader;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.VersionComparator;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShaderVersionComparator {
   private final String brandName;
   private final String patchName;
   private final String version;
   private final Path shaderpacks;
   private ShaderVersionComparator instance;
   private static final Pattern COMPLEMENTARY_VERSION_PATTERN = Pattern.compile("_r(\\d+)\\.(\\d+)(?:\\.(\\d+))?");

   public ShaderVersionComparator(String brandName, String patchName, String version, Path shaderpacks) {
      this.brandName = brandName;
      this.patchName = patchName;
      this.version = version;
      this.shaderpacks = shaderpacks;
   }

   public ShaderVersionComparator getInstance() {
      if (this.instance == null) {
         this.instance = new ShaderVersionComparator(this.brandName, this.patchName, this.version, this.shaderpacks);
      }

      return this.instance;
   }

   public boolean isNewerShaderVersion(String fileName) {
      if (!fileName.contains(this.brandName)) {
         return false;
      }

      int[] fileVersion = this.extractComplementaryVersionNumbers(fileName);
      int[] targetVersion = this.extractComplementaryVersionNumbers(this.version);
      return VersionComparator.compareVersionArrays(fileVersion, targetVersion) > 0;
   }

   public String getComplementaryVersionFromFileName(String fileName) {
      int[] versionNumbers = this.extractComplementaryVersionNumbers(fileName);
      StringBuilder sb = new StringBuilder("r").append(versionNumbers[0]).append(".").append(versionNumbers[1]);
      if (versionNumbers[2] > 0) {
         sb.append(".").append(versionNumbers[2]);
      }

      return sb.toString();
   }

   public int[] extractComplementaryVersionNumbers(String filename) {
      int[] version = new int[]{0, 0, 0};
      Matcher matcher = COMPLEMENTARY_VERSION_PATTERN.matcher(filename);
      if (matcher.find()) {
         version[0] = Integer.parseInt(matcher.group(1));
         version[1] = Integer.parseInt(matcher.group(2));
         version[2] = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 0;
      }

      return version;
   }

   public Path findNewerComplementaryVersion() {
      try {
         if (this.shaderpacks == null || !Files.exists(this.shaderpacks)) {
            return null;
         }

         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         Path var7;
         label102: {
            try {
               for (Path path : stream) {
                  String fileName = path.getFileName().toString();
                  if (fileName.contains(this.brandName)
                     && !this.isPatchedPack(fileName)
                     && !isTestOrDevVersion(fileName)
                     && this.isNewerShaderVersion(fileName)) {
                     boolean isFile = Files.isRegularFile(path) && fileName.endsWith(".zip");
                     boolean isDir = Files.isDirectory(path);
                     if (isFile || isDir) {
                        var7 = path;
                        break label102;
                     }
                  }
               }
            } catch (Throwable var9) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }
               }

               throw var9;
            }

            if (stream != null) {
               stream.close();
            }

            return null;
         }

         if (stream != null) {
            stream.close();
         }

         return var7;
      } catch (Exception e) {
         debugLog("Error checking for newer shader versions: " + e.getMessage());
         return null;
      }
   }

   public Path findHighestOlderComplementaryVersion() {
      Path highestVersionPath = null;
      int[] highestVersion = new int[]{0, 0, 0};

      try {
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         try {
            for (Path path : stream) {
               if (this.isOlderComplementaryShader(path, Files.isRegularFile(path) && path.toString().endsWith(".zip"))) {
                  int[] version = this.extractComplementaryVersionNumbers(path.getFileName().toString());
                  if (VersionComparator.compareVersionArrays(version, highestVersion) > 0) {
                     highestVersion = version;
                     highestVersionPath = path;
                  }
               }
            }
         } catch (Throwable var8) {
            if (stream != null) {
               try {
                  stream.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (stream != null) {
            stream.close();
         }
      } catch (IOException e) {
         debugLog("Error checking for older shader versions: " + e.getMessage());
      }

      return highestVersionPath;
   }

   public Path findDevOnlyComplementaryVersion() {
      Path highestDevPath = null;
      int[] highestDevVersion = null;

      try {
         if (this.shaderpacks == null || !Files.exists(this.shaderpacks)) {
            return null;
         }

         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         Object var12;
         label109: {
            try {
               for (Path path : stream) {
                  String name = path.getFileName().toString();
                  if (name.contains(this.brandName) && !this.isPatchedPack(name)) {
                     boolean isFile = Files.isRegularFile(path) && name.endsWith(".zip");
                     if (isFile || Files.isDirectory(path)) {
                        if (!isTestOrDevVersion(name)) {
                           if (name.matches(".*_r\\d+\\.\\d+(?:\\.\\d+)?.*")) {
                              debugLog("Found release version " + name + ", not a dev-only setup");
                              var12 = null;
                              break label109;
                           }
                        } else {
                           int[] devVersion = this.extractComplementaryVersionNumbers(name);
                           if (highestDevVersion == null || VersionComparator.compareVersionArrays(devVersion, highestDevVersion) > 0) {
                              highestDevVersion = devVersion;
                              highestDevPath = path;
                           }
                        }
                     }
                  }
               }
            } catch (Throwable var10) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (stream != null) {
               stream.close();
            }

            return highestDevPath;
         }

         if (stream != null) {
            stream.close();
         }

         return (Path)var12;
      } catch (IOException e) {
         debugLog("Error checking for dev shader versions: " + e.getMessage());
         return highestDevPath;
      }
   }

   public boolean isOlderComplementaryShader(Path path, boolean isFile) {
      String name = path.getFileName().toString();
      boolean isComplementary = name.contains(this.brandName)
         && name.matches(".*_r\\d+\\.\\d+(?:\\.\\d+)?.*")
         && !this.isPatchedPack(name)
         && !isTestOrDevVersion(name);
      if (isComplementary) {
         int[] fileVersion = this.extractComplementaryVersionNumbers(name);
         int[] targetVersion = this.extractComplementaryVersionNumbers(this.version);
         boolean isOlder = VersionComparator.compareVersionArrays(fileVersion, targetVersion) < 0;
         return isOlder && (isFile ? name.endsWith(".zip") : Files.isDirectory(path));
      } else {
         return false;
      }
   }

   private boolean isPatchedPack(String name) {
      return name.contains(this.patchName) || name.contains(" + ");
   }

   public static boolean isTestOrDevVersion(String fileName) {
      String fileNameLower = fileName.toLowerCase(Locale.ROOT);
      return fileNameLower.contains("test") || fileNameLower.contains("fix") || fileNameLower.contains("dev") || fileNameLower.contains("pre");
   }

   public static int compareConfigFileVersions(String v1, String v2) {
      String[] fullVersion1 = v1.split("\\|");
      String[] fullVersion2 = v2.split("\\|");
      int epCompare = VersionComparator.compareVersionsWithDev(fullVersion1[0], fullVersion2[0]);
      if (epCompare != 0) {
         debugLog("Comparing versions: " + v1 + " vs " + v2 + " - patch versions differ: " + epCompare);
         return epCompare;
      } else {
         int result = VersionComparator.compareVersionsWithDev(fullVersion1[1], fullVersion2[1]);
         debugLog("Comparing versions: " + v1 + " vs " + v2 + " - main versions: " + result);
         return result;
      }
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderVersionComparator] " + message);
   }
}

package com.euphoriapatches.euphoria_patcher.io;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.ShaderPatcher;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.ShaderPatcherException;
import com.euphoriapatches.shadow.org.apache.commons.io.FileUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ArchiveOperations {
   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ArchiveOperations] " + message);
   }

   public static Path extract(Path source, Path targetDir, String operationName) {
      debugLog("Extracting: " + source.getFileName() + " to " + targetDir);
      if (Files.isDirectory(source)) {
         debugLog("Source is already a directory, no extraction needed");
         return source;
      }

      try {
         ShaderPatcher.extract(source, targetDir);
         debugLog("Extraction completed successfully");
         return targetDir;
      } catch (ShaderPatcherException e) {
         debugLog("Error " + operationName + ": " + e.getMessage());
         EuphoriaPatcher.log(2, "Error " + operationName + ": " + e.getMessage());
         return null;
      }
   }

   public static Path createTempDirectory() {
      try {
         Path temp = Files.createTempDirectory("euphoria-patcher-");
         debugLog("Created temporary directory: " + temp);
         return temp;
      } catch (IOException e) {
         debugLog("Error creating temporary directory: " + e.getMessage());
         EuphoriaPatcher.log(3, "Error creating temporary directory: " + e.getMessage());
         return null;
      }
   }

   public static void deleteTempDirectory(Path tempDir) {
      if (tempDir != null && Files.exists(tempDir)) {
         try {
            debugLog("Cleaning up temp directory: " + tempDir);
            FileUtils.deleteDirectory(tempDir.toFile());
         } catch (IOException e) {
            debugLog("Failed to clean up temp directory: " + e.getMessage());
         }
      } else {
         debugLog("Temp directory is null or does not exist: " + tempDir);
      }
   }

   public static void deleteRecursively(Path path) throws IOException {
      if (isRealDirectory(path)) {
         DirectoryStream<Path> entries = Files.newDirectoryStream(path);

         try {
            for (Path entry : entries) {
               deleteRecursively(entry);
            }
         } catch (Throwable var5) {
            if (entries != null) {
               try {
                  entries.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (entries != null) {
            entries.close();
         }
      }

      Files.delete(path);
   }

   private static boolean isRealDirectory(Path path) throws IOException {
      BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
      return attributes.isDirectory() && !attributes.isSymbolicLink() && !attributes.isOther();
   }

   private static String normalizeZipEntryPath(String path) {
      String normalized = path.replace("\\", "/");

      while (normalized.startsWith("/")) {
         normalized = normalized.substring(1);
      }

      return normalized;
   }

   private static ZipEntry findEntryWithOptionalSingleTopLevelFolder(ZipFile zipFile, String filePathInZip) {
      String normalizedPath = normalizeZipEntryPath(filePathInZip);
      ZipEntry exactMatch = zipFile.getEntry(normalizedPath);
      if (exactMatch != null && !exactMatch.isDirectory()) {
         return exactMatch;
      }

      String nestedSuffix = "/" + normalizedPath;
      Enumeration<? extends ZipEntry> entries = zipFile.entries();

      while (entries.hasMoreElements()) {
         ZipEntry candidate = entries.nextElement();
         if (candidate != null && !candidate.isDirectory()) {
            String candidatePath = normalizeZipEntryPath(candidate.getName());
            if (candidatePath.endsWith(nestedSuffix)) {
               String topLevelFolder = candidatePath.substring(0, candidatePath.length() - nestedSuffix.length());
               if (!topLevelFolder.isEmpty() && topLevelFolder.indexOf(47) == -1) {
                  debugLog("Resolved nested zip entry: " + candidatePath + " for requested path: " + normalizedPath);
                  return candidate;
               }
            }
         }
      }

      return null;
   }

   public static boolean fileExistsInZip(Path zipPath, String filePathInZip) {
      if (Files.exists(zipPath) && zipPath.toString().endsWith(".zip")) {
         int maxAttempts = 3;

         for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
               ZipFile zipFile = new ZipFile(zipPath.toFile());

               boolean var7;
               try {
                  ZipEntry entry = findEntryWithOptionalSingleTopLevelFolder(zipFile, filePathInZip);
                  boolean exists = entry != null && !entry.isDirectory();
                  debugLog("Checked for " + filePathInZip + " in " + zipPath.getFileName() + ": " + exists + " (attempt " + attempt + ")");
                  var7 = exists;
               } catch (Throwable var9) {
                  try {
                     zipFile.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }

                  throw var9;
               }

               zipFile.close();
               return var7;
            } catch (IOException e) {
               debugLog("Error checking file in zip (attempt " + attempt + "): " + e.getMessage());
            }
         }

         debugLog("Failed after " + maxAttempts + " attempts, returning false");
         return false;
      } else {
         return false;
      }
   }

   public static String readFileFromZip(Path zipPath, String filePathInZip) {
      if (Files.exists(zipPath) && zipPath.toString().endsWith(".zip")) {
         try {
            ZipFile zipFile = new ZipFile(zipPath.toFile());

            Object var13;
            label61: {
               String var14;
               try {
                  ZipEntry entry = findEntryWithOptionalSingleTopLevelFolder(zipFile, filePathInZip);
                  if (entry == null || entry.isDirectory()) {
                     debugLog("File not found in zip: " + filePathInZip);
                     var13 = null;
                     break label61;
                  }

                  StringBuilder content = new StringBuilder();
                  BufferedReader reader = new BufferedReader(new InputStreamReader(zipFile.getInputStream(entry), StandardCharsets.UTF_8));

                  String line;
                  try {
                     while ((line = reader.readLine()) != null) {
                        content.append(line).append("\n");
                     }
                  } catch (Throwable var10) {
                     try {
                        reader.close();
                     } catch (Throwable var9) {
                        var10.addSuppressed(var9);
                     }

                     throw var10;
                  }

                  reader.close();
                  debugLog("Read " + content.length() + " bytes from " + filePathInZip + " in " + zipPath.getFileName());
                  var14 = content.toString();
               } catch (Throwable var11) {
                  try {
                     zipFile.close();
                  } catch (Throwable var8) {
                     var11.addSuppressed(var8);
                  }

                  throw var11;
               }

               zipFile.close();
               return var14;
            }

            zipFile.close();
            return (String)var13;
         } catch (IOException e) {
            debugLog("Error reading file from zip: " + e.getMessage());
            return null;
         }
      } else {
         return null;
      }
   }
}

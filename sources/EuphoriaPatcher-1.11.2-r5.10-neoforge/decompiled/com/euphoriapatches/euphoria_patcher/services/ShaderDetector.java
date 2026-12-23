package com.euphoriapatches.euphoria_patcher.services;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.io.ArchiveOperations;
import com.euphoriapatches.euphoria_patcher.io.JsonUtilReader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.UserPersistentData;
import com.euphoriapatches.euphoria_patcher.util.VersionComparator;
import com.euphoriapatches.euphoria_patcher.util.shader.PackVersionReader;
import com.euphoriapatches.euphoria_patcher.util.shader.ShaderPropertyReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.DirectoryStream.Filter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class ShaderDetector {
   private static final int[] INITIAL_EUPHORIA_CHECK_DELAYS_MS = new int[]{0, 50, 150, 300};
   private static final int REQUIRED_CONSECUTIVE_EUPHORIA_CHECKS = 2;
   private static final Map<Path, Boolean> euphoriaShaderCache = new ConcurrentHashMap<>();
   private final String brandName;
   private final String patchName;
   private final String version;
   private final String patchVersion;
   private final String commonLocation;
   private final String shaderMyFileLocation;
   private final Path shaderpacks;
   private final ShaderValidator shaderValidator;
   private int totalFilesToScan = 0;
   private final String buildDateStr;
   private final Integer currentBuildDate;
   private static final Pattern numberedDevPattern = Pattern.compile("Comp.*EuphoriaPatches_(\\d+\\.\\d+\\.\\d+)-dev\\d+\\.zip");
   private static final Pattern earlyDevPattern = Pattern.compile("EuphoriaPatches_earlyDev_(\\d{4}-\\d{2}-\\d{2})\\.zip");
   private static boolean hasAnyDevVersion = false;

   public ShaderDetector(
      String brandName, String patchName, String version, String patchVersion, String commonLocation, String shaderMyFileLocation, Path shaderpacks
   ) {
      this.brandName = brandName;
      this.patchName = patchName;
      this.version = version;
      this.patchVersion = patchVersion;
      this.commonLocation = commonLocation;
      this.shaderMyFileLocation = shaderMyFileLocation;
      this.shaderpacks = shaderpacks;
      this.shaderValidator = new ShaderValidator();
      this.buildDateStr = JsonUtilReader.getString("buildDate");
      this.currentBuildDate = this.parseBuildDate(this.buildDateStr);
   }

   public ShaderDetector.ShaderInfo detectInstalledShaders(ShaderNamingService namingService) {
      ShaderDetector.ShaderInfo info = new ShaderDetector.ShaderInfo();

      try {
         this.checkForExistingPatchedShaders(info);
         if (info.isAlreadyInstalled) {
            boolean successfulDataRead = this.checkForMissingStyle(info);
            if (!info.isAlreadyInstalled) {
               this.debugLog("Found missing style to patch: " + (info.styleReimagined ? "Unbound" : "Reimagined"));
               return info;
            }

            if (successfulDataRead) {
               if (info.styleReimagined && info.styleUnbound) {
                  this.debugLog("Both styles already installed, skipping detection");
               } else {
                  this.debugLog("User does not have the other style base shader installed, skipping detection");
               }
            } else {
               this.debugLog("Could not read data.json, skipping detection");
            }

            return info;
         }

         if (PatchLibrary.getFailure() != null) {
            this.debugLog("Bundled patch is unusable, skipping shader detection");
            return info;
         }

         List<Path> potentialShaderPaths = new ArrayList<>();
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks, path -> this.isBrandNameShader(path, true));

         try {
            stream.forEach(potentialShaderPaths::add);
         } catch (Throwable var10) {
            if (stream != null) {
               try {
                  stream.close();
               } catch (Throwable var8) {
                  var10.addSuppressed(var8);
               }
            }

            throw var10;
         }

         if (stream != null) {
            stream.close();
         }

         stream = Files.newDirectoryStream(this.shaderpacks, path -> this.isBrandNameShader(path, false));

         try {
            stream.forEach(potentialShaderPaths::add);
         } catch (Throwable var9) {
            if (stream != null) {
               try {
                  stream.close();
               } catch (Throwable var7) {
                  var9.addSuppressed(var7);
               }
            }

            throw var9;
         }

         if (stream != null) {
            stream.close();
         }

         for (Path path : potentialShaderPaths) {
            this.processShaderPath(path, info, namingService);
            if (info.styleReimagined && info.styleUnbound) {
               break;
            }
         }

         if (info.baseFile == null) {
            this.log(2, 0, "No shaders with expected name pattern found, checking via byte size...");
            this.log(2, 0, "If you have a lot of shaders installed, this may take a while. Please be patient.");
            this.log(2, 0, "Please wait... \n");
            Path shaderByByteSize = this.findShaderByByteSize(namingService);
            if (shaderByByteSize != null) {
               this.log(0, "Found valid shader by byte size: " + shaderByByteSize.getFileName());
               String name = shaderByByteSize.getFileName().toString();
               info.styleReimagined = name.contains("Reimagined") || !name.contains("Unbound");
               info.styleUnbound = name.contains("Unbound");
               info.baseFile = shaderByByteSize;
               this.checkIfAlreadyInstalled(shaderByByteSize, info, namingService);
            }
         }
      } catch (IOException e) {
         this.log(3, "Error reading shaderpacks directory: " + e.getMessage());
      }

      return info;
   }

   public void checkForExistingPatchedShaders(ShaderDetector.ShaderInfo info) {
      try {
         if (!this.checkForNewerDevVersion(info)) {
            Filter<Path> patchedFilter = path -> path.getFileName().toString().contains(this.brandName)
               && path.getFileName().toString().contains(" + " + this.patchName + this.patchVersion)
               && (Files.isDirectory(path) || Files.isRegularFile(path) && path.toString().endsWith(".zip"));
            DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks, patchedFilter);

            label160: {
               try {
                  Iterator var4 = stream.iterator();

                  do {
                     if (!var4.hasNext()) {
                        break label160;
                     }

                     Path path = (Path)var4.next();
                     this.checkIfAlreadyInstalled(path, info, null);
                  } while (!info.isAlreadyInstalled);
               } catch (Throwable var17) {
                  if (stream != null) {
                     try {
                        stream.close();
                     } catch (Throwable var15) {
                        var17.addSuppressed(var15);
                     }
                  }

                  throw var17;
               }

               if (stream != null) {
                  stream.close();
               }

               return;
            }

            if (stream != null) {
               stream.close();
            }

            this.debugLog("No existing patched shaders found by standard naming pattern, checking for Euphoria Patches files...");
            stream = Files.newDirectoryStream(this.shaderpacks, x$0 -> Files.isDirectory(x$0));

            label161: {
               label172: {
                  try {
                     if (info.isAlreadyInstalled) {
                        break label172;
                     }

                     for (Path directory : stream) {
                        Path myFilePath = directory.resolve(this.shaderMyFileLocation);
                        this.debugLog("Checking directory: " + directory.getFileName() + " for myFile.glsl");
                        if (Files.exists(myFilePath)) {
                           this.debugLog("Found myFile.glsl in directory: " + directory.getFileName());
                           BufferedReader reader = Files.newBufferedReader(myFilePath);

                           String firstLine;
                           try {
                              firstLine = reader.readLine();
                           } catch (Throwable var16) {
                              if (reader != null) {
                                 try {
                                    reader.close();
                                 } catch (Throwable var14) {
                                    var16.addSuppressed(var14);
                                 }
                              }

                              throw var16;
                           }

                           if (reader != null) {
                              reader.close();
                           }

                           if (firstLine != null && firstLine.startsWith("// Euphoria Patches")) {
                              String fileVersion = firstLine.replace("// Euphoria Patches ", "").trim();
                              String expectedVersion = this.patchVersion.replace("_", "");
                              this.debugLog("Found potential correct Euphoria Patches version in: " + directory.getFileName());
                              this.debugLog("File version: " + fileVersion + ", Expected: " + expectedVersion);
                              int comparison = VersionComparator.compareVersionStrings(fileVersion, expectedVersion);
                              if (comparison >= 0) {
                                 String dirName = directory.getFileName().toString();
                                 if (!dirName.equals("Euphoria-Patches") && !dirName.matches("dev\\d+") && !dirName.contains("earlyDev")) {
                                    if (comparison == 0) {
                                       this.debugLog("Exact version match found");
                                    } else {
                                       this.debugLog("File version is newer than expected version");
                                    }

                                    this.debugLog("Version match found - this is a correct Euphoria Patches installation");
                                    info.isAlreadyInstalled = true;
                                    info.installedDir = directory;
                                    if (dirName.contains("Reimagined")) {
                                       info.styleReimagined = true;
                                    } else if (dirName.contains("Unbound")) {
                                       info.styleUnbound = true;
                                    } else {
                                       String detectedStyle = ShaderPropertyReader.detectStyleFromCommonFile(directory, this.commonLocation);
                                       info.styleReimagined = "Reimagined".equals(detectedStyle);
                                       info.styleUnbound = "Unbound".equals(detectedStyle);
                                    }

                                    this.log(0, this.patchName + this.patchVersion + " is already installed as the renamed folder: " + directory.getFileName());
                                    break label161;
                                 }

                                 this.debugLog("Skipping dev Euphoria-Patches versions");
                              }
                           }
                        }
                     }
                  } catch (Throwable var18) {
                     if (stream != null) {
                        try {
                           stream.close();
                        } catch (Throwable var13) {
                           var18.addSuppressed(var13);
                        }
                     }

                     throw var18;
                  }

                  if (stream != null) {
                     stream.close();
                  }

                  return;
               }

               if (stream != null) {
                  stream.close();
               }

               return;
            }

            if (stream != null) {
               stream.close();
            }
         }
      } catch (IOException e) {
         this.log(3, "Error checking for existing patched shaders: " + e.getMessage());
      }
   }

   public boolean isBrandNameShader(Path path, boolean isFile) {
      String name = path.getFileName().toString();
      this.debugLog("is " + name + " a brand name shader?");
      if (isFile) {
         if (!name.endsWith(".zip")) {
            return false;
         }
      } else if (!Files.isDirectory(path)) {
         return false;
      }

      if (!name.startsWith(this.brandName)) {
         return false;
      }

      if (name.contains(this.patchName)) {
         return false;
      }

      if (!name.contains(this.version)) {
         return false;
      }

      if (name.contains(" + ")) {
         return false;
      }

      if (name.contains("_dev")) {
         return false;
      }

      if (name.contains("_pre")) {
         return false;
      }

      this.debugLog("Yes! " + name + " matches brand name shader pattern");
      return true;
   }

   public Path findShaderByByteSize(ShaderNamingService namingService) {
      try {
         this.resetFilesScannedCounter();
         List<Path> zipFiles = new ArrayList<>();
         List<Path> dirs = new ArrayList<>();
         int skippedCount = 0;
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         try {
            for (Path p : stream) {
               boolean isZip = Files.isRegularFile(p) && p.toString().endsWith(".zip");
               boolean isDir = Files.isDirectory(p);
               if (isZip || isDir) {
                  if (this.isPopularShaderName(p)) {
                     skippedCount++;
                  } else if (isZip) {
                     zipFiles.add(p);
                  } else {
                     dirs.add(p);
                  }
               }
            }
         } catch (Throwable var11) {
            if (stream != null) {
               try {
                  stream.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }
            }

            throw var11;
         }

         if (stream != null) {
            stream.close();
         }

         int zipFileCount = zipFiles.size();
         int dirCount = dirs.size();
         this.totalFilesToScan = zipFileCount + dirCount;
         this.debugLog(
            "Total files to scan: "
               + this.totalFilesToScan
               + " ("
               + zipFileCount
               + " ZIP files, "
               + dirCount
               + " directories) - skipped "
               + skippedCount
               + " popular shaders"
         );
         List<Path> allPaths = new ArrayList<>(zipFiles);
         allPaths.addAll(dirs);
         Path validShader = this.shaderValidator
            .validateByByteSizeParallel(allPaths, (scanned, total) -> this.log(2, 0, "Please wait... Scanned " + scanned + " of " + total + " files so far"));
         if (validShader != null) {
            return namingService.renameToCorrectShaderName(validShader);
         }
      } catch (IOException e) {
         this.log(3, "Error searching for shaders by byte size: " + e.getMessage());
      }

      return null;
   }

   public void processShaderPath(Path path, ShaderDetector.ShaderInfo info, ShaderNamingService namingService) {
      String name = path.getFileName().toString();
      boolean styleFromName = false;
      if (name.contains("Reimagined")) {
         info.styleReimagined = true;
         styleFromName = true;
         if (info.baseFile == null) {
            info.baseFile = path;
         }
      } else if (name.contains("Unbound")) {
         info.styleUnbound = true;
         styleFromName = true;
         if (info.baseFile == null) {
            info.baseFile = path;
         }
      }

      if (!styleFromName) {
         String detectedStyle = ShaderPropertyReader.detectStyleFromCommonFile(path, this.commonLocation);
         if ("Reimagined".equals(detectedStyle)) {
            info.styleReimagined = true;
            if (info.baseFile == null) {
               info.baseFile = path;
            }
         } else if ("Unbound".equals(detectedStyle)) {
            info.styleUnbound = true;
            if (info.baseFile == null) {
               info.baseFile = path;
            }
         }

         this.log(0, "Shader style not in filename, detected " + detectedStyle + " from common.glsl");
      }

      this.checkIfAlreadyInstalled(path, info, namingService);
   }

   public void checkIfAlreadyInstalled(Path path, ShaderDetector.ShaderInfo info, ShaderNamingService namingService) {
      boolean isDirectPatchedDir = path.getFileName().toString().contains(" + " + this.patchName + this.patchVersion);
      Path potentialInstallPath;
      if (isDirectPatchedDir) {
         potentialInstallPath = path;
         String name = path.getFileName().toString();
         String baseName = name.substring(0, name.indexOf(" + " + this.patchName + this.patchVersion));
         Path potentialBaseZip = this.shaderpacks.resolve(baseName + ".zip");
         info.styleReimagined = name.contains("Reimagined");
         info.styleUnbound = name.contains("Unbound");
         if (Files.exists(potentialBaseZip)) {
            info.baseFile = potentialBaseZip;
         }
      } else {
         if (namingService != null) {
            potentialInstallPath = this.getPatchedShaderPath(path);
         } else {
            potentialInstallPath = null;
         }

         if (info.baseFile == null) {
            info.baseFile = path;
         }
      }

      if (!info.isAlreadyInstalled && potentialInstallPath != null) {
         if (Files.exists(potentialInstallPath)) {
            this.verifyEuphoriaInstallation(potentialInstallPath, info);
         }
      }
   }

   public boolean hasEuphoriaFile(Path dir) throws IOException {
      Stream<Path> paths = Files.walk(dir);

      boolean var3;
      try {
         var3 = paths.filter(x$0 -> Files.isRegularFile(x$0)).anyMatch(p -> p.getFileName().toString().contains("EuphoriaPatches"));
      } catch (Throwable var6) {
         if (paths != null) {
            try {
               paths.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (paths != null) {
         paths.close();
      }

      return var3;
   }

   public void verifyEuphoriaInstallation(Path potentialInstallPath, ShaderDetector.ShaderInfo info) {
      if (!info.isAlreadyInstalled && potentialInstallPath != null) {
         try {
            boolean containsEuphoria = this.hasEuphoriaFile(potentialInstallPath);
            if (containsEuphoria) {
               info.isAlreadyInstalled = true;
               info.installedDir = potentialInstallPath;
               this.log(0, this.patchName + this.patchVersion + " is already installed.");
            } else {
               this.log(0, "Found incomplete installation. Cleaning up " + potentialInstallPath.getFileName());
               ArchiveOperations.deleteRecursively(potentialInstallPath);
               info.isAlreadyInstalled = false;
            }
         } catch (IOException e) {
            this.log(3, "Error checking installation status. Cleaning up: " + e.getMessage());

            try {
               ArchiveOperations.deleteRecursively(potentialInstallPath);
            } catch (IOException ex) {
               this.log(3, "Error deleting directory: " + ex.getMessage());
            }

            info.isAlreadyInstalled = false;
         }
      }
   }

   public boolean hasShaderpackNamed(String name) {
      try {
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         boolean var7;
         label62: {
            try {
               for (Path path : stream) {
                  String fileName = path.getFileName().toString();
                  String baseName = fileName.toLowerCase(Locale.ROOT).endsWith(".zip") ? fileName.substring(0, fileName.length() - ".zip".length()) : fileName;
                  if (baseName.equals(name)) {
                     this.debugLog("Found shaderpack named \"" + name + "\": " + fileName);
                     var7 = true;
                     break label62;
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

            return false;
         }

         if (stream != null) {
            stream.close();
         }

         return var7;
      } catch (IOException e) {
         this.debugLog("Error checking for shaderpack \"" + name + "\": " + e.getMessage());
         return false;
      }
   }

   public boolean noDevVersionsInstalled() {
      if (hasAnyDevVersion) {
         return false;
      }

      try {
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         boolean var5;
         label72: {
            try {
               for (Path path : stream) {
                  if (Files.isRegularFile(path)) {
                     String fileName = path.getFileName().toString();
                     if (numberedDevPattern.matcher(fileName).matches() || earlyDevPattern.matcher(fileName).matches()) {
                        hasAnyDevVersion = true;
                        this.debugLog("Found dev version: " + fileName);
                        var5 = false;
                        break label72;
                     }
                  }
               }
            } catch (Throwable var7) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (stream != null) {
               stream.close();
            }

            return true;
         }

         if (stream != null) {
            stream.close();
         }

         return var5;
      } catch (IOException e) {
         this.debugLog("Error checking for dev versions: " + e.getMessage());
         return true;
      }
   }

   public boolean isNewerDevVersion(Path path, ShaderDetector.ShaderInfo info) {
      if (!Files.isRegularFile(path)) {
         return false;
      }

      String fileName = path.getFileName().toString();
      String currentVersion = this.patchVersion.replace("_", "");
      if (this.checkNumberedDevVersion(fileName, currentVersion)) {
         hasAnyDevVersion = true;
         if (info != null) {
            info.isAlreadyInstalled = true;
            info.installedDir = path;
            String devVersion = fileName.replaceAll(".*EuphoriaPatches_(\\d+\\.\\d+\\.\\d+)-dev\\d+\\.zip", "$1");
            this.log(0, "Your dev version: " + devVersion + " vs current public release version: " + currentVersion);
            this.log(0, "Your dev version is more recent than the last public release. Enjoy!");
            this.log(0, "Thanks for the support! <3");
         }

         return true;
      } else if (this.checkEarlyDevVersion(fileName, this.currentBuildDate)) {
         hasAnyDevVersion = true;
         if (info != null) {
            info.isAlreadyInstalled = true;
            info.installedDir = path;
            String devDateStr = fileName.replaceAll(".*EuphoriaPatches_earlyDev_(\\d{4}-\\d{2}-\\d{2})\\.zip", "$1");
            this.log(0, "Your earlyDev version date: " + devDateStr + " vs current build date: " + this.buildDateStr);
            this.log(0, "Your earlyDev version is more recent than the last public release. Enjoy!");
            this.log(0, "Thanks for the support! <3");
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean isNewerDevVersion(Path path) {
      return this.isNewerDevVersion(path, null);
   }

   private boolean checkForNewerDevVersion(ShaderDetector.ShaderInfo info) {
      try {
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         boolean var5;
         label58: {
            try {
               for (Path path : stream) {
                  if (Files.isRegularFile(path) && this.isNewerDevVersion(path, info)) {
                     var5 = true;
                     break label58;
                  }
               }
            } catch (Throwable var7) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (stream != null) {
               stream.close();
            }

            return false;
         }

         if (stream != null) {
            stream.close();
         }

         return var5;
      } catch (IOException e) {
         this.debugLog("Error checking for dev versions: " + e.getMessage());
         return false;
      }
   }

   public Integer parseBuildDate(String buildDateStr) {
      if (buildDateStr != null && !buildDateStr.equals("year-month-day")) {
         try {
            Integer date = Integer.parseInt(buildDateStr.replace("-", ""));
            this.debugLog("Current build date: " + buildDateStr + " (" + date + ")");
            return date;
         } catch (NumberFormatException e) {
            this.debugLog("Could not parse build date: " + buildDateStr);
         }
      }

      return null;
   }

   private boolean checkNumberedDevVersion(String fileName, String currentVersion) {
      Matcher matcher = numberedDevPattern.matcher(fileName);
      if (matcher.matches()) {
         String devVersion = matcher.group(1);
         this.debugLog("Found numbered dev version file: " + fileName + " with version: " + devVersion);
         int comparison = VersionComparator.compareVersionStrings(devVersion, currentVersion);
         if (comparison > 0) {
            this.debugLog("Dev version " + devVersion + " is newer than current patch version " + currentVersion);
            return true;
         }

         this.debugLog("Dev version " + devVersion + " is older or equal to current patch version " + currentVersion);
      }

      return false;
   }

   private boolean checkEarlyDevVersion(String fileName, Integer currentBuildDate) {
      Matcher matcher = earlyDevPattern.matcher(fileName);
      if (matcher.matches() && currentBuildDate != null) {
         String devDateStr = matcher.group(1);
         this.debugLog("Found earlyDev file: " + fileName + " with date: " + devDateStr);

         try {
            int devDate = Integer.parseInt(devDateStr.replace("-", ""));
            this.debugLog("Comparing dates: earlyDev=" + devDate + " vs current=" + currentBuildDate);
            if (devDate > currentBuildDate) {
               this.debugLog("EarlyDev date " + devDateStr + " is newer than current build date");
               return true;
            }

            this.debugLog("EarlyDev date " + devDateStr + " is older or equal to current build date");
         } catch (NumberFormatException e) {
            this.debugLog("Could not parse earlyDev date: " + devDateStr);
         }
      }

      return false;
   }

   private void resetFilesScannedCounter() {
      this.totalFilesToScan = 0;
      this.debugLog("Reset files scanned counter");
   }

   private boolean isPopularShaderName(Path path) {
      try {
         String nameLower = path.getFileName().toString().toLowerCase(Locale.ROOT);

         for (String regex : Arrays.asList(
            ".*bsl_v\\d+\\..*",
            ".*sildur's.*",
            ".*spooklementary.*",
            ".*pixelcraftshaders_.*",
            "ep_earlyDev_\\d+.*",
            "outdated complementary.*_r\\d+.*ep.*",
            "comp\\d+.*ep_\\d+.*",
            ".*photon_v\\d+.*",
            ".*hysteria-shaders.*",
            "rethinking-voxels_r\\d+.*",
            "solas shader v\\d+.*",
            "superdupervanilla.*",
            "insanity-shader.*",
            ".*(bliss_v\\d+|bliss-shader).*",
            ".*\\b(continuum)\\b.*",
            ".*(chocapic|chocapic13).*",
            ".*astra.*lex.*",
            "euphoriapatches_earlydev_.*"
         )) {
            if (nameLower.matches(regex)) {
               this.debugLog("Skipping popular shader name during byte-size scan: " + path.getFileName() + " (matches " + regex + ")");
               return true;
            }
         }
      } catch (Exception var6) {
      }

      return false;
   }

   private void log(int level, String message) {
      EuphoriaPatcher.log(level, message);
   }

   private void log(int level, int fadeTimer, String message) {
      EuphoriaPatcher.log(level, fadeTimer, message);
   }

   private void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderDetector] " + message);
   }

   private boolean performSingleEuphoriaShaderCheck(Path shaderPath) {
      try {
         if (Files.isDirectory(shaderPath)) {
            Path myFilePath = shaderPath.resolve(this.shaderMyFileLocation);
            boolean exists = Files.exists(myFilePath);
            this.debugLog("Checked directory " + shaderPath.getFileName() + " for myFile: " + exists);
            return exists;
         }

         if (Files.isRegularFile(shaderPath) && shaderPath.toString().endsWith(".zip")) {
            boolean exists = ArchiveOperations.fileExistsInZip(shaderPath, this.shaderMyFileLocation);
            this.debugLog("Checked zip " + shaderPath.getFileName() + " for myFile: " + exists);
            return exists;
         }
      } catch (Exception e) {
         this.debugLog("Error checking if shader is Euphoria Patches: " + e.getMessage());
      }

      return false;
   }

   public boolean isEuphoriaPatchesShader(Path shaderPath) {
      if (shaderPath == null) {
         this.debugLog("isEuphoriaPatchesShader called with null path, returning false");
         return false;
      }

      Boolean cached = euphoriaShaderCache.get(shaderPath);
      if (cached != null) {
         this.debugLog("isEuphoriaPatchesShader cache hit for " + shaderPath.getFileName() + ": " + cached);
         return cached;
      }

      int consecutiveMatches = 0;
      Boolean previousResult = null;
      Boolean lastObservedResult = null;

      for (int i = 0; i < INITIAL_EUPHORIA_CHECK_DELAYS_MS.length; i++) {
         int delayMs = INITIAL_EUPHORIA_CHECK_DELAYS_MS[i];
         if (delayMs > 0) {
            try {
               Thread.sleep(delayMs);
            } catch (InterruptedException e) {
               Thread.currentThread().interrupt();
               this.debugLog("Interrupted during initial Euphoria shader verification checks");
               break;
            }
         }

         boolean currentResult = this.performSingleEuphoriaShaderCheck(shaderPath);
         lastObservedResult = currentResult;
         if (previousResult != null && previousResult == currentResult) {
            consecutiveMatches++;
         } else {
            consecutiveMatches = 1;
         }

         previousResult = currentResult;
         this.debugLog("Initial Euphoria shader check #" + (i + 1) + " result: " + currentResult + " (streak=" + consecutiveMatches + ")");
         if (consecutiveMatches >= 2) {
            euphoriaShaderCache.put(shaderPath, currentResult);
            this.debugLog("Committed Euphoria shader cache for " + shaderPath.getFileName() + ": " + currentResult);
            return currentResult;
         }
      }

      if (lastObservedResult == null) {
         this.debugLog("No valid observation obtained for " + shaderPath.getFileName() + ", returning false");
         return false;
      } else {
         boolean fallbackResult = lastObservedResult;
         this.debugLog("Unstable initial Euphoria shader checks for " + shaderPath.getFileName() + ", returning uncached result: " + fallbackResult);
         return fallbackResult;
      }
   }

   public String getEuphoriaPatchesVersionFromShader(Path shaderPath) {
      return this.isEuphoriaPatchesShader(shaderPath) ? this.readVersionFromPackJson(shaderPath) : null;
   }

   public String readVersionFromPackJson(Path shaderPath) {
      return PackVersionReader.readVersion(shaderPath);
   }

   private boolean checkForMissingStyle(ShaderDetector.ShaderInfo info) {
      if (info.styleReimagined && info.styleUnbound) {
         this.debugLog("Both styles already installed");
         return false;
      }

      if (!UserPersistentData.dataFileExists()) {
         this.debugLog("No data file exists, cannot check for missing styles");
         return false;
      }

      UserPersistentData.PersistentShaderData data = UserPersistentData.load();
      if (data.styleReimagined == null || data.styleUnbound == null) {
         this.debugLog("Could not load data.json, cannot check for missing styles");
         return false;
      }

      if (data.styleReimagined && data.styleUnbound) {
         this.debugLog("Both styles marked as installed in data.json");
         info.styleReimagined = true;
         info.styleUnbound = true;
         return true;
      }

      String missingStyle;
      if (data.styleReimagined) {
         missingStyle = "Unbound";
         this.debugLog("Reimagined is installed, checking for Unbound");
      } else {
         if (!data.styleUnbound) {
            this.debugLog("No styles marked as installed in data.json");
            return false;
         }

         missingStyle = "Reimagined";
         this.debugLog("Unbound is installed, checking for Reimagined");
      }

      Path missingStyleShader = this.findBaseShaderByStyle(missingStyle);
      if (missingStyleShader != null) {
         this.debugLog("Found missing style shader: " + missingStyleShader.getFileName());
         info.baseFile = missingStyleShader;
         info.isAlreadyInstalled = false;
         if ("Reimagined".equals(missingStyle)) {
            info.styleReimagined = true;
            info.styleUnbound = data.styleUnbound;
         } else {
            info.styleUnbound = true;
            info.styleReimagined = data.styleReimagined;
         }
      } else {
         this.debugLog("Missing style " + missingStyle + " shader not found");
      }

      return true;
   }

   private Path findBaseShaderByStyle(String style) {
      String expectedName = this.brandName + style + this.version;
      this.debugLog("Looking for base shader: " + expectedName);

      try {
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         Path var7;
         label73: {
            label78: {
               try {
                  for (Path path : stream) {
                     String fileName = path.getFileName().toString();
                     if (fileName.equals(expectedName + ".zip") && Files.isRegularFile(path)) {
                        this.debugLog("Found exact match (zip): " + fileName);
                        var7 = path;
                        break label78;
                     }

                     if (fileName.equals(expectedName) && Files.isDirectory(path)) {
                        this.debugLog("Found exact match (directory): " + fileName);
                        var7 = path;
                        break label73;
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
         }

         if (stream != null) {
            stream.close();
         }

         return var7;
      } catch (IOException e) {
         this.debugLog("Error searching for base shader by style: " + e.getMessage());
         return null;
      }
   }

   public Path getPatchedShaderPath(Path baseFile) {
      if (baseFile == null) {
         this.log(3, "Cannot create patched shader path - base file is null");
         return null;
      }

      try {
         return baseFile.resolveSibling(PatchLibrary.get().getOutputName(baseFile));
      } catch (Exception e) {
         this.log(3, "Error creating patched shader path: " + e.getMessage());
         return null;
      }
   }

   public Path findInstalledShaderPath(Path baseFile, Path installedDir) {
      if (installedDir != null) {
         this.debugLog("Using already detected installed directory: " + installedDir);
         return installedDir;
      } else {
         return baseFile != null ? this.getPatchedShaderPath(baseFile) : this.findPatchedShaderDirectory();
      }
   }

   public Path findPatchedShaderDirectory() {
      try {
         Filter<Path> filter = pathx -> (Files.isDirectory(pathx) || Files.isRegularFile(pathx) && pathx.toString().endsWith(".zip"))
            && pathx.getFileName().toString().contains(this.brandName)
            && pathx.getFileName().toString().contains(" + " + this.patchName + this.patchVersion);
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks, filter);

         Path var5;
         label49: {
            try {
               Iterator var3 = stream.iterator();
               if (var3.hasNext()) {
                  Path path = (Path)var3.next();
                  this.debugLog("Found patched shader directory: " + path.getFileName());
                  var5 = path;
                  break label49;
               }
            } catch (Throwable var7) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (stream != null) {
               stream.close();
            }

            return null;
         }

         if (stream != null) {
            stream.close();
         }

         return var5;
      } catch (IOException e) {
         this.debugLog("Error finding patched shader directory: " + e.getMessage());
         return null;
      }
   }

   public static class ShaderInfo {
      public Path baseFile = null;
      public Path installedDir = null;
      public boolean styleReimagined = false;
      public boolean styleUnbound = false;
      public boolean isAlreadyInstalled = false;
   }
}

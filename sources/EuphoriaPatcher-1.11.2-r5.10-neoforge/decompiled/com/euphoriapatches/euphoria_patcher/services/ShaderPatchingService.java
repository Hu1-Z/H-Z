package com.euphoriapatches.euphoria_patcher.services;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.io.ArchiveOperations;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.UserInstallErrorMessages;
import com.euphoriapatches.euphoria_patcher.util.shader.ShaderVersionComparator;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.PatchResult;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.ShaderPatcher;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.BaseHashMismatchException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.BaseSizeMismatchException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.InvalidPackException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.OutputExistsException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.PackIoException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.PatchNotFoundException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.ShaderPatcherException;
import com.euphoriapatches.shadow.org.apache.commons.io.FileUtils;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class ShaderPatchingService {
   private final String patchName;
   private final String commonLocation;
   private final Path shaderpacks;

   public ShaderPatchingService(String patchName, String commonLocation, Path shaderpacks) {
      this.patchName = patchName;
      this.commonLocation = commonLocation;
      this.shaderpacks = shaderpacks;
   }

   public boolean processAndPatchShaders(ShaderDetector.ShaderInfo info, Path temp) {
      try {
         if (info.baseFile == null) {
            return false;
         }

         ShaderPatcher patcher = PatchLibrary.get();
         String originalFileName = info.baseFile.getFileName().toString();
         String archiveName = originalFileName.replace(".zip", "") + ".tar";
         Path baseCopy = temp.resolve(originalFileName);

         try {
            ShaderPatcher.extract(info.baseFile, baseCopy);
         } catch (ShaderPatcherException e) {
            return this.handleFailure(e, archiveName, originalFileName);
         }

         this.normalizeShaderStyleInCommon(baseCopy);
         if (ShaderVersionComparator.isTestOrDevVersion(archiveName)) {
            this.debugLog("Test/fix version detected: " + originalFileName);

            try {
               patcher.verifyBase(baseCopy);
               UserInstallErrorMessages.handleDevVersion(archiveName, originalFileName);
            } catch (BaseHashMismatchException e) {
               UserInstallErrorMessages.handleDevVersion(archiveName, originalFileName);
            } catch (ShaderPatcherException e) {
               return this.handleFailure(e, archiveName, originalFileName);
            }

            return false;
         } else {
            PatchResult result = patcher.apply(baseCopy, this.shaderpacks);
            Path patchedFile = result.getOutputDir();
            this.debugLog("Patched shader written to: " + patchedFile);
            this.debugLog("Applying style settings...");
            this.applyStyleSettings(patchedFile, info.styleUnbound, info.styleReimagined);
            this.log(1, this.patchName + " was successfully installed. Enjoy! -SpacEagle17");
            return true;
         }
      } catch (ShaderPatcherException e) {
         return this.handleFailure(e, null, info.baseFile != null ? info.baseFile.getFileName().toString() : null);
      } catch (IOException e) {
         this.debugLog("Error applying patch file: " + e.getMessage());
         this.log(3, "Error applying patch file: " + e.getMessage());
         this.log(3, EuphoriaLogger.getStackTrace(e));
         return false;
      } finally {
         ArchiveOperations.deleteTempDirectory(temp);
      }
   }

   private boolean handleFailure(ShaderPatcherException e, String archiveName, String originalFileName) {
      this.debugLog("Patching failed: " + e);
      if (archiveName == null && originalFileName != null) {
         archiveName = originalFileName.replace(".zip", "") + ".tar";
      }

      if (e instanceof BaseSizeMismatchException || e instanceof InvalidPackException) {
         UserInstallErrorMessages.handleSizeMismatch(archiveName, originalFileName, getVersionComparator());
      } else if (e instanceof BaseHashMismatchException) {
         if (ShaderVersionComparator.isTestOrDevVersion(archiveName)) {
            UserInstallErrorMessages.handleDevVersion(archiveName, originalFileName);
         } else {
            UserInstallErrorMessages.handleHashMismatch(archiveName, originalFileName);
         }
      } else if (e instanceof PatchNotFoundException) {
         UserInstallErrorMessages.handlePatchUnavailable(e);
      } else if (e instanceof OutputExistsException) {
         this.log(2, "The patched shader already exists: " + e.getPath());
      } else if (e instanceof PackIoException) {
         this.log(3, "Error while patching: " + e.getMessage());
         this.log(3, EuphoriaLogger.getStackTrace(e));
      } else {
         this.log(3, "Error applying patch file: " + e.getMessage());
         this.log(3, EuphoriaLogger.getStackTrace(e));
      }

      return false;
   }

   private static ShaderVersionComparator getVersionComparator() {
      EuphoriaPatcher instance = EuphoriaPatcher.getInstance();
      return instance != null ? instance.getVersionComparator() : null;
   }

   public void normalizeShaderStyleInCommon(Path baseExtracted) {
      try {
         Path commons = baseExtracted.resolve(this.commonLocation);
         String config = FileUtils.readFileToString(commons.toFile(), "UTF-8").replaceFirst("SHADER_STYLE [14]", "SHADER_STYLE 1");
         FileUtils.writeStringToFile(commons.toFile(), config, "UTF-8");
      } catch (IOException e) {
         this.log(3, "Error normalizing shader style in common file: " + e.getMessage());
      }
   }

   public void applyStyleSettings(Path patchedFile, boolean styleUnbound, boolean styleReimagined) throws IOException {
      if (styleUnbound || styleReimagined) {
         File commons = new File(patchedFile.toFile(), this.commonLocation);
         String commonContent = FileUtils.readFileToString(commons, "UTF-8");
         String reimaginedConfig = commonContent.replaceFirst("SHADER_STYLE [14]", "SHADER_STYLE 1");
         String unboundConfig = commonContent.replaceFirst("SHADER_STYLE [14]", "SHADER_STYLE 4");
         if (!styleReimagined) {
            FileUtils.writeStringToFile(commons, unboundConfig, "UTF-8");
         } else if (!styleUnbound) {
            FileUtils.writeStringToFile(commons, reimaginedConfig, "UTF-8");
         } else {
            boolean isReimagined = patchedFile.getFileName().toString().contains("Reimagined");
            String otherStyle = isReimagined ? "Unbound" : "Reimagined";
            String currentStyle = isReimagined ? "Reimagined" : "Unbound";
            File otherStyleFile = new File(patchedFile.getParent().toFile(), patchedFile.getFileName().toString().replace(currentStyle, otherStyle));
            if (!otherStyleFile.exists()) {
               this.debugLog("Creating missing " + otherStyle + " style from newly patched " + currentStyle);
               FileUtils.copyDirectory(patchedFile.toFile(), otherStyleFile);
               if (isReimagined) {
                  FileUtils.writeStringToFile(new File(otherStyleFile, this.commonLocation), unboundConfig, "UTF-8");
               } else {
                  FileUtils.writeStringToFile(new File(otherStyleFile, this.commonLocation), reimaginedConfig, "UTF-8");
               }
            } else {
               this.debugLog("Other style (" + otherStyle + ") already exists, not overwriting");
            }

            if (isReimagined) {
               FileUtils.writeStringToFile(commons, reimaginedConfig, "UTF-8");
            } else {
               FileUtils.writeStringToFile(commons, unboundConfig, "UTF-8");
            }
         }
      }
   }

   private void log(int level, String message) {
      EuphoriaPatcher.log(level, message);
   }

   private void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderPatchingService] " + message);
   }
}

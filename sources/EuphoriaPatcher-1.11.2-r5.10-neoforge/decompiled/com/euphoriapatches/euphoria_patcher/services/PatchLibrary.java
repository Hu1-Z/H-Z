package com.euphoriapatches.euphoria_patcher.services;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.PatchInfo;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.PatchSource;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.ShaderPatcher;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.ShaderPatcherException;

public final class PatchLibrary {
   private static ShaderPatcher instance;
   private static ShaderPatcherException failure;

   private PatchLibrary() {
   }

   public static synchronized ShaderPatcher get() throws ShaderPatcherException {
      if (failure != null) {
         throw failure;
      }

      if (instance == null) {
         try {
            instance = ShaderPatcher.builder(PatchSource.classpath(EuphoriaPatcher.class, PatchInfo.PATCH_RESOURCE))
               .expectPatchName(PatchInfo.SPEC.getPatchName())
               .expectPatchVersion(PatchInfo.SPEC.getPatchVersion())
               .debugLog(message -> EuphoriaLogger.debugLog("[ShaderPatcher] " + message))
               .build();
         } catch (ShaderPatcherException e) {
            failure = e;
            throw e;
         }
      }

      return instance;
   }

   public static ShaderPatcherException getFailure() {
      try {
         get();
         return null;
      } catch (ShaderPatcherException e) {
         return e;
      }
   }
}

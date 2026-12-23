package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception;

import java.nio.file.Path;

public class PatchCorruptException extends ShaderPatcherException {
   private static final long serialVersionUID = 1L;

   public PatchCorruptException(String message, Path path, Throwable cause) {
      super(message, path, cause);
   }
}

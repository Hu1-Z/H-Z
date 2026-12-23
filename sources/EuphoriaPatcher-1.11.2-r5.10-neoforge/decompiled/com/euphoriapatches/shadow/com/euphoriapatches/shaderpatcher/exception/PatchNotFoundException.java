package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception;

import java.nio.file.Path;

public class PatchNotFoundException extends ShaderPatcherException {
   private static final long serialVersionUID = 1L;

   public PatchNotFoundException(String description, Path path, Throwable cause) {
      super("Patch file not found: " + description, path, cause);
   }
}

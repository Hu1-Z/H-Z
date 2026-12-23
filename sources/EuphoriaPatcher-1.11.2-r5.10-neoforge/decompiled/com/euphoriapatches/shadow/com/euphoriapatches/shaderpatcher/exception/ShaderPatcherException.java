package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception;

import java.nio.file.Path;

public class ShaderPatcherException extends Exception {
   private static final long serialVersionUID = 1L;
   private final transient Path path;

   public ShaderPatcherException(String message, Path path, Throwable cause) {
      super(message, cause);
      this.path = path;
   }

   public Path getPath() {
      return this.path;
   }
}

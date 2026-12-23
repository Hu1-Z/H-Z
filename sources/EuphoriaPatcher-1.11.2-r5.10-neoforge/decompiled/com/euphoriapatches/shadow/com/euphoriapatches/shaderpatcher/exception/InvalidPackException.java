package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception;

import java.nio.file.Path;

public class InvalidPackException extends ShaderPatcherException {
   private static final long serialVersionUID = 1L;

   public InvalidPackException(String message, Path path, Throwable cause) {
      super(message, path, cause);
   }
}

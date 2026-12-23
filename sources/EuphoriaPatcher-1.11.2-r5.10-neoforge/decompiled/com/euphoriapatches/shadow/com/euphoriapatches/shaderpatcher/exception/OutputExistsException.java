package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception;

import java.nio.file.Path;

public class OutputExistsException extends ShaderPatcherException {
   private static final long serialVersionUID = 1L;

   public OutputExistsException(Path path) {
      super("Output already exists: " + path, path, null);
   }
}

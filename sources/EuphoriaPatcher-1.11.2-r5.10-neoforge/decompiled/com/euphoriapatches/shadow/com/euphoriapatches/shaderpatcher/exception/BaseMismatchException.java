package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.BaseFingerprint;
import java.nio.file.Path;

public abstract class BaseMismatchException extends ShaderPatcherException {
   private static final long serialVersionUID = 1L;
   private final BaseFingerprint expected;
   private final BaseFingerprint actual;

   BaseMismatchException(String message, Path path, BaseFingerprint expected, BaseFingerprint actual) {
      super(message, path, null);
      this.expected = expected;
      this.actual = actual;
   }

   public BaseFingerprint getExpected() {
      return this.expected;
   }

   public BaseFingerprint getActual() {
      return this.actual;
   }
}

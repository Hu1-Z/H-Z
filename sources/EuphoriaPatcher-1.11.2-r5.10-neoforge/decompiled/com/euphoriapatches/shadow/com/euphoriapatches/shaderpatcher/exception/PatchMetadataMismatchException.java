package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception;

public class PatchMetadataMismatchException extends ShaderPatcherException {
   private static final long serialVersionUID = 1L;
   private final String field;
   private final String expected;
   private final String actual;

   public PatchMetadataMismatchException(String field, String expected, String actual) {
      super("Patch " + field + " mismatch: expected \"" + expected + "\" but the patch file says \"" + actual + "\"", null, null);
      this.field = field;
      this.expected = expected;
      this.actual = actual;
   }

   public String getField() {
      return this.field;
   }

   public String getExpected() {
      return this.expected;
   }

   public String getActual() {
      return this.actual;
   }
}

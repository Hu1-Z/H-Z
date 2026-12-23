package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import java.io.Serializable;
import java.util.zip.ZipException;

public class UnsupportedZipFeatureException extends ZipException {
   private static final long serialVersionUID = 20161219L;
   private final UnsupportedZipFeatureException.Feature reason;
   private final transient ZipArchiveEntry entry;

   public UnsupportedZipFeatureException(UnsupportedZipFeatureException.Feature reason) {
      super("Unsupported feature " + reason + " used in archive.");
      this.reason = reason;
      this.entry = null;
   }

   public UnsupportedZipFeatureException(UnsupportedZipFeatureException.Feature reason, ZipArchiveEntry entry) {
      super("Unsupported feature " + reason + " used in entry " + entry.getName());
      this.reason = reason;
      this.entry = entry;
   }

   public UnsupportedZipFeatureException(ZipMethod method, ZipArchiveEntry entry) {
      super("Unsupported compression method " + entry.getMethod() + " (" + method.name() + ") used in entry " + entry.getName());
      this.reason = UnsupportedZipFeatureException.Feature.METHOD;
      this.entry = entry;
   }

   public ZipArchiveEntry getEntry() {
      return this.entry;
   }

   public UnsupportedZipFeatureException.Feature getFeature() {
      return this.reason;
   }

   public static class Feature implements Serializable {
      private static final long serialVersionUID = 4112582948775420359L;
      public static final UnsupportedZipFeatureException.Feature ENCRYPTION = new UnsupportedZipFeatureException.Feature("encryption");
      public static final UnsupportedZipFeatureException.Feature METHOD = new UnsupportedZipFeatureException.Feature("compression method");
      public static final UnsupportedZipFeatureException.Feature DATA_DESCRIPTOR = new UnsupportedZipFeatureException.Feature("data descriptor");
      public static final UnsupportedZipFeatureException.Feature SPLITTING = new UnsupportedZipFeatureException.Feature("splitting");
      public static final UnsupportedZipFeatureException.Feature UNKNOWN_COMPRESSED_SIZE = new UnsupportedZipFeatureException.Feature("unknown compressed size");
      private final String name;

      private Feature(String name) {
         this.name = name;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}

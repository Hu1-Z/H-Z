package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher;

import java.io.Serializable;
import java.util.Locale;

public final class BaseFingerprint implements Serializable {
   private static final long serialVersionUID = 1L;
   private final long size;
   private final String sha256;

   private BaseFingerprint(long size, String sha256) {
      this.size = size;
      this.sha256 = sha256;
   }

   public static BaseFingerprint of(long size, String sha256) {
      if (size < 0L) {
         throw new IllegalArgumentException("size must not be negative: " + size);
      } else if (sha256 != null && sha256.matches("[0-9a-fA-F]{64}")) {
         return new BaseFingerprint(size, sha256.toLowerCase(Locale.ROOT));
      } else {
         throw new IllegalArgumentException("sha256 must be 64 hexadecimal characters: " + sha256);
      }
   }

   public long getSize() {
      return this.size;
   }

   public String getSha256() {
      return this.sha256;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      }

      if (!(o instanceof BaseFingerprint)) {
         return false;
      }

      BaseFingerprint other = (BaseFingerprint)o;
      return this.size == other.size && this.sha256.equals(other.sha256);
   }

   @Override
   public int hashCode() {
      return 31 * Long.hashCode(this.size) + this.sha256.hashCode();
   }

   @Override
   public String toString() {
      return this.size + " bytes, sha256 " + this.sha256;
   }
}

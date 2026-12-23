package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.tar;

import java.util.Objects;

public final class TarArchiveStructSparse {
   private final long offset;
   private final long numbytes;

   public TarArchiveStructSparse(long offset, long numBytes) {
      if (offset < 0L) {
         throw new IllegalArgumentException("offset must not be negative");
      }

      if (numBytes < 0L) {
         throw new IllegalArgumentException("numbytes must not be negative");
      }

      this.offset = offset;
      this.numbytes = numBytes;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         TarArchiveStructSparse that = (TarArchiveStructSparse)o;
         return this.offset == that.offset && this.numbytes == that.numbytes;
      } else {
         return false;
      }
   }

   public long getNumbytes() {
      return this.numbytes;
   }

   public long getOffset() {
      return this.offset;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.offset, this.numbytes);
   }

   @Override
   public String toString() {
      return "TarArchiveStructSparse{offset=" + this.offset + ", numbytes=" + this.numbytes + '}';
   }
}

package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.tar;

import java.io.InputStream;

final class TarArchiveSparseZeroInputStream extends InputStream {
   @Override
   public int read() {
      return 0;
   }

   @Override
   public long skip(long n) {
      return n;
   }
}

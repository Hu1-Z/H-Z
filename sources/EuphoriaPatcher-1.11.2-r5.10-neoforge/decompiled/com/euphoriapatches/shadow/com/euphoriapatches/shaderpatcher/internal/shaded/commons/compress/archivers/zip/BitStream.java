package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.BitInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteOrder;

final class BitStream extends BitInputStream {
   BitStream(InputStream in) {
      super(in, ByteOrder.LITTLE_ENDIAN);
   }

   long nextBits(int n) throws IOException {
      if (n >= 0 && n <= 8) {
         return this.readBits(n);
      } else {
         throw new IOException("Trying to read " + n + " bits, at most 8 are allowed");
      }
   }

   int nextByte() throws IOException {
      return (int)this.readBits(8);
   }
}

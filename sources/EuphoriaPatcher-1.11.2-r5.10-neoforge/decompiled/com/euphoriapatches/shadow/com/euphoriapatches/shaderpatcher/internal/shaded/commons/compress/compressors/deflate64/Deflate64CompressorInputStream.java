package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.deflate64;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.InputStreamStatistics;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.IOUtils;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;

public class Deflate64CompressorInputStream extends CompressorInputStream implements InputStreamStatistics {
   private InputStream originalStream;
   private HuffmanDecoder decoder;
   private long compressedBytesRead;
   private final byte[] oneByte = new byte[1];

   Deflate64CompressorInputStream(HuffmanDecoder decoder) {
      this.decoder = decoder;
   }

   public Deflate64CompressorInputStream(InputStream in) {
      this(new HuffmanDecoder(in));
      this.originalStream = in;
   }

   @Override
   public int available() throws IOException {
      return this.decoder != null ? this.decoder.available() : 0;
   }

   @Override
   public void close() throws IOException {
      try {
         this.closeDecoder();
      } finally {
         IOUtils.close(this.originalStream);
         this.originalStream = null;
      }
   }

   private void closeDecoder() {
      Closeable c = this.decoder;
      IOUtils.closeQuietly(c);
      this.decoder = null;
   }

   @Override
   public long getCompressedCount() {
      return this.compressedBytesRead;
   }

   @Override
   public int read() throws IOException {
      while (true) {
         int r = this.read(this.oneByte);
         switch (r) {
            case -1:
               return -1;
            case 0:
               break;
            case 1:
               return this.oneByte[0] & 0xFF;
            default:
               throw new IllegalStateException("Invalid return value from read: " + r);
         }
      }
   }

   @Override
   public int read(byte[] b, int off, int len) throws IOException {
      if (len == 0) {
         return 0;
      }

      int read = -1;
      if (this.decoder != null) {
         try {
            read = this.decoder.decode(b, off, len);
         } catch (RuntimeException ex) {
            throw new IOException("Invalid Deflate64 input", ex);
         }

         this.compressedBytesRead = this.decoder.getBytesRead();
         this.count(read);
         if (read == -1) {
            this.closeDecoder();
         }
      }

      return read;
   }
}

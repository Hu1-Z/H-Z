package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.lzma;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.InputStreamStatistics;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.IOUtils;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.build.AbstractStreamBuilder;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.input.BoundedInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.tukaani.xz.LZMAInputStream;
import org.tukaani.xz.MemoryLimitException;

public class LZMACompressorInputStream extends CompressorInputStream implements InputStreamStatistics {
   private final BoundedInputStream countingStream;
   private final InputStream in;

   public static LZMACompressorInputStream.Builder builder() {
      return new LZMACompressorInputStream.Builder();
   }

   public static boolean matches(byte[] signature, int length) {
      return signature != null && length >= 3 && signature[0] == 93 && signature[1] == 0 && signature[2] == 0;
   }

   private LZMACompressorInputStream(LZMACompressorInputStream.Builder builder) throws IOException {
      try {
         this.in = new LZMAInputStream(
            this.countingStream = BoundedInputStream.builder().setInputStream(builder.getInputStream()).get(), builder.memoryLimitKiB
         );
      } catch (MemoryLimitException e) {
         throw new com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.MemoryLimitException(
            e.getMemoryNeeded(), e.getMemoryLimit(), e
         );
      }
   }

   public LZMACompressorInputStream(InputStream inputStream) throws IOException {
      this(builder().setInputStream(inputStream));
   }

   @Deprecated
   public LZMACompressorInputStream(InputStream inputStream, int memoryLimitKiB) throws IOException {
      this(builder().setInputStream(inputStream).setMemoryLimitKiB(memoryLimitKiB));
   }

   @Override
   public int available() throws IOException {
      return this.in.available();
   }

   @Override
   public void close() throws IOException {
      this.in.close();
   }

   @Override
   public long getCompressedCount() {
      return this.countingStream.getCount();
   }

   @Override
   public int read() throws IOException {
      int ret = this.in.read();
      this.count(ret == -1 ? 0 : 1);
      return ret;
   }

   @Override
   public int read(byte[] buf, int off, int len) throws IOException {
      int ret = this.in.read(buf, off, len);
      this.count(ret);
      return ret;
   }

   @Override
   public long skip(long n) throws IOException {
      return IOUtils.skip(this.in, n);
   }

   public static class Builder extends AbstractStreamBuilder<LZMACompressorInputStream, LZMACompressorInputStream.Builder> {
      private int memoryLimitKiB = -1;

      public LZMACompressorInputStream get() throws IOException {
         return new LZMACompressorInputStream(this);
      }

      public LZMACompressorInputStream.Builder setMemoryLimitKiB(int memoryLimitKiB) {
         this.memoryLimitKiB = memoryLimitKiB;
         return this;
      }
   }
}

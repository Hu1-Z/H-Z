package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.xz;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.InputStreamStatistics;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.IOUtils;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.build.AbstractStreamBuilder;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.input.BoundedInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.tukaani.xz.MemoryLimitException;
import org.tukaani.xz.SingleXZInputStream;
import org.tukaani.xz.XZ;
import org.tukaani.xz.XZInputStream;

public class XZCompressorInputStream extends CompressorInputStream implements InputStreamStatistics {
   private final BoundedInputStream countingStream;
   private final InputStream in;

   public static XZCompressorInputStream.Builder builder() {
      return new XZCompressorInputStream.Builder();
   }

   public static boolean matches(byte[] signature, int length) {
      if (length < XZ.HEADER_MAGIC.length) {
         return false;
      }

      for (int i = 0; i < XZ.HEADER_MAGIC.length; i++) {
         if (signature[i] != XZ.HEADER_MAGIC[i]) {
            return false;
         }
      }

      return true;
   }

   private XZCompressorInputStream(XZCompressorInputStream.Builder builder) throws IOException {
      this.countingStream = BoundedInputStream.builder().setInputStream(builder.getInputStream()).get();
      if (builder.decompressConcatenated) {
         this.in = new XZInputStream(this.countingStream, builder.memoryLimitKiB);
      } else {
         this.in = new SingleXZInputStream(this.countingStream, builder.memoryLimitKiB);
      }
   }

   public XZCompressorInputStream(InputStream inputStream) throws IOException {
      this(builder().setInputStream(inputStream));
   }

   @Deprecated
   public XZCompressorInputStream(InputStream inputStream, boolean decompressConcatenated) throws IOException {
      this(builder().setInputStream(inputStream).setDecompressConcatenated(decompressConcatenated));
   }

   @Deprecated
   public XZCompressorInputStream(InputStream inputStream, boolean decompressConcatenated, int memoryLimitKiB) throws IOException {
      this(builder().setInputStream(inputStream).setDecompressConcatenated(decompressConcatenated).setMemoryLimitKiB(memoryLimitKiB));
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
      try {
         int ret = this.in.read();
         this.count(ret == -1 ? -1 : 1);
         return ret;
      } catch (MemoryLimitException e) {
         throw new com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.MemoryLimitException(
            e.getMemoryNeeded(), e.getMemoryLimit(), e
         );
      }
   }

   @Override
   public int read(byte[] buf, int off, int len) throws IOException {
      if (len == 0) {
         return 0;
      }

      try {
         int ret = this.in.read(buf, off, len);
         this.count(ret);
         return ret;
      } catch (MemoryLimitException e) {
         throw new com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.MemoryLimitException(
            e.getMemoryNeeded(), e.getMemoryLimit(), e
         );
      }
   }

   @Override
   public long skip(long n) throws IOException {
      try {
         return IOUtils.skip(this.in, n);
      } catch (MemoryLimitException e) {
         throw new com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.MemoryLimitException(
            e.getMemoryNeeded(), e.getMemoryLimit(), e
         );
      }
   }

   public static class Builder extends AbstractStreamBuilder<XZCompressorInputStream, XZCompressorInputStream.Builder> {
      private int memoryLimitKiB = -1;
      private boolean decompressConcatenated;

      public XZCompressorInputStream get() throws IOException {
         return new XZCompressorInputStream(this);
      }

      public XZCompressorInputStream.Builder setDecompressConcatenated(boolean decompressConcatenated) {
         this.decompressConcatenated = decompressConcatenated;
         return this;
      }

      public XZCompressorInputStream.Builder setMemoryLimitKiB(int memoryLimitKiB) {
         this.memoryLimitKiB = memoryLimitKiB;
         return this;
      }
   }
}

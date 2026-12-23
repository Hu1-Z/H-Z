package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.lzma;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorOutputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.build.AbstractStreamBuilder;
import java.io.IOException;
import java.io.OutputStream;
import org.tukaani.xz.LZMA2Options;
import org.tukaani.xz.LZMAOutputStream;

public class LZMACompressorOutputStream extends CompressorOutputStream<LZMAOutputStream> {
   public static LZMACompressorOutputStream.Builder builder() {
      return new LZMACompressorOutputStream.Builder();
   }

   private LZMACompressorOutputStream(LZMACompressorOutputStream.Builder builder) throws IOException {
      super(new LZMAOutputStream(builder.getOutputStream(), builder.lzma2Options, -1L));
   }

   public LZMACompressorOutputStream(OutputStream outputStream) throws IOException {
      this(builder().setOutputStream(outputStream));
   }

   @Override
   public void finish() throws IOException {
      this.out().finish();
   }

   @Override
   public void flush() throws IOException {
   }

   @Override
   public void write(byte[] buf, int off, int len) throws IOException {
      this.out.write(buf, off, len);
   }

   public static class Builder extends AbstractStreamBuilder<LZMACompressorOutputStream, LZMACompressorOutputStream.Builder> {
      private LZMA2Options lzma2Options = new LZMA2Options();

      public LZMACompressorOutputStream get() throws IOException {
         return new LZMACompressorOutputStream(this);
      }

      public LZMACompressorOutputStream.Builder setLzma2Options(LZMA2Options lzma2Options) {
         this.lzma2Options = lzma2Options != null ? lzma2Options : new LZMA2Options();
         return this;
      }
   }
}

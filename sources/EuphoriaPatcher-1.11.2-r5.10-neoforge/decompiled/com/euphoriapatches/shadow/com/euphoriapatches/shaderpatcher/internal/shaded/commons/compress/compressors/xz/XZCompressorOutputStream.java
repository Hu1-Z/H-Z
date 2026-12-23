package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.xz;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorOutputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.build.AbstractStreamBuilder;
import java.io.IOException;
import java.io.OutputStream;
import org.tukaani.xz.LZMA2Options;
import org.tukaani.xz.XZOutputStream;

public class XZCompressorOutputStream extends CompressorOutputStream<XZOutputStream> {
   public static XZCompressorOutputStream.Builder builder() {
      return new XZCompressorOutputStream.Builder();
   }

   private XZCompressorOutputStream(XZCompressorOutputStream.Builder builder) throws IOException {
      super(new XZOutputStream(builder.getOutputStream(), builder.lzma2Options));
   }

   public XZCompressorOutputStream(OutputStream outputStream) throws IOException {
      this(builder().setOutputStream(outputStream));
   }

   @Deprecated
   public XZCompressorOutputStream(OutputStream outputStream, int preset) throws IOException {
      super(new XZOutputStream(outputStream, new LZMA2Options(preset)));
   }

   @Override
   public void finish() throws IOException {
      this.out().finish();
   }

   @Override
   public void write(byte[] buf, int off, int len) throws IOException {
      this.out.write(buf, off, len);
   }

   public static class Builder extends AbstractStreamBuilder<XZCompressorOutputStream, XZCompressorOutputStream.Builder> {
      private LZMA2Options lzma2Options = new LZMA2Options();

      public XZCompressorOutputStream get() throws IOException {
         return new XZCompressorOutputStream(this);
      }

      public XZCompressorOutputStream.Builder setLzma2Options(LZMA2Options lzma2Options) {
         this.lzma2Options = lzma2Options != null ? lzma2Options : new LZMA2Options();
         return this;
      }
   }
}

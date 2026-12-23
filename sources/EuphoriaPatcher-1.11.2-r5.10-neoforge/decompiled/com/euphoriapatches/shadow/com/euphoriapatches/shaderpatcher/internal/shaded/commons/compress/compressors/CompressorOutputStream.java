package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.CompressFilterOutputStream;
import java.io.OutputStream;

public abstract class CompressorOutputStream<T extends OutputStream> extends CompressFilterOutputStream<T> {
   public CompressorOutputStream() {
   }

   public CompressorOutputStream(T out) {
      super(out);
   }
}

package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.CompressException;

public class CompressorException extends CompressException {
   private static final long serialVersionUID = -2932901310255908814L;

   public CompressorException(String message) {
      super(message);
   }

   public CompressorException(String message, Throwable cause) {
      super(message, cause);
   }
}

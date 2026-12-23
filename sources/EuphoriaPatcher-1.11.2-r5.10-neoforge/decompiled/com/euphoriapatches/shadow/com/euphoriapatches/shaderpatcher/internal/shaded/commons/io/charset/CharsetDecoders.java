package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.charset;

import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;

public final class CharsetDecoders {
   public static CharsetDecoder toCharsetDecoder(CharsetDecoder charsetDecoder) {
      return charsetDecoder != null ? charsetDecoder : Charset.defaultCharset().newDecoder();
   }

   private CharsetDecoders() {
   }
}

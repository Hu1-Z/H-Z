package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.pack200;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

final class InMemoryCachingStreamBridge extends AbstractStreamBridge {
   InMemoryCachingStreamBridge() {
      super(new ByteArrayOutputStream());
   }

   @Override
   InputStream createInputStream() throws IOException {
      return new ByteArrayInputStream(((ByteArrayOutputStream)this.out).toByteArray());
   }
}

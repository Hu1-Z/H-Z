package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.pack200;

import java.io.IOException;

public enum Pack200Strategy {
   IN_MEMORY {
      @Override
      AbstractStreamBridge newStreamBridge() {
         return new InMemoryCachingStreamBridge();
      }
   },
   TEMP_FILE {
      @Override
      AbstractStreamBridge newStreamBridge() throws IOException {
         return new TempFileCachingStreamBridge();
      }
   };

   Pack200Strategy() {
   }

   abstract AbstractStreamBridge newStreamBridge() throws IOException;
}

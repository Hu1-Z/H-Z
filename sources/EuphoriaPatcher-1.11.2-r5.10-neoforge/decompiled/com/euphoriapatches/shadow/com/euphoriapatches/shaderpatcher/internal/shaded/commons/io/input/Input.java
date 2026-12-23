package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.input;

import java.io.IOException;

class Input {
   static void checkOpen(boolean isOpen) throws IOException {
      if (!isOpen) {
         throw new IOException("Closed");
      }
   }
}

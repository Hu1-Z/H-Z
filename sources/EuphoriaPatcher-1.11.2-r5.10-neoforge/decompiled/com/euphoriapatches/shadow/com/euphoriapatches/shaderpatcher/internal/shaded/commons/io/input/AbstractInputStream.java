package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.input;

import java.io.IOException;
import java.io.InputStream;

public abstract class AbstractInputStream extends InputStream {
   private boolean closed;

   void checkOpen() throws IOException {
      Input.checkOpen(!this.isClosed());
   }

   @Override
   public void close() throws IOException {
      super.close();
      this.closed = true;
   }

   public boolean isClosed() {
      return this.closed;
   }

   public void setClosed(boolean closed) {
      this.closed = closed;
   }
}

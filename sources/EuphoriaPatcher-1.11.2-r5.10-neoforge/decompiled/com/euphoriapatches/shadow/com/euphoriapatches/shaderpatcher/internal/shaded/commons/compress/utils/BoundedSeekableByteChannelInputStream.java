package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils;

import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;

public class BoundedSeekableByteChannelInputStream extends BoundedArchiveInputStream {
   private final SeekableByteChannel channel;

   public BoundedSeekableByteChannelInputStream(long start, long remaining, SeekableByteChannel channel) {
      super(start, remaining);
      this.channel = channel;
   }

   @Override
   protected int read(long pos, ByteBuffer buf) throws IOException {
      int read;
      synchronized (this.channel) {
         this.channel.position(pos);
         read = this.channel.read(buf);
      }

      ((Buffer)buf).flip();
      return read;
   }
}

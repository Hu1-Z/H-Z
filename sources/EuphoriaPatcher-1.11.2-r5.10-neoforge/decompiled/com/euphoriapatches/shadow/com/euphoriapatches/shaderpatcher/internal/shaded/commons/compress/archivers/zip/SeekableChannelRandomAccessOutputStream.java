package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;

final class SeekableChannelRandomAccessOutputStream extends RandomAccessOutputStream {
   private final SeekableByteChannel channel;

   SeekableChannelRandomAccessOutputStream(SeekableByteChannel channel) {
      this.channel = channel;
   }

   @Override
   public synchronized void close() throws IOException {
      this.channel.close();
   }

   @Override
   public synchronized long position() throws IOException {
      return this.channel.position();
   }

   @Override
   public synchronized void write(byte[] b, int off, int len) throws IOException {
      ZipIoUtil.writeAll(this.channel, ByteBuffer.wrap(b, off, len));
   }

   @Override
   public synchronized void writeAll(byte[] b, int off, int len, long position) throws IOException {
      long saved = this.channel.position();

      try {
         this.channel.position(position);
         ZipIoUtil.writeAll(this.channel, ByteBuffer.wrap(b, off, len));
      } finally {
         this.channel.position(saved);
      }
   }
}

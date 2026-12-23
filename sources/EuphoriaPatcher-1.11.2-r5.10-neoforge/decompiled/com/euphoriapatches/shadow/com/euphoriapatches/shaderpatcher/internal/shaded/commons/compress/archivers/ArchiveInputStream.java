package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.Charsets;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.function.IOConsumer;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.function.IOIterator;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.input.NullInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Iterator;
import java.util.Objects;

public abstract class ArchiveInputStream<E extends ArchiveEntry> extends FilterInputStream {
   private static final int BYTE_MASK = 255;
   private final byte[] single = new byte[1];
   private long bytesRead;
   private Charset charset;

   public ArchiveInputStream() {
      this(new NullInputStream(), Charset.defaultCharset());
   }

   private ArchiveInputStream(InputStream inputStream, Charset charset) {
      super(inputStream);
      this.charset = Charsets.toCharset(charset);
   }

   protected ArchiveInputStream(InputStream inputStream, String charsetName) {
      this(inputStream, Charsets.toCharset(charsetName));
   }

   public boolean canReadEntryData(ArchiveEntry archiveEntry) {
      return true;
   }

   protected void count(int read) {
      this.count((long)read);
   }

   protected void count(long read) {
      if (read != -1L) {
         this.bytesRead += read;
      }
   }

   public void forEach(IOConsumer<? super E> action) throws IOException {
      this.iterator().forEachRemaining(Objects.requireNonNull(action));
   }

   public long getBytesRead() {
      return this.bytesRead;
   }

   public Charset getCharset() {
      return this.charset;
   }

   @Deprecated
   public int getCount() {
      return (int)this.bytesRead;
   }

   public abstract E getNextEntry() throws IOException;

   public IOIterator<E> iterator() {
      return new ArchiveInputStream.ArchiveEntryIOIterator();
   }

   @Override
   public synchronized void mark(int readlimit) {
   }

   @Override
   public boolean markSupported() {
      return false;
   }

   protected void pushedBackBytes(long pushedBack) {
      this.bytesRead -= pushedBack;
   }

   @Override
   public int read() throws IOException {
      int num = this.read(this.single, 0, 1);
      return num == -1 ? -1 : this.single[0] & 0xFF;
   }

   @Override
   public synchronized void reset() throws IOException {
   }

   final class ArchiveEntryIOIterator implements IOIterator<E> {
      private ArchiveEntry next;

      @Override
      public boolean hasNext() throws IOException {
         if (this.next == null) {
            this.next = ArchiveInputStream.this.getNextEntry();
         }

         return this.next != null;
      }

      public synchronized E next() throws IOException {
         if (this.next != null) {
            E e = (E)this.next;
            this.next = null;
            return e;
         } else {
            return ArchiveInputStream.this.getNextEntry();
         }
      }

      @Override
      public Iterator<E> unwrap() {
         return null;
      }
   }
}

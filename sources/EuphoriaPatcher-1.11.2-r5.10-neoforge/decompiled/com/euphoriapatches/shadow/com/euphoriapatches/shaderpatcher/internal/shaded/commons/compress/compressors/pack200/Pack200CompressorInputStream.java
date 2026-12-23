package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.pack200;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.java.util.jar.Pack200;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.IOUtils;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.jar.JarOutputStream;

public class Pack200CompressorInputStream extends CompressorInputStream {
   private static final byte[] CAFE_DOOD = new byte[]{-54, -2, -48, 13};
   private static final int SIG_LENGTH = CAFE_DOOD.length;
   private final InputStream originalInputStream;
   private final AbstractStreamBridge abstractStreamBridge;

   public static boolean matches(byte[] signature, int length) {
      if (length < SIG_LENGTH) {
         return false;
      }

      for (int i = 0; i < SIG_LENGTH; i++) {
         if (signature[i] != CAFE_DOOD[i]) {
            return false;
         }
      }

      return true;
   }

   public Pack200CompressorInputStream(File file) throws IOException {
      this(file, Pack200Strategy.IN_MEMORY);
   }

   public Pack200CompressorInputStream(File file, Map<String, String> properties) throws IOException {
      this(file, Pack200Strategy.IN_MEMORY, properties);
   }

   public Pack200CompressorInputStream(File file, Pack200Strategy mode) throws IOException {
      this(null, file, mode, null);
   }

   public Pack200CompressorInputStream(File file, Pack200Strategy mode, Map<String, String> properties) throws IOException {
      this(null, file, mode, properties);
   }

   public Pack200CompressorInputStream(InputStream inputStream) throws IOException {
      this(inputStream, Pack200Strategy.IN_MEMORY);
   }

   private Pack200CompressorInputStream(InputStream inputStream, File file, Pack200Strategy mode, Map<String, String> properties) throws IOException {
      this.originalInputStream = inputStream;
      this.abstractStreamBridge = mode.newStreamBridge();
      JarOutputStream jarOut = new JarOutputStream(this.abstractStreamBridge);

      try {
         Pack200.Unpacker unpacker = Pack200.newUnpacker();
         if (properties != null) {
            unpacker.properties().putAll(properties);
         }

         if (file == null) {
            unpacker.unpack(inputStream, jarOut);
         } else {
            unpacker.unpack(file, jarOut);
         }
      } catch (Throwable var9) {
         try {
            jarOut.close();
         } catch (Throwable var8) {
            var9.addSuppressed(var8);
         }

         throw var9;
      }

      jarOut.close();
   }

   public Pack200CompressorInputStream(InputStream inputStream, Map<String, String> properties) throws IOException {
      this(inputStream, Pack200Strategy.IN_MEMORY, properties);
   }

   public Pack200CompressorInputStream(InputStream inputStream, Pack200Strategy mode) throws IOException {
      this(inputStream, null, mode, null);
   }

   public Pack200CompressorInputStream(InputStream inputStream, Pack200Strategy mode, Map<String, String> properties) throws IOException {
      this(inputStream, null, mode, properties);
   }

   @Override
   public int available() throws IOException {
      return this.getInputStream().available();
   }

   @Override
   public void close() throws IOException {
      try {
         this.abstractStreamBridge.stop();
      } finally {
         IOUtils.close(this.originalInputStream);
      }
   }

   private InputStream getInputStream() throws IOException {
      return this.abstractStreamBridge.getInputStream();
   }

   @Override
   public synchronized void mark(int limit) {
      try {
         this.getInputStream().mark(limit);
      } catch (IOException ex) {
         throw new UncheckedIOException(ex);
      }
   }

   @Override
   public boolean markSupported() {
      try {
         return this.getInputStream().markSupported();
      } catch (IOException ex) {
         return false;
      }
   }

   @Override
   public int read() throws IOException {
      return this.getInputStream().read();
   }

   @Override
   public int read(byte[] b) throws IOException {
      return this.getInputStream().read(b);
   }

   @Override
   public int read(byte[] b, int off, int count) throws IOException {
      return this.getInputStream().read(b, off, count);
   }

   @Override
   public synchronized void reset() throws IOException {
      this.getInputStream().reset();
   }

   @Override
   public long skip(long count) throws IOException {
      return IOUtils.skip(this.getInputStream(), count);
   }
}

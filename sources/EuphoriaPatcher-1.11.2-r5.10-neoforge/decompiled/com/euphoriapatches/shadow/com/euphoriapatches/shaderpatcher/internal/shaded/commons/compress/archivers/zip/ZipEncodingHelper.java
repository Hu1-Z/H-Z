package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.Charsets;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public abstract class ZipEncodingHelper {
   static final ZipEncoding ZIP_ENCODING_UTF_8 = getZipEncoding(StandardCharsets.UTF_8);

   public static ZipEncoding getZipEncoding(Charset charset) {
      return new NioZipEncoding(Charsets.toCharset(charset));
   }

   public static ZipEncoding getZipEncoding(String name) {
      return new NioZipEncoding(toSafeCharset(name));
   }

   static ByteBuffer growBufferBy(ByteBuffer buffer, int increment) {
      ((Buffer)buffer).limit(buffer.position());
      ((Buffer)buffer).rewind();
      ByteBuffer on = ByteBuffer.allocate(buffer.capacity() + increment);
      on.put(buffer);
      return on;
   }

   static boolean isUTF8(Charset charset) {
      return isUTF8Alias(Charsets.toCharset(charset).name());
   }

   private static boolean isUTF8Alias(String name) {
      return StandardCharsets.UTF_8.name().equalsIgnoreCase(name) || StandardCharsets.UTF_8.aliases().stream().anyMatch(name::equalsIgnoreCase);
   }

   private static Charset toSafeCharset(String name) {
      try {
         return Charsets.toCharset(name);
      } catch (IllegalArgumentException | NullPointerException ignored) {
         return Charset.defaultCharset();
      }
   }
}

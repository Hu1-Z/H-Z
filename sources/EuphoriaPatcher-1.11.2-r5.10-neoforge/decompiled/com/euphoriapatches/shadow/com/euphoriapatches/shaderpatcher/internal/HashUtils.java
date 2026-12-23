package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.BaseFingerprint;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class HashUtils {
   private static final char[] HEX = "0123456789abcdef".toCharArray();

   private HashUtils() {
   }

   public static MessageDigest sha256() {
      try {
         return MessageDigest.getInstance("SHA-256");
      } catch (NoSuchAlgorithmException e) {
         throw new IllegalStateException("SHA-256 is not available", e);
      }
   }

   public static String sha256Hex(byte[] bytes) {
      return hex(sha256().digest(bytes));
   }

   public static String sha256Hex(Path file) throws IOException {
      MessageDigest digest = sha256();
      byte[] buffer = new byte[65536];
      InputStream in = Files.newInputStream(file);

      int read;
      try {
         while ((read = in.read(buffer)) != -1) {
            digest.update(buffer, 0, read);
         }
      } catch (Throwable var7) {
         if (in != null) {
            try {
               in.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (in != null) {
         in.close();
      }

      return hex(digest.digest());
   }

   public static BaseFingerprint fingerprint(Path file) throws IOException {
      return BaseFingerprint.of(Files.size(file), sha256Hex(file));
   }

   public static BaseFingerprint fingerprint(byte[] bytes) {
      return BaseFingerprint.of(bytes.length, sha256Hex(bytes));
   }

   public static String hex(byte[] bytes) {
      char[] out = new char[bytes.length * 2];

      for (int i = 0; i < bytes.length; i++) {
         int v = bytes[i] & 255;
         out[i * 2] = HEX[v >>> 4];
         out[i * 2 + 1] = HEX[v & 15];
      }

      return new String(out);
   }
}

package dev.kostromdan.mods.crash_assistant.common_config.mod_list;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ModFingerprinter {
   private static final int BUFFER_SIZE = 65536;

   public static ModFingerprinter.IdentificationResult identify(Path path) throws IOException {
      int normalizedLength = 0;

      try (InputStream stream = new BufferedInputStream(Files.newInputStream(path), 65536)) {
         byte[] buffer = new byte[65536];

         int read;
         while ((read = stream.read(buffer)) != -1) {
            for (int i = 0; i < read; i++) {
               if (!isWhitespace(buffer[i])) {
                  normalizedLength++;
               }
            }
         }
      }

      MessageDigest sha1Digest;
      try {
         sha1Digest = MessageDigest.getInstance("SHA-1");
      } catch (NoSuchAlgorithmException e) {
         throw new RuntimeException("SHA-1 algorithm not found in JVM", e);
      }

      long murmurValue = computeMurmur2AndSha1Streamed(path, normalizedLength, sha1Digest);
      String sha1Hex = bytesToHex(sha1Digest.digest());
      return new ModFingerprinter.IdentificationResult(murmurValue, sha1Hex);
   }

   private static boolean isWhitespace(byte b) {
      return b == 9 || b == 10 || b == 13 || b == 32;
   }

   private static String bytesToHex(byte[] hash) {
      StringBuilder hexString = new StringBuilder(2 * hash.length);

      for (byte b : hash) {
         String hex = Integer.toHexString(255 & b);
         if (hex.length() == 1) {
            hexString.append('0');
         }

         hexString.append(hex);
      }

      return hexString.toString();
   }

   private static long computeMurmur2AndSha1Streamed(Path path, int length, MessageDigest sha1Digest) throws IOException {
      int m = 1540483477;
      int r = 24;
      int seed = 1;
      int h = seed ^ length;

      try (InputStream stream = new BufferedInputStream(Files.newInputStream(path), 65536)) {
         byte[] buffer = new byte[65536];
         byte[] chunkBuffer = new byte[4];
         int chunkIndex = 0;

         int read;
         while ((read = stream.read(buffer)) != -1) {
            sha1Digest.update(buffer, 0, read);

            for (int i = 0; i < read; i++) {
               byte b = buffer[i];
               if (!isWhitespace(b)) {
                  chunkBuffer[chunkIndex++] = b;
                  if (chunkIndex == 4) {
                     int k = chunkBuffer[0] & 255 | (chunkBuffer[1] & 255) << 8 | (chunkBuffer[2] & 255) << 16 | (chunkBuffer[3] & 255) << 24;
                     k *= 1540483477;
                     k ^= k >>> 24;
                     k *= 1540483477;
                     h *= 1540483477;
                     h ^= k;
                     chunkIndex = 0;
                  }
               }
            }
         }

         if (chunkIndex > 0) {
            switch (chunkIndex) {
               case 3:
                  h ^= (chunkBuffer[2] & 255) << 16;
               case 2:
                  h ^= (chunkBuffer[1] & 255) << 8;
               case 1:
                  h ^= chunkBuffer[0] & 255;
                  h *= 1540483477;
            }
         }
      }

      h ^= h >>> 13;
      h *= 1540483477;
      h ^= h >>> 15;
      return h & 4294967295L;
   }

   public static class IdentificationResult {
      private final long curseForgeHash;
      private final String modrinthHash;

      public IdentificationResult(long curseForgeHash, String modrinthHash) {
         this.curseForgeHash = curseForgeHash;
         this.modrinthHash = modrinthHash;
      }

      public long getCurseForgeHash() {
         return this.curseForgeHash;
      }

      public String getModrinthHash() {
         return this.modrinthHash;
      }

      @Override
      public String toString() {
         return String.format("Result[CF=%d, MR=%s]", this.curseForgeHash, this.modrinthHash);
      }
   }
}

package com.tacz.guns.resource.network;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class GunPackSync {
   public static final int CHUNK_SIZE = 262144;
   public static final int MAX_SYNC_SIZE = 67108864;

   private GunPackSync() {
   }

   public static List<GunPackSync.Part> compressAndSplit(byte[] uncompressed) throws IOException {
      checkSize(uncompressed.length);
      ByteArrayOutputStream output = new ByteArrayOutputStream();

      try (GZIPOutputStream gzip = new GZIPOutputStream(output)) {
         gzip.write(uncompressed);
      }

      byte[] compressed = output.toByteArray();
      checkSize(compressed.length);
      UUID transferId = UUID.randomUUID();
      ArrayList parts = new ArrayList();

      for (int offset = 0; offset < compressed.length; offset += 262144) {
         parts.add(
            new GunPackSync.Part(
               transferId,
               offset / 262144,
               compressed.length,
               uncompressed.length,
               Arrays.copyOfRange(compressed, offset, Math.min(offset + 262144, compressed.length))
            )
         );
      }

      return List.copyOf(parts);
   }

   private static byte[] decompress(byte[] compressed, int uncompressedSize) throws IOException {
      try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
         byte[] uncompressed = gzip.readNBytes(uncompressedSize + 1);
         if (uncompressed.length != uncompressedSize) {
            throw new IOException("Gun pack sync decompressed size does not match " + uncompressedSize);
         } else {
            return uncompressed;
         }
      }
   }

   private static void checkSize(int size) {
      if (size <= 0 || size > 67108864) {
         throw new IllegalArgumentException("Gun pack sync size must be between 1 and 67108864 bytes: " + size);
      }
   }

   public record Part(UUID transferId, int index, int compressedSize, int uncompressedSize, byte[] data) {
      public Part {
         Objects.requireNonNull(transferId);
         Objects.requireNonNull(data);
         GunPackSync.checkSize(compressedSize);
         GunPackSync.checkSize(uncompressedSize);
         int partCount = (compressedSize + 262144 - 1) / 262144;
         if (index >= 0 && index < partCount) {
            int expectedSize = Math.min(262144, compressedSize - index * 262144);
            if (data.length != expectedSize) {
               throw new IllegalArgumentException("Invalid gun pack sync part size: " + data.length);
            }
         } else {
            throw new IllegalArgumentException("Invalid gun pack sync part index: " + index);
         }
      }
   }

   public static final class Receiver {
      private UUID transferId;
      private byte[] compressed;
      private int uncompressedSize;
      private int nextIndex;

      public byte[] accept(GunPackSync.Part part) throws IOException {
         if (part.index() == 0) {
            this.clear();
            this.transferId = part.transferId();
            this.compressed = new byte[part.compressedSize()];
            this.uncompressedSize = part.uncompressedSize();
         }

         if (part.transferId().equals(this.transferId)
            && part.index() == this.nextIndex
            && this.compressed.length == part.compressedSize()
            && this.uncompressedSize == part.uncompressedSize()) {
            int offset = part.index() * 262144;
            System.arraycopy(part.data(), 0, this.compressed, offset, part.data().length);
            this.nextIndex++;
            if (offset + part.data().length < this.compressed.length) {
               return null;
            }

            byte[] complete = this.compressed;
            int completeSize = this.uncompressedSize;
            this.clear();
            return GunPackSync.decompress(complete, completeSize);
         } else {
            this.clear();
            throw new IllegalArgumentException("Inconsistent or out-of-order gun pack sync part");
         }
      }

      public void clear() {
         this.transferId = null;
         this.compressed = null;
         this.uncompressedSize = 0;
         this.nextIndex = 0;
      }
   }
}

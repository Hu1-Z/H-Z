package com.euphoriapatches.euphoria_patcher.features.steganography;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public class SteganographyCodec {
   private static final byte[] MAGIC = new byte[]{69, 85, 80, 72};
   private static final int HEADER_SIZE_BYTES = 12;
   private static final int HEADER_SIZE_BITS = 96;
   private static final int EUPHORIA_FLAG_BIT_INDEX = 96;
   private static final int TEXT_START_BIT = 97;
   public static final int BITS_PER_PIXEL = 1;

   private SteganographyCodec() {
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[SteganographyCodec] " + message);
   }

   public static boolean hasCapacity(int width, int height, String text) {
      if (text == null || text.isEmpty()) {
         debugLog("hasCapacity() called with empty text");
         return false;
      }

      if (width > 0 && height > 0) {
         long capacityBits = (long)width * height * 1L;
         long neededBits = requiredChannelBits(text);
         boolean fits = neededBits <= capacityBits;
         if (!fits) {
            debugLog(
               "Capacity check failed: need "
                  + neededBits
                  + " bits ("
                  + neededBits / 8L
                  + " bytes incl. header), image provides "
                  + capacityBits
                  + " bits ("
                  + width
                  + "x"
                  + height
                  + " @ "
                  + 1
                  + " bits/pixel)"
            );
         } else {
            debugLog("Capacity check passed: need " + neededBits + " bits, image provides " + capacityBits + " bits");
         }

         return fits;
      } else {
         debugLog("hasCapacity() called with non-positive dimensions: " + width + "x" + height);
         return false;
      }
   }

   public static long requiredChannelBits(String text) {
      if (text == null) {
         return 0L;
      }

      byte[] compressedBytes = compress(text.getBytes(StandardCharsets.UTF_8));
      return 97L + compressedBytes.length * 8L;
   }

   public static boolean encode(byte[] channelData, String text, boolean isEuphoriaShader) {
      if (channelData == null) {
         debugLog("encode() called with null channel data, aborting");
         return false;
      }

      if (text != null && !text.isEmpty()) {
         byte[] rawTextBytes = text.getBytes(StandardCharsets.UTF_8);
         byte[] compressedBytes = compress(rawTextBytes);
         byte[] header = buildHeader(compressedBytes);
         long totalBits = 97L + compressedBytes.length * 8L;
         if (totalBits > channelData.length) {
            debugLog(
               "Payload too large for available capacity: need "
                  + totalBits
                  + " bits ("
                  + header.length
                  + " byte header + 1 flag bit + "
                  + compressedBytes.length
                  + " compressed bytes), have "
                  + channelData.length
                  + " channel bytes - skipping encode"
            );
            return false;
         } else {
            int bitIndex = writeBitsFromBytes(channelData, 0, header);
            channelData[bitIndex] = (byte)(channelData[bitIndex] & 254 | (isEuphoriaShader ? 1 : 0));
            writeBitsFromBytes(channelData, ++bitIndex, compressedBytes);
            debugLog(
               "Encoded payload: "
                  + rawTextBytes.length
                  + " raw text bytes -> "
                  + compressedBytes.length
                  + " compressed bytes ("
                  + header.length
                  + " byte header + 1 EP flag bit + compressed text with "
                  + String.format("%.1f", (1.0 - (double)compressedBytes.length / rawTextBytes.length) * 100.0)
                  + "% space saved), isEuphoriaShader="
                  + isEuphoriaShader
                  + ", used "
                  + totalBits
                  + "/"
                  + channelData.length
                  + " available channel bits ("
                  + String.format("%.1f", totalBits * 100.0 / channelData.length)
                  + "%)"
            );
            return true;
         }
      } else {
         debugLog("encode() called with empty text, nothing to embed");
         return false;
      }
   }

   private static int writeBitsFromBytes(byte[] channelData, int startBit, byte[] sourceBytes) {
      int bitIndex = startBit;

      for (byte sourceByte : sourceBytes) {
         for (int bit = 7; bit >= 0; bit--) {
            int value = sourceByte >> bit & 1;
            channelData[bitIndex] = (byte)(channelData[bitIndex] & 254 | value);
            bitIndex++;
         }
      }

      return bitIndex;
   }

   public static String decode(byte[] channelData) {
      if (channelData == null) {
         debugLog("decode() called with null channel data, aborting");
         return null;
      }

      if (channelData.length < 97) {
         debugLog("Not enough channel data for a header: have " + channelData.length + " bits, need " + 97);
         return null;
      }

      try {
         byte[] header = extractBytes(channelData, 0, 12);

         for (int i = 0; i < MAGIC.length; i++) {
            if (header[i] != MAGIC[i]) {
               debugLog("Magic header mismatch at byte " + i + " - not a steganography-tagged image");
               return null;
            }
         }

         int expectedCrc = readInt(header, 4);
         int length = readInt(header, 8);
         boolean isEuphoriaShader = (channelData[96] & 1) != 0;
         if (length <= 0) {
            debugLog("Decoded payload length is non-positive (" + length + "), rejecting");
            return null;
         }

         long totalBits = 97L + length * 8L;
         if (totalBits > channelData.length) {
            debugLog(
               "Decoded payload length ("
                  + length
                  + " bytes) exceeds available channel data ("
                  + channelData.length
                  + " bits available, "
                  + totalBits
                  + " needed) - truncated or corrupt, rejecting"
            );
            return null;
         }

         byte[] compressedBytes = extractBytes(channelData, 97, length);
         CRC32 crc32 = new CRC32();
         crc32.update(compressedBytes, 0, compressedBytes.length);
         int actualCrc = (int)crc32.getValue();
         String magicText = new String(header, 0, MAGIC.length, StandardCharsets.US_ASCII);
         debugLog(
            "Header: First bits are: "
               + magicText
               + " - CRC32 Checksum: expected: "
               + Integer.toHexString(expectedCrc)
               + ", image: "
               + Integer.toHexString(actualCrc)
               + " - Is Euphoria Patches Settings: "
               + isEuphoriaShader
               + " - Compressed Data Size: "
               + length
               + " Bytes ("
               + String.format("%.1f", length / 1024.0)
               + " kB) - Total Bits: "
               + totalBits
               + "/"
               + channelData.length
               + " ("
               + String.format("%.1f", totalBits * 100.0 / channelData.length)
               + "%)"
         );
         if (actualCrc != expectedCrc) {
            debugLog("CRC32 checksum mismatch - corrupt payload, rejecting");
            return null;
         }

         byte[] rawTextBytes;
         try {
            rawTextBytes = decompress(compressedBytes);
         } catch (DataFormatException e) {
            debugLog("Failed to decompress payload - corrupt data, rejecting: " + e.getMessage());
            return null;
         }

         String text = new String(rawTextBytes, StandardCharsets.UTF_8);
         debugLog("Decoded payload successfully: " + length + " compressed bytes -> " + rawTextBytes.length + " text bytes");
         return text;
      } catch (Exception e) {
         debugLog("Unexpected error while decoding, treating as no payload: " + e);
         return null;
      }
   }

   private static byte[] buildHeader(byte[] compressedBytes) {
      CRC32 crc32 = new CRC32();
      crc32.update(compressedBytes, 0, compressedBytes.length);
      int crc = (int)crc32.getValue();
      byte[] header = new byte[12];
      System.arraycopy(MAGIC, 0, header, 0, MAGIC.length);
      writeInt(header, 4, crc);
      writeInt(header, 8, compressedBytes.length);
      return header;
   }

   private static byte[] compress(byte[] input) {
      Deflater deflater = new Deflater(9, true);

      try {
         deflater.setInput(input);
         deflater.finish();
         ByteArrayOutputStream output = new ByteArrayOutputStream(Math.max(32, input.length / 2));
         byte[] buffer = new byte[1024];

         while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            output.write(buffer, 0, count);
         }

         return output.toByteArray();
      } finally {
         deflater.end();
      }
   }

   private static byte[] decompress(byte[] input) throws DataFormatException {
      Inflater inflater = new Inflater(true);

      try {
         inflater.setInput(input);
         ByteArrayOutputStream output = new ByteArrayOutputStream(Math.max(32, input.length * 2));
         byte[] buffer = new byte[1024];

         while (!inflater.finished()) {
            int count = inflater.inflate(buffer);
            if (count == 0) {
               if (inflater.needsInput() || inflater.needsDictionary()) {
                  throw new DataFormatException("Truncated or corrupt compressed data");
               }
               break;
            }

            output.write(buffer, 0, count);
         }

         return output.toByteArray();
      } finally {
         inflater.end();
      }
   }

   private static byte[] extractBytes(byte[] channelData, int startBit, int byteCount) {
      byte[] result = new byte[byteCount];

      for (int i = 0; i < byteCount; i++) {
         int value = 0;

         for (int bit = 0; bit < 8; bit++) {
            value = value << 1 | channelData[startBit + i * 8 + bit] & 1;
         }

         result[i] = (byte)value;
      }

      return result;
   }

   private static void writeInt(byte[] target, int offset, int value) {
      target[offset] = (byte)(value >>> 24);
      target[offset + 1] = (byte)(value >>> 16);
      target[offset + 2] = (byte)(value >>> 8);
      target[offset + 3] = (byte)value;
   }

   private static int readInt(byte[] source, int offset) {
      return (source[offset] & 0xFF) << 24 | (source[offset + 1] & 0xFF) << 16 | (source[offset + 2] & 0xFF) << 8 | source[offset + 3] & 0xFF;
   }
}

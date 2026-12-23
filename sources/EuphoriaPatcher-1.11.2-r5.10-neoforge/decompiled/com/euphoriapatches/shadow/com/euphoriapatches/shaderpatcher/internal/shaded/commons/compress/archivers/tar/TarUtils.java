package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.tar;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip.ZipEncoding;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip.ZipEncodingHelper;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.ParsingUtils;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.output.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TarUtils {
   private static final BigInteger NEG_1_BIG_INT = BigInteger.valueOf(-1L);
   private static final int BYTE_MASK = 255;
   static final ZipEncoding DEFAULT_ENCODING = ZipEncodingHelper.getZipEncoding(Charset.defaultCharset());
   static final ZipEncoding FALLBACK_ENCODING = new ZipEncoding() {
      @Override
      public boolean canEncode(String name) {
         return true;
      }

      @Override
      public String decode(byte[] buffer) {
         int length = buffer.length;
         StringBuilder result = new StringBuilder(length);

         for (byte b : buffer) {
            if (b == 0) {
               break;
            }

            result.append((char)(b & 0xFF));
         }

         return result.toString();
      }

      @Override
      public ByteBuffer encode(String name) {
         return ByteBuffer.wrap(name.getBytes(StandardCharsets.US_ASCII));
      }
   };

   public static long computeCheckSum(byte[] buf) {
      long sum = 0L;

      for (byte element : buf) {
         sum += 0xFF & element;
      }

      return sum;
   }

   private static String exceptionMessage(byte[] buffer, int offset, int length, int current, byte currentByte) {
      String string = new String(buffer, offset, length, Charset.defaultCharset());
      string = string.replace("\u0000", "{NUL}");
      return "Invalid byte " + currentByte + " at offset " + (current - offset) + " in '" + string + "' len=" + length;
   }

   private static void formatBigIntegerBinary(long value, byte[] buf, int offset, int length, boolean negative) {
      BigInteger val = BigInteger.valueOf(value);
      byte[] b = val.toByteArray();
      int len = b.length;
      if (len > length - 1) {
         throw new IllegalArgumentException("Value " + value + " is too large for " + length + " byte field.");
      }

      int off = offset + length - len;
      System.arraycopy(b, 0, buf, off, len);
      Arrays.fill(buf, offset + 1, off, (byte)(negative ? 255 : 0));
   }

   public static int formatCheckSumOctalBytes(long value, byte[] buf, int offset, int length) {
      int idx = length - 2;
      formatUnsignedOctalString(value, buf, offset, idx);
      buf[offset + idx++] = 0;
      buf[offset + idx] = 32;
      return offset + length;
   }

   private static void formatLongBinary(long value, byte[] buf, int offset, int length, boolean negative) {
      int bits = (length - 1) * 8;
      long max = 1L << bits;
      long val = Math.abs(value);
      if (val >= 0L && val < max) {
         if (negative) {
            val ^= max - 1L;
            val = ++val | 255L << bits;
         }

         for (int i = offset + length - 1; i >= offset; i--) {
            buf[i] = (byte)val;
            val >>= 8;
         }
      } else {
         throw new IllegalArgumentException("Value " + value + " is too large for " + length + " byte field.");
      }
   }

   public static int formatLongOctalBytes(long value, byte[] buf, int offset, int length) {
      int idx = length - 1;
      formatUnsignedOctalString(value, buf, offset, idx);
      buf[offset + idx] = 32;
      return offset + length;
   }

   public static int formatLongOctalOrBinaryBytes(long value, byte[] buf, int offset, int length) {
      long maxAsOctalChar = length == 8 ? 2097151L : 8589934591L;
      boolean negative = value < 0L;
      if (!negative && value <= maxAsOctalChar) {
         return formatLongOctalBytes(value, buf, offset, length);
      }

      if (length < 9) {
         formatLongBinary(value, buf, offset, length, negative);
      } else {
         formatBigIntegerBinary(value, buf, offset, length, negative);
      }

      buf[offset] = (byte)(negative ? 255 : 128);
      return offset + length;
   }

   public static int formatNameBytes(String name, byte[] buf, int offset, int length) {
      try {
         return formatNameBytes(name, buf, offset, length, DEFAULT_ENCODING);
      } catch (IOException ex) {
         try {
            return formatNameBytes(name, buf, offset, length, FALLBACK_ENCODING);
         } catch (IOException ex2) {
            throw new UncheckedIOException(ex2);
         }
      }
   }

   public static int formatNameBytes(String name, byte[] buf, int offset, int length, ZipEncoding encoding) throws IOException {
      int len = name.length();
      ByteBuffer b = encoding.encode(name);

      while (b.limit() > length && len > 0) {
         b = encoding.encode(name.substring(0, --len));
      }

      int limit = b.limit() - b.position();
      System.arraycopy(b.array(), b.arrayOffset(), buf, offset, limit);
      Arrays.fill(buf, offset + limit, offset + length, (byte)0);
      return offset + length;
   }

   public static int formatOctalBytes(long value, byte[] buf, int offset, int length) {
      int idx = length - 2;
      formatUnsignedOctalString(value, buf, offset, idx);
      buf[offset + idx++] = 32;
      buf[offset + idx] = 0;
      return offset + length;
   }

   public static void formatUnsignedOctalString(long value, byte[] buffer, int offset, int length) {
      int remaining = length;
      remaining--;
      if (value == 0L) {
         buffer[offset + remaining--] = 48;
      } else {
         long val;
         for (val = value; remaining >= 0 && val != 0L; remaining--) {
            buffer[offset + remaining] = (byte)(48 + (byte)(val & 7L));
            val >>>= 3;
         }

         if (val != 0L) {
            throw new IllegalArgumentException(value + "=" + Long.toOctalString(value) + " will not fit in octal number buffer of length " + length);
         }
      }

      while (remaining >= 0) {
         buffer[offset + remaining] = 48;
         remaining--;
      }

      Arrays.fill(buffer, offset, offset + remaining + 1, (byte)48);
   }

   private static long parseBinaryBigInteger(byte[] buffer, int offset, int length, boolean negative) {
      byte[] remainder = new byte[length - 1];
      System.arraycopy(buffer, offset + 1, remainder, 0, length - 1);
      BigInteger val = new BigInteger(remainder);
      if (negative) {
         val = val.add(NEG_1_BIG_INT).not();
      }

      if (val.bitLength() > 63) {
         throw new IllegalArgumentException("At offset " + offset + ", " + length + " byte binary number exceeds maximum signed long value");
      } else {
         return negative ? -val.longValue() : val.longValue();
      }
   }

   private static long parseBinaryLong(byte[] buffer, int offset, int length, boolean negative) {
      if (length >= 9) {
         throw new IllegalArgumentException("At offset " + offset + ", " + length + " byte binary number exceeds maximum signed long value");
      }

      long val = 0L;

      for (int i = 1; i < length; i++) {
         val = (val << 8) + (buffer[offset + i] & 0xFF);
      }

      if (negative) {
         val = --val ^ (long)Math.pow(2.0, (length - 1) * 8.0) - 1L;
      }

      return negative ? -val : val;
   }

   public static boolean parseBoolean(byte[] buffer, int offset) {
      return buffer[offset] == 1;
   }

   protected static List<TarArchiveStructSparse> parseFromPAX01SparseHeaders(String sparseMap) throws IOException {
      List<TarArchiveStructSparse> sparseHeaders = new ArrayList<>();
      String[] sparseHeaderStrings = sparseMap.split(",");
      if (sparseHeaderStrings.length % 2 == 1) {
         throw new IOException("Corrupted TAR archive. Bad format in GNU.sparse.map PAX Header");
      }

      for (int i = 0; i < sparseHeaderStrings.length; i += 2) {
         long sparseOffset = ParsingUtils.parseLongValue(sparseHeaderStrings[i]);
         if (sparseOffset < 0L) {
            throw new IOException("Corrupted TAR archive. Sparse struct offset contains negative value");
         }

         long sparseNumbytes = ParsingUtils.parseLongValue(sparseHeaderStrings[i + 1]);
         if (sparseNumbytes < 0L) {
            throw new IOException("Corrupted TAR archive. Sparse struct numbytes contains negative value");
         }

         sparseHeaders.add(new TarArchiveStructSparse(sparseOffset, sparseNumbytes));
      }

      return Collections.unmodifiableList(sparseHeaders);
   }

   public static String parseName(byte[] buffer, int offset, int length) {
      try {
         return parseName(buffer, offset, length, DEFAULT_ENCODING);
      } catch (IOException ex) {
         try {
            return parseName(buffer, offset, length, FALLBACK_ENCODING);
         } catch (IOException ex2) {
            throw new UncheckedIOException(ex2);
         }
      }
   }

   public static String parseName(byte[] buffer, int offset, int length, ZipEncoding encoding) throws IOException {
      int len = 0;

      for (int i = offset; len < length && buffer[i] != 0; i++) {
         len++;
      }

      if (len > 0) {
         byte[] b = new byte[len];
         System.arraycopy(buffer, offset, b, 0, len);
         return encoding.decode(b);
      } else {
         return "";
      }
   }

   public static long parseOctal(byte[] buffer, int offset, int length) {
      long result = 0L;
      int end = offset + length;
      int start = offset;
      if (length < 2) {
         throw new IllegalArgumentException("Length " + length + " must be at least 2");
      }

      if (buffer[start] == 0) {
         return 0L;
      }

      while (start < end && buffer[start] == 32) {
         start++;
      }

      for (byte trailer = buffer[end - 1]; start < end && (trailer == 0 || trailer == 32); trailer = buffer[end - 1]) {
         end--;
      }

      while (start < end) {
         byte currentByte = buffer[start];
         if (currentByte < 48 || currentByte > 55) {
            throw new IllegalArgumentException(exceptionMessage(buffer, offset, length, start, currentByte));
         }

         result = (result << 3) + (currentByte - 48);
         start++;
      }

      return result;
   }

   public static long parseOctalOrBinary(byte[] buffer, int offset, int length) {
      if ((buffer[offset] & 128) == 0) {
         return parseOctal(buffer, offset, length);
      }

      boolean negative = buffer[offset] == -1;
      return length < 9 ? parseBinaryLong(buffer, offset, length, negative) : parseBinaryBigInteger(buffer, offset, length, negative);
   }

   @Deprecated
   protected static List<TarArchiveStructSparse> parsePAX01SparseHeaders(String sparseMap) {
      try {
         return parseFromPAX01SparseHeaders(sparseMap);
      } catch (IOException ex) {
         throw new UncheckedIOException(ex.getMessage(), ex);
      }
   }

   protected static List<TarArchiveStructSparse> parsePAX1XSparseHeaders(InputStream inputStream, int recordSize) throws IOException {
      List<TarArchiveStructSparse> sparseHeaders = new ArrayList<>();
      long bytesRead = 0L;
      long[] readResult = readLineOfNumberForPax1x(inputStream);
      long sparseHeadersCount = readResult[0];
      if (sparseHeadersCount < 0L) {
         throw new IOException("Corrupted TAR archive. Negative value in sparse headers block");
      }

      bytesRead += readResult[1];

      while (sparseHeadersCount-- > 0L) {
         readResult = readLineOfNumberForPax1x(inputStream);
         long sparseOffset = readResult[0];
         if (sparseOffset < 0L) {
            throw new IOException("Corrupted TAR archive. Sparse header block offset contains negative value");
         }

         bytesRead += readResult[1];
         readResult = readLineOfNumberForPax1x(inputStream);
         long sparseNumbytes = readResult[0];
         if (sparseNumbytes < 0L) {
            throw new IOException("Corrupted TAR archive. Sparse header block numbytes contains negative value");
         }

         bytesRead += readResult[1];
         sparseHeaders.add(new TarArchiveStructSparse(sparseOffset, sparseNumbytes));
      }

      long bytesToSkip = recordSize - bytesRead % recordSize;
      IOUtils.skip(inputStream, bytesToSkip);
      return sparseHeaders;
   }

   @Deprecated
   protected static Map<String, String> parsePaxHeaders(
      InputStream inputStream, List<TarArchiveStructSparse> sparseHeaders, Map<String, String> globalPaxHeaders
   ) throws IOException {
      return parsePaxHeaders(inputStream, sparseHeaders, globalPaxHeaders, -1L);
   }

   protected static Map<String, String> parsePaxHeaders(
      InputStream inputStream, List<TarArchiveStructSparse> sparseHeaders, Map<String, String> globalPaxHeaders, long headerSize
   ) throws IOException {
      Map<String, String> headers = new HashMap<>(globalPaxHeaders);
      Long offset = null;
      int totalRead = 0;

      while (true) {
         int len = 0;
         int read = 0;

         while (true) {
            int ch;
            if ((ch = inputStream.read()) != -1) {
               read++;
               totalRead++;
               if (ch != 10) {
                  if (ch != 32) {
                     if (ch < 48 || ch > 57) {
                        throw new IOException("Failed to read Paxheader. Encountered a non-number while reading length");
                     }

                     len *= 10;
                     len += ch - 48;
                     continue;
                  }

                  ByteArrayOutputStream coll = new ByteArrayOutputStream();

                  while ((ch = inputStream.read()) != -1) {
                     read++;
                     totalRead++;
                     if (totalRead < 0 || headerSize >= 0L && totalRead >= headerSize) {
                        break;
                     }

                     if (ch == 61) {
                        String keyword = coll.toString(StandardCharsets.UTF_8);
                        int restLen = len - read;
                        if (restLen <= 1) {
                           headers.remove(keyword);
                        } else {
                           if (headerSize >= 0L && restLen > headerSize - totalRead) {
                              throw new IOException("Paxheader value size " + restLen + " exceeds size of header record");
                           }

                           byte[] rest = IOUtils.readRange(inputStream, restLen);
                           int got = rest.length;
                           if (got != restLen) {
                              throw new IOException("Failed to read Paxheader. Expected " + restLen + " bytes, read " + got);
                           }

                           totalRead += restLen;
                           if (rest[restLen - 1] != 10) {
                              throw new IOException("Failed to read Paxheader.Value should end with a newline");
                           }

                           String value = new String(rest, 0, restLen - 1, StandardCharsets.UTF_8);
                           headers.put(keyword, value);
                           if (keyword.equals("GNU.sparse.offset")) {
                              if (offset != null) {
                                 sparseHeaders.add(new TarArchiveStructSparse(offset, 0L));
                              }

                              try {
                                 offset = Long.valueOf(value);
                              } catch (NumberFormatException ex) {
                                 throw new IOException("Failed to read Paxheader.GNU.sparse.offset contains a non-numeric value");
                              }

                              if (offset < 0L) {
                                 throw new IOException("Failed to read Paxheader.GNU.sparse.offset contains negative value");
                              }
                           }

                           if (keyword.equals("GNU.sparse.numbytes")) {
                              if (offset == null) {
                                 throw new IOException("Failed to read Paxheader.GNU.sparse.offset is expected before GNU.sparse.numbytes shows up.");
                              }

                              long numbytes = ParsingUtils.parseLongValue(value);
                              if (numbytes < 0L) {
                                 throw new IOException("Failed to read Paxheader.GNU.sparse.numbytes contains negative value");
                              }

                              sparseHeaders.add(new TarArchiveStructSparse(offset, numbytes));
                              offset = null;
                           }
                        }
                        break;
                     }

                     coll.write((byte)ch);
                  }
               }
            }

            if (ch == -1) {
               if (offset != null) {
                  sparseHeaders.add(new TarArchiveStructSparse(offset, 0L));
               }

               return headers;
            }
            break;
         }
      }
   }

   public static TarArchiveStructSparse parseSparse(byte[] buffer, int offset) {
      long sparseOffset = parseOctalOrBinary(buffer, offset, 12);
      long sparseNumbytes = parseOctalOrBinary(buffer, offset + 12, 12);
      return new TarArchiveStructSparse(sparseOffset, sparseNumbytes);
   }

   private static long[] readLineOfNumberForPax1x(InputStream inputStream) throws IOException {
      long result = 0L;
      long bytesRead = 0L;

      int number;
      while ((number = inputStream.read()) != 10) {
         bytesRead++;
         if (number == -1) {
            throw new IOException("Unexpected EOF when reading parse information of 1.X PAX format");
         }

         if (number < 48 || number > 57) {
            throw new IOException("Corrupted TAR archive. Non-numeric value in sparse headers block");
         }

         result = result * 10L + (number - 48);
      }

      return new long[]{result, ++bytesRead};
   }

   static List<TarArchiveStructSparse> readSparseStructs(byte[] buffer, int offset, int entries) throws IOException {
      List<TarArchiveStructSparse> sparseHeaders = new ArrayList<>();

      for (int i = 0; i < entries; i++) {
         try {
            TarArchiveStructSparse sparseHeader = parseSparse(buffer, offset + i * 24);
            if (sparseHeader.getOffset() < 0L) {
               throw new IOException("Corrupted TAR archive, sparse entry with negative offset");
            }

            if (sparseHeader.getNumbytes() < 0L) {
               throw new IOException("Corrupted TAR archive, sparse entry with negative numbytes");
            }

            sparseHeaders.add(sparseHeader);
         } catch (IllegalArgumentException ex) {
            throw new IOException("Corrupted TAR archive, sparse entry is invalid", ex);
         }
      }

      return Collections.unmodifiableList(sparseHeaders);
   }

   public static boolean verifyCheckSum(byte[] header) {
      long storedSum = parseOctal(header, 148, 8);
      long unsignedSum = 0L;
      long signedSum = 0L;

      for (int i = 0; i < header.length; i++) {
         byte b = header[i];
         if (148 <= i && i < 156) {
            b = 32;
         }

         unsignedSum += 0xFF & b;
         signedSum += b;
      }

      return storedSum == unsignedSum || storedSum == signedSum;
   }

   private TarUtils() {
   }
}

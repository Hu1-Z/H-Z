package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.lzw;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.MemoryLimitException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.BitInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.InputStreamStatistics;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteOrder;

public abstract class LZWInputStream extends CompressorInputStream implements InputStreamStatistics {
   private static final int MAX_CODE_SIZE = 31;
   protected static final int DEFAULT_CODE_SIZE = 9;
   protected static final int UNUSED_PREFIX = -1;
   private final byte[] oneByte = new byte[1];
   protected final BitInputStream in;
   private int clearCode = -1;
   private int codeSize = 9;
   private byte previousCodeFirstChar;
   private int previousCode = -1;
   private int tableSize;
   private int[] prefixes;
   private byte[] characters;
   private byte[] outputStack;
   private int outputStackLocation;

   protected LZWInputStream(InputStream inputStream, ByteOrder byteOrder) {
      this.in = new BitInputStream(inputStream, byteOrder);
   }

   protected abstract int addEntry(int var1, byte var2) throws IOException;

   protected int addEntry(int previousCode, byte character, int maxTableSize) {
      if (this.tableSize < maxTableSize) {
         this.prefixes[this.tableSize] = previousCode;
         this.characters[this.tableSize] = character;
         return this.tableSize++;
      } else {
         return -1;
      }
   }

   protected int addRepeatOfPreviousCode() throws IOException {
      if (this.previousCode == -1) {
         throw new IOException("The first code can't be a reference to its preceding code");
      } else {
         return this.addEntry(this.previousCode, this.previousCodeFirstChar);
      }
   }

   @Override
   public void close() throws IOException {
      this.in.close();
   }

   protected abstract int decompressNextSymbol() throws IOException;

   protected int expandCodeToOutputStack(int code, boolean addedUnfinishedEntry) throws IOException {
      int entry = code;

      while (entry >= 0) {
         this.outputStack[--this.outputStackLocation] = this.characters[entry];
         entry = this.prefixes[entry];
      }

      if (this.previousCode != -1 && !addedUnfinishedEntry) {
         this.addEntry(this.previousCode, this.outputStack[this.outputStackLocation]);
      }

      this.previousCode = code;
      this.previousCodeFirstChar = this.outputStack[this.outputStackLocation];
      return this.outputStackLocation;
   }

   protected int getClearCode() {
      return this.clearCode;
   }

   protected int getCodeSize() {
      return this.codeSize;
   }

   @Override
   public long getCompressedCount() {
      return this.in.getBytesRead();
   }

   protected int getPrefix(int offset) {
      return this.prefixes[offset];
   }

   protected int getPrefixesLength() {
      return this.prefixes.length;
   }

   protected int getTableSize() {
      return this.tableSize;
   }

   protected void incrementCodeSize() {
      this.codeSize++;
   }

   protected void initializeTables(int maxCodeSize) {
      if (1 << maxCodeSize >= 256 && this.getCodeSize() <= maxCodeSize) {
         int maxTableSize = 1 << maxCodeSize;
         this.prefixes = new int[maxTableSize];
         this.characters = new byte[maxTableSize];
         this.outputStack = new byte[maxTableSize];
         this.outputStackLocation = maxTableSize;
         int max = 256;

         for (int i = 0; i < 256; i++) {
            this.prefixes[i] = -1;
            this.characters[i] = (byte)i;
         }
      } else {
         throw new IllegalArgumentException("maxCodeSize " + maxCodeSize + " is out of bounds.");
      }
   }

   protected void initializeTables(int maxCodeSize, int memoryLimiKiB) throws MemoryLimitException {
      if (maxCodeSize <= 0) {
         throw new IllegalArgumentException("maxCodeSize is " + maxCodeSize + ", must be bigger than 0");
      }

      if (memoryLimiKiB > -1) {
         int maxTableSize = 1 << maxCodeSize;
         long memoryUsageBytes = maxTableSize * 6L;
         long memoryUsageKiB = memoryUsageBytes >> 10;
         if (memoryUsageKiB > memoryLimiKiB) {
            throw new MemoryLimitException(memoryUsageKiB, memoryLimiKiB);
         }
      }

      this.initializeTables(maxCodeSize);
   }

   @Override
   public int read() throws IOException {
      int ret = this.read(this.oneByte);
      return ret < 0 ? ret : 0xFF & this.oneByte[0];
   }

   @Override
   public int read(byte[] b, int off, int len) throws IOException {
      if (len == 0) {
         return 0;
      }

      int bytesRead;
      for (bytesRead = this.readFromStack(b, off, len); len - bytesRead > 0; bytesRead += this.readFromStack(b, off + bytesRead, len - bytesRead)) {
         int result = this.decompressNextSymbol();
         if (result < 0) {
            if (bytesRead > 0) {
               this.count(bytesRead);
               return bytesRead;
            }

            return result;
         }
      }

      this.count(bytesRead);
      return bytesRead;
   }

   private int readFromStack(byte[] b, int off, int len) {
      int remainingInStack = this.outputStack.length - this.outputStackLocation;
      if (remainingInStack > 0) {
         int maxLength = Math.min(remainingInStack, len);
         System.arraycopy(this.outputStack, this.outputStackLocation, b, off, maxLength);
         this.outputStackLocation += maxLength;
         return maxLength;
      } else {
         return 0;
      }
   }

   protected int readNextCode() throws IOException {
      if (this.codeSize > 31) {
         throw new IllegalArgumentException("Code size must not be bigger than 31");
      } else {
         return (int)this.in.readBits(this.codeSize);
      }
   }

   protected void resetCodeSize() {
      this.setCodeSize(9);
   }

   protected void resetPreviousCode() {
      this.previousCode = -1;
   }

   protected void setClearCode(int codeSize) {
      this.clearCode = 1 << codeSize - 1;
   }

   protected void setCodeSize(int codeSize) {
      this.codeSize = codeSize;
   }

   protected void setPrefix(int offset, int value) {
      this.prefixes[offset] = value;
   }

   protected void setTableSize(int tableSize) {
      this.tableSize = tableSize;
   }
}

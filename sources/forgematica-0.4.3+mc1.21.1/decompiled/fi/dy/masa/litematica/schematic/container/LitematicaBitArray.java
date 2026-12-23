package fi.dy.masa.litematica.schematic.container;

import javax.annotation.Nullable;
import org.apache.commons.lang3.Validate;

public class LitematicaBitArray {
   private final long[] longArray;
   private final int bitsPerEntry;
   private final long maxEntryValue;
   private final long arraySize;

   public LitematicaBitArray(int bitsPerEntryIn, long arraySizeIn) {
      this(bitsPerEntryIn, arraySizeIn, null);
   }

   public LitematicaBitArray(int bitsPerEntryIn, long arraySizeIn, @Nullable long[] longArrayIn) {
      Validate.inclusiveBetween(1L, 32L, bitsPerEntryIn);
      this.arraySize = arraySizeIn;
      this.bitsPerEntry = bitsPerEntryIn;
      this.maxEntryValue = (1L << bitsPerEntryIn) - 1L;
      if (longArrayIn != null) {
         this.longArray = longArrayIn;
      } else {
         this.longArray = new long[(int)(roundUp(arraySizeIn * bitsPerEntryIn, 64L) / 64L)];
      }
   }

   public void setAt(long index, int value) {
      long startOffset = index * this.bitsPerEntry;
      int startArrIndex = (int)(startOffset >> 6);
      int endArrIndex = (int)((index + 1L) * this.bitsPerEntry - 1L >> 6);
      int startBitOffset = (int)(startOffset & 63L);
      this.longArray[startArrIndex] = this.longArray[startArrIndex] & ~(this.maxEntryValue << startBitOffset) | (value & this.maxEntryValue) << startBitOffset;
      if (startArrIndex != endArrIndex) {
         int endOffset = 64 - startBitOffset;
         int j1 = this.bitsPerEntry - endOffset;
         this.longArray[endArrIndex] = this.longArray[endArrIndex] >>> j1 << j1 | (value & this.maxEntryValue) >> endOffset;
      }
   }

   public int getAt(long index) {
      long startOffset = index * this.bitsPerEntry;
      int startArrIndex = (int)(startOffset >> 6);
      int endArrIndex = (int)((index + 1L) * this.bitsPerEntry - 1L >> 6);
      int startBitOffset = (int)(startOffset & 63L);
      if (startArrIndex == endArrIndex) {
         return (int)(this.longArray[startArrIndex] >>> startBitOffset & this.maxEntryValue);
      }

      int endOffset = 64 - startBitOffset;
      return (int)((this.longArray[startArrIndex] >>> startBitOffset | this.longArray[endArrIndex] << endOffset) & this.maxEntryValue);
   }

   public long[] getBackingLongArray() {
      return this.longArray;
   }

   public long size() {
      return this.arraySize;
   }

   public static long roundUp(long value, long interval) {
      if (interval == 0L) {
         return 0L;
      }

      if (value == 0L) {
         return interval;
      }

      if (value < 0L) {
         interval *= -1L;
      }

      long remainder = value % interval;
      return remainder == 0L ? value : value + interval - remainder;
   }
}

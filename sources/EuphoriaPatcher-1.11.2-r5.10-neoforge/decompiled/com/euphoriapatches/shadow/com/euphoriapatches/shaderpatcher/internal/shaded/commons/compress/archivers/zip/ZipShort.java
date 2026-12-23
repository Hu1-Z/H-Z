package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.ByteUtils;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.ArrayUtils;
import java.io.Serializable;

public final class ZipShort implements Cloneable, Serializable {
   private static final int SIZE = 2;
   public static final ZipShort ZERO = new ZipShort(0);
   private static final long serialVersionUID = 1L;
   private final int value;

   public static byte[] getBytes(int value) {
      byte[] result = new byte[2];
      putShort(value, result, 0);
      return result;
   }

   public static int getValue(byte[] bytes) {
      return getValue(bytes, 0);
   }

   public static int getValue(byte[] bytes, int offset) {
      return (int)ByteUtils.fromLittleEndian(bytes, offset, 2);
   }

   static ZipShort lengthOf(byte[] array) {
      return new ZipShort(ArrayUtils.getLength(array));
   }

   public static void putShort(int value, byte[] buf, int offset) {
      ByteUtils.toLittleEndian(buf, value, offset, 2);
   }

   public ZipShort(byte[] bytes) {
      this(bytes, 0);
   }

   public ZipShort(byte[] bytes, int offset) {
      this.value = getValue(bytes, offset);
   }

   public ZipShort(int value) {
      this.value = value;
   }

   @Override
   public Object clone() {
      try {
         return super.clone();
      } catch (CloneNotSupportedException cnfe) {
         throw new UnsupportedOperationException(cnfe);
      }
   }

   @Override
   public boolean equals(Object o) {
      return !(o instanceof ZipShort) ? false : this.value == ((ZipShort)o).getValue();
   }

   public byte[] getBytes() {
      byte[] result = new byte[2];
      ByteUtils.toLittleEndian(result, this.value, 0, 2);
      return result;
   }

   public int getValue() {
      return this.value;
   }

   @Override
   public int hashCode() {
      return this.value;
   }

   @Override
   public String toString() {
      return "ZipShort value: " + this.value;
   }
}

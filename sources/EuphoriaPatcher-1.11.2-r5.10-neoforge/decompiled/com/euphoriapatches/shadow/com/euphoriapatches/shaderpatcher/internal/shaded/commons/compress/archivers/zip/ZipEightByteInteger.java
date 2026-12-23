package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import java.io.Serializable;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class ZipEightByteInteger implements Serializable {
   static final int BYTES = 8;
   private static final long serialVersionUID = 1L;
   public static final ZipEightByteInteger ZERO = new ZipEightByteInteger(0L);
   private static final BigInteger HIGHEST_BIT = BigInteger.ONE.shiftLeft(63);
   private final long value;

   public static byte[] getBytes(BigInteger value) {
      return getBytes(value.longValue());
   }

   public static byte[] getBytes(long value) {
      return ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(value).array();
   }

   public static long getLongValue(byte[] bytes) {
      return getLongValue(bytes, 0);
   }

   public static long getLongValue(byte[] bytes, int offset) {
      return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getLong(offset);
   }

   public static BigInteger getValue(byte[] bytes) {
      return getValue(bytes, 0);
   }

   public static BigInteger getValue(byte[] bytes, int offset) {
      return toUnsignedBigInteger(getLongValue(bytes, offset));
   }

   static BigInteger toUnsignedBigInteger(long value) {
      return value >= 0L ? BigInteger.valueOf(value) : BigInteger.valueOf(value & Long.MAX_VALUE).add(HIGHEST_BIT);
   }

   public ZipEightByteInteger(BigInteger value) {
      this.value = value.longValue();
   }

   public ZipEightByteInteger(byte[] bytes) {
      this(bytes, 0);
   }

   public ZipEightByteInteger(byte[] bytes, int offset) {
      this.value = getLongValue(bytes, offset);
   }

   public ZipEightByteInteger(long value) {
      this.value = value;
   }

   @Override
   public boolean equals(Object o) {
      return !(o instanceof ZipEightByteInteger) ? false : this.value == ((ZipEightByteInteger)o).value;
   }

   public byte[] getBytes() {
      return getBytes(this.value);
   }

   public long getLongValue() {
      return this.value;
   }

   public BigInteger getValue() {
      return toUnsignedBigInteger(this.value);
   }

   @Override
   public int hashCode() {
      return Long.hashCode(this.value);
   }

   @Override
   public String toString() {
      return Long.toUnsignedString(this.value);
   }
}

package org.mozilla.javascript.typedarrays;

public class ByteIo {
   public static Byte readInt8(byte[] buf, int offset) {
      return buf[offset];
   }

   public static void writeInt8(byte[] buf, int offset, int val) {
      buf[offset] = (byte)val;
   }

   public static Integer readUint8(byte[] buf, int offset) {
      return buf[offset] & 0xFF;
   }

   public static void writeUint8(byte[] buf, int offset, int val) {
      buf[offset] = (byte)(val & 0xFF);
   }

   private static short doReadInt16(byte[] buf, int offset, boolean littleEndian) {
      return littleEndian ? (short)(buf[offset] & 0xFF | (buf[offset + 1] & 255) << 8) : (short)((buf[offset] & 255) << 8 | buf[offset + 1] & 0xFF);
   }

   private static void doWriteInt16(byte[] buf, int offset, int val, boolean littleEndian) {
      if (littleEndian) {
         buf[offset] = (byte)(val & 0xFF);
         buf[offset + 1] = (byte)(val >>> 8 & 0xFF);
      } else {
         buf[offset] = (byte)(val >>> 8 & 0xFF);
         buf[offset + 1] = (byte)(val & 0xFF);
      }
   }

   public static Short readInt16(byte[] buf, int offset, boolean littleEndian) {
      return doReadInt16(buf, offset, littleEndian);
   }

   public static void writeInt16(byte[] buf, int offset, int val, boolean littleEndian) {
      doWriteInt16(buf, offset, val, littleEndian);
   }

   public static Integer readUint16(byte[] buf, int offset, boolean littleEndian) {
      return doReadInt16(buf, offset, littleEndian) & 65535;
   }

   public static void writeUint16(byte[] buf, int offset, int val, boolean littleEndian) {
      doWriteInt16(buf, offset, val & 65535, littleEndian);
   }

   public static Integer readInt32(byte[] buf, int offset, boolean littleEndian) {
      return littleEndian
         ? buf[offset] & 0xFF | (buf[offset + 1] & 0xFF) << 8 | (buf[offset + 2] & 0xFF) << 16 | (buf[offset + 3] & 0xFF) << 24
         : (buf[offset] & 0xFF) << 24 | (buf[offset + 1] & 0xFF) << 16 | (buf[offset + 2] & 0xFF) << 8 | buf[offset + 3] & 0xFF;
   }

   public static void writeInt32(byte[] buf, int offset, int val, boolean littleEndian) {
      if (littleEndian) {
         buf[offset] = (byte)(val & 0xFF);
         buf[offset + 1] = (byte)(val >>> 8 & 0xFF);
         buf[offset + 2] = (byte)(val >>> 16 & 0xFF);
         buf[offset + 3] = (byte)(val >>> 24 & 0xFF);
      } else {
         buf[offset] = (byte)(val >>> 24 & 0xFF);
         buf[offset + 1] = (byte)(val >>> 16 & 0xFF);
         buf[offset + 2] = (byte)(val >>> 8 & 0xFF);
         buf[offset + 3] = (byte)(val & 0xFF);
      }
   }

   public static long readUint32Primitive(byte[] buf, int offset, boolean littleEndian) {
      return littleEndian
         ? (buf[offset] & 255L | (buf[offset + 1] & 255L) << 8 | (buf[offset + 2] & 255L) << 16 | (buf[offset + 3] & 255L) << 24) & 4294967295L
         : ((buf[offset] & 255L) << 24 | (buf[offset + 1] & 255L) << 16 | (buf[offset + 2] & 255L) << 8 | buf[offset + 3] & 255L) & 4294967295L;
   }

   public static void writeUint32(byte[] buf, int offset, long val, boolean littleEndian) {
      if (littleEndian) {
         buf[offset] = (byte)(val & 255L);
         buf[offset + 1] = (byte)(val >>> 8 & 255L);
         buf[offset + 2] = (byte)(val >>> 16 & 255L);
         buf[offset + 3] = (byte)(val >>> 24 & 255L);
      } else {
         buf[offset] = (byte)(val >>> 24 & 255L);
         buf[offset + 1] = (byte)(val >>> 16 & 255L);
         buf[offset + 2] = (byte)(val >>> 8 & 255L);
         buf[offset + 3] = (byte)(val & 255L);
      }
   }

   public static Object readUint32(byte[] buf, int offset, boolean littleEndian) {
      return readUint32Primitive(buf, offset, littleEndian);
   }

   public static long readUint64Primitive(byte[] buf, int offset, boolean littleEndian) {
      return littleEndian
         ? buf[offset] & 255L
            | (buf[offset + 1] & 255L) << 8
            | (buf[offset + 2] & 255L) << 16
            | (buf[offset + 3] & 255L) << 24
            | (buf[offset + 4] & 255L) << 32
            | (buf[offset + 5] & 255L) << 40
            | (buf[offset + 6] & 255L) << 48
            | (buf[offset + 7] & 255L) << 56
         : (buf[offset] & 255L) << 56
            | (buf[offset + 1] & 255L) << 48
            | (buf[offset + 2] & 255L) << 40
            | (buf[offset + 3] & 255L) << 32
            | (buf[offset + 4] & 255L) << 24
            | (buf[offset + 5] & 255L) << 16
            | (buf[offset + 6] & 255L) << 8
            | (buf[offset + 7] & 255L) << 0;
   }

   public static void writeUint64(byte[] buf, int offset, long val, boolean littleEndian) {
      if (littleEndian) {
         buf[offset] = (byte)(val & 255L);
         buf[offset + 1] = (byte)(val >>> 8 & 255L);
         buf[offset + 2] = (byte)(val >>> 16 & 255L);
         buf[offset + 3] = (byte)(val >>> 24 & 255L);
         buf[offset + 4] = (byte)(val >>> 32 & 255L);
         buf[offset + 5] = (byte)(val >>> 40 & 255L);
         buf[offset + 6] = (byte)(val >>> 48 & 255L);
         buf[offset + 7] = (byte)(val >>> 56 & 255L);
      } else {
         buf[offset] = (byte)(val >>> 56 & 255L);
         buf[offset + 1] = (byte)(val >>> 48 & 255L);
         buf[offset + 2] = (byte)(val >>> 40 & 255L);
         buf[offset + 3] = (byte)(val >>> 32 & 255L);
         buf[offset + 4] = (byte)(val >>> 24 & 255L);
         buf[offset + 5] = (byte)(val >>> 16 & 255L);
         buf[offset + 6] = (byte)(val >>> 8 & 255L);
         buf[offset + 7] = (byte)(val & 255L);
      }
   }

   public static Float readFloat32(byte[] buf, int offset, boolean littleEndian) {
      long base = readUint32Primitive(buf, offset, littleEndian);
      return Float.intBitsToFloat((int)base);
   }

   public static void writeFloat32(byte[] buf, int offset, double val, boolean littleEndian) {
      long base = Float.floatToIntBits((float)val);
      writeUint32(buf, offset, base, littleEndian);
   }

   public static Double readFloat64(byte[] buf, int offset, boolean littleEndian) {
      long base = readUint64Primitive(buf, offset, littleEndian);
      return Double.longBitsToDouble(base);
   }

   public static void writeFloat64(byte[] buf, int offset, double val, boolean littleEndian) {
      long base = Double.doubleToLongBits(val);
      writeUint64(buf, offset, base, littleEndian);
   }
}

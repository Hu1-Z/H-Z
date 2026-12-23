package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipException;

public abstract class PKWareExtraHeader implements ZipExtraField {
   private final ZipShort headerId;
   private byte[] localData;
   private byte[] centralData;

   protected PKWareExtraHeader(ZipShort headerId) {
      this.headerId = headerId;
   }

   protected final void assertMinimalLength(int minimum, int length) throws ZipException {
      if (length < minimum) {
         throw new ZipException(this.getClass().getName() + " is too short, only " + length + " bytes, expected at least " + minimum);
      }
   }

   @Override
   public byte[] getCentralDirectoryData() {
      return this.centralData != null ? ZipUtil.copy(this.centralData) : this.getLocalFileDataData();
   }

   @Override
   public ZipShort getCentralDirectoryLength() {
      return this.centralData != null ? new ZipShort(this.centralData.length) : this.getLocalFileDataLength();
   }

   @Override
   public ZipShort getHeaderId() {
      return this.headerId;
   }

   @Override
   public byte[] getLocalFileDataData() {
      return ZipUtil.copy(this.localData);
   }

   @Override
   public ZipShort getLocalFileDataLength() {
      return ZipShort.lengthOf(this.localData);
   }

   @Override
   public void parseFromCentralDirectoryData(byte[] data, int offset, int length) throws ZipException {
      byte[] tmp = Arrays.copyOfRange(data, offset, offset + length);
      this.setCentralDirectoryData(tmp);
      if (this.localData == null) {
         this.setLocalFileDataData(tmp);
      }
   }

   @Override
   public void parseFromLocalFileData(byte[] data, int offset, int length) throws ZipException {
      this.setLocalFileDataData(Arrays.copyOfRange(data, offset, offset + length));
   }

   public void setCentralDirectoryData(byte[] data) {
      this.centralData = ZipUtil.copy(data);
   }

   public void setLocalFileDataData(byte[] data) {
      this.localData = ZipUtil.copy(data);
   }

   public enum EncryptionAlgorithm {
      DES(26113),
      RC2pre52(26114),
      TripleDES168(26115),
      TripleDES192(26121),
      AES128(26126),
      AES192(26127),
      AES256(26128),
      RC2(26370),
      RC4(26625),
      UNKNOWN(65535);

      private static final Map<Integer, PKWareExtraHeader.EncryptionAlgorithm> codeToEnum;
      private final int code;

      public static PKWareExtraHeader.EncryptionAlgorithm getAlgorithmByCode(int code) {
         return codeToEnum.get(code);
      }

      EncryptionAlgorithm(final int code) {
         this.code = code;
      }

      public int getCode() {
         return this.code;
      }

      static {
         Map<Integer, PKWareExtraHeader.EncryptionAlgorithm> cte = new HashMap<>();

         for (PKWareExtraHeader.EncryptionAlgorithm method : values()) {
            cte.put(method.getCode(), method);
         }

         codeToEnum = Collections.unmodifiableMap(cte);
      }
   }

   public enum HashAlgorithm {
      NONE(0),
      CRC32(1),
      MD5(32771),
      SHA1(32772),
      RIPEND160(32775),
      SHA256(32780),
      SHA384(32781),
      SHA512(32782);

      private static final Map<Integer, PKWareExtraHeader.HashAlgorithm> codeToEnum;
      private final int code;

      public static PKWareExtraHeader.HashAlgorithm getAlgorithmByCode(int code) {
         return codeToEnum.get(code);
      }

      HashAlgorithm(final int code) {
         this.code = code;
      }

      public int getCode() {
         return this.code;
      }

      static {
         Map<Integer, PKWareExtraHeader.HashAlgorithm> cte = new HashMap<>();

         for (PKWareExtraHeader.HashAlgorithm method : values()) {
            cte.put(method.getCode(), method);
         }

         codeToEnum = Collections.unmodifiableMap(cte);
      }
   }
}

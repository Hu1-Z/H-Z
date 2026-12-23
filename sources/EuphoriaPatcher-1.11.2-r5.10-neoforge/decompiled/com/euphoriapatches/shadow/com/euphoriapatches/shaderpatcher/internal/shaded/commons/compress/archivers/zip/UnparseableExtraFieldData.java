package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import java.util.Arrays;

public final class UnparseableExtraFieldData implements ZipExtraField {
   private static final ZipShort HEADER_ID = new ZipShort(44225);
   private byte[] localFileData;
   private byte[] centralDirectoryData;

   @Override
   public byte[] getCentralDirectoryData() {
      return this.centralDirectoryData == null ? this.getLocalFileDataData() : ZipUtil.copy(this.centralDirectoryData);
   }

   @Override
   public ZipShort getCentralDirectoryLength() {
      return this.centralDirectoryData == null ? this.getLocalFileDataLength() : new ZipShort(this.centralDirectoryData.length);
   }

   @Override
   public ZipShort getHeaderId() {
      return HEADER_ID;
   }

   @Override
   public byte[] getLocalFileDataData() {
      return ZipUtil.copy(this.localFileData);
   }

   @Override
   public ZipShort getLocalFileDataLength() {
      return ZipShort.lengthOf(this.localFileData);
   }

   @Override
   public void parseFromCentralDirectoryData(byte[] buffer, int offset, int length) {
      this.centralDirectoryData = Arrays.copyOfRange(buffer, offset, offset + length);
      if (this.localFileData == null) {
         this.parseFromLocalFileData(buffer, offset, length);
      }
   }

   @Override
   public void parseFromLocalFileData(byte[] buffer, int offset, int length) {
      this.localFileData = Arrays.copyOfRange(buffer, offset, offset + length);
   }
}

package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.ByteUtils;
import java.util.zip.ZipException;

public final class JarMarker implements ZipExtraField {
   static final ZipShort ID = new ZipShort(51966);
   private static final ZipShort NULL = new ZipShort(0);
   private static final JarMarker DEFAULT = new JarMarker();

   public static JarMarker getInstance() {
      return DEFAULT;
   }

   @Override
   public byte[] getCentralDirectoryData() {
      return ByteUtils.EMPTY_BYTE_ARRAY;
   }

   @Override
   public ZipShort getCentralDirectoryLength() {
      return NULL;
   }

   @Override
   public ZipShort getHeaderId() {
      return ID;
   }

   @Override
   public byte[] getLocalFileDataData() {
      return ByteUtils.EMPTY_BYTE_ARRAY;
   }

   @Override
   public ZipShort getLocalFileDataLength() {
      return NULL;
   }

   @Override
   public void parseFromCentralDirectoryData(byte[] buffer, int offset, int length) throws ZipException {
      this.parseFromLocalFileData(buffer, offset, length);
   }

   @Override
   public void parseFromLocalFileData(byte[] data, int offset, int length) throws ZipException {
      if (length != 0) {
         throw new ZipException("JarMarker doesn't expect any data");
      }
   }
}

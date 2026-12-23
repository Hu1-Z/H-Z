package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

public class UnicodeCommentExtraField extends AbstractUnicodeExtraField {
   public static final ZipShort UCOM_ID = new ZipShort(25461);

   public UnicodeCommentExtraField() {
   }

   public UnicodeCommentExtraField(String comment, byte[] bytes) {
      super(comment, bytes);
   }

   public UnicodeCommentExtraField(String text, byte[] bytes, int off, int len) {
      super(text, bytes, off, len);
   }

   @Override
   public ZipShort getHeaderId() {
      return UCOM_ID;
   }
}

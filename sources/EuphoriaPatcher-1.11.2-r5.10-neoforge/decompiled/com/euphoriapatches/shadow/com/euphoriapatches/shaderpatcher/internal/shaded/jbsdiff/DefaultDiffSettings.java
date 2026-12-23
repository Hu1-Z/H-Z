package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff.sort.SuffixSort;

public class DefaultDiffSettings implements DiffSettings {
   private String compression;

   public DefaultDiffSettings() {
      this.compression = "bzip2";
   }

   public DefaultDiffSettings(String compression) {
      this.compression = compression;
   }

   @Override
   public String getCompression() {
      return this.compression;
   }

   @Override
   public int[] sort(byte[] input) {
      int[] I = new int[input.length + 1];
      int[] V = new int[input.length + 1];
      SuffixSort.qsufsort(I, V, input);
      return I;
   }
}

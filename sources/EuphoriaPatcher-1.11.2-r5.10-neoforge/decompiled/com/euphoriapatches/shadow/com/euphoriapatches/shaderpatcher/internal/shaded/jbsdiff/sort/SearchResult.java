package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff.sort;

public class SearchResult {
   private int length;
   private int position;

   public SearchResult(int length, int position) {
      this.length = length;
      this.position = position;
   }

   @Override
   public String toString() {
      return new String("length = " + this.length + ", position = " + this.position);
   }

   public int getLength() {
      return this.length;
   }

   public int getPosition() {
      return this.position;
   }
}

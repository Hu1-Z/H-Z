package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff.sort;

public class SuffixSort {
   public static void qsufsort(int[] I, int[] V, byte[] data) {
      int[] buckets = new int[256];

      for (int i = 0; i < data.length; i++) {
         buckets[data[i] & 0xFF]++;
      }

      for (int var7 = 1; var7 < 256; var7++) {
         buckets[var7] += buckets[var7 - 1];
      }

      for (int var8 = 255; var8 > 0; var8--) {
         buckets[var8] = buckets[var8 - 1];
      }

      buckets[0] = 0;
      int var9 = 0;

      while (var9 < data.length) {
         I[++buckets[data[var9] & 0xFF]] = var9++;
      }

      I[0] = data.length;

      for (int var10 = 0; var10 < data.length; var10++) {
         V[var10] = buckets[data[var10] & 0xFF];
      }

      V[data.length] = 0;

      for (int var11 = 1; var11 < 256; var11++) {
         if (buckets[var11] == buckets[var11 - 1] + 1) {
            I[buckets[var11]] = -1;
         }
      }

      I[0] = -1;

      for (int h = 1; I[0] != -(data.length + 1); h += h) {
         int len = 0;
         var9 = 0;

         while (var9 < data.length + 1) {
            if (I[var9] < 0) {
               len -= I[var9];
               var9 -= I[var9];
            } else {
               if (len != 0) {
                  I[var9 - len] = -len;
               }

               len = V[I[var9]] + 1 - var9;
               split(I, V, var9, len, h);
               var9 += len;
               len = 0;
            }
         }

         if (len != 0) {
            I[var9 - len] = -len;
         }
      }

      var9 = 0;

      while (var9 < data.length + 1) {
         I[V[var9]] = var9++;
      }
   }

   public static void split(int[] I, int[] V, int start, int len, int h) {
      if (len < 16) {
         int k = start;

         while (k < start + len) {
            int j = 1;
            int x = V[I[k] + h];

            for (int i = 1; k + i < start + len; i++) {
               if (V[I[k + i] + h] < x) {
                  x = V[I[k + i] + h];
                  j = 0;
               }

               if (V[I[k + i] + h] == x) {
                  int tmp = I[k + j];
                  I[k + j] = I[k + i];
                  I[k + i] = tmp;
                  j++;
               }
            }

            for (int var15 = 0; var15 < j; var15++) {
               V[I[k + var15]] = k + j - 1;
            }

            if (j == 1) {
               I[k] = -1;
            }

            k += j;
         }
      } else {
         int x = V[I[start + len / 2] + h];
         int jj = 0;
         int kk = 0;

         for (int i = start; i < start + len; i++) {
            if (V[I[i] + h] < x) {
               jj++;
            }

            if (V[I[i] + h] == x) {
               kk++;
            }
         }

         jj += start;
         kk += jj;
         int var12 = start;
         int j = 0;
         int k = 0;

         while (var12 < jj) {
            if (V[I[var12] + h] < x) {
               var12++;
            } else if (V[I[var12] + h] == x) {
               int tmp = I[var12];
               I[var12] = I[jj + j];
               I[jj + j] = tmp;
               j++;
            } else {
               int tmp = I[var12];
               I[var12] = I[kk + k];
               I[kk + k] = tmp;
               k++;
            }
         }

         while (jj + j < kk) {
            if (V[I[jj + j] + h] == x) {
               j++;
            } else {
               int tmp = I[jj + j];
               I[jj + j] = I[kk + k];
               I[kk + k] = tmp;
               k++;
            }
         }

         if (jj > start) {
            split(I, V, start, jj - start, h);
         }

         for (int var13 = 0; var13 < kk - jj; var13++) {
            V[I[jj + var13]] = kk - 1;
         }

         if (jj == kk - 1) {
            I[jj] = -1;
         }

         if (start + len > kk) {
            split(I, V, kk, start + len - kk, h);
         }
      }
   }

   private static int matchLength(byte[] bytesA, int offsetA, byte[] bytesB, int offsetB) {
      int oldLimit = bytesA.length - offsetA;
      int newLimit = bytesB.length - offsetB;
      int i = 0;

      while (i < oldLimit && i < newLimit && bytesA[i + offsetA] == bytesB[i + offsetB]) {
         i++;
      }

      return i;
   }

   public static SearchResult search(int[] I, byte[] oldBytes, int oldOffset, byte[] newBytes, int newOffset, int start, int end) {
      if (end - start < 2) {
         int x = matchLength(oldBytes, I[start], newBytes, newOffset);
         int y = matchLength(oldBytes, I[end], newBytes, newOffset);
         return x > y ? new SearchResult(x, I[start]) : new SearchResult(y, I[end]);
      } else {
         int center = start + (end - start) / 2;
         return compareBytes(oldBytes, I[center], newBytes, newOffset) < 0
            ? search(I, oldBytes, 0, newBytes, newOffset, center, end)
            : search(I, oldBytes, 0, newBytes, newOffset, start, center);
      }
   }

   private static int compareBytes(byte[] bytesA, int offsetA, byte[] bytesB, int offsetB) {
      int length = Math.min(bytesA.length - offsetA, bytesB.length - offsetB);
      int valA = 0;
      int valB = 0;

      for (int i = 0; i < length; i++) {
         valA = bytesA[i + offsetA] & 255;
         valB = bytesB[i + offsetB] & 255;
         if (valA != valB) {
            break;
         }
      }

      return valA - valB;
   }
}

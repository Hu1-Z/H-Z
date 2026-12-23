package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.bzip2;

import java.util.Arrays;
import java.util.BitSet;

final class BlockSort {
   private static final int FTAB_LENGTH = 65537;
   private static final int QSORT_STACK_SIZE = 1000;
   private static final int FALLBACK_QSORT_STACK_SIZE = 100;
   private static final int STACK_SIZE = Math.max(1000, 100);
   private static final int FALLBACK_QSORT_SMALL_THRESH = 10;
   private static final int[] INCS = new int[]{1, 4, 13, 40, 121, 364, 1093, 3280, 9841, 29524, 88573, 265720, 797161, 2391484};
   private static final int SMALL_THRESH = 20;
   private static final int DEPTH_THRESH = 10;
   private static final int WORK_FACTOR = 30;
   private static final int SETMASK = 2097152;
   private static final int CLEARMASK = -2097153;
   private int workDone;
   private int workLimit;
   private boolean firstAttempt;
   private final int[] stack_ll = new int[STACK_SIZE];
   private final int[] stack_hh = new int[STACK_SIZE];
   private final int[] stack_dd = new int[1000];
   private final int[] mainSort_runningOrder = new int[256];
   private final int[] mainSort_copy = new int[256];
   private final boolean[] mainSort_bigDone = new boolean[256];
   private final int[] ftab = new int[65537];
   private final char[] quadrant;
   private int[] eclass;

   private static int med3(int a, int b, int c) {
      return a < b ? (b < c ? b : (a < c ? c : a)) : (b > c ? b : (a > c ? c : a));
   }

   private static void vswap(int[] fmap, int p1, int p2, int n) {
      n += p1;

      while (p1 < n) {
         int t = fmap[p1];
         fmap[p1++] = fmap[p2];
         fmap[p2++] = t;
      }
   }

   BlockSort(BZip2CompressorOutputStream.Data data) {
      this.quadrant = data.sfmap;
   }

   void blockSort(BZip2CompressorOutputStream.Data data, int last) {
      this.workLimit = 30 * last;
      this.workDone = 0;
      this.firstAttempt = true;
      if (last + 1 < 10000) {
         this.fallbackSort(data, last);
      } else {
         this.mainSort(data, last);
         if (this.firstAttempt && this.workDone > this.workLimit) {
            this.fallbackSort(data, last);
         }
      }

      int[] fmap = data.fmap;
      data.origPtr = -1;

      for (int i = 0; i <= last; i++) {
         if (fmap[i] == 0) {
            data.origPtr = i;
            break;
         }
      }
   }

   private void fallbackQSort3(int[] fmap, int[] eclass, int loSt, int hiSt) {
      long r = 0L;
      int sp = 0;
      this.fpush(sp++, loSt, hiSt);

      label69:
      while (sp > 0) {
         int[] s = this.fpop(--sp);
         int lo = s[0];
         int hi = s[1];
         if (hi - lo < 10) {
            this.fallbackSimpleSort(fmap, eclass, lo, hi);
         } else {
            r = (r * 7621L + 1L) % 32768L;
            long r3 = r % 3L;
            long med;
            if (r3 == 0L) {
               med = eclass[fmap[lo]];
            } else if (r3 == 1L) {
               med = eclass[fmap[lo + hi >>> 1]];
            } else {
               med = eclass[fmap[hi]];
            }

            int ltLo = lo;
            int unLo = lo;
            int gtHi = hi;
            int unHi = hi;

            while (true) {
               if (unLo <= unHi) {
                  int n = eclass[fmap[unLo]] - (int)med;
                  if (n == 0) {
                     this.fswap(fmap, unLo, ltLo);
                     ltLo++;
                     unLo++;
                     continue;
                  }

                  if (n <= 0) {
                     unLo++;
                     continue;
                  }
               }

               while (true) {
                  if (unLo <= unHi) {
                     int n = eclass[fmap[unHi]] - (int)med;
                     if (n == 0) {
                        this.fswap(fmap, unHi, gtHi);
                        gtHi--;
                        unHi--;
                        continue;
                     }

                     if (n >= 0) {
                        unHi--;
                        continue;
                     }
                  }

                  if (unLo > unHi) {
                     if (gtHi >= ltLo) {
                        int n = Math.min(ltLo - lo, unLo - ltLo);
                        this.fvswap(fmap, lo, unLo - n, n);
                        int m = Math.min(hi - gtHi, gtHi - unHi);
                        this.fvswap(fmap, unHi + 1, hi - m + 1, m);
                        n = lo + unLo - ltLo - 1;
                        m = hi - (gtHi - unHi) + 1;
                        if (n - lo > hi - m) {
                           this.fpush(sp++, lo, n);
                           this.fpush(sp++, m, hi);
                        } else {
                           this.fpush(sp++, m, hi);
                           this.fpush(sp++, lo, n);
                        }
                     }
                     continue label69;
                  }

                  this.fswap(fmap, unLo, unHi);
                  unLo++;
                  unHi--;
                  break;
               }
            }
         }
      }
   }

   private void fallbackSimpleSort(int[] fmap, int[] eclass, int lo, int hi) {
      if (lo != hi) {
         if (hi - lo > 3) {
            for (int i = hi - 4; i >= lo; i--) {
               int tmp = fmap[i];
               int ec_tmp = eclass[tmp];

               int j;
               for (j = i + 4; j <= hi && ec_tmp > eclass[fmap[j]]; j += 4) {
                  fmap[j - 4] = fmap[j];
               }

               fmap[j - 4] = tmp;
            }
         }

         for (int i = hi - 1; i >= lo; i--) {
            int tmp = fmap[i];
            int ec_tmp = eclass[tmp];

            int j;
            for (j = i + 1; j <= hi && ec_tmp > eclass[fmap[j]]; j++) {
               fmap[j - 1] = fmap[j];
            }

            fmap[j - 1] = tmp;
         }
      }
   }

   void fallbackSort(BZip2CompressorOutputStream.Data data, int last) {
      data.block[0] = data.block[last + 1];
      this.fallbackSort(data.fmap, data.block, last + 1);

      for (int i = 0; i < last + 1; i++) {
         data.fmap[i]--;
      }

      for (int i = 0; i < last + 1; i++) {
         if (data.fmap[i] == -1) {
            data.fmap[i] = last;
            break;
         }
      }
   }

   void fallbackSort(int[] fmap, byte[] block, int nblock) {
      int[] ftab = new int[257];
      int[] eclass = this.getEclass();

      for (int i = 0; i < nblock; i++) {
         eclass[i] = 0;
      }

      for (int var17 = 0; var17 < nblock; var17++) {
         ftab[block[var17] & 0xFF]++;
      }

      for (int var18 = 1; var18 < 257; var18++) {
         ftab[var18] += ftab[var18 - 1];
      }

      int var19 = 0;

      while (var19 < nblock) {
         int j = block[var19] & 255;
         int k = ftab[j] - 1;
         ftab[j] = k;
         fmap[k] = var19++;
      }

      int nBhtab = 64 + nblock;
      BitSet bhtab = new BitSet(nBhtab);

      for (int var20 = 0; var20 < 256; var20++) {
         bhtab.set(ftab[var20]);
      }

      for (int var21 = 0; var21 < 32; var21++) {
         bhtab.set(nblock + 2 * var21);
         bhtab.clear(nblock + 2 * var21 + 1);
      }

      int H = 1;

      int nNotDone;
      do {
         int j = 0;

         for (int var22 = 0; var22 < nblock; var22++) {
            if (bhtab.get(var22)) {
               j = var22;
            }

            int k = fmap[var22] - H;
            if (k < 0) {
               k += nblock;
            }

            eclass[k] = j;
         }

         nNotDone = 0;
         int r = -1;

         while (true) {
            int k = r + 1;
            k = bhtab.nextClearBit(k);
            int l = k - 1;
            if (l >= nblock) {
               break;
            }

            k = bhtab.nextSetBit(k + 1);
            r = k - 1;
            if (r >= nblock) {
               break;
            }

            if (r > l) {
               nNotDone += r - l + 1;
               this.fallbackQSort3(fmap, eclass, l, r);
               int cc = -1;

               for (int var23 = l; var23 <= r; var23++) {
                  int cc1 = eclass[fmap[var23]];
                  if (cc != cc1) {
                     bhtab.set(var23);
                     cc = cc1;
                  }
               }
            }
         }

         H *= 2;
      } while (H <= nblock && nNotDone != 0);
   }

   private int[] fpop(int sp) {
      return new int[]{this.stack_ll[sp], this.stack_hh[sp]};
   }

   private void fpush(int sp, int lz, int hz) {
      this.stack_ll[sp] = lz;
      this.stack_hh[sp] = hz;
   }

   private void fswap(int[] fmap, int zz1, int zz2) {
      int zztmp = fmap[zz1];
      fmap[zz1] = fmap[zz2];
      fmap[zz2] = zztmp;
   }

   private void fvswap(int[] fmap, int yyp1, int yyp2, int yyn) {
      while (yyn > 0) {
         this.fswap(fmap, yyp1, yyp2);
         yyp1++;
         yyp2++;
         yyn--;
      }
   }

   private int[] getEclass() {
      if (this.eclass == null) {
         this.eclass = new int[this.quadrant.length / 2];
      }

      return this.eclass;
   }

   private void mainQSort3(BZip2CompressorOutputStream.Data dataShadow, int loSt, int hiSt, int dSt, int last) {
      int[] stack_ll = this.stack_ll;
      int[] stack_hh = this.stack_hh;
      int[] stack_dd = this.stack_dd;
      int[] fmap = dataShadow.fmap;
      byte[] block = dataShadow.block;
      stack_ll[0] = loSt;
      stack_hh[0] = hiSt;
      stack_dd[0] = dSt;
      int sp = 1;

      label64:
      while (--sp >= 0) {
         int lo = stack_ll[sp];
         int hi = stack_hh[sp];
         int d = stack_dd[sp];
         if (hi - lo >= 20 && d <= 10) {
            int d1 = d + 1;
            int med = med3(block[fmap[lo] + d1] & 255, block[fmap[hi] + d1] & 255, block[fmap[lo + hi >>> 1] + d1] & 255);
            int unLo = lo;
            int unHi = hi;
            int ltLo = lo;
            int gtHi = hi;

            while (true) {
               if (unLo <= unHi) {
                  int n = (block[fmap[unLo] + d1] & 255) - med;
                  if (n == 0) {
                     int temp = fmap[unLo];
                     fmap[unLo++] = fmap[ltLo];
                     fmap[ltLo++] = temp;
                     continue;
                  }

                  if (n < 0) {
                     unLo++;
                     continue;
                  }
               }

               while (true) {
                  if (unLo <= unHi) {
                     int n = (block[fmap[unHi] + d1] & 255) - med;
                     if (n == 0) {
                        int temp = fmap[unHi];
                        fmap[unHi--] = fmap[gtHi];
                        fmap[gtHi--] = temp;
                        continue;
                     }

                     if (n > 0) {
                        unHi--;
                        continue;
                     }
                  }

                  if (unLo > unHi) {
                     if (gtHi < ltLo) {
                        stack_ll[sp] = lo;
                        stack_hh[sp] = hi;
                        stack_dd[sp] = d1;
                     } else {
                        int n = Math.min(ltLo - lo, unLo - ltLo);
                        vswap(fmap, lo, unLo - n, n);
                        int m = Math.min(hi - gtHi, gtHi - unHi);
                        vswap(fmap, unLo, hi - m + 1, m);
                        n = lo + unLo - ltLo - 1;
                        m = hi - (gtHi - unHi) + 1;
                        stack_ll[sp] = lo;
                        stack_hh[sp] = n;
                        stack_dd[sp] = d;
                        stack_ll[++sp] = n + 1;
                        stack_hh[sp] = m - 1;
                        stack_dd[sp] = d1;
                        stack_ll[++sp] = m;
                        stack_hh[sp] = hi;
                        stack_dd[sp] = d;
                     }

                     sp++;
                     continue label64;
                  }

                  int temp = fmap[unLo];
                  fmap[unLo++] = fmap[unHi];
                  fmap[unHi--] = temp;
                  break;
               }
            }
         } else if (this.mainSimpleSort(dataShadow, lo, hi, d, last)) {
            return;
         }
      }
   }

   private boolean mainSimpleSort(BZip2CompressorOutputStream.Data dataShadow, int lo, int hi, int d, int lastShadow) {
      int bigN = hi - lo + 1;
      if (bigN < 2) {
         return this.firstAttempt && this.workDone > this.workLimit;
      }

      int hp = 0;

      while (INCS[hp] < bigN) {
         hp++;
      }

      int[] fmap = dataShadow.fmap;
      char[] quadrant = this.quadrant;
      byte[] block = dataShadow.block;
      int lastPlus1 = lastShadow + 1;
      boolean firstAttemptShadow = this.firstAttempt;
      int workLimitShadow = this.workLimit;
      int workDoneShadow = this.workDone;

      label193:
      while (--hp >= 0) {
         int h = INCS[hp];
         int mj = lo + h - 1;
         int i = lo + h;

         while (i <= hi) {
            for (int k = 3; i <= hi && --k >= 0; i++) {
               int v = fmap[i];
               int vd = v + d;
               int j = i;
               boolean onceRunned = false;
               int a = 0;

               label185:
               while (true) {
                  if (onceRunned) {
                     fmap[j] = a;
                     if ((j -= h) <= mj) {
                        break;
                     }
                  } else {
                     onceRunned = true;
                  }

                  a = fmap[j - h];
                  int i1 = a + d;
                  int i2 = vd;
                  if (block[i1 + 1] == block[i2 + 1]) {
                     if (block[i1 + 2] == block[i2 + 2]) {
                        if (block[i1 + 3] == block[i2 + 3]) {
                           if (block[i1 + 4] == block[i2 + 4]) {
                              if (block[i1 + 5] == block[i2 + 5]) {
                                 i1 += 6;
                                 byte var10000 = block[i1];
                                 i2 += 6;
                                 if (var10000 == block[i2]) {
                                    int x = lastShadow;

                                    while (true) {
                                       if (x <= 0) {
                                          break label185;
                                       }

                                       x -= 4;
                                       if (block[i1 + 1] != block[i2 + 1]) {
                                          if ((block[i1 + 1] & 255) <= (block[i2 + 1] & 255)) {
                                             break label185;
                                          }
                                          break;
                                       }

                                       if (quadrant[i1] != quadrant[i2]) {
                                          if (quadrant[i1] <= quadrant[i2]) {
                                             break label185;
                                          }
                                          break;
                                       }

                                       if (block[i1 + 2] != block[i2 + 2]) {
                                          if ((block[i1 + 2] & 255) <= (block[i2 + 2] & 255)) {
                                             break label185;
                                          }
                                          break;
                                       }

                                       if (quadrant[i1 + 1] != quadrant[i2 + 1]) {
                                          if (quadrant[i1 + 1] <= quadrant[i2 + 1]) {
                                             break label185;
                                          }
                                          break;
                                       }

                                       if (block[i1 + 3] != block[i2 + 3]) {
                                          if ((block[i1 + 3] & 255) <= (block[i2 + 3] & 255)) {
                                             break label185;
                                          }
                                          break;
                                       }

                                       if (quadrant[i1 + 2] != quadrant[i2 + 2]) {
                                          if (quadrant[i1 + 2] <= quadrant[i2 + 2]) {
                                             break label185;
                                          }
                                          break;
                                       }

                                       if (block[i1 + 4] != block[i2 + 4]) {
                                          if ((block[i1 + 4] & 255) <= (block[i2 + 4] & 255)) {
                                             break label185;
                                          }
                                          break;
                                       }

                                       if (quadrant[i1 + 3] != quadrant[i2 + 3]) {
                                          if (quadrant[i1 + 3] <= quadrant[i2 + 3]) {
                                             break label185;
                                          }
                                          break;
                                       }

                                       i1 += 4;
                                       if (i1 >= lastPlus1) {
                                          i1 -= lastPlus1;
                                       }

                                       i2 += 4;
                                       if (i2 >= lastPlus1) {
                                          i2 -= lastPlus1;
                                       }

                                       workDoneShadow++;
                                    }
                                 } else if ((block[i1] & 255) <= (block[i2] & 255)) {
                                    break;
                                 }
                              } else if ((block[i1 + 5] & 255) <= (block[i2 + 5] & 255)) {
                                 break;
                              }
                           } else if ((block[i1 + 4] & 255) <= (block[i2 + 4] & 255)) {
                              break;
                           }
                        } else if ((block[i1 + 3] & 255) <= (block[i2 + 3] & 255)) {
                           break;
                        }
                     } else if ((block[i1 + 2] & 255) <= (block[i2 + 2] & 255)) {
                        break;
                     }
                  } else if ((block[i1 + 1] & 255) <= (block[i2 + 1] & 255)) {
                     break;
                  }
               }

               fmap[j] = v;
            }

            if (firstAttemptShadow && i <= hi && workDoneShadow > workLimitShadow) {
               break label193;
            }
         }
      }

      this.workDone = workDoneShadow;
      return firstAttemptShadow && workDoneShadow > workLimitShadow;
   }

   void mainSort(BZip2CompressorOutputStream.Data dataShadow, int lastShadow) {
      int[] runningOrder = this.mainSort_runningOrder;
      int[] copy = this.mainSort_copy;
      boolean[] bigDone = this.mainSort_bigDone;
      int[] ftab = this.ftab;
      byte[] block = dataShadow.block;
      int[] fmap = dataShadow.fmap;
      char[] quadrant = this.quadrant;
      int workLimitShadow = this.workLimit;
      boolean firstAttemptShadow = this.firstAttempt;
      Arrays.fill(ftab, 0);

      for (int i = 0; i < 20; i++) {
         block[lastShadow + i + 2] = block[i % (lastShadow + 1) + 1];
      }

      int i = lastShadow + 20 + 1;

      while (--i >= 0) {
         quadrant[i] = 0;
      }

      block[0] = block[lastShadow + 1];
      i = block[0] & 255;

      for (int ix = 0; ix <= lastShadow; ix++) {
         int c2 = block[ix + 1] & 255;
         ftab[(i << 8) + c2]++;
         i = c2;
      }

      for (int ix = 1; ix <= 65536; ix++) {
         ftab[ix] += ftab[ix - 1];
      }

      i = block[1] & 255;

      for (int ix = 0; ix < lastShadow; ix++) {
         int c2 = block[ix + 2] & 255;
         fmap[--ftab[(i << 8) + c2]] = ix;
         i = c2;
      }

      fmap[--ftab[((block[lastShadow + 1] & 255) << 8) + (block[1] & 255)]] = lastShadow;

      for (int ix = 256; --ix >= 0; runningOrder[ix] = ix) {
         bigDone[ix] = false;
      }

      int h = 364;

      while (h != 1) {
         h /= 3;

         for (int ix = h; ix <= 255; ix++) {
            int vv = runningOrder[ix];
            int a = ftab[vv + 1 << 8] - ftab[vv << 8];
            int b = h - 1;
            int j = ix;

            for (int ro = runningOrder[j - h]; ftab[ro + 1 << 8] - ftab[ro << 8] > a; ro = runningOrder[j - h]) {
               runningOrder[j] = ro;
               j -= h;
               if (j <= b) {
                  break;
               }
            }

            runningOrder[j] = vv;
         }
      }

      for (int ix = 0; ix <= 255; ix++) {
         int ss = runningOrder[ix];

         for (int j = 0; j <= 255; j++) {
            int sb = (ss << 8) + j;
            int ftab_sb = ftab[sb];
            if ((ftab_sb & 2097152) != 2097152) {
               int lo = ftab_sb & -2097153;
               int hi = (ftab[sb + 1] & -2097153) - 1;
               if (hi > lo) {
                  this.mainQSort3(dataShadow, lo, hi, 2, lastShadow);
                  if (firstAttemptShadow && this.workDone > workLimitShadow) {
                     return;
                  }
               }

               ftab[sb] = ftab_sb | 2097152;
            }
         }

         for (int j = 0; j <= 255; j++) {
            copy[j] = ftab[(j << 8) + ss] & -2097153;
         }

         int j = ftab[ss << 8] & -2097153;

         for (int hj = ftab[ss + 1 << 8] & -2097153; j < hj; j++) {
            int fmap_j = fmap[j];
            i = block[fmap_j] & 255;
            if (!bigDone[i]) {
               fmap[copy[i]] = fmap_j == 0 ? lastShadow : fmap_j - 1;
               copy[i]++;
            }
         }

         j = 256;

         while (--j >= 0) {
            ftab[(j << 8) + ss] = ftab[(j << 8) + ss] | 2097152;
         }

         bigDone[ss] = true;
         if (ix < 255) {
            j = ftab[ss << 8] & -2097153;
            int bbSize = (ftab[ss + 1 << 8] & -2097153) - j;
            int shifts = 0;

            while (bbSize >> shifts > 65534) {
               shifts++;
            }

            for (int jx = 0; jx < bbSize; jx++) {
               int a2update = fmap[j + jx];
               char qVal = (char)(jx >> shifts);
               quadrant[a2update] = qVal;
               if (a2update < 20) {
                  quadrant[a2update + lastShadow + 1] = qVal;
               }
            }
         }
      }
   }
}

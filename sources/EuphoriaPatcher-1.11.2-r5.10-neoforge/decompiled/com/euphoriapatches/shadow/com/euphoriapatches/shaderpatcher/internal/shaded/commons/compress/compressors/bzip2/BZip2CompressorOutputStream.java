package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.bzip2;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

public class BZip2CompressorOutputStream extends CompressorOutputStream<OutputStream> implements BZip2Constants {
   public static final int MIN_BLOCKSIZE = 1;
   public static final int MAX_BLOCKSIZE = 9;
   private static final int GREATER_ICOST = 15;
   private static final int LESSER_ICOST = 0;
   private int last;
   private final int blockSize100k;
   private int bsBuff;
   private int bsLive;
   private final CRC crc = new CRC();
   private int nInUse;
   private int nMTF;
   private int currentChar = -1;
   private int runLength;
   private int combinedCRC;
   private final int allowableBlockSize;
   private BZip2CompressorOutputStream.Data data;
   private BlockSort blockSorter;

   public static int chooseBlockSize(long inputLength) {
      return inputLength > 0L ? (int)Math.min(inputLength / 132000L + 1L, 9L) : 9;
   }

   private static void hbAssignCodes(int[] code, byte[] length, int minLen, int maxLen, int alphaSize) {
      int vec = 0;

      for (int n = minLen; n <= maxLen; n++) {
         for (int i = 0; i < alphaSize; i++) {
            if ((length[i] & 255) == n) {
               code[i] = vec++;
            }
         }

         vec <<= 1;
      }
   }

   private static void hbMakeCodeLengths(byte[] len, int[] freq, BZip2CompressorOutputStream.Data dat, int alphaSize, int maxLen) {
      int[] heap = dat.heap;
      int[] weight = dat.weight;
      int[] parent = dat.parent;
      int i = alphaSize;

      while (--i >= 0) {
         weight[i + 1] = (freq[i] == 0 ? 1 : freq[i]) << 8;
      }

      boolean tooLong = true;

      while (tooLong) {
         tooLong = false;
         int nNodes = alphaSize;
         int nHeap = 0;
         heap[0] = 0;
         weight[0] = 0;
         parent[0] = -2;

         for (int ix = 1; ix <= alphaSize; ix++) {
            parent[ix] = -1;
            heap[++nHeap] = ix;
            int zz = nHeap;

            int tmp;
            for (tmp = heap[zz]; weight[tmp] < weight[heap[zz >> 1]]; zz >>= 1) {
               heap[zz] = heap[zz >> 1];
            }

            heap[zz] = tmp;
         }

         while (nHeap > 1) {
            int n1 = heap[1];
            heap[1] = heap[nHeap];
            nHeap--;
            int yy = 0;
            int zz = 1;
            int tmp = heap[1];

            while (true) {
               yy = zz << 1;
               if (yy > nHeap) {
                  break;
               }

               if (yy < nHeap && weight[heap[yy + 1]] < weight[heap[yy]]) {
                  yy++;
               }

               if (weight[tmp] < weight[heap[yy]]) {
                  break;
               }

               heap[zz] = heap[yy];
               zz = yy;
            }

            heap[zz] = tmp;
            int n2 = heap[1];
            heap[1] = heap[nHeap];
            nHeap--;
            int var27 = 0;
            zz = 1;
            tmp = heap[1];

            while (true) {
               var27 = zz << 1;
               if (var27 > nHeap) {
                  break;
               }

               if (var27 < nHeap && weight[heap[var27 + 1]] < weight[heap[var27]]) {
                  var27++;
               }

               if (weight[tmp] < weight[heap[var27]]) {
                  break;
               }

               heap[zz] = heap[var27];
               zz = var27;
            }

            heap[zz] = tmp;
            parent[n1] = parent[n2] = ++nNodes;
            int weight_n1 = weight[n1];
            int weight_n2 = weight[n2];
            weight[nNodes] = (weight_n1 & -256) + (weight_n2 & -256) | 1 + Math.max(weight_n1 & 0xFF, weight_n2 & 0xFF);
            parent[nNodes] = -1;
            heap[++nHeap] = nNodes;
            int var37 = 0;
            zz = nHeap;
            var37 = heap[zz];

            for (int weight_tmp = weight[var37]; weight_tmp < weight[heap[zz >> 1]]; zz >>= 1) {
               heap[zz] = heap[zz >> 1];
            }

            heap[zz] = var37;
         }

         for (int ix = 1; ix <= alphaSize; ix++) {
            int j = 0;

            int parent_k;
            for (int k = ix; (parent_k = parent[k]) >= 0; j++) {
               k = parent_k;
            }

            len[ix - 1] = (byte)j;
            if (j > maxLen) {
               tooLong = true;
            }
         }

         if (tooLong) {
            for (int ix = 1; ix < alphaSize; ix++) {
               int j = weight[ix] >> 8;
               j = 1 + (j >> 1);
               weight[ix] = j << 8;
            }
         }
      }
   }

   public BZip2CompressorOutputStream(OutputStream out) throws IOException {
      this(out, 9);
   }

   public BZip2CompressorOutputStream(OutputStream out, int blockSize) throws IOException {
      super(out);
      if (blockSize < 1) {
         throw new IllegalArgumentException("blockSize(" + blockSize + ") < 1");
      }

      if (blockSize > 9) {
         throw new IllegalArgumentException("blockSize(" + blockSize + ") > 9");
      }

      this.blockSize100k = blockSize;
      this.allowableBlockSize = this.blockSize100k * 100000 - 20;
      this.init();
   }

   private void blockSort() {
      this.blockSorter.blockSort(this.data, this.last);
   }

   private void bsFinishedWithStream() throws IOException {
      while (this.bsLive > 0) {
         int ch = this.bsBuff >> 24;
         this.out.write(ch);
         this.bsBuff <<= 8;
         this.bsLive -= 8;
      }
   }

   private void bsPutInt(int u) throws IOException {
      this.bsW(8, u >> 24 & 0xFF);
      this.bsW(8, u >> 16 & 0xFF);
      this.bsW(8, u >> 8 & 0xFF);
      this.bsW(8, u & 0xFF);
   }

   private void bsPutUByte(int c) throws IOException {
      this.bsW(8, c);
   }

   private void bsW(int n, int v) throws IOException {
      OutputStream outShadow = this.out;
      int bsLiveShadow = this.bsLive;
      int bsBuffShadow = this.bsBuff;

      while (bsLiveShadow >= 8) {
         outShadow.write(bsBuffShadow >> 24);
         bsBuffShadow <<= 8;
         bsLiveShadow -= 8;
      }

      this.bsBuff = bsBuffShadow | v << 32 - bsLiveShadow - n;
      this.bsLive = bsLiveShadow + n;
   }

   @Override
   public void close() throws IOException {
      if (!this.isClosed()) {
         try {
            this.finish();
         } finally {
            super.close();
         }
      }
   }

   private void endBlock() throws IOException {
      int blockCRC = this.crc.getValue();
      this.combinedCRC = this.combinedCRC << 1 | this.combinedCRC >>> 31;
      this.combinedCRC ^= blockCRC;
      if (this.last != -1) {
         this.blockSort();
         this.bsPutUByte(49);
         this.bsPutUByte(65);
         this.bsPutUByte(89);
         this.bsPutUByte(38);
         this.bsPutUByte(83);
         this.bsPutUByte(89);
         this.bsPutInt(blockCRC);
         this.bsW(1, 0);
         this.moveToFrontCodeAndSend();
      }
   }

   private void endCompression() throws IOException {
      this.bsPutUByte(23);
      this.bsPutUByte(114);
      this.bsPutUByte(69);
      this.bsPutUByte(56);
      this.bsPutUByte(80);
      this.bsPutUByte(144);
      this.bsPutInt(this.combinedCRC);
      this.bsFinishedWithStream();
   }

   @Override
   public void finish() throws IOException {
      if (!this.isClosed()) {
         try {
            if (this.runLength > 0) {
               this.writeRun();
            }

            this.currentChar = -1;
            this.endBlock();
            this.endCompression();
         } finally {
            this.blockSorter = null;
            this.data = null;
         }
      }
   }

   @Override
   public void flush() throws IOException {
      if (this.out != null) {
         super.flush();
      }
   }

   private void generateMTFValues() {
      int lastShadow = this.last;
      BZip2CompressorOutputStream.Data dataShadow = this.data;
      boolean[] inUse = dataShadow.inUse;
      byte[] block = dataShadow.block;
      int[] fmap = dataShadow.fmap;
      char[] sfmap = dataShadow.sfmap;
      int[] mtfFreq = dataShadow.mtfFreq;
      byte[] unseqToSeq = dataShadow.unseqToSeq;
      byte[] yy = dataShadow.generateMTFValues_yy;
      int nInUseShadow = 0;

      for (int i = 0; i < 256; i++) {
         if (inUse[i]) {
            unseqToSeq[i] = (byte)nInUseShadow;
            nInUseShadow++;
         }
      }

      this.nInUse = nInUseShadow;
      int eob = nInUseShadow + 1;
      Arrays.fill(mtfFreq, 0, eob + 1, 0);
      int i = nInUseShadow;

      while (--i >= 0) {
         yy[i] = (byte)i;
      }

      i = 0;
      int zPend = 0;

      for (int ix = 0; ix <= lastShadow; ix++) {
         byte ll_i = unseqToSeq[block[fmap[ix]] & 0xFF];
         byte tmp = yy[0];
         int j = 0;

         while (ll_i != tmp) {
            j++;
            byte tmp2 = tmp;
            tmp = yy[j];
            yy[j] = tmp2;
         }

         yy[0] = tmp;
         if (j == 0) {
            zPend++;
         } else {
            if (zPend > 0) {
               zPend--;

               while (true) {
                  if ((zPend & 1) == 0) {
                     sfmap[i] = 0;
                     i++;
                     mtfFreq[0]++;
                  } else {
                     sfmap[i] = 1;
                     i++;
                     mtfFreq[1]++;
                  }

                  if (zPend < 2) {
                     zPend = 0;
                     break;
                  }

                  zPend = zPend - 2 >> 1;
               }
            }

            sfmap[i] = (char)(j + 1);
            i++;
            mtfFreq[j + 1]++;
         }
      }

      if (zPend > 0) {
         zPend--;

         while (true) {
            if ((zPend & 1) == 0) {
               sfmap[i] = 0;
               i++;
               mtfFreq[0]++;
            } else {
               sfmap[i] = 1;
               i++;
               mtfFreq[1]++;
            }

            if (zPend < 2) {
               break;
            }

            zPend = zPend - 2 >> 1;
         }
      }

      sfmap[i] = (char)eob;
      mtfFreq[eob]++;
      this.nMTF = i + 1;
   }

   public final int getBlockSize() {
      return this.blockSize100k;
   }

   private void init() throws IOException {
      this.bsPutUByte(66);
      this.bsPutUByte(90);
      this.data = new BZip2CompressorOutputStream.Data(this.blockSize100k);
      this.blockSorter = new BlockSort(this.data);
      this.bsPutUByte(104);
      this.bsPutUByte(48 + this.blockSize100k);
      this.combinedCRC = 0;
      this.initBlock();
   }

   private void initBlock() {
      this.crc.reset();
      this.last = -1;
      boolean[] inUse = this.data.inUse;
      int i = 256;

      while (--i >= 0) {
         inUse[i] = false;
      }
   }

   private void moveToFrontCodeAndSend() throws IOException {
      this.bsW(24, this.data.origPtr);
      this.generateMTFValues();
      this.sendMTFValues();
   }

   private void sendMTFValues() throws IOException {
      byte[][] len = this.data.sendMTFValues_len;
      int alphaSize = this.nInUse + 2;
      int t = 6;

      while (--t >= 0) {
         byte[] len_t = len[t];
         int v = alphaSize;

         while (--v >= 0) {
            len_t[v] = 15;
         }
      }

      t = this.nMTF < 200 ? 2 : (this.nMTF < 600 ? 3 : (this.nMTF < 1200 ? 4 : (this.nMTF < 2400 ? 5 : 6)));
      this.sendMTFValues0(t, alphaSize);
      int nSelectors = this.sendMTFValues1(t, alphaSize);
      this.sendMTFValues2(t, nSelectors);
      this.sendMTFValues3(t, alphaSize);
      this.sendMTFValues4();
      this.sendMTFValues5(t, nSelectors);
      this.sendMTFValues6(t, alphaSize);
      this.sendMTFValues7();
   }

   private void sendMTFValues0(int nGroups, int alphaSize) {
      byte[][] len = this.data.sendMTFValues_len;
      int[] mtfFreq = this.data.mtfFreq;
      int remF = this.nMTF;
      int gs = 0;

      for (int nPart = nGroups; nPart > 0; nPart--) {
         int tFreq = remF / nPart;
         int ge = gs - 1;
         int aFreq = 0;
         int a = alphaSize - 1;

         while (aFreq < tFreq && ge < a) {
            aFreq += mtfFreq[++ge];
         }

         if (ge > gs && nPart != nGroups && nPart != 1 && (nGroups - nPart & 1) != 0) {
            aFreq -= mtfFreq[ge--];
         }

         byte[] len_np = len[nPart - 1];
         int v = alphaSize;

         while (--v >= 0) {
            if (v >= gs && v <= ge) {
               len_np[v] = 0;
            } else {
               len_np[v] = 15;
            }
         }

         gs = ge + 1;
         remF -= aFreq;
      }
   }

   private int sendMTFValues1(int nGroups, int alphaSize) {
      BZip2CompressorOutputStream.Data dataShadow = this.data;
      int[][] rfreq = dataShadow.sendMTFValues_rfreq;
      int[] fave = dataShadow.sendMTFValues_fave;
      short[] cost = dataShadow.sendMTFValues_cost;
      char[] sfmap = dataShadow.sfmap;
      byte[] selector = dataShadow.selector;
      byte[][] len = dataShadow.sendMTFValues_len;
      byte[] len_0 = len[0];
      byte[] len_1 = len[1];
      byte[] len_2 = len[2];
      byte[] len_3 = len[3];
      byte[] len_4 = len[4];
      byte[] len_5 = len[5];
      int nMTFShadow = this.nMTF;
      int nSelectors = 0;

      for (int iter = 0; iter < 4; iter++) {
         int t = nGroups;

         while (--t >= 0) {
            fave[t] = 0;
            int[] rfreqt = rfreq[t];
            int i = alphaSize;

            while (--i >= 0) {
               rfreqt[i] = 0;
            }
         }

         nSelectors = 0;
         t = 0;

         while (t < this.nMTF) {
            int ge = Math.min(t + 50 - 1, nMTFShadow - 1);
            byte mask = -1;
            if (nGroups == 6) {
               short cost0 = 0;
               short cost1 = 0;
               short cost2 = 0;
               short cost3 = 0;
               short cost4 = 0;
               short cost5 = 0;

               for (int i = t; i <= ge; i++) {
                  int icv = sfmap[i];
                  cost0 += (short)(len_0[icv] & -1);
                  cost1 += (short)(len_1[icv] & -1);
                  cost2 += (short)(len_2[icv] & -1);
                  cost3 += (short)(len_3[icv] & -1);
                  cost4 += (short)(len_4[icv] & -1);
                  cost5 += (short)(len_5[icv] & -1);
               }

               cost[0] = cost0;
               cost[1] = cost1;
               cost[2] = cost2;
               cost[3] = cost3;
               cost[4] = cost4;
               cost[5] = cost5;
            } else {
               int tx = nGroups;

               while (--tx >= 0) {
                  cost[tx] = 0;
               }

               for (int i = t; i <= ge; i++) {
                  int icv = sfmap[i];
                  int txx = nGroups;

                  while (--txx >= 0) {
                     cost[txx] += (short)(len[txx][icv] & -1);
                  }
               }
            }

            int bt = -1;
            int tx = nGroups;
            int bc = 999999999;

            while (--tx >= 0) {
               int cost_t = cost[tx];
               if (cost_t < bc) {
                  bc = cost_t;
                  bt = tx;
               }
            }

            fave[bt]++;
            selector[nSelectors] = (byte)bt;
            nSelectors++;
            int[] rfreq_bt = rfreq[bt];

            for (int i = t; i <= ge; i++) {
               rfreq_bt[sfmap[i]]++;
            }

            t = ge + 1;
         }

         for (int tx = 0; tx < nGroups; tx++) {
            hbMakeCodeLengths(len[tx], rfreq[tx], this.data, alphaSize, 20);
         }
      }

      return nSelectors;
   }

   private void sendMTFValues2(int nGroups, int nSelectors) {
      BZip2CompressorOutputStream.Data dataShadow = this.data;
      byte[] pos = dataShadow.sendMTFValues2_pos;
      int i = nGroups;

      while (--i >= 0) {
         pos[i] = (byte)i;
      }

      for (int ix = 0; ix < nSelectors; ix++) {
         byte ll_i = dataShadow.selector[ix];
         byte tmp = pos[0];
         int j = 0;

         while (ll_i != tmp) {
            j++;
            byte tmp2 = tmp;
            tmp = pos[j];
            pos[j] = tmp2;
         }

         pos[0] = tmp;
         dataShadow.selectorMtf[ix] = (byte)j;
      }
   }

   private void sendMTFValues3(int nGroups, int alphaSize) {
      int[][] code = this.data.sendMTFValues_code;
      byte[][] len = this.data.sendMTFValues_len;

      for (int t = 0; t < nGroups; t++) {
         int minLen = 32;
         int maxLen = 0;
         byte[] len_t = len[t];
         int i = alphaSize;

         while (--i >= 0) {
            int l = len_t[i] & 255;
            if (l > maxLen) {
               maxLen = l;
            }

            if (l < minLen) {
               minLen = l;
            }
         }

         hbAssignCodes(code[t], len[t], minLen, maxLen, alphaSize);
      }
   }

   private void sendMTFValues4() throws IOException {
      boolean[] inUse = this.data.inUse;
      boolean[] inUse16 = this.data.sentMTFValues4_inUse16;
      int i = 16;

      while (--i >= 0) {
         inUse16[i] = false;
         int i16 = i * 16;
         int j = 16;

         while (--j >= 0) {
            if (inUse[i16 + j]) {
               inUse16[i] = true;
               break;
            }
         }
      }

      for (int ix = 0; ix < 16; ix++) {
         this.bsW(1, inUse16[ix] ? 1 : 0);
      }

      OutputStream outShadow = this.out;
      int bsLiveShadow = this.bsLive;
      int bsBuffShadow = this.bsBuff;

      for (int ix = 0; ix < 16; ix++) {
         if (inUse16[ix]) {
            int i16 = ix * 16;

            for (int j = 0; j < 16; j++) {
               while (bsLiveShadow >= 8) {
                  outShadow.write(bsBuffShadow >> 24);
                  bsBuffShadow <<= 8;
                  bsLiveShadow -= 8;
               }

               if (inUse[i16 + j]) {
                  bsBuffShadow |= 1 << 32 - bsLiveShadow - 1;
               }

               bsLiveShadow++;
            }
         }
      }

      this.bsBuff = bsBuffShadow;
      this.bsLive = bsLiveShadow;
   }

   private void sendMTFValues5(int nGroups, int nSelectors) throws IOException {
      this.bsW(3, nGroups);
      this.bsW(15, nSelectors);
      OutputStream outShadow = this.out;
      byte[] selectorMtf = this.data.selectorMtf;
      int bsLiveShadow = this.bsLive;
      int bsBuffShadow = this.bsBuff;

      for (int i = 0; i < nSelectors; i++) {
         int j = 0;

         for (int hj = selectorMtf[i] & 255; j < hj; j++) {
            while (bsLiveShadow >= 8) {
               outShadow.write(bsBuffShadow >> 24);
               bsBuffShadow <<= 8;
               bsLiveShadow -= 8;
            }

            bsBuffShadow |= 1 << 32 - bsLiveShadow - 1;
            bsLiveShadow++;
         }

         while (bsLiveShadow >= 8) {
            outShadow.write(bsBuffShadow >> 24);
            bsBuffShadow <<= 8;
            bsLiveShadow -= 8;
         }

         bsLiveShadow++;
      }

      this.bsBuff = bsBuffShadow;
      this.bsLive = bsLiveShadow;
   }

   private void sendMTFValues6(int nGroups, int alphaSize) throws IOException {
      byte[][] len = this.data.sendMTFValues_len;
      OutputStream outShadow = this.out;
      int bsLiveShadow = this.bsLive;
      int bsBuffShadow = this.bsBuff;

      for (int t = 0; t < nGroups; t++) {
         byte[] len_t = len[t];
         int curr = len_t[0] & 255;

         while (bsLiveShadow >= 8) {
            outShadow.write(bsBuffShadow >> 24);
            bsBuffShadow <<= 8;
            bsLiveShadow -= 8;
         }

         bsBuffShadow |= curr << 32 - bsLiveShadow - 5;
         bsLiveShadow += 5;

         for (int i = 0; i < alphaSize; i++) {
            int lti;
            for (lti = len_t[i] & 255; curr < lti; curr++) {
               while (bsLiveShadow >= 8) {
                  outShadow.write(bsBuffShadow >> 24);
                  bsBuffShadow <<= 8;
                  bsLiveShadow -= 8;
               }

               bsBuffShadow |= 2 << 32 - bsLiveShadow - 2;
               bsLiveShadow += 2;
            }

            while (curr > lti) {
               while (bsLiveShadow >= 8) {
                  outShadow.write(bsBuffShadow >> 24);
                  bsBuffShadow <<= 8;
                  bsLiveShadow -= 8;
               }

               bsBuffShadow |= 3 << 32 - bsLiveShadow - 2;
               bsLiveShadow += 2;
               curr--;
            }

            while (bsLiveShadow >= 8) {
               outShadow.write(bsBuffShadow >> 24);
               bsBuffShadow <<= 8;
               bsLiveShadow -= 8;
            }

            bsLiveShadow++;
         }
      }

      this.bsBuff = bsBuffShadow;
      this.bsLive = bsLiveShadow;
   }

   private void sendMTFValues7() throws IOException {
      BZip2CompressorOutputStream.Data dataShadow = this.data;
      byte[][] len = dataShadow.sendMTFValues_len;
      int[][] code = dataShadow.sendMTFValues_code;
      OutputStream outShadow = this.out;
      byte[] selector = dataShadow.selector;
      char[] sfmap = dataShadow.sfmap;
      int nMTFShadow = this.nMTF;
      int selCtr = 0;
      int bsLiveShadow = this.bsLive;
      int bsBuffShadow = this.bsBuff;

      for (int gs = 0; gs < nMTFShadow; selCtr++) {
         int ge = Math.min(gs + 50 - 1, nMTFShadow - 1);
         int selector_selCtr = selector[selCtr] & 255;
         int[] code_selCtr = code[selector_selCtr];
         byte[] len_selCtr = len[selector_selCtr];

         while (gs <= ge) {
            int sfmap_i = sfmap[gs];

            while (bsLiveShadow >= 8) {
               outShadow.write(bsBuffShadow >> 24);
               bsBuffShadow <<= 8;
               bsLiveShadow -= 8;
            }

            int n = len_selCtr[sfmap_i] & 255;
            bsBuffShadow |= code_selCtr[sfmap_i] << 32 - bsLiveShadow - n;
            bsLiveShadow += n;
            gs++;
         }

         gs = ge + 1;
      }

      this.bsBuff = bsBuffShadow;
      this.bsLive = bsLiveShadow;
   }

   @Override
   public void write(byte[] buf, int offs, int len) throws IOException {
      if (offs < 0) {
         throw new IndexOutOfBoundsException("offs(" + offs + ") < 0.");
      }

      if (len < 0) {
         throw new IndexOutOfBoundsException("len(" + len + ") < 0.");
      }

      if (offs + len > buf.length) {
         throw new IndexOutOfBoundsException("offs(" + offs + ") + len(" + len + ") > buf.length(" + buf.length + ").");
      }

      this.checkOpen();
      int hi = offs + len;

      while (offs < hi) {
         this.write0(buf[offs++]);
      }
   }

   @Override
   public void write(int b) throws IOException {
      this.checkOpen();
      this.write0(b);
   }

   private void write0(int b) throws IOException {
      if (this.currentChar != -1) {
         b &= 255;
         if (this.currentChar == b) {
            if (++this.runLength > 254) {
               this.writeRun();
               this.currentChar = -1;
               this.runLength = 0;
            }
         } else {
            this.writeRun();
            this.runLength = 1;
            this.currentChar = b;
         }
      } else {
         this.currentChar = b & 0xFF;
         this.runLength++;
      }
   }

   private void writeRun() throws IOException {
      int lastShadow = this.last;
      if (lastShadow < this.allowableBlockSize) {
         int currentCharShadow = this.currentChar;
         BZip2CompressorOutputStream.Data dataShadow = this.data;
         dataShadow.inUse[currentCharShadow] = true;
         byte ch = (byte)currentCharShadow;
         int runLengthShadow = this.runLength;
         this.crc.update(currentCharShadow, runLengthShadow);
         switch (runLengthShadow) {
            case 1:
               dataShadow.block[lastShadow + 2] = ch;
               this.last = lastShadow + 1;
               break;
            case 2:
               dataShadow.block[lastShadow + 2] = ch;
               dataShadow.block[lastShadow + 3] = ch;
               this.last = lastShadow + 2;
               break;
            case 3: {
               byte[] block = dataShadow.block;
               block[lastShadow + 2] = ch;
               block[lastShadow + 3] = ch;
               block[lastShadow + 4] = ch;
               this.last = lastShadow + 3;
               break;
            }
            default: {
               runLengthShadow -= 4;
               dataShadow.inUse[runLengthShadow] = true;
               byte[] block = dataShadow.block;
               block[lastShadow + 2] = ch;
               block[lastShadow + 3] = ch;
               block[lastShadow + 4] = ch;
               block[lastShadow + 5] = ch;
               block[lastShadow + 6] = (byte)runLengthShadow;
               this.last = lastShadow + 5;
            }
         }
      } else {
         this.endBlock();
         this.initBlock();
         this.writeRun();
      }
   }

   static final class Data {
      final boolean[] inUse = new boolean[256];
      final byte[] unseqToSeq = new byte[256];
      final int[] mtfFreq = new int[258];
      final byte[] selector = new byte[18002];
      final byte[] selectorMtf = new byte[18002];
      final byte[] generateMTFValues_yy = new byte[256];
      final byte[][] sendMTFValues_len = new byte[6][258];
      final int[][] sendMTFValues_rfreq = new int[6][258];
      final int[] sendMTFValues_fave = new int[6];
      final short[] sendMTFValues_cost = new short[6];
      final int[][] sendMTFValues_code = new int[6][258];
      final byte[] sendMTFValues2_pos = new byte[6];
      final boolean[] sentMTFValues4_inUse16 = new boolean[16];
      final int[] heap = new int[260];
      final int[] weight = new int[516];
      final int[] parent = new int[516];
      final byte[] block;
      final int[] fmap;
      final char[] sfmap;
      int origPtr;

      Data(int blockSize100k) {
         int n = blockSize100k * 100000;
         this.block = new byte[n + 1 + 20];
         this.fmap = new int[n];
         this.sfmap = new char[2 * n];
      }
   }
}

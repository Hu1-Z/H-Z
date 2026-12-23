package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.deflate64;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.BitInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.ByteUtils;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.ExactMath;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.ArrayFill;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteOrder;
import java.util.Arrays;

class HuffmanDecoder implements Closeable {
   private static final short[] RUN_LENGTH_TABLE = new short[]{
      96,
      128,
      160,
      192,
      224,
      256,
      288,
      320,
      353,
      417,
      481,
      545,
      610,
      738,
      866,
      994,
      1123,
      1379,
      1635,
      1891,
      2148,
      2660,
      3172,
      3684,
      4197,
      5221,
      6245,
      7269,
      112
   };
   private static final int[] DISTANCE_TABLE = new int[]{
      16,
      32,
      48,
      64,
      81,
      113,
      146,
      210,
      275,
      403,
      532,
      788,
      1045,
      1557,
      2070,
      3094,
      4119,
      6167,
      8216,
      12312,
      16409,
      24601,
      32794,
      49178,
      65563,
      98331,
      131100,
      196636,
      262173,
      393245,
      524318,
      786462
   };
   private static final int[] CODE_LENGTHS_ORDER = new int[]{16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15};
   private static final int[] FIXED_LITERALS = new int[288];
   private static final int[] FIXED_DISTANCE = ArrayFill.fill(new int[32], 5);
   private boolean finalBlock;
   private HuffmanDecoder.DecoderState state;
   private BitInputStream reader;
   private final InputStream in;
   private final HuffmanDecoder.DecodingMemory memory = new HuffmanDecoder.DecodingMemory();

   private static HuffmanDecoder.BinaryTreeNode buildTree(int[] litTable) {
      int[] literalCodes = getCodes(litTable);
      HuffmanDecoder.BinaryTreeNode root = new HuffmanDecoder.BinaryTreeNode(0);

      for (int i = 0; i < litTable.length; i++) {
         int len = litTable[i];
         if (len != 0) {
            HuffmanDecoder.BinaryTreeNode node = root;
            int lit = literalCodes[len - 1];

            for (int p = len - 1; p >= 0; p--) {
               int bit = lit & 1 << p;
               node = bit == 0 ? node.left() : node.right();
               if (node == null) {
                  throw new IllegalStateException("node doesn't exist in Huffman tree");
               }
            }

            node.leaf(i);
            literalCodes[len - 1]++;
         }
      }

      return root;
   }

   private static int[] getCodes(int[] litTable) {
      int max = 0;
      int[] blCount = new int[65];

      for (int aLitTable : litTable) {
         if (aLitTable < 0 || aLitTable > 64) {
            throw new IllegalArgumentException("Invalid code " + aLitTable + " in literal table");
         }

         max = Math.max(max, aLitTable);
         blCount[aLitTable]++;
      }

      blCount = Arrays.copyOf(blCount, max + 1);
      int code = 0;
      int[] nextCode = new int[max + 1];

      for (int i = 0; i <= max; i++) {
         code = code + blCount[i] << 1;
         nextCode[i] = code;
      }

      return nextCode;
   }

   private static int nextSymbol(BitInputStream reader, HuffmanDecoder.BinaryTreeNode tree) throws IOException {
      HuffmanDecoder.BinaryTreeNode node = tree;

      while (node != null && node.literal == -1) {
         long bit = readBits(reader, 1);
         node = bit == 0L ? node.leftNode : node.rightNode;
      }

      return node != null ? node.literal : -1;
   }

   private static void populateDynamicTables(BitInputStream reader, int[] literals, int[] distances) throws IOException {
      int codeLengths = (int)(readBits(reader, 4) + 4L);
      int[] codeLengthValues = new int[19];

      for (int cLen = 0; cLen < codeLengths; cLen++) {
         codeLengthValues[CODE_LENGTHS_ORDER[cLen]] = (int)readBits(reader, 3);
      }

      HuffmanDecoder.BinaryTreeNode codeLengthTree = buildTree(codeLengthValues);
      int[] auxBuffer = new int[literals.length + distances.length];
      int value = -1;
      int length = 0;
      int off = 0;

      while (off < auxBuffer.length) {
         if (length > 0) {
            auxBuffer[off++] = value;
            length--;
         } else {
            int symbol = nextSymbol(reader, codeLengthTree);
            if (symbol < 16) {
               value = symbol;
               auxBuffer[off++] = value;
            } else {
               switch (symbol) {
                  case 16:
                     length = (int)(readBits(reader, 2) + 3L);
                     break;
                  case 17:
                     value = 0;
                     length = (int)(readBits(reader, 3) + 3L);
                     break;
                  case 18:
                     value = 0;
                     length = (int)(readBits(reader, 7) + 11L);
               }
            }
         }
      }

      System.arraycopy(auxBuffer, 0, literals, 0, literals.length);
      System.arraycopy(auxBuffer, literals.length, distances, 0, distances.length);
   }

   private static long readBits(BitInputStream reader, int numBits) throws IOException {
      long r = reader.readBits(numBits);
      if (r == -1L) {
         throw new EOFException("Truncated Deflate64 Stream");
      } else {
         return r;
      }
   }

   HuffmanDecoder(InputStream in) {
      this.reader = new BitInputStream(in, ByteOrder.LITTLE_ENDIAN);
      this.in = in;
      this.state = new HuffmanDecoder.InitialState();
   }

   int available() throws IOException {
      return this.state.available();
   }

   @Override
   public void close() {
      this.state = new HuffmanDecoder.InitialState();
      this.reader = null;
   }

   public int decode(byte[] b) throws IOException {
      return this.decode(b, 0, b.length);
   }

   public int decode(byte[] b, int off, int len) throws IOException {
      while (!this.finalBlock || this.state.hasData()) {
         if (this.state.state() == HuffmanState.INITIAL) {
            this.finalBlock = this.readBits(1) == 1L;
            int mode = (int)this.readBits(2);
            switch (mode) {
               case 0:
                  this.switchToUncompressedState();
                  break;
               case 1:
                  this.state = new HuffmanDecoder.HuffmanCodes(HuffmanState.FIXED_CODES, FIXED_LITERALS, FIXED_DISTANCE);
                  break;
               case 2:
                  int[][] tables = this.readDynamicTables();
                  this.state = new HuffmanDecoder.HuffmanCodes(HuffmanState.DYNAMIC_CODES, tables[0], tables[1]);
                  break;
               default:
                  throw new IllegalStateException("Unsupported compression: " + mode);
            }
         } else {
            int r = this.state.read(b, off, len);
            if (r != 0) {
               return r;
            }
         }
      }

      return -1;
   }

   long getBytesRead() {
      return this.reader.getBytesRead();
   }

   private long readBits(int numBits) throws IOException {
      return readBits(this.reader, numBits);
   }

   private int[][] readDynamicTables() throws IOException {
      int[][] result = new int[2][];
      int literals = (int)(this.readBits(5) + 257L);
      result[0] = new int[literals];
      int distances = (int)(this.readBits(5) + 1L);
      result[1] = new int[distances];
      populateDynamicTables(this.reader, result[0], result[1]);
      return result;
   }

   private void switchToUncompressedState() throws IOException {
      this.reader.alignWithByteBoundary();
      long bLen = this.readBits(16);
      long bNLen = this.readBits(16);
      if (((bLen ^ 65535L) & 65535L) != bNLen) {
         throw new IllegalStateException("Illegal LEN / NLEN values");
      }

      this.state = new HuffmanDecoder.UncompressedState(bLen);
   }

   static {
      Arrays.fill(FIXED_LITERALS, 0, 144, 8);
      Arrays.fill(FIXED_LITERALS, 144, 256, 9);
      Arrays.fill(FIXED_LITERALS, 256, 280, 7);
      Arrays.fill(FIXED_LITERALS, 280, 288, 8);
   }

   private static final class BinaryTreeNode {
      private final int bits;
      int literal = -1;
      HuffmanDecoder.BinaryTreeNode leftNode;
      HuffmanDecoder.BinaryTreeNode rightNode;

      private BinaryTreeNode(int bits) {
         this.bits = bits;
      }

      void leaf(int symbol) {
         this.literal = symbol;
         this.leftNode = null;
         this.rightNode = null;
      }

      HuffmanDecoder.BinaryTreeNode left() {
         if (this.leftNode == null && this.literal == -1) {
            this.leftNode = new HuffmanDecoder.BinaryTreeNode(this.bits + 1);
         }

         return this.leftNode;
      }

      HuffmanDecoder.BinaryTreeNode right() {
         if (this.rightNode == null && this.literal == -1) {
            this.rightNode = new HuffmanDecoder.BinaryTreeNode(this.bits + 1);
         }

         return this.rightNode;
      }
   }

   private abstract static class DecoderState {
      private DecoderState() {
      }

      abstract int available() throws IOException;

      abstract boolean hasData();

      abstract int read(byte[] var1, int var2, int var3) throws IOException;

      abstract HuffmanState state();
   }

   private static final class DecodingMemory {
      private final byte[] memory;
      private final int mask;
      private int wHead;
      private boolean wrappedAround;

      private DecodingMemory() {
         this(16);
      }

      private DecodingMemory(int bits) {
         this.memory = new byte[1 << bits];
         this.mask = this.memory.length - 1;
      }

      byte add(byte b) {
         this.memory[this.wHead] = b;
         this.wHead = this.incCounter(this.wHead);
         return b;
      }

      void add(byte[] b, int off, int len) {
         for (int i = off; i < off + len; i++) {
            this.add(b[i]);
         }
      }

      private int incCounter(int counter) {
         int newCounter = counter + 1 & this.mask;
         if (!this.wrappedAround && newCounter < counter) {
            this.wrappedAround = true;
         }

         return newCounter;
      }

      void recordToBuffer(int distance, int length, byte[] buff) {
         if (distance > this.memory.length) {
            throw new IllegalStateException("Illegal distance parameter: " + distance);
         }

         int start = this.wHead - distance & this.mask;
         if (!this.wrappedAround && start >= this.wHead) {
            throw new IllegalStateException("Attempt to read beyond memory: dist=" + distance);
         }

         int i = 0;

         for (int pos = start; i < length; pos = this.incCounter(pos)) {
            buff[i] = this.add(this.memory[pos]);
            i++;
         }
      }
   }

   private final class HuffmanCodes extends HuffmanDecoder.DecoderState {
      private boolean endOfBlock;
      private final HuffmanState state;
      private final HuffmanDecoder.BinaryTreeNode lengthTree;
      private final HuffmanDecoder.BinaryTreeNode distanceTree;
      private int runBufferPos;
      private byte[] runBuffer = ByteUtils.EMPTY_BYTE_ARRAY;
      private int runBufferLength;

      HuffmanCodes(final HuffmanState state, final int[] lengths, final int[] distance) {
         this.state = state;
         this.lengthTree = HuffmanDecoder.buildTree(lengths);
         this.distanceTree = HuffmanDecoder.buildTree(distance);
      }

      @Override
      int available() {
         return this.runBufferLength - this.runBufferPos;
      }

      private int copyFromRunBuffer(byte[] b, int off, int len) {
         int bytesInBuffer = this.runBufferLength - this.runBufferPos;
         int copiedBytes = 0;
         if (bytesInBuffer > 0) {
            copiedBytes = Math.min(len, bytesInBuffer);
            System.arraycopy(this.runBuffer, this.runBufferPos, b, off, copiedBytes);
            this.runBufferPos += copiedBytes;
         }

         return copiedBytes;
      }

      private int decodeNext(byte[] b, int off, int len) throws IOException {
         if (this.endOfBlock) {
            return -1;
         }

         int result = this.copyFromRunBuffer(b, off, len);

         while (result < len) {
            int symbol = HuffmanDecoder.nextSymbol(HuffmanDecoder.this.reader, this.lengthTree);
            if (symbol < 256) {
               b[off + result++] = HuffmanDecoder.this.memory.add((byte)symbol);
            } else {
               if (symbol <= 256) {
                  this.endOfBlock = true;
                  return result;
               }

               int runMask = HuffmanDecoder.RUN_LENGTH_TABLE[symbol - 257];
               int run = runMask >>> 5;
               int runXtra = runMask & 31;
               run = ExactMath.add(run, HuffmanDecoder.this.readBits(runXtra));
               int distSym = HuffmanDecoder.nextSymbol(HuffmanDecoder.this.reader, this.distanceTree);
               int distMask = HuffmanDecoder.DISTANCE_TABLE[distSym];
               int dist = distMask >>> 4;
               int distXtra = distMask & 15;
               dist = ExactMath.add(dist, HuffmanDecoder.this.readBits(distXtra));
               if (this.runBuffer.length < run) {
                  this.runBuffer = new byte[run];
               }

               this.runBufferLength = run;
               this.runBufferPos = 0;
               HuffmanDecoder.this.memory.recordToBuffer(dist, run, this.runBuffer);
               result += this.copyFromRunBuffer(b, off + result, len - result);
            }
         }

         return result;
      }

      @Override
      boolean hasData() {
         return !this.endOfBlock;
      }

      @Override
      int read(byte[] b, int off, int len) throws IOException {
         return len == 0 ? 0 : this.decodeNext(b, off, len);
      }

      @Override
      HuffmanState state() {
         return this.endOfBlock ? HuffmanState.INITIAL : this.state;
      }
   }

   private static final class InitialState extends HuffmanDecoder.DecoderState {
      private InitialState() {
      }

      @Override
      int available() {
         return 0;
      }

      @Override
      boolean hasData() {
         return false;
      }

      @Override
      int read(byte[] b, int off, int len) throws IOException {
         if (len == 0) {
            return 0;
         } else {
            throw new IllegalStateException("Cannot read in this state");
         }
      }

      @Override
      HuffmanState state() {
         return HuffmanState.INITIAL;
      }
   }

   private final class UncompressedState extends HuffmanDecoder.DecoderState {
      private final long blockLength;
      private long read;

      private UncompressedState(final long blockLength) {
         this.blockLength = blockLength;
      }

      @Override
      int available() throws IOException {
         return (int)Math.min(this.blockLength - this.read, HuffmanDecoder.this.reader.bitsAvailable() / 8L);
      }

      @Override
      boolean hasData() {
         return this.read < this.blockLength;
      }

      @Override
      int read(byte[] b, int off, int len) throws IOException {
         if (len == 0) {
            return 0;
         }

         int max = (int)Math.min(this.blockLength - this.read, len);
         int readSoFar = 0;

         while (readSoFar < max) {
            int readNow;
            if (HuffmanDecoder.this.reader.bitsCached() > 0) {
               byte next = (byte)HuffmanDecoder.this.readBits(8);
               b[off + readSoFar] = HuffmanDecoder.this.memory.add(next);
               readNow = 1;
            } else {
               readNow = HuffmanDecoder.this.in.read(b, off + readSoFar, max - readSoFar);
               if (readNow == -1) {
                  throw new EOFException("Truncated Deflate64 Stream");
               }

               HuffmanDecoder.this.memory.add(b, off + readSoFar, readNow);
            }

            this.read += readNow;
            readSoFar += readNow;
         }

         return max;
      }

      @Override
      HuffmanState state() {
         return this.read < this.blockLength ? HuffmanState.STORED : HuffmanState.INITIAL;
      }
   }
}

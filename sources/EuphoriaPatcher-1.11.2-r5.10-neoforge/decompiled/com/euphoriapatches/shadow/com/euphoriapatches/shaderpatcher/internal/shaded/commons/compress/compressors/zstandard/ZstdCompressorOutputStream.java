package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.zstandard;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorOutputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.build.AbstractStreamBuilder;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.ArrayUtils;
import com.github.luben.zstd.ZstdOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class ZstdCompressorOutputStream extends CompressorOutputStream<ZstdOutputStream> {
   public static ZstdCompressorOutputStream.Builder builder() {
      return new ZstdCompressorOutputStream.Builder();
   }

   private static ZstdOutputStream toZstdOutputStream(ZstdCompressorOutputStream.Builder builder) throws IOException {
      OutputStream outputStream = builder.getOutputStream();
      return outputStream instanceof ZstdOutputStream
         ? (ZstdOutputStream)outputStream
         : new ZstdOutputStream(outputStream)
            .setChainLog(builder.chainLog)
            .setChecksum(builder.checksum)
            .setCloseFrameOnFlush(builder.closeFrameOnFlush)
            .setDict(builder.dict != null ? builder.dict : ArrayUtils.EMPTY_BYTE_ARRAY)
            .setHashLog(builder.hashLog)
            .setJobSize(builder.jobSize)
            .setLevel(builder.level)
            .setMinMatch(builder.minMatch)
            .setOverlapLog(builder.overlapLog)
            .setSearchLog(builder.searchLog)
            .setStrategy(builder.strategy)
            .setTargetLength(builder.targetLength)
            .setWindowLog(builder.windowLog)
            .setWorkers(builder.workers);
   }

   private ZstdCompressorOutputStream(ZstdCompressorOutputStream.Builder builder) throws IOException {
      super(toZstdOutputStream(builder));
   }

   public ZstdCompressorOutputStream(OutputStream outStream) throws IOException {
      this(builder().setOutputStream(outStream));
   }

   @Deprecated
   public ZstdCompressorOutputStream(OutputStream outStream, int level) throws IOException {
      this(builder().setOutputStream(outStream).setLevel(level));
   }

   @Deprecated
   public ZstdCompressorOutputStream(OutputStream outStream, int level, boolean closeFrameOnFlush) throws IOException {
      this(builder().setOutputStream(outStream).setLevel(level).setCloseFrameOnFlush(closeFrameOnFlush));
   }

   @Deprecated
   public ZstdCompressorOutputStream(OutputStream outStream, int level, boolean closeFrameOnFlush, boolean checksum) throws IOException {
      this(builder().setOutputStream(outStream).setLevel(level).setCloseFrameOnFlush(closeFrameOnFlush).setChecksum(checksum));
   }

   @Override
   public void write(byte[] buf, int off, int len) throws IOException {
      this.out.write(buf, off, len);
   }

   public static final class Builder extends AbstractStreamBuilder<ZstdCompressorOutputStream, ZstdCompressorOutputStream.Builder> {
      private int chainLog;
      private boolean checksum;
      private boolean closeFrameOnFlush;
      private byte[] dict;
      private int hashLog;
      private int jobSize;
      private int level = ZstdConstants.ZSTD_CLEVEL_DEFAULT;
      private int minMatch;
      private int overlapLog;
      private int searchLog;
      private int strategy;
      private int targetLength;
      private int windowLog;
      private int workers;

      public ZstdCompressorOutputStream get() throws IOException {
         return new ZstdCompressorOutputStream(this);
      }

      public ZstdCompressorOutputStream.Builder setChainLog(int chainLog) {
         this.chainLog = chainLog;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setChecksum(boolean checksum) {
         this.checksum = checksum;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setCloseFrameOnFlush(boolean closeFrameOnFlush) {
         this.closeFrameOnFlush = closeFrameOnFlush;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setDict(byte[] dict) {
         this.dict = dict;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setHashLog(int hashLog) {
         this.hashLog = hashLog;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setJobSize(int jobSize) {
         this.jobSize = jobSize;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setLevel(int level) {
         this.level = level;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setMinMatch(int minMatch) {
         this.minMatch = minMatch;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setOverlapLog(int overlapLog) {
         this.overlapLog = overlapLog;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setSearchLog(int searchLog) {
         this.searchLog = searchLog;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setStrategy(int strategy) {
         this.strategy = strategy;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setTargetLength(int targetLength) {
         this.targetLength = targetLength;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setWindowLog(int windowLog) {
         this.windowLog = windowLog;
         return this;
      }

      public ZstdCompressorOutputStream.Builder setWorkers(int workers) {
         this.workers = workers;
         return this;
      }
   }
}

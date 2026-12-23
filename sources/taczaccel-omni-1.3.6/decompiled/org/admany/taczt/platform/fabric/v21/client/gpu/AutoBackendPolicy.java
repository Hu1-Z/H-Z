package org.admany.taczt.platform.fabric.v21.client.gpu;

import java.util.Arrays;

public final class AutoBackendPolicy {
   private static final int BLOCK_FRAMES = 24;
   private static final int SETTLE_FRAMES = 4;
   private static final int PAIRS = 6;
   private final long[] block = new long[128];
   private final double[] ratios = new double[6];
   private int warm;
   private int phase;
   private int frames;
   private int count;
   private int pairs;
   private int wins;
   private long readyAt;
   private long recheckAt;
   private long blockStart;
   private final long minimumBlockNanos;
   private double cpuMedian;
   private boolean complete;
   private boolean useGpu;
   private boolean rejected;
   private long lastSeenFrame = -1L;

   public AutoBackendPolicy() {
      this(120, 2000000000L, 100000000L);
   }

   AutoBackendPolicy(int warmFrames, long warmNanos) {
      this(warmFrames, warmNanos, 0L);
   }

   AutoBackendPolicy(int warmFrames, long warmNanos, long minimumBlockNanos) {
      this.warm = warmFrames;
      this.readyAt = System.nanoTime() + warmNanos;
      this.minimumBlockNanos = minimumBlockNanos;
   }

   public boolean gpu() {
      return !this.complete && this.warm <= 0 ? (this.phase & 1) != 0 : this.useGpu;
   }

   public boolean complete() {
      return this.complete;
   }

   void observeFrame(long frame) {
      if (this.lastSeenFrame >= 0L && frame - this.lastSeenFrame > 1L && !this.complete) {
         this.restart(System.nanoTime());
      }

      this.lastSeenFrame = frame;
   }

   boolean activeIn(long frame) {
      return this.lastSeenFrame >= 0L && this.lastSeenFrame >= frame - 1L;
   }

   private void restart(long now) {
      this.complete = false;
      this.phase = this.frames = this.count = this.pairs = this.wins = 0;
      this.warm = 60;
      this.readyAt = now;
   }

   public void rejectGpu() {
      this.complete = this.rejected = true;
      this.useGpu = false;
   }

   public void record(long elapsed, boolean renderedGpu) {
      this.record(elapsed, renderedGpu, System.nanoTime());
   }

   void record(long elapsed, boolean renderedGpu, long now) {
      if (!this.rejected && elapsed > 0L) {
         if (this.complete) {
            if (now < this.recheckAt) {
               return;
            }

            this.restart(now);
         }

         if (now >= this.readyAt) {
            if (this.warm > 0) {
               this.warm--;
            } else if (renderedGpu == this.gpu()) {
               if (this.frames == 0) {
                  this.blockStart = now;
               }

               if (++this.frames > 4) {
                  this.block[this.count++ % this.block.length] = elapsed;
               }

               if (this.frames >= 24 && now - this.blockStart >= this.minimumBlockNanos) {
                  int samples = Math.min(this.count, this.block.length);
                  Arrays.sort(this.block, 0, samples);
                  double median = samples % 2 != 0 ? this.block[samples / 2] : this.block[samples / 2 - 1] / 2.0 + this.block[samples / 2] / 2.0;
                  if (!renderedGpu) {
                     this.cpuMedian = median;
                  } else {
                     this.ratios[this.pairs++] = median / this.cpuMedian;
                     if (median < this.cpuMedian * 0.97) {
                        this.wins++;
                     }
                  }

                  this.phase++;
                  this.frames = this.count = 0;
                  if (this.pairs == 6) {
                     Arrays.sort(this.ratios);
                     double ratio = (this.ratios[2] + this.ratios[3]) / 2.0;
                     this.useGpu = this.wins >= 5 && ratio < 0.97;
                     this.complete = true;
                     this.recheckAt = now + 60000000000L;
                  }
               }
            }
         }
      }
   }
}

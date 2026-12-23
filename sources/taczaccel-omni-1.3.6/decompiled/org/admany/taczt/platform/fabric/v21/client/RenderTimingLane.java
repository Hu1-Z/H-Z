package org.admany.taczt.platform.fabric.v21.client;

import java.util.Arrays;

final class RenderTimingLane {
   private static final int CAPACITY = 65536;
   private long[] samples;
   private int count;
   private int next;
   private long totalNanos;
   private long maximumNanos;

   void record(long started) {
      if (started != 0L) {
         if (this.samples == null) {
            this.samples = new long[65536];
         }

         long elapsed = Math.max(0L, System.nanoTime() - started);
         if (this.count == 65536) {
            long discarded = this.samples[this.next];
            this.totalNanos -= discarded;
            this.samples[this.next] = elapsed;
            this.totalNanos += elapsed;
         } else {
            this.samples[this.next] = elapsed;
            this.count++;
            this.totalNanos += elapsed;
         }

         this.next = (this.next + 1) % 65536;
      }
   }

   RenderTimingLane.Snapshot snapshotAndReset() {
      long[] copy = this.samples == null ? new long[0] : Arrays.copyOf(this.samples, this.count);
      Arrays.sort(copy);
      this.maximumNanos = this.count == 0 ? 0L : copy[this.count - 1];
      RenderTimingLane.Snapshot snapshot = new RenderTimingLane.Snapshot(
         this.count, this.totalNanos, this.maximumNanos, percentile(copy, 0.5), percentile(copy, 0.95), percentile(copy, 0.99)
      );
      this.count = 0;
      this.next = 0;
      this.totalNanos = 0L;
      this.maximumNanos = 0L;
      return snapshot;
   }

   private static double percentile(long[] values, double fraction) {
      if (values.length == 0) {
         return 0.0;
      }

      int index = Math.min(values.length - 1, (int)Math.ceil(values.length * fraction) - 1);
      return values[index] / 1000.0;
   }

   record Snapshot(long renders, long totalNanos, long maximumNanos, double p50Micros, double p95Micros, double p99Micros) {
      double averageMicros() {
         return this.renders == 0L ? 0.0 : this.totalNanos / 1000.0 / this.renders;
      }

      double totalMillis() {
         return this.totalNanos / 1000000.0;
      }

      double maximumMicros() {
         return this.maximumNanos / 1000.0;
      }
   }
}

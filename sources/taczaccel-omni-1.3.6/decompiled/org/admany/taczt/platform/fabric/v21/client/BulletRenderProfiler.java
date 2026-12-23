package org.admany.taczt.platform.fabric.v21.client;

public final class BulletRenderProfiler {
   private static final RenderTimingLane LANE = new RenderTimingLane();

   private BulletRenderProfiler() {
   }

   public static long begin() {
      return TacztClientBenchmark.isProfilingActive() ? System.nanoTime() : 0L;
   }

   public static void end(long started) {
      LANE.record(started);
   }

   public static BulletRenderProfiler.Snapshot snapshotAndReset() {
      RenderTimingLane.Snapshot snapshot = LANE.snapshotAndReset();
      return new BulletRenderProfiler.Snapshot(
         snapshot.renders(), snapshot.totalNanos(), snapshot.maximumNanos(), snapshot.p50Micros(), snapshot.p95Micros(), snapshot.p99Micros()
      );
   }

   public record Snapshot(long renders, long totalNanos, long maximumNanos, double p50Micros, double p95Micros, double p99Micros) {
      public double averageMicros() {
         return this.renders == 0L ? 0.0 : this.totalNanos / 1000.0 / this.renders;
      }

      public double totalMillis() {
         return this.totalNanos / 1000000.0;
      }

      public double maximumMicros() {
         return this.maximumNanos / 1000.0;
      }
   }
}

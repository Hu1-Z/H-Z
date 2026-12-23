package org.admany.taczt.platform.fabric.v21.client;

import java.util.Arrays;
import java.util.Locale;

public final class TacztClientBenchmark {
   private static final int MAX_SAMPLES = 36000;
   private static final long CAPTURE_NANOS = Math.max(5, Math.min(120, Integer.getInteger("taczt.benchmark.seconds", 30))) * 1000000000L;
   private static final long[] FRAME_NANOS = new long[36000];
   private static volatile boolean running;
   private static long renderStartNanos;
   private static long deadlineNanos;
   private static volatile TacztClientBenchmark.Summary completedSummary;
   private static int samples;
   private static int writeIndex;

   private TacztClientBenchmark() {
   }

   public static synchronized void start() {
      WholeFrameMetrics.reset();
      WholeFrameGpuTimers.reset();
      RenderPassProfiler.reset();
      running = true;
      renderStartNanos = 0L;
      samples = 0;
      writeIndex = 0;
      deadlineNanos = System.nanoTime() + CAPTURE_NANOS;
      completedSummary = null;
   }

   public static synchronized void stop() {
      running = false;
      renderStartNanos = 0L;
      deadlineNanos = 0L;
   }

   public static boolean isRunning() {
      return running;
   }

   public static boolean isProfilingActive() {
      return running && Boolean.getBoolean("taczt.profile.render");
   }

   public static void beginFrame() {
      if (running) {
         renderStartNanos = System.nanoTime();
      }
   }

   public static void endFrame() {
      if (running) {
         long started = renderStartNanos;
         if (started != 0L) {
            FRAME_NANOS[writeIndex] = System.nanoTime() - started;
            writeIndex = (writeIndex + 1) % 36000;
            if (samples < 36000) {
               samples++;
            }

            renderStartNanos = 0L;
            if (System.nanoTime() >= deadlineNanos) {
               running = false;
               deadlineNanos = 0L;
               completedSummary = summary();
            }
         }
      }
   }

   public static TacztClientBenchmark.Summary consumeCompletedSummary() {
      TacztClientBenchmark.Summary result = completedSummary;
      completedSummary = null;
      return result;
   }

   public static int captureSeconds() {
      return (int)(CAPTURE_NANOS / 1000000000L);
   }

   public static TacztClientBenchmark.Summary summary() {
      if (samples == 0) {
         return TacztClientBenchmark.Summary.empty();
      }

      long[] values = new long[samples];
      if (samples < 36000) {
         System.arraycopy(FRAME_NANOS, 0, values, 0, samples);
      } else {
         int tail = 36000 - writeIndex;
         System.arraycopy(FRAME_NANOS, writeIndex, values, 0, tail);
         System.arraycopy(FRAME_NANOS, 0, values, tail, writeIndex);
      }

      long total = 0L;
      int above16 = 0;
      int above33 = 0;
      int above50 = 0;
      int above100 = 0;

      for (long value : values) {
         total += value;
         if (value > 16670000L) {
            above16++;
         }

         if (value > 33330000L) {
            above33++;
         }

         if (value > 50000000L) {
            above50++;
         }

         if (value > 100000000L) {
            above100++;
         }
      }

      Arrays.sort(values);
      return new TacztClientBenchmark.Summary(
         samples,
         total / 1000000.0 / samples,
         percentile(values, 0.5),
         percentile(values, 0.95),
         percentile(values, 0.99),
         values[values.length - 1] / 1000000.0,
         above16,
         above33,
         above50,
         above100
      );
   }

   private static double percentile(long[] values, double percentile) {
      int index = Math.min(values.length - 1, (int)Math.ceil(percentile * values.length) - 1);
      return values[index] / 1000000.0;
   }

   public record Summary(
      int samples,
      double meanMillis,
      double p50Millis,
      double p95Millis,
      double p99Millis,
      double maxMillis,
      int above16Millis,
      int above33Millis,
      int above50Millis,
      int above100Millis
   ) {
      private static TacztClientBenchmark.Summary empty() {
         return new TacztClientBenchmark.Summary(0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0, 0, 0);
      }

      public String format() {
         return String.format(
            Locale.ROOT,
            "%d render-tick wall-time samples (outer frame cap/present wait excluded). Average %.3fms. Median %.3fms. P95 %.3fms. P99 %.3fms. Worst frame %.3fms. Frames over 16.67ms: %d. Over 33.33ms: %d. Over 50ms: %d. Over 100ms: %d.",
            this.samples,
            this.meanMillis,
            this.p50Millis,
            this.p95Millis,
            this.p99Millis,
            this.maxMillis,
            this.above16Millis,
            this.above33Millis,
            this.above50Millis,
            this.above100Millis
         );
      }
   }
}

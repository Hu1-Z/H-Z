package org.admany.taczt.platform.fabric.v21.client;

import java.lang.management.CompilationMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import java.util.Locale;

public final class WholeFrameMetrics {
   private static final ThreadMXBean THREADS = ManagementFactory.getThreadMXBean();
   private static final long[] FRAMES = new long[120000];
   private static int count;
   private static long previous;
   private static long cpuStart;
   private static long cpuEnd;
   private static long gcCountStart;
   private static long gcMillisStart;
   private static long compilationStart;

   private WholeFrameMetrics() {
   }

   public static void reset() {
      count = 0;
      previous = 0L;
      cpuStart = 0L;
      cpuEnd = 0L;
      gcCountStart = gcCount();
      gcMillisStart = gcMillis();
      compilationStart = compilationMillis();
   }

   private static long gcCount() {
      return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(bean -> Math.max(0L, bean.getCollectionCount())).sum();
   }

   private static long gcMillis() {
      return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(bean -> Math.max(0L, bean.getCollectionTime())).sum();
   }

   private static long compilationMillis() {
      CompilationMXBean bean = ManagementFactory.getCompilationMXBean();
      return bean != null && bean.isCompilationTimeMonitoringSupported() ? bean.getTotalCompilationTime() : 0L;
   }

   public static WholeFrameMetrics.RuntimeActivity runtimeActivity() {
      return new WholeFrameMetrics.RuntimeActivity(
         gcCount() - gcCountStart,
         gcMillis() - gcMillisStart,
         compilationMillis() - compilationStart,
         ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed()
      );
   }

   public static void boundary() {
      if (!TacztClientBenchmark.isRunning()) {
         previous = 0L;
      } else {
         long now = System.nanoTime();
         if (previous != 0L && count < FRAMES.length) {
            FRAMES[count++] = now - previous;
         }

         previous = now;
         if (THREADS.isCurrentThreadCpuTimeSupported()) {
            if (!THREADS.isThreadCpuTimeEnabled()) {
               THREADS.setThreadCpuTimeEnabled(true);
            }

            cpuEnd = THREADS.getCurrentThreadCpuTime();
            if (cpuStart == 0L) {
               cpuStart = cpuEnd;
            }
         }
      }
   }

   public static String report() {
      WholeFrameMetrics.Snapshot value = snapshot();
      return String.format(
         Locale.ROOT,
         "wholeFrames=%d P50=%.3fms P95=%.3fms P99=%.3fms renderThreadCPU=%.3fms",
         value.samples,
         value.p50Millis,
         value.p95Millis,
         value.p99Millis,
         value.renderThreadCpuMillis
      );
   }

   public static WholeFrameMetrics.Snapshot snapshot() {
      long[] values = Arrays.copyOf(FRAMES, count);
      Arrays.sort(values);
      double cpu = (cpuEnd - cpuStart) / 1000000.0;
      return new WholeFrameMetrics.Snapshot(
         count, percentile(values, 0.5), percentile(values, 0.95), percentile(values, 0.99), cpu, count == 0 ? 0.0 : cpu / count
      );
   }

   private static double percentile(long[] values, double p) {
      return values.length == 0 ? 0.0 : values[Math.min(values.length - 1, (int)Math.ceil(values.length * p) - 1)] / 1000000.0;
   }

   public record RuntimeActivity(long gcCollections, long gcMillis, long compilerMillis, long heapUsedBytes) {
   }

   public record Snapshot(int samples, double p50Millis, double p95Millis, double p99Millis, double renderThreadCpuMillis, double cpuMillisPerFrame) {
   }
}

package org.admany.taczt.platform.fabric.v21.client;

import java.util.Arrays;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

public final class WholeFrameGpuTimers {
   private static final boolean ENABLED = Boolean.getBoolean("taczt.profile.frameGpu");
   private static final int SLOTS = 128;
   private static final int[] QUERIES = new int[256];
   private static final int[] EPOCHS = new int[128];
   private static final long[] SAMPLES = new long[120000];
   private static boolean initialized;
   private static int head;
   private static int tail;
   private static int pending;
   private static int open = -1;
   private static int epoch;
   private static int count;
   private static int dropped;

   private WholeFrameGpuTimers() {
   }

   public static void reset() {
      epoch++;
      dropped = 0;
      count = 0;
   }

   public static void begin() {
      if (ENABLED && GL.getCapabilities().OpenGL33) {
         if (!initialized) {
            GL15.glGenQueries(QUERIES);
            initialized = true;
         }

         poll();
         if (TacztClientBenchmark.isRunning()) {
            if (pending == 128) {
               dropped++;
            } else {
               open = head;
               EPOCHS[open] = epoch;
               GL33.glQueryCounter(QUERIES[open * 2], 36392);
               head = (head + 1) % 128;
               pending++;
            }
         }
      }
   }

   public static void end() {
      if (open >= 0) {
         GL33.glQueryCounter(QUERIES[open * 2 + 1], 36392);
         open = -1;
      }
   }

   private static void poll() {
      for (int budget = 0; pending > 0 && budget < 32 && tail != open; budget++) {
         int end = QUERIES[tail * 2 + 1];
         if (GL15.glGetQueryObjecti(end, 34919) == 0) {
            break;
         }

         long elapsed = GL33.glGetQueryObjectui64(end, 34918) - GL33.glGetQueryObjectui64(QUERIES[tail * 2], 34918);
         if (EPOCHS[tail] == epoch && elapsed >= 0L && count < SAMPLES.length) {
            SAMPLES[count++] = elapsed;
         }

         tail = (tail + 1) % 128;
         pending--;
      }
   }

   public static WholeFrameGpuTimers.Snapshot snapshot() {
      long[] sorted = Arrays.copyOf(SAMPLES, count);
      Arrays.sort(sorted);
      double total = 0.0;

      for (long value : sorted) {
         total += value;
      }

      return new WholeFrameGpuTimers.Snapshot(
         ENABLED,
         count,
         count == 0 ? 0.0 : total / count / 1000000.0,
         percentile(sorted, 0.5),
         percentile(sorted, 0.95),
         percentile(sorted, 0.99),
         dropped,
         pending
      );
   }

   private static double percentile(long[] values, double fraction) {
      return values.length == 0 ? 0.0 : values[Math.min(values.length - 1, (int)Math.ceil(values.length * fraction) - 1)] / 1000000.0;
   }

   public static void close() {
      if (initialized) {
         GL15.glDeleteQueries(QUERIES);
      }

      initialized = false;
      pending = 0;
      tail = 0;
      head = 0;
      open = -1;
   }

   public record Snapshot(boolean enabled, int samples, double meanMillis, double p50Millis, double p95Millis, double p99Millis, int dropped, int pending) {
   }
}

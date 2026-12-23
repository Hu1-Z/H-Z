package org.admany.taczt.platform.fabric.v21.client;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

public final class RenderPassProfiler {
   public static final boolean ENABLED = Boolean.getBoolean("taczt.profile.passes");
   private static final int SLOTS = 2048;
   private static final int[] queries = new int[4096];
   private static final int[] epochs = new int[2048];
   private static final long[] starts = new long[2048];
   private static final long[] cpu = new long[2048];
   private static final String[] labels = new String[2048];
   private static final Map<String, RenderPassProfiler.Totals> totals = new LinkedHashMap<>();
   private static int head;
   private static int tail;
   private static int pending;
   private static int epoch;
   private static int dropped;
   private static long previousSubmitEnd;
   private static long submissionGaps;
   private static boolean initialized;

   private RenderPassProfiler() {
   }

   public static void reset() {
      epoch++;
      totals.clear();
      dropped = 0;
      submissionGaps = 0L;
      previousSubmitEnd = 0L;
   }

   public static int begin(String label) {
      if (ENABLED && TacztClientBenchmark.isRunning() && GL.getCapabilities().OpenGL33) {
         if (!initialized) {
            GL15.glGenQueries(queries);
            initialized = true;
         }

         if (pending == 2048) {
            dropped++;
            return -1;
         }

         int slot = head;
         head = (head + 1) % 2048;
         pending++;
         labels[slot] = label;
         epochs[slot] = epoch;
         cpu[slot] = -1L;
         starts[slot] = System.nanoTime();
         if (previousSubmitEnd != 0L) {
            submissionGaps = submissionGaps + Math.max(0L, starts[slot] - previousSubmitEnd);
         }

         previousSubmitEnd = 0L;
         GL33.glQueryCounter(queries[slot * 2], 36392);
         return slot;
      } else {
         return -1;
      }
   }

   public static void end(int slot) {
      if (slot >= 0) {
         GL33.glQueryCounter(queries[slot * 2 + 1], 36392);
         previousSubmitEnd = System.nanoTime();
         cpu[slot] = previousSubmitEnd - starts[slot];
      }
   }

   public static void poll() {
      previousSubmitEnd = 0L;
      if (initialized) {
         for (int budget = 0; pending > 0 && budget < 512 && cpu[tail] >= 0L && GL15.glGetQueryObjecti(queries[tail * 2 + 1], 34919) != 0; budget++) {
            long elapsed = GL33.glGetQueryObjectui64(queries[tail * 2 + 1], 34918) - GL33.glGetQueryObjectui64(queries[tail * 2], 34918);
            if (epochs[tail] == epoch && elapsed >= 0L) {
               String label = labels[tail];
               if (totals.size() < 128 || totals.containsKey(label)) {
                  RenderPassProfiler.Totals value = totals.computeIfAbsent(label, key -> new RenderPassProfiler.Totals());
                  value.samples++;
                  value.cpuNs = value.cpuNs + cpu[tail];
                  value.gpuNs += elapsed;
                  value.maxGpuNs = Math.max(value.maxGpuNs, elapsed);
               }
            }

            labels[tail] = null;
            tail = (tail + 1) % 2048;
            pending--;
         }
      }
   }

   public static Map<String, Object> snapshot() {
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("enabled", ENABLED);
      result.put("dropped", dropped);
      result.put("pending", pending);
      result.put("cpuBetweenInstrumentedSubmissionsNs", submissionGaps);
      result.put("passes", new LinkedHashMap<>(totals));
      return result;
   }

   public static void close() {
      if (initialized) {
         GL15.glDeleteQueries(queries);
      }

      initialized = false;
      pending = 0;
      tail = 0;
      head = 0;
      Arrays.fill(labels, null);
      reset();
   }

   private static final class Totals {
      long samples;
      long cpuNs;
      long gpuNs;
      long maxGpuNs;
   }
}

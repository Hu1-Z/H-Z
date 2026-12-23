package org.admany.taczt.platform.fabric.v21.client.gpu;

import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

public final class GpuStageTimers implements AutoCloseable {
   private static final int SLOTS = 256;
   private final int[] queries = new int[512];
   private final GpuStageTimers.Stage[] stages = new GpuStageTimers.Stage[256];
   private final long[] totals = new long[GpuStageTimers.Stage.values().length];
   private final long[] samples = new long[this.totals.length];
   private int head;
   private int tail;
   private int pending;
   public long dropped;

   public GpuStageTimers() {
      for (int i = 0; i < this.queries.length; i++) {
         this.queries[i] = GL15.glGenQueries();
      }
   }

   public int begin(GpuStageTimers.Stage stage) {
      if (this.pending == 256) {
         this.dropped++;
         return -1;
      } else {
         int slot = this.head;
         this.stages[slot] = stage;
         GL33.glQueryCounter(this.queries[slot * 2], 36392);
         this.head = (this.head + 1) % 256;
         this.pending++;
         return slot;
      }
   }

   public void end(int slot) {
      if (slot >= 0) {
         GL33.glQueryCounter(this.queries[slot * 2 + 1], 36392);
      }
   }

   public void poll() {
      for (int budget = 0; this.pending > 0 && budget < 32; budget++) {
         int end = this.queries[this.tail * 2 + 1];
         if (GL15.glGetQueryObjecti(end, 34919) == 0) {
            break;
         }

         long elapsed = GL33.glGetQueryObjectui64(end, 34918) - GL33.glGetQueryObjectui64(this.queries[this.tail * 2], 34918);
         int stage = this.stages[this.tail].ordinal();
         this.totals[stage] = this.totals[stage] + elapsed;
         this.samples[stage]++;
         this.tail = (this.tail + 1) % 256;
         this.pending--;
      }
   }

   public String stats() {
      return "gpuTransformNs="
         + this.totals[0]
         + " gpuTransformSamples="
         + this.samples[0]
         + " gpuDrawNs="
         + this.totals[1]
         + " gpuDrawSamples="
         + this.samples[1]
         + " gpuQueryDropped="
         + this.dropped;
   }

   @Override
   public void close() {
      for (int query : this.queries) {
         GL15.glDeleteQueries(query);
      }
   }

   public enum Stage {
      TRANSFORM,
      DRAW;
   }
}

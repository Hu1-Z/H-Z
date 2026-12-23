package org.admany.quantified.core.common.opencl.gpu.task;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.admany.quantified.core.common.opencl.gpu.GPUMonitor;

public final class GPUTaskTracker {
   private final AtomicLong activeVramBytes = new AtomicLong();
   private final AtomicInteger activeComputeUnits = new AtomicInteger();
   private final AtomicInteger fallbackHeat = new AtomicInteger();
   private final AtomicLong lastTaskActivityMs = new AtomicLong(System.currentTimeMillis());

   public long estimatedActiveVramBytes() {
      return Math.max(0L, this.activeVramBytes.get());
   }

   public GPUMonitor.TaskSample beginTask(long estimatedVramBytes, int estimatedComputeUnits) {
      long vram = Math.max(0L, estimatedVramBytes);
      int compute = Math.max(1, estimatedComputeUnits);
      this.activeVramBytes.addAndGet(vram);
      this.activeComputeUnits.addAndGet(compute);
      this.lastTaskActivityMs.set(System.currentTimeMillis());
      return new GPUMonitor.TaskSample(vram, compute, System.nanoTime());
   }

   public void endTask(GPUMonitor.TaskSample sample) {
      if (sample != null) {
         this.activeVramBytes.updateAndGet(current -> Math.max(0L, current - sample.estimatedVramBytes()));
         this.activeComputeUnits.updateAndGet(current -> Math.max(0, current - sample.estimatedComputeUnits()));
         this.lastTaskActivityMs.set(System.currentTimeMillis());
      }
   }

   public void recordFallback() {
      this.fallbackHeat.addAndGet(2);
      this.lastTaskActivityMs.set(System.currentTimeMillis());
   }

   public void clearTracking() {
      this.activeVramBytes.set(0L);
      this.activeComputeUnits.set(0);
      this.fallbackHeat.set(0);
      this.lastTaskActivityMs.set(System.currentTimeMillis());
   }

   public long getActiveVramBytes() {
      return this.activeVramBytes.get();
   }

   public int getActiveComputeUnits() {
      return this.activeComputeUnits.get();
   }

   public int getFallbackHeat() {
      return this.fallbackHeat.getAndUpdate(existing -> existing > 0 ? existing - 1 : 0);
   }

   public long getLastTaskActivityMs() {
      return this.lastTaskActivityMs.get();
   }
}

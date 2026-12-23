package org.admany.quantified.core.common.opencl.gpu.memory;

import java.util.concurrent.atomic.AtomicLong;

public final class GPUMemoryManager {
   private static final double BASE_BUDGET_FRACTION = 0.25;
   private static final double PRESSURE_THRESHOLD = 0.75;
   private static final double BUFFER_FRACTION = 0.05;
   private static final double MIN_BUDGET_FRACTION = 0.05;
   private static final long MIN_ABSOLUTE_BUDGET_BYTES = 67108864L;
   private static final long FALLBACK_TOTAL_BYTES = 2147483648L;
   private final AtomicLong baselineUsedVramBytes = new AtomicLong(-1L);
   private volatile long detectedTotalVramBytes = 2147483648L;
   private volatile long apiBudgetBytes = computeBaseBudget(2147483648L);

   public long getConfiguredVramBytes() {
      return this.detectedTotalVramBytes;
   }

   public long getTotalVramBytes() {
      return this.apiBudgetBytes;
   }

   public void configureVram(long detectedVramBytes) {
      if (detectedVramBytes <= 0L) {
         detectedVramBytes = this.detectedTotalVramBytes > 0L ? this.detectedTotalVramBytes : 2147483648L;
      }

      this.detectedTotalVramBytes = detectedVramBytes;
      this.apiBudgetBytes = computeBaseBudget(detectedVramBytes);
      this.baselineUsedVramBytes.set(-1L);
   }

   public GPUMemoryManager.BudgetSnapshot evaluate(long observedUsedBytes) {
      long gpuTotal = this.detectedTotalVramBytes > 0L ? this.detectedTotalVramBytes : 2147483648L;
      long clampedUsed = Math.max(0L, Math.min(observedUsedBytes, gpuTotal));
      double systemUsageRatio = gpuTotal > 0L ? (double)clampedUsed / gpuTotal : 0.0;
      double targetFraction = 0.25;
      if (systemUsageRatio > 0.75) {
         double availableFraction = Math.max(0.0, 1.0 - systemUsageRatio);
         double downscaled = Math.max(0.05, availableFraction - 0.05);
         targetFraction = Math.min(0.25, downscaled);
      }

      targetFraction = Math.max(0.05, Math.min(0.25, targetFraction));
      long minBudget = computeMinimumBudget(gpuTotal);
      long baseBudget = computeBaseBudget(gpuTotal);
      long targetBudget = Math.max(minBudget, (long)Math.floor(gpuTotal * targetFraction));
      this.apiBudgetBytes = Math.max(minBudget, Math.min(baseBudget, targetBudget));
      return new GPUMemoryManager.BudgetSnapshot(gpuTotal, this.apiBudgetBytes, systemUsageRatio);
   }

   public void updateBaseline(long usedBytes) {
      long baseline = this.baselineUsedVramBytes.get();
      if (baseline < 0L || usedBytes < baseline) {
         long newBaseline = Math.min(usedBytes, this.detectedTotalVramBytes);
         this.baselineUsedVramBytes.set(newBaseline);
      }
   }

   public long getAdjustedUsed(long usedBytes) {
      long baseline = this.baselineUsedVramBytes.get();
      if (baseline < 0L) {
         long newBaseline = Math.min(usedBytes, this.detectedTotalVramBytes);
         this.baselineUsedVramBytes.set(newBaseline);
         baseline = newBaseline;
      }

      long adjustedUsed = usedBytes - baseline;
      if (adjustedUsed < 0L) {
         adjustedUsed = 0L;
      }

      return adjustedUsed;
   }

   public void resetBaseline() {
      this.baselineUsedVramBytes.set(-1L);
   }

   private static long computeBaseBudget(long totalBytes) {
      if (totalBytes <= 0L) {
         return Math.max(67108864L, (long)Math.floor(5.368709E8F));
      }

      long budget = (long)Math.floor(totalBytes * 0.25);
      long minBudget = computeMinimumBudget(totalBytes);
      return Math.max(minBudget, Math.min(totalBytes, budget));
   }

   private static long computeMinimumBudget(long totalBytes) {
      long fractionBudget = (long)Math.floor(totalBytes * 0.05);
      return Math.max(67108864L, fractionBudget);
   }

   public record BudgetSnapshot(long gpuTotalBytes, long apiBudgetBytes, double systemUsageRatio) {
   }
}

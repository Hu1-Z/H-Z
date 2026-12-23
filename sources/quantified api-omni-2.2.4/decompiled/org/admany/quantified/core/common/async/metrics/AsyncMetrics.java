package org.admany.quantified.core.common.async.metrics;

import java.util.concurrent.atomic.LongAdder;

public final class AsyncMetrics {
   private final LongAdder requests = new LongAdder();
   private final LongAdder cacheHits = new LongAdder();
   private final LongAdder tasksCreated = new LongAdder();
   private final LongAdder successes = new LongAdder();
   private final LongAdder failures = new LongAdder();
   private final LongAdder coalesced = new LongAdder();
   private final LongAdder totalComputeTimeNanos = new LongAdder();
   private final LongAdder rejectedSubmissions = new LongAdder();
   private final LongAdder threadSafetyViolations = new LongAdder();
   private final LongAdder typeDefaults = new LongAdder();
   private final LongAdder scoreSanitisations = new LongAdder();
   private final LongAdder safetyOverrides = new LongAdder();
   private final LongAdder timeouts = new LongAdder();
   private final LongAdder cancellations = new LongAdder();

   public void incrementRequests() {
      this.requests.increment();
   }

   public void incrementCacheHits() {
      this.cacheHits.increment();
   }

   public void incrementTasksCreated() {
      this.tasksCreated.increment();
   }

   public void recordSuccess(long durationNanos) {
      this.successes.increment();
      if (durationNanos > 0L) {
         this.totalComputeTimeNanos.add(durationNanos);
      }
   }

   public void recordFailure() {
      this.failures.increment();
   }

   public void incrementCoalesced() {
      this.coalesced.increment();
   }

   public void recordRejectedSubmission() {
      this.rejectedSubmissions.increment();
   }

   public void recordThreadSafetyViolation() {
      this.threadSafetyViolations.increment();
   }

   public void recordTypeDefaulted() {
      this.typeDefaults.increment();
   }

   public void recordScoreSanitised() {
      this.scoreSanitisations.increment();
   }

   public void recordSafetyOverride() {
      this.safetyOverrides.increment();
   }

   public void recordTimeout() {
      this.timeouts.increment();
   }

   public void recordCancellation() {
      this.cancellations.increment();
   }

   public long requests() {
      return this.requests.sum();
   }

   public long cacheHits() {
      return this.cacheHits.sum();
   }

   public long tasksCreated() {
      return this.tasksCreated.sum();
   }

   public long successes() {
      return this.successes.sum();
   }

   public long failures() {
      return this.failures.sum();
   }

   public long coalesced() {
      return this.coalesced.sum();
   }

   public long rejectedSubmissions() {
      return this.rejectedSubmissions.sum();
   }

   public long threadSafetyViolations() {
      return this.threadSafetyViolations.sum();
   }

   public long typeDefaults() {
      return this.typeDefaults.sum();
   }

   public long scoreSanitisations() {
      return this.scoreSanitisations.sum();
   }

   public long safetyOverrides() {
      return this.safetyOverrides.sum();
   }

   public long timeouts() {
      return this.timeouts.sum();
   }

   public long cancellations() {
      return this.cancellations.sum();
   }

   public double averageComputeMillis() {
      long successCount = this.successes.sum();
      return successCount == 0L ? 0.0 : this.totalComputeTimeNanos.sum() / 1000000.0 / successCount;
   }

   public AsyncMetrics.AsyncMetricsSnapshot snapshot(int cacheSize) {
      return new AsyncMetrics.AsyncMetricsSnapshot(
         this.requests(),
         this.cacheHits(),
         this.tasksCreated(),
         this.successes(),
         this.failures(),
         this.coalesced(),
         this.averageComputeMillis(),
         cacheSize,
         this.threadSafetyViolations(),
         this.rejectedSubmissions(),
         this.typeDefaults(),
         this.scoreSanitisations(),
         this.safetyOverrides(),
         this.timeouts(),
         this.cancellations()
      );
   }

   public record AsyncMetricsSnapshot(
      long requests,
      long cacheHits,
      long tasksCreated,
      long successes,
      long failures,
      long coalesced,
      double averageComputeMillis,
      int cacheSize,
      long threadSafetyViolations,
      long rejectedSubmissions,
      long typeDefaults,
      long scoreSanitisations,
      long safetyOverrides,
      long timeouts,
      long cancellations
   ) {
   }
}

package org.admany.quantified.core.common.async.task;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public final class PriorityTask implements Comparable<PriorityTask> {
   private final long taskKey;
   private final PriorityTaskType type;
   private final Runnable payload;
   private final long enqueuedAtNanos;
   private final TaskMetadata metadata;
   private final String modId;
   private volatile double score;
   private final AtomicBoolean superseded = new AtomicBoolean(false);
   private final Runnable onDrop;

   public PriorityTask(long taskKey, PriorityTaskType type, double score, Runnable payload) {
      this(taskKey, type, score, payload, TaskMetadata.DEFAULT, "");
   }

   public PriorityTask(long taskKey, PriorityTaskType type, double score, Runnable payload, TaskMetadata metadata) {
      this(taskKey, type, score, payload, metadata, "");
   }

   public PriorityTask(long taskKey, PriorityTaskType type, double score, Runnable payload, TaskMetadata metadata, String modId) {
      this(taskKey, type, score, payload, metadata, modId, null);
   }

   public PriorityTask(long taskKey, PriorityTaskType type, double score, Runnable payload, TaskMetadata metadata, String modId, Runnable onDrop) {
      this.taskKey = taskKey;
      this.type = Objects.requireNonNull(type, "type");
      this.payload = Objects.requireNonNull(payload, "payload");
      this.metadata = Objects.requireNonNull(metadata, "metadata");
      this.modId = Objects.requireNonNullElse(modId, "");
      this.score = score;
      this.enqueuedAtNanos = System.nanoTime();
      this.onDrop = onDrop;
   }

   public void notifyDrop() {
      if (this.onDrop != null) {
         try {
            this.onDrop.run();
         } catch (Throwable var2) {
         }
      }
   }

   public long taskKey() {
      return this.taskKey;
   }

   public PriorityTaskType type() {
      return this.type;
   }

   public Runnable payload() {
      return this.payload;
   }

   public double score() {
      return this.score;
   }

   public TaskMetadata metadata() {
      return this.metadata;
   }

   public String modId() {
      return this.modId;
   }

   public void adjustScore(double delta) {
      this.score += delta;
   }

   public void markSuperseded() {
      this.superseded.set(true);
   }

   public boolean isSuperseded() {
      return this.superseded.get();
   }

   public long enqueuedAtNanos() {
      return this.enqueuedAtNanos;
   }

   public int compareTo(PriorityTask other) {
      return -Double.compare(this.score, other.score);
   }
}

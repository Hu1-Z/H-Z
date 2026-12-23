package org.admany.quantified.core.common.async.task;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public final class TaskMetadata {
   public static final TaskMetadata DEFAULT = builder().build();
   public static final TaskMetadata NON_BATCHABLE = builder().batchable(false).build();
   private final double estimatedCost;
   private final boolean batchable;
   private final boolean gpuPreferred;
   private final boolean gpuRequired;
   private final int preferredBatchSize;
   private final int maximumBatchSize;
   private final String affinityKey;
   private final TaskMetadata.GpuBatchWorkload gpuWorkload;

   private TaskMetadata(TaskMetadata.Builder builder) {
      this.estimatedCost = Math.max(0.0, builder.estimatedCost);
      this.batchable = builder.batchable;
      this.gpuPreferred = builder.gpuPreferred || builder.gpuRequired;
      this.gpuRequired = builder.gpuRequired;
      if (builder.batchable) {
         int preferred = Math.max(1, builder.preferredBatchSize);
         int max = Math.max(preferred, builder.maximumBatchSize);
         this.preferredBatchSize = preferred;
         this.maximumBatchSize = max;
      } else {
         this.preferredBatchSize = 1;
         this.maximumBatchSize = 1;
      }

      this.affinityKey = Objects.requireNonNullElse(builder.affinityKey, "");
      this.gpuWorkload = builder.gpuWorkload;
   }

   public double estimatedCost() {
      return this.estimatedCost;
   }

   public boolean batchable() {
      return this.batchable;
   }

   public boolean gpuPreferred() {
      return this.gpuPreferred;
   }

   public boolean gpuRequired() {
      return this.gpuRequired;
   }

   public int preferredBatchSize() {
      return this.preferredBatchSize;
   }

   public int maximumBatchSize() {
      return this.maximumBatchSize;
   }

   public String affinityKey() {
      return this.affinityKey;
   }

   public Optional<TaskMetadata.GpuBatchWorkload> gpuWorkload() {
      return Optional.ofNullable(this.gpuWorkload);
   }

   public TaskMetadata.Builder toBuilder() {
      return new TaskMetadata.Builder(this);
   }

   public static TaskMetadata.Builder builder() {
      return new TaskMetadata.Builder();
   }

   public static TaskMetadata batchableAffinity(String affinityKey, int preferredBatchSize, int maximumBatchSize) {
      TaskMetadata.Builder builder = new TaskMetadata.Builder();
      builder.affinityKey(affinityKey);
      builder.batchable(true);
      builder.preferredBatchSize(preferredBatchSize);
      builder.maximumBatchSize(maximumBatchSize);
      return new TaskMetadata(builder);
   }

   public static TaskMetadata merge(TaskMetadata current, TaskMetadata incoming) {
      if (incoming == null) {
         return current;
      }

      if (current == null || current == DEFAULT) {
         return incoming;
      }

      if (incoming == DEFAULT) {
         return current;
      }

      TaskMetadata.Builder builder = current.toBuilder();
      builder.estimatedCost(Math.max(current.estimatedCost(), incoming.estimatedCost()));
      builder.batchable(current.batchable() && incoming.batchable());
      if (incoming.gpuRequired()) {
         builder.gpuRequired(true);
      } else if (incoming.gpuPreferred()) {
         builder.gpuPreferred(true);
      }

      builder.preferredBatchSize(Math.max(current.preferredBatchSize(), incoming.preferredBatchSize()));
      builder.maximumBatchSize(Math.max(current.maximumBatchSize(), incoming.maximumBatchSize()));
      if (!incoming.affinityKey().isEmpty()) {
         builder.affinityKey(incoming.affinityKey());
      }

      if (incoming.gpuWorkload != null) {
         builder.gpuWorkload(incoming.gpuWorkload);
      }

      return builder.build();
   }

   public static final class Builder {
      private double estimatedCost = 1.0;
      private boolean batchable = true;
      private boolean gpuPreferred;
      private boolean gpuRequired;
      private int preferredBatchSize = 32;
      private int maximumBatchSize = 128;
      private String affinityKey = "";
      private TaskMetadata.GpuBatchWorkload gpuWorkload;

      private Builder() {
      }

      private Builder(TaskMetadata metadata) {
         this.estimatedCost = metadata.estimatedCost;
         this.batchable = metadata.batchable;
         this.gpuPreferred = metadata.gpuPreferred;
         this.gpuRequired = metadata.gpuRequired;
         this.preferredBatchSize = metadata.preferredBatchSize;
         this.maximumBatchSize = metadata.maximumBatchSize;
         this.affinityKey = metadata.affinityKey;
         this.gpuWorkload = metadata.gpuWorkload;
      }

      public TaskMetadata.Builder estimatedCost(double estimatedCost) {
         this.estimatedCost = Math.max(0.0, estimatedCost);
         return this;
      }

      public TaskMetadata.Builder batchable(boolean batchable) {
         this.batchable = batchable;
         return this;
      }

      public TaskMetadata.Builder gpuPreferred(boolean gpuPreferred) {
         this.gpuPreferred = gpuPreferred;
         return this;
      }

      public TaskMetadata.Builder gpuRequired(boolean gpuRequired) {
         this.gpuRequired = gpuRequired;
         return this;
      }

      public TaskMetadata.Builder preferredBatchSize(int preferredBatchSize) {
         this.preferredBatchSize = preferredBatchSize;
         return this;
      }

      public TaskMetadata.Builder maximumBatchSize(int maximumBatchSize) {
         this.maximumBatchSize = maximumBatchSize;
         return this;
      }

      public TaskMetadata.Builder affinityKey(String affinityKey) {
         this.affinityKey = affinityKey;
         return this;
      }

      public TaskMetadata.Builder gpuWorkload(TaskMetadata.GpuBatchWorkload gpuWorkload) {
         this.gpuWorkload = gpuWorkload;
         return this;
      }

      public TaskMetadata build() {
         return new TaskMetadata(this);
      }
   }

   @FunctionalInterface
   public interface GpuBatchWorkload {
      CompletableFuture<Void> submit(String var1, List<PriorityTask> var2, TaskMetadata var3);
   }
}

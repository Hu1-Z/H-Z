package org.admany.quantified.api.model;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import org.admany.quantified.core.common.async.task.PriorityTaskType;

public final class QuantifiedTask<T> {
   private final String modId;
   private final String name;
   private final Supplier<T> work;
   private final PriorityTaskType priority;
   private final boolean autoPriority;
   private final boolean threadSafe;
   private final Optional<Duration> timeout;
   private final boolean gpuPreferred;
   private final boolean gpuRequired;
   private final String batchKey;

   private QuantifiedTask(QuantifiedTask.Builder<T> builder) {
      this.modId = builder.modId;
      this.name = builder.name;
      this.work = builder.work;
      this.priority = builder.priority;
      this.autoPriority = builder.autoPriority;
      this.threadSafe = builder.threadSafe;
      this.timeout = Optional.ofNullable(builder.timeout);
      this.gpuPreferred = builder.gpuPreferred;
      this.gpuRequired = builder.gpuRequired;
      this.batchKey = builder.batchKey;
   }

   public String modId() {
      return this.modId;
   }

   public String name() {
      return this.name;
   }

   public Supplier<T> work() {
      return this.work;
   }

   public PriorityTaskType priority() {
      return this.priority;
   }

   public boolean autoPriority() {
      return this.autoPriority;
   }

   public boolean threadSafe() {
      return this.threadSafe;
   }

   public Optional<Duration> timeout() {
      return this.timeout;
   }

   public boolean gpuPreferred() {
      return this.gpuPreferred;
   }

   public boolean gpuRequired() {
      return this.gpuRequired;
   }

   public String batchKey() {
      return this.batchKey;
   }

   public static <T> QuantifiedTask.Builder<T> builder(String modId, String name, Supplier<T> work) {
      return new QuantifiedTask.Builder<>(modId, name, work);
   }

   public static final class Builder<T> {
      private final String modId;
      private final String name;
      private final Supplier<T> work;
      private PriorityTaskType priority = PriorityTaskType.OTHER;
      private boolean autoPriority = true;
      private boolean threadSafe = true;
      private Duration timeout;
      private boolean gpuPreferred = false;
      private boolean gpuRequired = false;
      private String batchKey;

      private Builder(String modId, String name, Supplier<T> work) {
         this.modId = Objects.requireNonNull(modId, "modId");
         this.name = Objects.requireNonNull(name, "name");
         this.work = Objects.requireNonNull(work, "work");
      }

      public QuantifiedTask.Builder<T> priority(PriorityTaskType priority) {
         this.priority = Objects.requireNonNull(priority, "priority");
         this.autoPriority = false;
         return this;
      }

      public QuantifiedTask.Builder<T> priorityAuto() {
         this.autoPriority = true;
         this.priority = PriorityTaskType.OTHER;
         return this;
      }

      public QuantifiedTask.Builder<T> priorityForeground() {
         return this.priority(PriorityTaskType.FOREGROUND);
      }

      public QuantifiedTask.Builder<T> priorityBackground() {
         return this.priority(PriorityTaskType.BACKGROUND);
      }

      public QuantifiedTask.Builder<T> threadSafe() {
         return this.threadSafe(true);
      }

      public QuantifiedTask.Builder<T> notThreadSafe() {
         return this.threadSafe(false);
      }

      public QuantifiedTask.Builder<T> threadSafe(boolean threadSafe) {
         this.threadSafe = threadSafe;
         return this;
      }

      public QuantifiedTask.Builder<T> timeout(Duration timeout) {
         this.timeout = timeout;
         return this;
      }

      public QuantifiedTask.Builder<T> gpuPreferred() {
         this.gpuPreferred = true;
         return this;
      }

      public QuantifiedTask.Builder<T> gpuRequired() {
         this.gpuRequired = true;
         return this;
      }

      public QuantifiedTask.Builder<T> batchKey(String batchKey) {
         this.batchKey = batchKey;
         return this;
      }

      public QuantifiedTask<T> build() {
         return new QuantifiedTask<>(this);
      }

      public String modId() {
         return this.modId;
      }
   }
}

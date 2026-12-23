package org.admany.quantified.api.graph;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import org.admany.quantified.api.ExecutionPriority;
import org.admany.quantified.api.QuantifiedAPI;
import org.admany.quantified.api.StableTaskKeys;

public final class QuantifiedTaskGraph {
   private QuantifiedTaskGraph() {
   }

   public static QuantifiedTaskGraph.Builder builder(String modId, String graphName) {
      return new QuantifiedTaskGraph.Builder(modId, graphName, StableTaskKeys.of("graph", modId, graphName));
   }

   public static QuantifiedTaskGraph.Builder builder(String modId, String graphName, long graphKey) {
      return new QuantifiedTaskGraph.Builder(modId, graphName, graphKey);
   }

   public static final class Builder {
      private final String modId;
      private final String graphName;
      private long graphKey;
      private final LinkedHashMap<String, QuantifiedTaskGraph.NodeHandle<?>> nodes = new LinkedHashMap<>();
      private String localityKey;
      private QuantifiedTaskGraph.ExecutionMode executionMode = QuantifiedTaskGraph.ExecutionMode.SCHEDULED;

      private Builder(String modId, String graphName, long graphKey) {
         this.modId = Objects.requireNonNull(modId, "modId");
         this.graphName = Objects.requireNonNull(graphName, "graphName");
         this.graphKey = graphKey;
      }

      public QuantifiedTaskGraph.Builder key(long graphKey) {
         this.graphKey = graphKey;
         return this;
      }

      public QuantifiedTaskGraph.Builder key(String graphKey) {
         this.graphKey = StableTaskKeys.named("graph", this.modId, this.graphName, graphKey);
         return this;
      }

      public QuantifiedTaskGraph.Builder localityKey(String localityKey) {
         this.localityKey = localityKey;
         return this;
      }

      public QuantifiedTaskGraph.Builder locality(String localityKey) {
         return this.localityKey(localityKey);
      }

      public QuantifiedTaskGraph.Builder executionMode(QuantifiedTaskGraph.ExecutionMode executionMode) {
         this.executionMode = Objects.requireNonNull(executionMode, "executionMode");
         return this;
      }

      public QuantifiedTaskGraph.Builder wavefront() {
         return this.executionMode(QuantifiedTaskGraph.ExecutionMode.WAVEFRONT);
      }

      public QuantifiedTaskGraph.Builder scheduled() {
         return this.executionMode(QuantifiedTaskGraph.ExecutionMode.SCHEDULED);
      }

      public <T> QuantifiedTaskGraph.NodeHandle<T> node(String name, Supplier<T> work) {
         Objects.requireNonNull(work, "work");
         return this.node(name, context -> work.get());
      }

      public <T> QuantifiedTaskGraph.NodeHandle<T> node(String name, QuantifiedTaskGraph.NodeWork<T> work) {
         Objects.requireNonNull(work, "work");
         String normalized = Objects.requireNonNull(name, "name").trim();
         if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Node name must not be blank");
         }

         if (this.nodes.containsKey(normalized)) {
            throw new IllegalArgumentException("Duplicate graph node: " + normalized);
         }

         QuantifiedTaskGraph.NodeHandle<T> handle = new QuantifiedTaskGraph.NodeHandle<>(this, normalized, work);
         this.nodes.put(normalized, handle);
         return handle;
      }

      public String modId() {
         return this.modId;
      }

      public String graphName() {
         return this.graphName;
      }

      public long graphKey() {
         return this.graphKey;
      }

      public String localityKey() {
         return this.localityKey;
      }

      public QuantifiedTaskGraph.ExecutionMode executionMode() {
         return this.executionMode;
      }

      public Collection<QuantifiedTaskGraph.NodeHandle<?>> nodes() {
         return Collections.unmodifiableCollection(this.nodes.values());
      }

      public QuantifiedTaskGraph.NodeHandle<?> node(String name) {
         return name == null ? null : this.nodes.get(name);
      }

      public <T> CompletableFuture<T> submit(QuantifiedTaskGraph.NodeHandle<T> terminal) {
         return QuantifiedAPI.submitGraph(this, terminal);
      }

      public CompletableFuture<Map<String, Object>> submitAll() {
         return QuantifiedAPI.submitGraph(this);
      }
   }

   public enum ExecutionMode {
      SCHEDULED,
      WAVEFRONT;
   }

   public interface NodeContext {
      <T> T result(QuantifiedTaskGraph.NodeHandle<T> var1);

      Object result(String var1);

      Map<String, Object> dependencyResults();
   }

   public static final class NodeHandle<T> {
      private final QuantifiedTaskGraph.Builder owner;
      private final String name;
      private final QuantifiedTaskGraph.NodeWork<T> work;
      private final LinkedHashSet<String> dependencyNames = new LinkedHashSet<>();
      private ExecutionPriority priority = ExecutionPriority.AUTO;
      private boolean threadSafe = true;
      private Duration timeout;
      private String batchKey;
      private String localityKey;

      private NodeHandle(QuantifiedTaskGraph.Builder owner, String name, QuantifiedTaskGraph.NodeWork<T> work) {
         this.owner = owner;
         this.name = name;
         this.work = work;
      }

      public QuantifiedTaskGraph.NodeHandle<T> dependsOn(QuantifiedTaskGraph.NodeHandle<?>... dependencies) {
         if (dependencies == null) {
            return this;
         }

         for (QuantifiedTaskGraph.NodeHandle<?> dependency : dependencies) {
            if (dependency != null) {
               if (dependency.owner != this.owner) {
                  throw new IllegalArgumentException("Graph dependencies must belong to the same builder");
               }

               if (dependency == this) {
                  throw new IllegalArgumentException("Graph node cannot depend on itself: " + this.name);
               }

               this.dependencyNames.add(dependency.name);
            }
         }

         return this;
      }

      public QuantifiedTaskGraph.NodeHandle<T> priority(ExecutionPriority priority) {
         this.priority = Objects.requireNonNull(priority, "priority");
         return this;
      }

      public QuantifiedTaskGraph.NodeHandle<T> foreground() {
         return this.priority(ExecutionPriority.FOREGROUND);
      }

      public QuantifiedTaskGraph.NodeHandle<T> background() {
         return this.priority(ExecutionPriority.BACKGROUND);
      }

      public QuantifiedTaskGraph.NodeHandle<T> critical() {
         return this.priority(ExecutionPriority.CRITICAL);
      }

      public QuantifiedTaskGraph.NodeHandle<T> timeout(Duration timeout) {
         this.timeout = timeout;
         return this;
      }

      public QuantifiedTaskGraph.NodeHandle<T> threadSafe(boolean threadSafe) {
         this.threadSafe = threadSafe;
         return this;
      }

      public QuantifiedTaskGraph.NodeHandle<T> batchKey(String batchKey) {
         this.batchKey = batchKey;
         return this;
      }

      public QuantifiedTaskGraph.NodeHandle<T> localityKey(String localityKey) {
         this.localityKey = localityKey;
         return this;
      }

      public QuantifiedTaskGraph.Builder owner() {
         return this.owner;
      }

      public String name() {
         return this.name;
      }

      public Collection<String> dependencyNames() {
         return Collections.unmodifiableSet(this.dependencyNames);
      }

      public ExecutionPriority priority() {
         return this.priority;
      }

      public boolean threadSafe() {
         return this.threadSafe;
      }

      public Duration timeout() {
         return this.timeout;
      }

      public String batchKey() {
         return this.batchKey;
      }

      public String localityKey() {
         return this.localityKey;
      }

      public QuantifiedTaskGraph.NodeWork<T> work() {
         return this.work;
      }
   }

   @FunctionalInterface
   public interface NodeWork<T> {
      T execute(QuantifiedTaskGraph.NodeContext var1) throws Exception;
   }
}

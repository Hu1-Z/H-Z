package org.admany.quantified.api;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.admany.quantified.api.graph.QuantifiedTaskGraph;
import org.admany.quantified.core.common.async.task.PriorityTaskType;

final class TaskGraphExecutor {
   private TaskGraphExecutor() {
   }

   static <T> CompletableFuture<T> submit(QuantifiedHandle handle, QuantifiedTaskGraph.Builder builder, QuantifiedTaskGraph.NodeHandle<T> terminal) {
      Objects.requireNonNull(handle, "handle");
      Objects.requireNonNull(builder, "builder");
      Objects.requireNonNull(terminal, "terminal");
      if (terminal.owner() != builder) {
         return CompletableFuture.failedFuture(new IllegalArgumentException("Terminal node must belong to the submitted graph"));
      }

      TaskGraphExecutor.ValidationResult validation = validate(builder);
      if (validation.failure() != null) {
         return CompletableFuture.failedFuture(validation.failure());
      }

      LinkedHashSet<String> required = new LinkedHashSet<>();
      collectDependencies(builder, terminal.name(), required);
      TaskGraphExecutor.GraphRun run = new TaskGraphExecutor.GraphRun(handle, builder, required);
      return builder.executionMode() == QuantifiedTaskGraph.ExecutionMode.WAVEFRONT
         ? run.startTerminalWavefront(terminal.name())
         : run.startTerminal(terminal.name());
   }

   static CompletableFuture<Map<String, Object>> submitAll(QuantifiedHandle handle, QuantifiedTaskGraph.Builder builder) {
      Objects.requireNonNull(handle, "handle");
      Objects.requireNonNull(builder, "builder");
      TaskGraphExecutor.ValidationResult validation = validate(builder);
      if (validation.failure() != null) {
         return CompletableFuture.failedFuture(validation.failure());
      }

      LinkedHashSet<String> included = new LinkedHashSet<>();

      for (QuantifiedTaskGraph.NodeHandle<?> node : builder.nodes()) {
         included.add(node.name());
      }

      TaskGraphExecutor.GraphRun run = new TaskGraphExecutor.GraphRun(handle, builder, included);
      return builder.executionMode() == QuantifiedTaskGraph.ExecutionMode.WAVEFRONT ? run.startAllWavefront() : run.startAll();
   }

   private static void collectDependencies(QuantifiedTaskGraph.Builder builder, String nodeName, Set<String> into) {
      if (nodeName != null && into.add(nodeName)) {
         QuantifiedTaskGraph.NodeHandle<?> node = builder.node(nodeName);
         if (node != null) {
            for (String dependency : node.dependencyNames()) {
               collectDependencies(builder, dependency, into);
            }
         }
      }
   }

   private static TaskGraphExecutor.ValidationResult validate(QuantifiedTaskGraph.Builder builder) {
      Map<String, QuantifiedTaskGraph.NodeHandle<?>> nodes = new LinkedHashMap<>();

      for (QuantifiedTaskGraph.NodeHandle<?> node : builder.nodes()) {
         nodes.put(node.name(), node);
      }

      for (QuantifiedTaskGraph.NodeHandle<?> node : nodes.values()) {
         for (String dependency : node.dependencyNames()) {
            if (!nodes.containsKey(dependency)) {
               return new TaskGraphExecutor.ValidationResult(
                  new IllegalStateException("Graph node '" + node.name() + "' depends on missing node '" + dependency + "'")
               );
            }
         }
      }

      LinkedHashSet<String> visiting = new LinkedHashSet<>();
      LinkedHashSet<String> visited = new LinkedHashSet<>();

      for (String nodeName : nodes.keySet()) {
         IllegalStateException cycle = detectCycle(nodes, nodeName, visiting, visited);
         if (cycle != null) {
            return new TaskGraphExecutor.ValidationResult(cycle);
         }
      }

      return TaskGraphExecutor.ValidationResult.OK;
   }

   private static IllegalStateException detectCycle(
      Map<String, QuantifiedTaskGraph.NodeHandle<?>> nodes, String nodeName, Set<String> visiting, Set<String> visited
   ) {
      if (visited.contains(nodeName)) {
         return null;
      }

      if (!visiting.add(nodeName)) {
         return new IllegalStateException("Task graph contains a cycle involving '" + nodeName + "'");
      }

      QuantifiedTaskGraph.NodeHandle<?> node = nodes.get(nodeName);
      if (node != null) {
         for (String dependency : node.dependencyNames()) {
            IllegalStateException cycle = detectCycle(nodes, dependency, visiting, visited);
            if (cycle != null) {
               return cycle;
            }
         }
      }

      visiting.remove(nodeName);
      visited.add(nodeName);
      return null;
   }

   private static PriorityTaskType toPriorityType(ExecutionPriority priority) {
      if (priority == ExecutionPriority.BACKGROUND) {
         return PriorityTaskType.BACKGROUND;
      } else {
         return priority != ExecutionPriority.CRITICAL && priority != ExecutionPriority.FOREGROUND ? PriorityTaskType.OTHER : PriorityTaskType.FOREGROUND;
      }
   }

   private static Throwable unwrap(Throwable throwable) {
      Throwable current = throwable;

      while (current instanceof CompletionException && current.getCause() != null) {
         current = current.getCause();
      }

      return current;
   }

   private static <T> T cast(Object value) {
      return (T)value;
   }

   private static String normalize(String value) {
      if (value == null) {
         return null;
      }

      String trimmed = value.trim();
      return trimmed.isEmpty() ? null : trimmed;
   }

   private static String sanitize(String value) {
      if (value != null && !value.isBlank()) {
         String normalized = value.trim().toLowerCase(Locale.ROOT);
         StringBuilder out = new StringBuilder(normalized.length());

         for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '-' && c != '_' && c != '.') {
               out.append('_');
            } else {
               out.append(c);
            }
         }

         return out.toString();
      } else {
         return "default";
      }
   }

   private static final class GraphNodeContext implements QuantifiedTaskGraph.NodeContext {
      private final TaskGraphExecutor.RuntimeNode current;
      private final TaskGraphExecutor.RuntimeNode[] nodes;
      private final Map<String, Integer> nodeIndexes;

      private GraphNodeContext(TaskGraphExecutor.RuntimeNode current, TaskGraphExecutor.RuntimeNode[] nodes, Map<String, Integer> nodeIndexes) {
         this.current = current;
         this.nodes = nodes;
         this.nodeIndexes = nodeIndexes;
      }

      @Override
      public <T> T result(QuantifiedTaskGraph.NodeHandle<T> node) {
         Objects.requireNonNull(node, "node");
         if (node.owner() != this.current.handle.owner()) {
            throw new IllegalArgumentException("Graph context can only resolve nodes from the same builder");
         } else {
            return cast(this.resolve(node.name()));
         }
      }

      @Override
      public Object result(String nodeName) {
         return this.resolve(nodeName);
      }

      @Override
      public Map<String, Object> dependencyResults() {
         Map<String, Object> cached = this.current.dependencyResultMap;
         if (cached != null) {
            return cached;
         }

         if (this.current.dependencyIndexes.length == 0) {
            this.current.dependencyResultMap = Collections.emptyMap();
            return this.current.dependencyResultMap;
         }

         LinkedHashMap<String, Object> results = new LinkedHashMap<>(this.current.dependencyIndexes.length);

         for (int i = 0; i < this.current.dependencyIndexes.length; i++) {
            results.put(this.current.dependencyNames[i], this.resolveIndex(this.current.dependencyIndexes[i]));
         }

         Map<String, Object> built = Collections.unmodifiableMap(results);
         this.current.dependencyResultMap = built;
         return built;
      }

      private Object resolve(String nodeName) {
         if (nodeName != null && !nodeName.isBlank()) {
            Integer nodeIndex = this.nodeIndexes.get(nodeName);
            if (nodeIndex != null && this.isDependency(nodeIndex)) {
               return this.resolveIndex(nodeIndex);
            } else {
               throw new IllegalArgumentException("Node '" + this.current.handle.name() + "' cannot read non-dependency '" + nodeName + "'");
            }
         } else {
            throw new IllegalArgumentException("Dependency name must not be blank");
         }
      }

      private Object resolveIndex(int nodeIndex) {
         TaskGraphExecutor.RuntimeNode node = this.nodes[nodeIndex];
         if (!node.completed) {
            throw new IllegalStateException("Dependency result is not available yet: " + node.handle.name());
         } else {
            return node.value;
         }
      }

      private boolean isDependency(int nodeIndex) {
         for (int dependencyIndex : this.current.dependencyIndexes) {
            if (dependencyIndex == nodeIndex) {
               return true;
            }
         }

         return false;
      }

      private static <T> T cast(Object value) {
         return (T)value;
      }
   }

   private static final class GraphRun {
      private final QuantifiedHandle handle;
      private final QuantifiedTaskGraph.Builder builder;
      private final TaskGraphExecutor.RuntimeNode[] orderedNodes;
      private final Map<String, Integer> nodeIndexes;
      private final AtomicBoolean started = new AtomicBoolean(false);
      private final AtomicBoolean failed = new AtomicBoolean(false);
      private final CompletableFuture<Map<String, Object>> allResults = new CompletableFuture<>();

      private GraphRun(QuantifiedHandle handle, QuantifiedTaskGraph.Builder builder, Set<String> includedNames) {
         this.handle = handle;
         this.builder = builder;
         this.nodeIndexes = new LinkedHashMap<>(includedNames.size());
         this.orderedNodes = new TaskGraphExecutor.RuntimeNode[includedNames.size()];
         int index = 0;

         for (String name : includedNames) {
            QuantifiedTaskGraph.NodeHandle<?> node = builder.node(name);
            if (node != null) {
               this.nodeIndexes.put(name, index);
               this.orderedNodes[index] = new TaskGraphExecutor.RuntimeNode(
                  index, node, resolveAffinity(builder, node), TaskGraphExecutor.toPriorityType(node.priority())
               );
               index++;
            }
         }

         if (index != this.orderedNodes.length) {
            this.orderedNodes[index] = null;
         }

         TaskGraphExecutor.RuntimeNode[] compact = index == this.orderedNodes.length ? this.orderedNodes : Arrays.copyOf(this.orderedNodes, index);

         for (int i = 0; i < compact.length; i++) {
            this.orderedNodes[i] = compact[i];
         }

         if (compact != this.orderedNodes) {
            System.arraycopy(compact, 0, this.orderedNodes, 0, compact.length);
         }

         for (TaskGraphExecutor.RuntimeNode node : compact) {
            int depCount = 0;

            for (String dependencyName : node.handle.dependencyNames()) {
               if (this.nodeIndexes.containsKey(dependencyName)) {
                  depCount++;
               }
            }

            node.dependencyIndexes = new int[depCount];
            node.dependencyNames = new String[depCount];
            node.dependencyResultMap = depCount == 0 ? Collections.emptyMap() : null;
            int cursor = 0;

            for (String dependencyName : node.handle.dependencyNames()) {
               Integer dependencyIndex = this.nodeIndexes.get(dependencyName);
               if (dependencyIndex != null) {
                  node.dependencyIndexes[cursor] = dependencyIndex;
                  node.dependencyNames[cursor] = dependencyName;
                  cursor++;
               }
            }

            node.remainingDependencies = depCount;
         }

         int[] dependentCounts = new int[compact.length];

         for (TaskGraphExecutor.RuntimeNode node : compact) {
            for (int dependencyIndex : node.dependencyIndexes) {
               dependentCounts[dependencyIndex]++;
            }
         }

         for (TaskGraphExecutor.RuntimeNode node : compact) {
            node.dependentIndexes = new int[dependentCounts[node.index]];
         }

         int[] dependentCursors = new int[compact.length];

         for (TaskGraphExecutor.RuntimeNode node : compact) {
            for (int dependencyIndex : node.dependencyIndexes) {
               TaskGraphExecutor.RuntimeNode dependency = compact[dependencyIndex];
               dependency.dependentIndexes[dependentCursors[dependencyIndex]++] = node.index;
            }

            node.context = new TaskGraphExecutor.GraphNodeContext(node, compact, this.nodeIndexes);
         }

         if (compact.length == 0) {
            this.allResults.complete(Collections.emptyMap());
         }
      }

      private <T> CompletableFuture<T> startTerminal(String terminalName) {
         Integer terminalIndex = this.nodeIndexes.get(terminalName);
         return terminalIndex == null
            ? CompletableFuture.failedFuture(new IllegalArgumentException("Unknown terminal node: " + terminalName))
            : this.submitScheduledTask().thenApply(results -> TaskGraphExecutor.cast(results.get(terminalName)));
      }

      private CompletableFuture<Map<String, Object>> startAll() {
         return this.submitScheduledTask();
      }

      private <T> CompletableFuture<T> startTerminalWavefront(String terminalName) {
         Integer terminalIndex = this.nodeIndexes.get(terminalName);
         return terminalIndex == null
            ? CompletableFuture.failedFuture(new IllegalArgumentException("Unknown terminal node: " + terminalName))
            : this.submitWavefrontTask().thenApply(results -> TaskGraphExecutor.cast(results.get(terminalName)));
      }

      private CompletableFuture<Map<String, Object>> startAllWavefront() {
         return this.submitWavefrontTask();
      }

      private CompletableFuture<Map<String, Object>> submitWavefrontTask() {
         if (!this.started.compareAndSet(false, true)) {
            return this.allResults;
         }

         if (this.orderedNodes.length == 0) {
            return CompletableFuture.completedFuture(Collections.emptyMap());
         }

         CompletableFuture<Map<String, Object>> scheduled = this.allNodesThreadSafe()
            ? this.executeWavefrontAsync(this.buildReadyQueue(), 0)
            : this.handle
               .submitRuntimeTask(
                  this.graphTaskName("wavefront"),
                  this.highestPriorityType(),
                  this.highestPriority() == ExecutionPriority.AUTO,
                  false,
                  this.graphTimeout(),
                  this.resolveGraphAffinity(),
                  this::executeWavefrontSequential
               );
         scheduled.whenComplete((result, error) -> {
            if (error != null) {
               this.failGraph(error);
            } else {
               this.allResults.complete((Map<String, Object>)result);
            }
         });
         return this.allResults;
      }

      private CompletableFuture<Map<String, Object>> submitScheduledTask() {
         if (!this.started.compareAndSet(false, true)) {
            return this.allResults;
         }

         if (this.orderedNodes.length == 0) {
            return CompletableFuture.completedFuture(Collections.emptyMap());
         }

         CompletableFuture<Map<String, Object>> scheduled = this.handle
            .submitRuntimeTask(
               this.graphTaskName("scheduled"),
               this.highestPriorityType(),
               this.highestPriority() == ExecutionPriority.AUTO,
               this.allNodesThreadSafe(),
               this.graphTimeout(),
               this.resolveGraphAffinity(),
               this::executeScheduled
            );
         scheduled.whenComplete((result, error) -> {
            if (error != null) {
               this.failGraph(error);
            }
         });
         return scheduled;
      }

      private Map<String, Object> executeScheduled() {
         ArrayDeque<Integer> readyQueue = this.buildReadyQueue();

         for (int completed = 0; completed < this.orderedNodes.length; completed++) {
            Integer nodeIndex = readyQueue.pollFirst();
            if (nodeIndex == null) {
               throw new IllegalStateException("Task graph scheduled execution stalled; check dependencies");
            }

            TaskGraphExecutor.RuntimeNode node = this.orderedNodes[nodeIndex];
            node.value = this.executeNode(node);
            node.completed = true;
            this.enqueueDependents(node, readyQueue);
         }

         Map<String, Object> results = this.snapshotResults();
         this.allResults.complete(results);
         return results;
      }

      private CompletableFuture<Map<String, Object>> executeWavefrontAsync(ArrayDeque<Integer> readyQueue, int completed) {
         if (completed >= this.orderedNodes.length) {
            return CompletableFuture.completedFuture(this.snapshotResults());
         }

         if (readyQueue.isEmpty()) {
            return CompletableFuture.failedFuture(new IllegalStateException("Task graph wavefront stalled; check dependencies"));
         }

         int waveSize = readyQueue.size();
         CompletableFuture<TaskGraphExecutor.NodeResult>[] waveFutures = new CompletableFuture[waveSize];

         for (int i = 0; i < waveSize; i++) {
            int nodeIndex = readyQueue.removeFirst();
            waveFutures[i] = this.scheduleWavefrontNode(this.orderedNodes[nodeIndex]);
         }

         return CompletableFuture.allOf(waveFutures)
            .thenCompose(
               ignored -> {
                  int nextCompleted = completed;

                  for (CompletableFuture<TaskGraphExecutor.NodeResult> waveFuture : waveFutures) {
                     TaskGraphExecutor.NodeResult result = waveFuture.join();
                     TaskGraphExecutor.RuntimeNode node = result.node();
                     node.value = result.value();
                     node.completed = true;
                     this.enqueueDependents(node, readyQueue);
                     nextCompleted++;
                  }

                  return nextCompleted >= this.orderedNodes.length
                     ? CompletableFuture.completedFuture(this.snapshotResults())
                     : this.executeWavefrontAsync(readyQueue, nextCompleted);
               }
            );
      }

      private CompletableFuture<TaskGraphExecutor.NodeResult> scheduleWavefrontNode(TaskGraphExecutor.RuntimeNode node) {
         return this.handle
            .submitRuntimeTask(
               this.graphTaskName("wave/" + node.handle.name()),
               node.priorityType,
               node.handle.priority() == ExecutionPriority.AUTO,
               true,
               node.handle.timeout(),
               node.affinity,
               () -> this.executeWavefrontNode(node)
            );
      }

      private Map<String, Object> executeWavefrontSequential() {
         int completed = 0;
         ArrayDeque<Integer> readyQueue = this.buildReadyQueue();

         while (completed < this.orderedNodes.length) {
            if (readyQueue.isEmpty()) {
               throw new IllegalStateException("Task graph wavefront stalled; check dependencies");
            }

            int waveSize = readyQueue.size();

            for (int i = 0; i < waveSize; i++) {
               TaskGraphExecutor.RuntimeNode node = this.orderedNodes[readyQueue.removeFirst()];
               TaskGraphExecutor.NodeResult result = this.executeWavefrontNode(node);
               node.value = result.value();
               node.completed = true;
               this.enqueueDependents(node, readyQueue);
               completed++;
            }
         }

         return this.snapshotResults();
      }

      private ArrayDeque<Integer> buildReadyQueue() {
         ArrayDeque<Integer> ready = new ArrayDeque<>();

         for (TaskGraphExecutor.RuntimeNode node : this.orderedNodes) {
            if (!node.scheduled && node.remainingDependencies == 0) {
               node.scheduled = true;
               ready.addLast(node.index);
            }
         }

         return ready;
      }

      private TaskGraphExecutor.NodeResult executeWavefrontNode(TaskGraphExecutor.RuntimeNode node) {
         try {
            return new TaskGraphExecutor.NodeResult(node, this.executeNode(node));
         } catch (CompletionException completionException) {
            throw completionException;
         } catch (Throwable throwable) {
            throw new CompletionException(throwable);
         }
      }

      private Map<String, Object> snapshotResults() {
         LinkedHashMap<String, Object> resultMap = new LinkedHashMap<>(this.orderedNodes.length);

         for (TaskGraphExecutor.RuntimeNode node : this.orderedNodes) {
            resultMap.put(node.handle.name(), node.value);
         }

         return Collections.unmodifiableMap(resultMap);
      }

      private Object executeNode(TaskGraphExecutor.RuntimeNode node) {
         try {
            return node.handle.work().execute(node.context);
         } catch (RuntimeException runtimeException) {
            throw runtimeException;
         } catch (Exception exception) {
            throw new RuntimeException("Graph node failed: " + node.handle.name(), exception);
         }
      }

      private void failGraph(Throwable throwable) {
         Throwable root = TaskGraphExecutor.unwrap(throwable);
         if (this.failed.compareAndSet(false, true)) {
            this.allResults.completeExceptionally(root);
         }
      }

      private void enqueueDependents(TaskGraphExecutor.RuntimeNode node, ArrayDeque<Integer> readyQueue) {
         for (int dependentIndex : node.dependentIndexes) {
            TaskGraphExecutor.RuntimeNode dependent = this.orderedNodes[dependentIndex];
            if (--dependent.remainingDependencies == 0) {
               dependent.scheduled = true;
               readyQueue.addLast(dependentIndex);
            }
         }
      }

      private static String resolveAffinity(QuantifiedTaskGraph.Builder builder, QuantifiedTaskGraph.NodeHandle<?> handle) {
         String explicitBatchKey = TaskGraphExecutor.normalize(handle.batchKey());
         if (explicitBatchKey != null) {
            return explicitBatchKey;
         }

         String locality = TaskGraphExecutor.normalize(handle.localityKey());
         if (locality == null) {
            locality = TaskGraphExecutor.normalize(builder.localityKey());
         }

         if (locality == null) {
            locality = TaskGraphExecutor.normalize(builder.graphName());
         }

         return locality == null ? null : "graph|" + TaskGraphExecutor.sanitize(builder.graphName()) + "|" + TaskGraphExecutor.sanitize(locality);
      }

      private String resolveGraphAffinity() {
         String locality = TaskGraphExecutor.normalize(this.builder.localityKey());
         if (locality == null) {
            locality = TaskGraphExecutor.normalize(this.builder.graphName());
         }

         return locality == null
            ? "graph|" + TaskGraphExecutor.sanitize(this.builder.graphName()) + "|" + Long.toUnsignedString(this.builder.graphKey())
            : "graph|"
               + TaskGraphExecutor.sanitize(this.builder.graphName())
               + "|"
               + TaskGraphExecutor.sanitize(locality)
               + "|"
               + Long.toUnsignedString(this.builder.graphKey());
      }

      private String graphTaskName(String suffix) {
         return this.builder.graphName() + "/" + Long.toUnsignedString(this.builder.graphKey()) + "/" + suffix;
      }

      private boolean allNodesThreadSafe() {
         for (TaskGraphExecutor.RuntimeNode node : this.orderedNodes) {
            if (!node.handle.threadSafe()) {
               return false;
            }
         }

         return true;
      }

      private Duration graphTimeout() {
         Duration longest = null;

         for (TaskGraphExecutor.RuntimeNode node : this.orderedNodes) {
            Duration timeout = node.handle.timeout();
            if (timeout != null && (longest == null || timeout.compareTo(longest) > 0)) {
               longest = timeout;
            }
         }

         return longest;
      }

      private ExecutionPriority highestPriority() {
         ExecutionPriority highest = ExecutionPriority.AUTO;

         for (TaskGraphExecutor.RuntimeNode node : this.orderedNodes) {
            ExecutionPriority priority = node.handle.priority();
            if (priority == ExecutionPriority.CRITICAL) {
               return priority;
            }

            if (priority == ExecutionPriority.FOREGROUND) {
               highest = priority;
            } else if (priority == ExecutionPriority.BACKGROUND && highest == ExecutionPriority.AUTO) {
               highest = priority;
            }
         }

         return highest;
      }

      private PriorityTaskType highestPriorityType() {
         return TaskGraphExecutor.toPriorityType(this.highestPriority());
      }
   }

   private record NodeResult(TaskGraphExecutor.RuntimeNode node, Object value) {
   }

   private static final class RuntimeNode {
      private final int index;
      private final QuantifiedTaskGraph.NodeHandle<?> handle;
      private final String affinity;
      private final PriorityTaskType priorityType;
      private TaskGraphExecutor.GraphNodeContext context;
      private int[] dependencyIndexes = new int[0];
      private String[] dependencyNames = new String[0];
      private int[] dependentIndexes = new int[0];
      private int remainingDependencies;
      private boolean scheduled;
      private volatile Object value;
      private volatile boolean completed;
      private volatile Map<String, Object> dependencyResultMap;

      private RuntimeNode(int index, QuantifiedTaskGraph.NodeHandle<?> handle, String affinity, PriorityTaskType priorityType) {
         this.index = index;
         this.handle = handle;
         this.affinity = affinity;
         this.priorityType = priorityType;
      }
   }

   private record ValidationResult(IllegalStateException failure) {
      private static final TaskGraphExecutor.ValidationResult OK = new TaskGraphExecutor.ValidationResult(null);
   }
}

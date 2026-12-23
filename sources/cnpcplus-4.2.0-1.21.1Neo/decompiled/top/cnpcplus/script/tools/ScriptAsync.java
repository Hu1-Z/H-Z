package top.cnpcplus.script.tools;

import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Pre;

@EventBusSubscriber(modid = "cnpcplus")
public final class ScriptAsync {
   private static final Set<ScriptAsync.Task> ACTIVE = new LinkedHashSet<>();
   private static final AtomicInteger THREADS = new AtomicInteger();
   private static final LongAdder FINISHED = new LongAdder();
   private static final LongAdder FAILED = new LongAdder();
   private static final LongAdder NANOS = new LongAdder();
   private static ThreadPoolExecutor compute;
   private static ScheduledThreadPoolExecutor scheduler;

   public ScriptAsync.Task submit(String operation, String input) {
      return this.supply(operation, input);
   }

   public ScriptAsync.Task supply(String operation, String input) {
      ScriptWorld.server();
      if (input != null && input.length() <= 262144) {
         Supplier<String> work = switch (operation) {
            case "SHA256" -> () -> sha256(input);
            case "JSON_COMPACT" -> () -> JsonParser.parseString(input).toString();
            default -> null;
         };
         if (work == null) {
            return this.failed("UNSUPPORTED_OPERATION");
         }

         CompletableFuture<Object> result = new CompletableFuture<>();
         ScriptAsync.Task task = track(result);
         if (task.isDone()) {
            return task;
         }

         if (compute == null) {
            compute = new ThreadPoolExecutor(2, 2, 20L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(32), runnable -> thread(runnable, "compute"));
         }

         try {
            Future<?> job = compute.submit(() -> {
               long start = System.nanoTime();

               try {
                  if (!result.isDone()) {
                     result.complete(work.get());
                  }
               } catch (RuntimeException error) {
                  result.completeExceptionally(new IllegalArgumentException("OPERATION_FAILED"));
               } finally {
                  NANOS.add(System.nanoTime() - start);
               }
            });
            result.whenComplete((value, error) -> {
               if (result.isCancelled()) {
                  job.cancel(false);
               }
            });
         } catch (RejectedExecutionException rejected) {
            result.completeExceptionally(new IllegalStateException("TASK_REJECTED"));
         }

         return task;
      } else {
         return this.failed("INVALID_INPUT");
      }
   }

   public ScriptAsync.Task completed(String value) {
      return track(CompletableFuture.completedFuture(value));
   }

   public ScriptAsync.Task failed(String error) {
      return track(CompletableFuture.failedFuture(new IllegalStateException(error)));
   }

   public ScriptAsync.Task delay(int delayMillis) {
      CompletableFuture<Object> result = new CompletableFuture<>();
      ScriptAsync.Task task = track(result);
      schedule(task, delayMillis, () -> result.complete(null));
      return task;
   }

   public ScriptAsync.Task timeout(ScriptAsync.Task source, int timeoutMillis) {
      CompletableFuture<Object> result = new CompletableFuture<>();
      ScriptAsync.Task task = track(result);
      schedule(task, timeoutMillis, () -> result.completeExceptionally(new IllegalStateException("TIMED_OUT")));
      source.future.whenComplete((value, failure) -> transfer(result, value, failure));
      return task;
   }

   public ScriptAsync.Task all(ScriptAsync.Task[] tasks) {
      CompletableFuture<?>[] sources = futures(tasks);
      return track(CompletableFuture.allOf(sources).thenApply(ignored -> Arrays.stream(sources).map(source -> source.getNow(null)).toList()));
   }

   public ScriptAsync.Task any(ScriptAsync.Task[] tasks) {
      return tasks.length == 0 ? this.failed("EMPTY_GROUP") : track(CompletableFuture.anyOf(futures(tasks)));
   }

   public ScriptAsync.Group createGroup() {
      ScriptWorld.server();
      return new ScriptAsync.Group();
   }

   public ScriptAsync.Metrics getMetrics() {
      ScriptWorld.server();
      return new ScriptAsync.Metrics(ACTIVE.size(), compute == null ? 0 : compute.getQueue().size(), FINISHED.sum(), FAILED.sum(), NANOS.sum());
   }

   private static ScriptAsync.Task track(CompletableFuture<Object> future) {
      ScriptWorld.server();
      if (ACTIVE.size() >= 256) {
         return new ScriptAsync.Task(CompletableFuture.failedFuture(new IllegalStateException("TASK_REJECTED")), ScriptScope.current());
      }

      ScriptAsync.Task task = new ScriptAsync.Task(future, ScriptScope.current());
      ACTIVE.add(task);
      return task;
   }

   private static void schedule(ScriptAsync.Task task, int millis, Runnable run) {
      if (!task.isDone()) {
         if (millis < 0) {
            task.future.completeExceptionally(new IllegalArgumentException("INVALID_DURATION"));
         } else {
            if (scheduler == null) {
               scheduler = new ScheduledThreadPoolExecutor(1, runnable -> thread(runnable, "timer"));
               scheduler.setRemoveOnCancelPolicy(true);
            }

            ScheduledFuture<?> timer = scheduler.schedule(run, millis, TimeUnit.MILLISECONDS);
            task.future.whenComplete((value, error) -> timer.cancel(false));
         }
      }
   }

   private static CompletableFuture<?>[] futures(ScriptAsync.Task[] tasks) {
      return Arrays.stream(tasks).map(task -> task.future).toArray(CompletableFuture[]::new);
   }

   private static String reason(Throwable error) {
      return error instanceof CompletionException && error.getCause() != null ? reason(error.getCause()) : error.getMessage();
   }

   private static void transfer(CompletableFuture<Object> next, Object value, Throwable error) {
      if (error == null) {
         next.complete(value);
      } else {
         next.completeExceptionally(error);
      }
   }

   private static String sha256(String input) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8)));
      } catch (NoSuchAlgorithmException unavailable) {
         throw new IllegalStateException(unavailable);
      }
   }

   private static Thread thread(Runnable runnable, String kind) {
      Thread thread = new Thread(runnable, "CNPCplus-async-" + kind + "-" + THREADS.incrementAndGet());
      thread.setDaemon(true);
      return thread;
   }

   @SubscribeEvent
   public static void tick(Pre event) {
      for (ScriptAsync.Task task : List.copyOf(ACTIVE)) {
         if (task.owner != null && !task.owner.getAsBoolean()) {
            task.future.cancel(false);
            task.callbacks.clear();
         }

         if (task.isDone()) {
            ACTIVE.remove(task);
            if (!task.counted) {
               task.counted = true;
               FINISHED.increment();
               if (task.getState().equals("FAILED")) {
                  FAILED.increment();
               }
            }

            List<Runnable> ready = List.copyOf(task.callbacks);
            task.callbacks.clear();
            ready.forEach(Runnable::run);
         }
      }
   }

   @SubscribeEvent
   public static void stop(ServerStoppedEvent event) {
      for (ScriptAsync.Task task : ACTIVE) {
         task.future.cancel(false);
         task.callbacks.clear();
         task.owner = null;
      }

      ACTIVE.clear();
      if (compute != null) {
         compute.shutdownNow();
         compute = null;
      }

      if (scheduler != null) {
         scheduler.shutdownNow();
         scheduler = null;
      }

      FINISHED.reset();
      FAILED.reset();
      NANOS.reset();
   }

   @FunctionalInterface
   private interface Continuation {
      void run(CompletableFuture<Object> var1, Object var2, Throwable var3);
   }

   public static final class Group {
      private final Set<ScriptAsync.Task> tasks = new LinkedHashSet<>();

      public void add(ScriptAsync.Task task) {
         ScriptWorld.server();
         this.tasks.removeIf(ScriptAsync.Task::isDone);
         if (!task.isDone()) {
            this.tasks.add(task);
         }
      }

      public void cancel() {
         ScriptWorld.server();
         this.tasks.forEach(ScriptAsync.Task::cancel);
         this.tasks.clear();
      }
   }

   public record Metrics(int pending, int queuedCompute, long completed, long failed, long elapsedNanos) {
   }

   public static final class Task {
      private final CompletableFuture<Object> future;
      private BooleanSupplier owner;
      private final List<Runnable> callbacks = new ArrayList<>();
      private boolean counted;

      private Task(CompletableFuture<Object> future, BooleanSupplier owner) {
         this.future = future;
         this.owner = owner;
      }

      public boolean cancel() {
         ScriptWorld.server();
         return this.future.cancel(false);
      }

      public boolean isCancelled() {
         return this.future.isCancelled();
      }

      public boolean isDone() {
         return this.future.isDone();
      }

      public String getState() {
         return this.isCancelled() ? "CANCELLED" : (!this.isDone() ? "PENDING" : (this.future.isCompletedExceptionally() ? "FAILED" : "COMPLETED"));
      }

      public OperationResult.Diagnostic getError() {
         return this.future.isCompletedExceptionally() && !this.isCancelled()
            ? this.future
               .<OperationResult.Diagnostic>handle((value, error) -> OperationResult.failure("ASYNC", ScriptAsync.reason(error)).getDiagnostic())
               .getNow(null)
            : null;
      }

      public ScriptAsync.Task thenApply(Function<Object, Object> fn) {
         return this.chain((next, value, error) -> {
            if (error != null) {
               ScriptAsync.transfer(next, null, error);
            } else {
               next.complete(fn.apply(value));
            }
         });
      }

      public ScriptAsync.Task thenCompose(Function<Object, ScriptAsync.Task> fn) {
         return this.chain((next, value, error) -> {
            if (error != null) {
               ScriptAsync.transfer(next, null, error);
            } else {
               fn.apply(value).future.whenComplete((output, failed) -> ScriptAsync.transfer(next, output, failed));
            }
         });
      }

      public ScriptAsync.Task thenAccept(Consumer<Object> fn) {
         return this.thenApply(value -> {
            fn.accept(value);
            return null;
         });
      }

      public ScriptAsync.Task thenRun(Runnable fn) {
         return this.thenApply(value -> {
            fn.run();
            return null;
         });
      }

      public ScriptAsync.Task onSuccess(Consumer<Object> fn) {
         return this.thenAccept(fn);
      }

      public ScriptAsync.Task onFailure(Consumer<OperationResult.Diagnostic> fn) {
         return this.chain((next, value, error) -> {
            if (error != null) {
               fn.accept(this.getError());
            }

            ScriptAsync.transfer(next, value, error);
         });
      }

      public ScriptAsync.Task whenComplete(BiConsumer<Object, OperationResult.Diagnostic> fn) {
         return this.chain((next, value, error) -> {
            fn.accept(value, error == null ? null : this.getError());
            ScriptAsync.transfer(next, value, error);
         });
      }

      public ScriptAsync.Task recover(Function<OperationResult.Diagnostic, Object> fn) {
         return this.chain((next, value, error) -> next.complete(error == null ? value : fn.apply(this.getError())));
      }

      private ScriptAsync.Task chain(ScriptAsync.Continuation continuation) {
         ScriptWorld.server();
         CompletableFuture<Object> result = new CompletableFuture<>();
         ScriptAsync.Task next = ScriptAsync.track(result);
         if (next.isDone()) {
            return next;
         }

         this.callbacks.add(() -> {
            if (!result.isDone()) {
               if (!this.isCancelled() && next.owner.getAsBoolean()) {
                  this.future.handle((value, error) -> {
                     try {
                        ScriptScope.callback(next.owner, () -> continuation.run(result, value, error));
                     } catch (RuntimeException callbackError) {
                        result.completeExceptionally(new IllegalStateException("CALLBACK_FAILED"));
                     }

                     return null;
                  });
               } else {
                  result.cancel(false);
               }
            }
         });
         ScriptAsync.ACTIVE.add(this);
         return next;
      }
   }
}

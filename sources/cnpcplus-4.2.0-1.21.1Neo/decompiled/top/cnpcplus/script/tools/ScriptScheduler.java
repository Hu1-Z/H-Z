package top.cnpcplus.script.tools;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Pre;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = "cnpcplus")
public final class ScriptScheduler {
   private static final Map<Long, ScriptScheduler.TaskHandle> ACTIVE = new LinkedHashMap<>();
   private static long clock;
   private static long lastId;

   public ScriptScheduler.TaskHandle runLater(int delayTicks, Runnable task) {
      return schedule(delayTicks, 0, false, task, ScriptScope.current());
   }

   public ScriptScheduler.TaskHandle runRepeating(int initialDelayTicks, int intervalTicks, Runnable task) {
      if (intervalTicks < 1) {
         throw new IllegalArgumentException("Interval must be positive");
      } else {
         return schedule(initialDelayTicks, intervalTicks, true, task, ScriptScope.current());
      }
   }

   public ScriptScheduler.TaskHandle runWithDelay(int initialDelayTicks, int delayTicks, Runnable task) {
      if (delayTicks < 1) {
         throw new IllegalArgumentException("Delay must be positive");
      } else {
         return schedule(initialDelayTicks, delayTicks, false, task, ScriptScope.current());
      }
   }

   public boolean cancel(ScriptScheduler.TaskHandle handle) {
      return handle.cancel();
   }

   public boolean pause(ScriptScheduler.TaskHandle handle) {
      return handle.pause();
   }

   public boolean resume(ScriptScheduler.TaskHandle handle) {
      return handle.resume();
   }

   public ScriptScheduler.TaskGroup createGroup() {
      ScriptWorld.server();
      return new ScriptScheduler.TaskGroup(ScriptScope.current());
   }

   public ScriptScheduler.TaskGroup createGroup(Object owner) {
      ScriptWorld.server();
      BooleanSupplier script = ScriptScope.current();
      BooleanSupplier lifetime = ScriptScope.owner(owner);
      return new ScriptScheduler.TaskGroup(() -> script.getAsBoolean() && lifetime.getAsBoolean());
   }

   public ScriptScheduler.TaskGroup createGlobalGroup() {
      ScriptWorld.server();
      return new ScriptScheduler.TaskGroup(() -> true);
   }

   private static ScriptScheduler.TaskHandle schedule(int delay, int period, boolean fixedRate, Runnable action, BooleanSupplier owner) {
      ScriptWorld.server();
      if (delay < 0) {
         throw new IllegalArgumentException("Delay must be nonnegative");
      }

      ScriptScheduler.TaskHandle handle = new ScriptScheduler.TaskHandle(
         ++lastId, clock + Math.max(1, delay), period, fixedRate, Objects.requireNonNull(action), owner
      );
      if (ACTIVE.size() >= 1024) {
         handle.fail("TASK_REJECTED");
      } else {
         ACTIVE.put(handle.id, handle);
      }

      return handle;
   }

   static int taskCount() {
      ScriptWorld.server();
      return ACTIVE.size();
   }

   @SubscribeEvent
   public static void tick(Pre event) {
      clock++;

      for (ScriptScheduler.TaskHandle handle : List.copyOf(ACTIVE.values())) {
         if (handle.action != null) {
            if (!handle.owner.getAsBoolean()) {
               handle.finish("CANCELLED");
            } else if (handle.state.equals("SCHEDULED") && clock >= handle.next) {
               handle.state = "RUNNING";
               handle.last = clock;

               try {
                  ScriptScope.callback(handle.owner, handle.action);
               } catch (RuntimeException error) {
                  handle.fail("CALLBACK_FAILED");
                  LoggerFactory.getLogger("cnpcplus.script").warn("Scheduled script task {} failed", handle.id, error);
                  continue;
               }

               if (handle.state.equals("RUNNING")) {
                  if (handle.period == 0) {
                     handle.finish("COMPLETED");
                  } else {
                     handle.next = handle.fixedRate ? handle.next + handle.period : clock + handle.period;
                     handle.state = "SCHEDULED";
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void stop(ServerStoppedEvent event) {
      for (ScriptScheduler.TaskHandle handle : List.copyOf(ACTIVE.values())) {
         handle.finish("CANCELLED");
      }

      clock = 0L;
   }

   public static final class TaskGroup {
      private final BooleanSupplier owner;
      private boolean cancelled;

      private TaskGroup(BooleanSupplier owner) {
         this.owner = owner;
      }

      public ScriptScheduler.TaskHandle runLater(int delayTicks, Runnable task) {
         return ScriptScheduler.schedule(delayTicks, 0, false, task, () -> !this.cancelled && this.owner.getAsBoolean());
      }

      public ScriptScheduler.TaskHandle runRepeating(int initialDelayTicks, int intervalTicks, Runnable task) {
         if (intervalTicks < 1) {
            throw new IllegalArgumentException("Interval must be positive");
         } else {
            return ScriptScheduler.schedule(initialDelayTicks, intervalTicks, true, task, () -> !this.cancelled && this.owner.getAsBoolean());
         }
      }

      public void cancel() {
         ScriptWorld.server();
         this.cancelled = true;
      }
   }

   public static final class TaskHandle {
      private final long id;
      private final int period;
      private final boolean fixedRate;
      private String state = "SCHEDULED";
      private long next;
      private long last = -1L;
      private long pauseDelay;
      private Runnable action;
      private BooleanSupplier owner;
      private OperationResult.Diagnostic failure;

      private TaskHandle(long id, long next, int period, boolean fixedRate, Runnable action, BooleanSupplier owner) {
         this.id = id;
         this.next = next;
         this.period = period;
         this.fixedRate = fixedRate;
         this.action = action;
         this.owner = owner;
      }

      public long getId() {
         return this.id;
      }

      public String getState() {
         ScriptWorld.server();
         return this.state;
      }

      public long getNextRunTime() {
         return "SCHEDULED".equals(this.getState()) ? this.next : -1L;
      }

      public long getLastRunTime() {
         ScriptWorld.server();
         return this.last;
      }

      public OperationResult.Diagnostic getFailure() {
         ScriptWorld.server();
         return this.failure;
      }

      public boolean isCancelled() {
         return "CANCELLED".equals(this.getState());
      }

      public boolean isDone() {
         return switch (this.getState()) {
            case "COMPLETED", "CANCELLED", "FAILED" -> true;
            default -> false;
         };
      }

      public boolean cancel() {
         if (this.isDone()) {
            return false;
         }

         this.finish("CANCELLED");
         return true;
      }

      private boolean pause() {
         if (!"SCHEDULED".equals(this.getState())) {
            return false;
         }

         this.pauseDelay = Math.max(1L, this.next - ScriptScheduler.clock);
         this.state = "PAUSED";
         return true;
      }

      private boolean resume() {
         if (!"PAUSED".equals(this.getState())) {
            return false;
         }

         this.next = ScriptScheduler.clock + this.pauseDelay;
         this.state = "SCHEDULED";
         return true;
      }

      private void finish(String result) {
         this.state = result;
         this.action = null;
         this.owner = null;
         ScriptScheduler.ACTIVE.remove(this.id);
      }

      private void fail(String reason) {
         this.failure = OperationResult.failure("SCHEDULER", reason).getDiagnostic();
         ScriptDebug.record(this.failure);
         this.finish("FAILED");
      }
   }
}

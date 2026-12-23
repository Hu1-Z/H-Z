package org.admany.quantified.core.common.threading.health;

import java.lang.Thread.State;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.core.common.threading.core.ThreadRole;

public final class ThreadHealthMonitor {
   private static final Logger LOGGER = Logger.getLogger(ThreadHealthMonitor.class.getName());
   private static final ConcurrentMap<Long, ThreadHealthMonitor.Entry> ENTRIES = new ConcurrentHashMap<>();
   private static final Map<ThreadRole, AtomicInteger> ROLE_COUNTS = new EnumMap<>(ThreadRole.class);
   private static volatile Duration heartbeatTolerance = Duration.ofSeconds(5L);

   private ThreadHealthMonitor() {
   }

   public static void setHeartbeatTolerance(Duration tolerance) {
      if (tolerance != null && !tolerance.isZero() && !tolerance.isNegative()) {
         heartbeatTolerance = tolerance;
      } else {
         throw new IllegalArgumentException("Heartbeat tolerance must be positive");
      }
   }

   public static void register(Thread thread, ThreadRole role) {
      Objects.requireNonNull(thread, "thread");
      Objects.requireNonNull(role, "role");
      long id = safeThreadId(thread);
      ThreadHealthMonitor.Entry entry = new ThreadHealthMonitor.Entry(id, thread.getName(), role);
      ENTRIES.put(id, entry);
      ROLE_COUNTS.getOrDefault(role, ROLE_COUNTS.get(ThreadRole.UNKNOWN)).incrementAndGet();
      LOGGER.log(Level.FINEST, "Registered thread {0} as {1}", new Object[]{thread.getName(), role});
   }

   public static void unregister(Thread thread) {
      if (thread != null) {
         ThreadHealthMonitor.Entry removed = ENTRIES.remove(safeThreadId(thread));
         if (removed != null) {
            ROLE_COUNTS.get(removed.role).decrementAndGet();
            removed.terminated = true;
            removed.lastHeartbeat = Instant.now();
         }
      }
   }

   public static void heartbeat(ThreadRole role) {
      Thread current = Thread.currentThread();
      long id = safeThreadId(current);
      ThreadHealthMonitor.Entry entry = ENTRIES.computeIfAbsent(
         id, key -> new ThreadHealthMonitor.Entry(key, current.getName(), role == null ? ThreadRole.UNKNOWN : role)
      );
      entry.role = role == null ? ThreadRole.UNKNOWN : role;
      entry.lastHeartbeat = Instant.now();
      entry.lastState = current.getState();
   }

   public static void recordCrash(ThreadRole role, Throwable throwable) {
      Thread thread = Thread.currentThread();
      long id = safeThreadId(thread);
      ThreadHealthMonitor.Entry entry = ENTRIES.computeIfAbsent(
         id, key -> new ThreadHealthMonitor.Entry(key, thread.getName(), role == null ? ThreadRole.UNKNOWN : role)
      );
      entry.crashCount.incrementAndGet();
      entry.lastHeartbeat = Instant.now();
   }

   private static long safeThreadId(Thread thread) {
      if (thread == null) {
         return -1L;
      }

      try {
         Method threadId = Thread.class.getMethod("threadId");
         Object value = threadId.invoke(thread);
         if (value instanceof Long) {
            return (Long)value;
         }
      } catch (Throwable var4) {
      }

      try {
         Method getId = Thread.class.getMethod("getId");
         Object value = getId.invoke(thread);
         if (value instanceof Long) {
            return (Long)value;
         }
      } catch (Throwable var3) {
      }

      return -1L;
   }

   public static Optional<ThreadHealthStatus> status(long threadId) {
      ThreadHealthMonitor.Entry entry = ENTRIES.get(threadId);
      return entry == null ? Optional.empty() : Optional.of(entry.toStatus());
   }

   public static ThreadHealthSnapshot snapshot() {
      List<ThreadHealthStatus> statuses = new ArrayList<>(ENTRIES.size());
      int stalled = 0;
      int terminated = 0;
      Instant now = Instant.now();

      for (ThreadHealthMonitor.Entry entry : ENTRIES.values()) {
         ThreadHealthStatus status = entry.toStatus(now);
         statuses.add(status);
         if (status.state() == ThreadHealthState.STALLED) {
            stalled++;
         } else if (status.state() == ThreadHealthState.TERMINATED) {
            terminated++;
         }
      }

      statuses.sort((a, b) -> a.threadName().compareToIgnoreCase(b.threadName()));
      return new ThreadHealthSnapshot(now, statuses, stalled, terminated);
   }

   public static Map<ThreadRole, Integer> roleCounts() {
      Map<ThreadRole, Integer> counts = new EnumMap<>(ThreadRole.class);

      for (Map.Entry<ThreadRole, AtomicInteger> entry : ROLE_COUNTS.entrySet()) {
         counts.put(entry.getKey(), entry.getValue().get());
      }

      return counts;
   }

   private static ThreadHealthState deriveState(ThreadHealthMonitor.Entry entry, Instant now) {
      if (entry.terminated) {
         return ThreadHealthState.TERMINATED;
      } else {
         Duration sinceHeartbeat = Duration.between(entry.lastHeartbeat, now);
         if (sinceHeartbeat.compareTo(heartbeatTolerance) > 0) {
            return ThreadHealthState.STALLED;
         } else {
            return entry.lastState != State.WAITING && entry.lastState != State.TIMED_WAITING ? ThreadHealthState.HEALTHY : ThreadHealthState.IDLE;
         }
      }
   }

   static {
      for (ThreadRole role : ThreadRole.values()) {
         ROLE_COUNTS.put(role, new AtomicInteger());
      }
   }

   private static final class Entry {
      final long threadId;
      final String threadName;
      final AtomicInteger crashCount = new AtomicInteger();
      volatile ThreadRole role;
      volatile Instant lastHeartbeat;
      volatile State lastState;
      volatile boolean terminated;

      Entry(long threadId, String threadName, ThreadRole role) {
         this.threadId = threadId;
         this.threadName = threadName;
         this.role = role == null ? ThreadRole.UNKNOWN : role;
         this.lastHeartbeat = Instant.now();
         this.lastState = State.NEW;
      }

      ThreadHealthStatus toStatus() {
         return this.toStatus(Instant.now());
      }

      ThreadHealthStatus toStatus(Instant now) {
         ThreadHealthState state = ThreadHealthMonitor.deriveState(this, now);
         Duration idleDuration = Duration.between(this.lastHeartbeat, now);
         if (idleDuration.isNegative()) {
            idleDuration = Duration.ZERO;
         }

         return new ThreadHealthStatus(this.threadId, this.threadName, this.role, this.lastHeartbeat, idleDuration, this.crashCount.get(), state);
      }
   }
}

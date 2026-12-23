package dev.rilith.swinginglanterns.physics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;

public final class BoundedRecentEventQueue<T> {
   private final int capacity;
   private final ToLongFunction<? super T> timestamp;
   private final Deque<T> events;

   public BoundedRecentEventQueue(int capacity, ToLongFunction<? super T> timestamp) {
      if (capacity <= 0) {
         throw new IllegalArgumentException("capacity must be positive");
      }

      this.capacity = capacity;
      this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
      this.events = new ArrayDeque<>(capacity);
   }

   public boolean offerIfNotDuplicate(T event, BiPredicate<? super T, ? super T> duplicate) {
      Objects.requireNonNull(event, "event");
      Objects.requireNonNull(duplicate, "duplicate");

      for (T existing : this.events) {
         if (duplicate.test(existing, event)) {
            return false;
         }
      }

      if (this.events.size() == this.capacity) {
         this.events.removeFirst();
      }

      this.events.addLast(event);
      return true;
   }

   public int prune(long now, long maxAge) {
      if (maxAge < 0L) {
         throw new IllegalArgumentException("maxAge must be non-negative");
      }

      int before = this.events.size();
      this.events.removeIf(event -> {
         long age = now - this.timestamp.applyAsLong(event);
         return age < 0L || age > maxAge;
      });
      return before - this.events.size();
   }

   public List<T> drainRecent(long now, long maxAge, int maxCount) {
      if (maxCount < 0) {
         throw new IllegalArgumentException("maxCount must be non-negative");
      }

      this.prune(now, maxAge);
      if (maxCount != 0 && !this.events.isEmpty()) {
         int count = Math.min(maxCount, this.events.size());
         List<T> drained = new ArrayList<>(count);

         for (int i = 0; i < count; i++) {
            drained.add(this.events.removeFirst());
         }

         return drained;
      } else {
         return List.of();
      }
   }

   public T takeNewestMatching(long now, long maxAge, Predicate<? super T> match) {
      Objects.requireNonNull(match, "match");
      this.prune(now, maxAge);
      Iterator<T> iterator = this.events.descendingIterator();

      while (iterator.hasNext()) {
         T event = iterator.next();
         if (match.test(event)) {
            iterator.remove();
            return event;
         }
      }

      return null;
   }

   public boolean anyMatching(Predicate<? super T> match) {
      Objects.requireNonNull(match, "match");

      for (T event : this.events) {
         if (match.test(event)) {
            return true;
         }
      }

      return false;
   }

   public void clear() {
      this.events.clear();
   }

   public T peekOldest() {
      return this.events.peekFirst();
   }

   public T pollOldest() {
      return this.events.pollFirst();
   }

   public long oldestTimestamp() {
      T oldest = this.events.peekFirst();
      return oldest == null ? Long.MAX_VALUE : this.timestamp.applyAsLong(oldest);
   }

   public int size() {
      return this.events.size();
   }

   public boolean isEmpty() {
      return this.events.isEmpty();
   }
}

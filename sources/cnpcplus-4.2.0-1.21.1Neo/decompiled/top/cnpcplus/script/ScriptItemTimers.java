package top.cnpcplus.script;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.IntConsumer;
import noppes.npcs.api.CustomNPCsException;
import noppes.npcs.api.ITimers;

public final class ScriptItemTimers implements ITimers {
   private final Map<Integer, ScriptItemTimers.Timer> timers = new HashMap<>();

   public void start(int id, int ticks, boolean repeat) {
      if (this.has(id)) {
         throw new CustomNPCsException("There is already a timer with id: " + id, new Object[0]);
      }

      this.forceStart(id, ticks, repeat);
   }

   public void forceStart(int id, int ticks, boolean repeat) {
      this.timers.put(id, new ScriptItemTimers.Timer(Math.max(1, ticks), repeat));
   }

   public boolean has(int id) {
      return this.timers.containsKey(id);
   }

   public boolean stop(int id) {
      return this.timers.remove(id) != null;
   }

   public void clear() {
      this.timers.clear();
   }

   public void reset(int id) {
      ScriptItemTimers.Timer timer = this.timers.get(id);
      if (timer == null) {
         throw new CustomNPCsException("There is no timer with id: " + id, new Object[0]);
      }

      timer.remaining = timer.interval;
   }

   public void tick(IntConsumer fire) {
      if (!this.timers.isEmpty()) {
         for (Entry<Integer, ScriptItemTimers.Timer> entry : Map.copyOf(this.timers).entrySet()) {
            int id = entry.getKey();
            ScriptItemTimers.Timer timer = entry.getValue();
            if (this.timers.get(id) == timer && --timer.remaining <= 0) {
               if (timer.repeating) {
                  timer.remaining = timer.interval;
               } else {
                  this.timers.remove(id);
               }

               fire.accept(id);
            }
         }
      }
   }

   private static final class Timer {
      final int interval;
      final boolean repeating;
      int remaining;

      Timer(int interval, boolean repeating) {
         this.interval = interval;
         this.repeating = repeating;
         this.remaining = interval;
      }
   }
}

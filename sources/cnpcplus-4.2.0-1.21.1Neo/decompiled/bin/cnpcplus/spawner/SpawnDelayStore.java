package bin.cnpcplus.spawner;

import java.util.Map;
import java.util.WeakHashMap;
import noppes.npcs.roles.JobSpawner;

public final class SpawnDelayStore {
   private static final Map<JobSpawner, Integer> DELAY = new WeakHashMap<>();
   private static final Map<JobSpawner, Long> NEXT = new WeakHashMap<>();

   private SpawnDelayStore() {
   }

   public static synchronized int getDelay(JobSpawner job) {
      Integer v = DELAY.get(job);
      return v == null ? 0 : v;
   }

   public static synchronized void setDelay(JobSpawner job, int delay) {
      if (job != null) {
         DELAY.put(job, Math.max(0, delay));
      }
   }

   public static synchronized long getNextTime(JobSpawner job) {
      Long v = NEXT.get(job);
      return v == null ? 0L : v;
   }

   public static synchronized void setNextTime(JobSpawner job, long time) {
      if (job != null) {
         NEXT.put(job, time);
      }
   }
}

package top.npcpathfindinglegacy.tactics;

import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.UUID;

public final class TacticalDecisionBudget {
   private final LinkedHashMap<UUID, Long> waiting = new LinkedHashMap<>();
   private WeakReference<Object> owner = new WeakReference<>(null);
   private long tick = Long.MIN_VALUE;
   private int used;

   public boolean acquire(Object server, long now, UUID npc) {
      if (this.owner.get() != server || now < this.tick) {
         this.waiting.clear();
         this.owner = new WeakReference<>(server);
         this.tick = Long.MIN_VALUE;
      }

      if (this.tick != now) {
         this.tick = now;
         this.used = 0;
         this.waiting.entrySet().removeIf(e -> now - e.getValue() > 2L);
      }

      this.waiting.put(npc, now);
      if (this.used < 16 && this.waiting.keySet().iterator().next().equals(npc)) {
         this.waiting.remove(npc);
         this.used++;
         return true;
      } else {
         return false;
      }
   }
}

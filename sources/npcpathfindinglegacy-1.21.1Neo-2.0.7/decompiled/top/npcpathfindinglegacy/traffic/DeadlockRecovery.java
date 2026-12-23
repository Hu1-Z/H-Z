package top.npcpathfindinglegacy.traffic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class DeadlockRecovery {
   private final Map<UUID, DeadlockRecovery.Track> tracks = new HashMap<>();

   public DeadlockRecovery.Action update(UUID id, double x, double z, boolean moving, boolean queued, UUID blocker, int priority, long now) {
      DeadlockRecovery.Track track = this.tracks.computeIfAbsent(id, key -> new DeadlockRecovery.Track());
      track.touched = now;
      track.blocker = blocker;
      track.priority = priority;
      double distance = Math.hypot(x - track.x, z - track.z);
      if (!track.initialized || !moving || distance >= 0.2) {
         boolean hadPosition = track.initialized;
         track.initialized = true;
         track.x = x;
         track.z = z;
         track.progressed = now;
         if (hadPosition && distance >= 0.2) {
            track.goodDistance += distance;
         }

         if (!moving || track.goodDistance >= 1.5) {
            track.failures = 0;
            track.goodDistance = 0.0;
         }
      }

      if (moving && now >= track.nextCheck && now - track.progressed >= 40L) {
         track.nextCheck = now + 40L;
         UUID victim = this.cycleVictim(id, now);
         if (victim != null) {
            this.tracks.get(victim).forcedUntil = now + 80L;
            if (!victim.equals(id)) {
               return DeadlockRecovery.Action.NONE;
            }
         }

         if (queued && track.forcedUntil <= now) {
            return DeadlockRecovery.Action.NONE;
         } else if (++track.failures == 1) {
            return DeadlockRecovery.Action.LOCAL;
         } else if (track.failures >= 4 && now >= track.fullAfter) {
            track.fullAfter = now + 200L;
            track.failures = 2;
            return DeadlockRecovery.Action.FULL_PATH;
         } else {
            return DeadlockRecovery.Action.BACKOFF;
         }
      } else {
         return DeadlockRecovery.Action.NONE;
      }
   }

   public UUID cycleVictim(UUID start, long now) {
      List<UUID> chain = new ArrayList<>();
      UUID current = start;

      while (current != null && chain.size() < 64) {
         int repeated = chain.indexOf(current);
         if (repeated >= 0) {
            return chain.subList(repeated, chain.size()).stream().min((a, b) -> {
               int order = Integer.compare(this.tracks.get(a).priority, this.tracks.get(b).priority);
               return order != 0 ? order : b.compareTo(a);
            }).orElse(null);
         }

         DeadlockRecovery.Track track = this.tracks.get(current);
         if (track == null || now - track.touched > 40L) {
            return null;
         }

         chain.add(current);
         current = track.blocker;
      }

      return null;
   }

   public boolean yielding(UUID id, long now) {
      DeadlockRecovery.Track t = this.tracks.get(id);
      return t != null && t.forcedUntil > now;
   }

   public void remove(UUID id) {
      this.tracks.remove(id);
   }

   public void expire(long now) {
      this.tracks.values().removeIf(t -> now - t.touched > 100L);
   }

   public enum Action {
      NONE,
      LOCAL,
      BACKOFF,
      FULL_PATH;
   }

   private static final class Track {
      double x;
      double z;
      double goodDistance;
      long progressed;
      long nextCheck;
      long fullAfter;
      long touched;
      long forcedUntil;
      int failures;
      int priority;
      UUID blocker;
      boolean initialized;
   }
}

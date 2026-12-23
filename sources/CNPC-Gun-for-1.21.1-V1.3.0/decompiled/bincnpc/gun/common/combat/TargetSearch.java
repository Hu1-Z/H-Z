package bincnpc.gun.common.combat;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class TargetSearch {
   public static final int MAX_ENTITIES = 65536;
   public static final int MAX_AGE = 80;

   private TargetSearch() {
   }

   public static List<UUID> rank(TargetSearch.Snapshot snapshot) {
      if (snapshot.range() == 0) {
         return List.of();
      }

      double limit = (double)snapshot.range() * snapshot.range();
      return snapshot.entities()
         .stream()
         .filter(entity -> !entity.id().equals(snapshot.npc()) && distance(snapshot, entity) <= limit)
         .sorted(Comparator.<TargetSearch.Candidate>comparingDouble(entity -> distance(snapshot, entity)).thenComparing(TargetSearch.Candidate::id))
         .map(TargetSearch.Candidate::id)
         .toList();
   }

   private static double distance(TargetSearch.Snapshot snapshot, TargetSearch.Candidate entity) {
      double x = snapshot.x() - entity.x();
      double y = snapshot.y() - entity.y();
      double z = snapshot.z() - entity.z();
      return x * x + y * y + z * z;
   }

   public record Candidate(UUID id, double x, double y, double z) {
      public Candidate(UUID id, double x, double y, double z) {
         if (id != null && Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.z = z;
         } else {
            throw new IllegalArgumentException("target coordinates");
         }
      }
   }

   public record Snapshot(UUID npc, String dimension, long tick, double x, double y, double z, int range, List<TargetSearch.Candidate> entities) {
      public Snapshot(UUID npc, String dimension, long tick, double x, double y, double z, int range, List<TargetSearch.Candidate> entities) {
         if (npc != null
            && dimension != null
            && range >= 0
            && range <= 2048
            && Double.isFinite(x)
            && Double.isFinite(y)
            && Double.isFinite(z)
            && entities != null
            && entities.size() <= 65536) {
            entities = List.copyOf(entities);
            this.npc = npc;
            this.dimension = dimension;
            this.tick = tick;
            this.x = x;
            this.y = y;
            this.z = z;
            this.range = range;
            this.entities = entities;
         } else {
            throw new IllegalArgumentException("target snapshot");
         }
      }

      public boolean matches(UUID npc, String dimension, long now, int range, double x, double y, double z) {
         double dx = this.x - x;
         double dy = this.y - y;
         double dz = this.z - z;
         return this.npc.equals(npc)
            && this.dimension.equals(dimension)
            && this.range == range
            && now >= this.tick
            && now - this.tick <= 80L
            && dx * dx + dy * dy + dz * dz <= 256.0;
      }
   }
}

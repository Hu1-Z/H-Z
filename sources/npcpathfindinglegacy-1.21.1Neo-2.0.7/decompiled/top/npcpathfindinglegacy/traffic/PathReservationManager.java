package top.npcpathfindinglegacy.traffic;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import top.npcpathfindinglegacy.pathfinding.GridPos;

public final class PathReservationManager {
   private final Map<Long, PathReservationManager.Region> regions = new LinkedHashMap<>();
   private final Map<GridPos, Long> index = new HashMap<>();
   private final Map<UUID, PathReservationManager.Request> requests = new HashMap<>();
   private final Map<UUID, PathReservationManager.Presence> presence = new HashMap<>();
   private final Map<UUID, Long> yielding = new HashMap<>();
   private long sequence;

   public long register(Set<GridPos> cells, long now) {
      Set<Long> overlaps = new HashSet<>();

      for (GridPos cell : cells) {
         if (this.index.containsKey(cell)) {
            overlaps.add(this.index.get(cell));
         }
      }

      long id = overlaps.stream().min(Long::compare).orElseGet(() -> ++this.sequence);
      PathReservationManager.Region region = this.regions.computeIfAbsent(id, key -> new PathReservationManager.Region());

      for (long overlap : overlaps) {
         if (overlap != id) {
            PathReservationManager.Region merged = this.regions.remove(overlap);
            region.cells.addAll(merged.cells);
            if (region.owner == null && merged.owner != null) {
               region.owner = merged.owner;
               region.granted = merged.granted;
               region.progressed = merged.progressed;
               region.ownerX = merged.ownerX;
               region.ownerZ = merged.ownerZ;
               region.entered = merged.entered;
            }

            for (PathReservationManager.Request request : this.requests.values()) {
               if (request.region == overlap) {
                  request.region = id;
               }
            }
         }
      }

      region.cells.addAll(cells);
      region.touched = now;

      for (GridPos cell : region.cells) {
         this.index.put(cell, id);
      }

      return id;
   }

   public long regionAt(GridPos cell) {
      return this.index.getOrDefault(cell, 0L);
   }

   public boolean occupies(long regionId, UUID id) {
      PathReservationManager.Region region = this.regions.get(regionId);
      PathReservationManager.Presence p = this.presence.get(id);
      return region != null && p != null && this.inside(region, p);
   }

   public boolean mayTraverse(long regionId, UUID id) {
      PathReservationManager.Region region = this.regions.get(regionId);
      return region != null && (id.equals(region.owner) || this.occupies(regionId, id));
   }

   public boolean waitingForProgress(UUID id, long now) {
      PathReservationManager.Request request = this.requests.get(id);
      PathReservationManager.Region region = request == null ? null : this.regions.get(request.region);
      return region != null && (region.owner != null && now - region.progressed < 120L || now - request.joined < 120L);
   }

   public void observe(UUID id, double x, double y, double z, double radius, long now) {
      this.presence.put(id, new PathReservationManager.Presence(x, y, z, radius, now));
   }

   public PathReservationManager.Permission request(UUID id, long regionId, int priority, long now) {
      PathReservationManager.Region region = this.regions.get(regionId);
      if (region == null) {
         this.cancel(id);
         return PathReservationManager.Permission.FREE;
      }

      PathReservationManager.Request request = this.requests.get(id);
      if (request != null && request.region != regionId) {
         this.cancel(id);
      }

      request = this.requests.computeIfAbsent(id, key -> new PathReservationManager.Request(regionId, now, priority));
      request.touched = now;
      request.priority = priority;
      region.touched = now;
      this.maintainOwner(region, now);
      PathReservationManager.Presence here = this.presence.get(id);
      boolean inside = here != null && this.inside(region, here);
      if (this.yielding.getOrDefault(id, 0L) > now) {
         return new PathReservationManager.Permission(false, region.owner, inside);
      }

      if (region.owner == null) {
         UUID occupant = this.occupant(region, null);
         UUID next = occupant != null
            ? occupant
            : this.requests
               .entrySet()
               .stream()
               .filter(e -> e.getValue().region == regionId && now - e.getValue().touched <= 40L && this.yielding.getOrDefault(e.getKey(), 0L) <= now)
               .min(
                  Comparator.<Entry<UUID, PathReservationManager.Request>>comparingLong(e -> -(e.getValue().priority + (now - e.getValue().joined) / 40L))
                     .thenComparingLong(e -> e.getValue().joined)
                     .thenComparing(Entry::getKey)
               )
               .map(Entry::getKey)
               .orElse(null);
         if (next != null && this.requests.containsKey(next)) {
            region.owner = next;
            region.granted = region.progressed = now;
            region.entered = false;
            PathReservationManager.Presence p = this.presence.get(next);
            if (p != null) {
               region.ownerX = p.x;
               region.ownerZ = p.z;
            }
         } else if (occupant != null) {
            return new PathReservationManager.Permission(false, occupant, inside);
         }
      }

      if (!id.equals(region.owner)) {
         return new PathReservationManager.Permission(false, region.owner, inside);
      }

      UUID blocker = this.occupant(region, id);
      return blocker == null ? PathReservationManager.Permission.FREE : new PathReservationManager.Permission(false, blocker, false);
   }

   private void maintainOwner(PathReservationManager.Region region, long now) {
      UUID owner = region.owner;
      if (owner != null) {
         PathReservationManager.Presence p = this.presence.get(owner);
         PathReservationManager.Request request = this.requests.get(owner);
         if (p != null && now - p.touched <= 40L && request != null && now - request.touched <= 40L) {
            boolean inside = this.inside(region, p);
            if (region.entered && !inside) {
               region.owner = null;
               this.requests.remove(owner);
            } else {
               region.entered |= inside;
               double dx = p.x - region.ownerX;
               double dz = p.z - region.ownerZ;
               if (dx * dx + dz * dz >= 0.04) {
                  region.progressed = now;
                  region.ownerX = p.x;
                  region.ownerZ = p.z;
               }

               if (!region.entered && now - region.granted > 80L || now - region.progressed > 120L) {
                  this.yield(owner, now + 80L);
               }
            }
         } else {
            region.owner = null;
         }
      }
   }

   private UUID occupant(PathReservationManager.Region region, UUID except) {
      return this.presence
         .entrySet()
         .stream()
         .filter(e -> !e.getKey().equals(except) && this.inside(region, e.getValue()))
         .map(Entry::getKey)
         .min(UUID::compareTo)
         .orElse(null);
   }

   private boolean inside(PathReservationManager.Region region, PathReservationManager.Presence p) {
      for (int x = (int)Math.floor(p.x - p.radius); x <= (int)Math.floor(p.x + p.radius); x++) {
         for (int z = (int)Math.floor(p.z - p.radius); z <= (int)Math.floor(p.z + p.radius); z++) {
            for (int y = (int)Math.floor(p.y - 0.1); y <= (int)Math.floor(p.y + 0.1); y++) {
               if (region.cells.contains(new GridPos(x, y, z))) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public void yield(UUID id, long until) {
      this.cancel(id);
      this.yielding.put(id, until);
   }

   public void cancel(UUID id) {
      this.requests.remove(id);

      for (PathReservationManager.Region region : this.regions.values()) {
         if (id.equals(region.owner)) {
            region.owner = null;
         }
      }
   }

   public void remove(UUID id) {
      this.cancel(id);
      this.presence.remove(id);
      this.yielding.remove(id);
   }

   public void expire(long now) {
      this.presence.entrySet().removeIf(e -> now - e.getValue().touched > 40L);
      this.requests.entrySet().removeIf(e -> now - e.getValue().touched > 40L);
      this.yielding.values().removeIf(until -> until <= now);

      for (PathReservationManager.Region region : this.regions.values()) {
         this.maintainOwner(region, now);
      }

      this.regions
         .entrySet()
         .removeIf(
            e -> e.getValue().owner == null
               && now - e.getValue().touched > 200L
               && this.requests.values().stream().noneMatch(r -> r.region == (Long)e.getKey())
         );
      this.index.entrySet().removeIf(e -> !this.regions.containsKey(e.getValue()));
   }

   public record Permission(boolean allowed, UUID waitingOn, boolean retreat) {
      public static final PathReservationManager.Permission FREE = new PathReservationManager.Permission(true, null, false);
   }

   private record Presence(double x, double y, double z, double radius, long touched) {
   }

   private static final class Region {
      final Set<GridPos> cells = new HashSet<>();
      UUID owner;
      long granted;
      long progressed;
      long touched;
      double ownerX;
      double ownerZ;
      boolean entered;
   }

   private static final class Request {
      long region;
      long joined;
      long touched;
      int priority;

      Request(long region, long now, int priority) {
         this.region = region;
         this.joined = this.touched = now;
         this.priority = priority;
      }
   }
}

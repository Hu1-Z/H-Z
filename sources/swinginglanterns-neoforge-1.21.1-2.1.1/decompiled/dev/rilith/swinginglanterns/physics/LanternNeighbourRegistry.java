package dev.rilith.swinginglanterns.physics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class LanternNeighbourRegistry {
   public static final double MAX_INTERACTION_RADIUS = 4.0;
   private static final int CELL_SIZE = 8;
   public static final int MAX_CAPSULES = 34;
   static final double REJECT_MARGIN = 0.001;
   private LanternNeighbourRegistry.CellGrid published = new LanternNeighbourRegistry.CellGrid();
   private LanternNeighbourRegistry.CellGrid building = new LanternNeighbourRegistry.CellGrid();
   private List<LanternNeighbourRegistry.Entry> readPool = new ArrayList<>();
   private List<LanternNeighbourRegistry.Entry> writePool = new ArrayList<>();
   private int poolUsed;

   public void beginFrame() {
      LanternNeighbourRegistry.CellGrid swapGrids = this.published;
      this.published = this.building;
      this.building = swapGrids;
      this.building.clear();
      List<LanternNeighbourRegistry.Entry> swapPools = this.readPool;
      this.readPool = this.writePool;
      this.writePool = swapPools;
      this.poolUsed = 0;
   }

   public LanternNeighbourRegistry.Entry open(long id) {
      LanternNeighbourRegistry.Entry entry;
      if (this.poolUsed < this.writePool.size()) {
         entry = this.writePool.get(this.poolUsed);
      } else {
         entry = new LanternNeighbourRegistry.Entry();
         this.writePool.add(entry);
      }

      this.poolUsed++;
      entry.reset(id);
      return entry;
   }

   public void addCapsule(LanternNeighbourRegistry.Entry entry, double ax, double ay, double az, double bx, double by, double bz, double radius) {
      if (entry != null) {
         entry.add(ax, ay, az, bx, by, bz, radius);
      }
   }

   public void close(LanternNeighbourRegistry.Entry entry) {
      if (entry != null && entry.capsuleCount != 0) {
         entry.finish();
         this.building.add(cellKey(entry.centreX, entry.centreY, entry.centreZ), entry);
      }
   }

   public void collectNear(double x, double y, double z, long excludeId, List<LanternNeighbourRegistry.Entry> out) {
      this.collectNear(x, y, z, 4.0, excludeId, out);
   }

   public void collectNear(double x, double y, double z, double reach, long excludeId, List<LanternNeighbourRegistry.Entry> out) {
      this.collectNear(x, y, z, reach, x, y, z, excludeId, out);
   }

   public void collectNear(
      double x, double y, double z, double reach, double anchorX, double anchorY, double anchorZ, long excludeId, List<LanternNeighbourRegistry.Entry> out
   ) {
      out.clear();
      double callerReach = reach >= 0.0 ? Math.min(reach, 4.0) : 4.0;
      double span = callerReach + this.published.maxExtent();
      int baseX = Math.floorDiv((int)Math.floor(anchorX), 8);
      int baseY = Math.floorDiv((int)Math.floor(anchorY), 8);
      int baseZ = Math.floorDiv((int)Math.floor(anchorZ), 8);
      int minCellX = Math.max(baseX - 1, Math.floorDiv((int)Math.floor(x - span), 8));
      int maxCellX = Math.min(baseX + 1, Math.floorDiv((int)Math.floor(x + span), 8));
      int minCellY = Math.max(baseY - 1, Math.floorDiv((int)Math.floor(y - span), 8));
      int maxCellY = Math.min(baseY + 1, Math.floorDiv((int)Math.floor(y + span), 8));
      int minCellZ = Math.max(baseZ - 1, Math.floorDiv((int)Math.floor(z - span), 8));
      int maxCellZ = Math.min(baseZ + 1, Math.floorDiv((int)Math.floor(z + span), 8));

      for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
         for (int cellY = minCellY; cellY <= maxCellY; cellY++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
               List<LanternNeighbourRegistry.Entry> cell = this.published.get(packCell(cellX, cellY, cellZ));
               if (cell != null) {
                  for (int i = 0; i < cell.size(); i++) {
                     LanternNeighbourRegistry.Entry entry = cell.get(i);
                     if (entry.id != excludeId) {
                        double ddx = entry.centreX - x;
                        double ddy = entry.centreY - y;
                        double ddz = entry.centreZ - z;
                        double limit = entry.extent + callerReach;
                        if (!(ddx * ddx + ddy * ddy + ddz * ddz > limit * limit)) {
                           out.add(entry);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean deepestContact(
      List<LanternNeighbourRegistry.Entry> neighbours,
      double ax,
      double ay,
      double az,
      double bx,
      double by,
      double bz,
      double radius,
      LanternCollisionMath.Contact contact,
      LanternCollisionMath.Contact deepest
   ) {
      double midX = (ax + bx) * 0.5;
      double midY = (ay + by) * 0.5;
      double midZ = (az + bz) * 0.5;
      double axisX = bx - ax;
      double axisY = by - ay;
      double axisZ = bz - az;
      double reach = 0.5 * Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ) + radius + 0.001;
      double pad = radius + 0.001;
      double minX = Math.min(ax, bx) - pad;
      double maxX = Math.max(ax, bx) + pad;
      double minY = Math.min(ay, by) - pad;
      double maxY = Math.max(ay, by) + pad;
      double minZ = Math.min(az, bz) - pad;
      double maxZ = Math.max(az, bz) + pad;
      double deepestPenetration = 0.0;
      double normalX = 0.0;
      double normalY = 0.0;
      double normalZ = 0.0;
      double deepestT = 0.0;

      for (int i = 0; i < neighbours.size(); i++) {
         LanternNeighbourRegistry.Entry other = neighbours.get(i);
         double dx = other.centreX - midX;
         double dy = other.centreY - midY;
         double dz = other.centreZ - midZ;
         double distanceSq = dx * dx + dy * dy + dz * dz;
         double limit = reach + other.extent;
         if (!(distanceSq > limit * limit) || !(distanceSq < Double.POSITIVE_INFINITY)) {
            for (int j = 0; j < other.capsuleCount; j++) {
               double r = other.radius[j];
               double sx = other.startX[j];
               double ex = other.endX[j];
               if (!(Math.min(sx, ex) - r > maxX) && !(minX > Math.max(sx, ex) + r)) {
                  double sy = other.startY[j];
                  double ey = other.endY[j];
                  if (!(Math.min(sy, ey) - r > maxY) && !(minY > Math.max(sy, ey) + r)) {
                     double sz = other.startZ[j];
                     double ez = other.endZ[j];
                     if (!(Math.min(sz, ez) - r > maxZ)
                        && !(minZ > Math.max(sz, ez) + r)
                        && LanternCollisionMath.capsuleCapsule(ax, ay, az, bx, by, bz, radius, sx, sy, sz, ex, ey, ez, r, contact)
                        && !(contact.penetration <= deepestPenetration)) {
                        deepestPenetration = contact.penetration;
                        normalX = contact.normalX;
                        normalY = contact.normalY;
                        normalZ = contact.normalZ;
                        deepestT = contact.firstT;
                     }
                  }
               }
            }
         }
      }

      deepest.clear();
      deepest.penetration = deepestPenetration;
      deepest.normalX = normalX;
      deepest.normalY = normalY;
      deepest.normalZ = normalZ;
      deepest.firstT = deepestT;
      return deepestPenetration > 0.0;
   }

   public boolean isEmpty() {
      return this.published.isEmpty();
   }

   public void clear() {
      this.published.clear();
      this.building.clear();
      this.readPool.clear();
      this.writePool.clear();
      this.poolUsed = 0;
   }

   private static long cellKey(double x, double y, double z) {
      return packCell(Math.floorDiv((int)Math.floor(x), 8), Math.floorDiv((int)Math.floor(y), 8), Math.floorDiv((int)Math.floor(z), 8));
   }

   private static long packCell(int cellX, int cellY, int cellZ) {
      return (cellX & 2097151L) << 42 | (cellY & 2097151L) << 21 | cellZ & 2097151L;
   }

   private static final class CellGrid {
      private long[] keys = new long[64];
      private boolean[] used = new boolean[64];
      private List<LanternNeighbourRegistry.Entry>[] lists = newLists(64);
      private int size;
      private double maxExtent;

      boolean isEmpty() {
         return this.size == 0;
      }

      double maxExtent() {
         return this.maxExtent;
      }

      void clear() {
         if (this.size > 0) {
            Arrays.fill(this.used, false);
            this.size = 0;
         }

         this.maxExtent = 0.0;
      }

      List<LanternNeighbourRegistry.Entry> get(long key) {
         int mask = this.keys.length - 1;

         for (int i = slot(key, mask); this.used[i]; i = i + 1 & mask) {
            if (this.keys[i] == key) {
               return this.lists[i];
            }
         }

         return null;
      }

      void add(long key, LanternNeighbourRegistry.Entry entry) {
         if (entry.extent > this.maxExtent) {
            this.maxExtent = entry.extent;
         }

         if ((this.size + 1) * 2 > this.keys.length) {
            this.grow();
         }

         int mask = this.keys.length - 1;

         int i;
         for (i = slot(key, mask); this.used[i]; i = i + 1 & mask) {
            if (this.keys[i] == key) {
               this.lists[i].add(entry);
               return;
            }
         }

         this.used[i] = true;
         this.keys[i] = key;
         this.size++;
         List<LanternNeighbourRegistry.Entry> list = this.lists[i];
         if (list == null) {
            list = new ArrayList<>();
            this.lists[i] = list;
         } else {
            list.clear();
         }

         list.add(entry);
      }

      private void grow() {
         long[] oldKeys = this.keys;
         boolean[] oldUsed = this.used;
         List<LanternNeighbourRegistry.Entry>[] oldLists = this.lists;
         int capacity = oldKeys.length * 2;
         this.keys = new long[capacity];
         this.used = new boolean[capacity];
         this.lists = newLists(capacity);
         int mask = capacity - 1;

         for (int j = 0; j < oldKeys.length; j++) {
            if (oldUsed[j]) {
               int i = slot(oldKeys[j], mask);

               while (this.used[i]) {
                  i = i + 1 & mask;
               }

               this.used[i] = true;
               this.keys[i] = oldKeys[j];
               this.lists[i] = oldLists[j];
            }
         }
      }

      private static int slot(long key, int mask) {
         long h = key * -7046029254386353131L;
         return (int)(h ^ h >>> 32) & mask;
      }

      private static List<LanternNeighbourRegistry.Entry>[] newLists(int capacity) {
         return new List[capacity];
      }
   }

   public static final class Entry {
      public long id;
      public int capsuleCount;
      public final double[] startX = new double[34];
      public final double[] startY = new double[34];
      public final double[] startZ = new double[34];
      public final double[] endX = new double[34];
      public final double[] endY = new double[34];
      public final double[] endZ = new double[34];
      public final double[] radius = new double[34];
      public double centreX;
      public double centreY;
      public double centreZ;
      public double extent;

      void reset(long entryId) {
         this.id = entryId;
         this.capsuleCount = 0;
         this.centreX = this.centreY = this.centreZ = 0.0;
         this.extent = 0.0;
      }

      void add(double ax, double ay, double az, double bx, double by, double bz, double r) {
         if (this.capsuleCount < 34) {
            int i = this.capsuleCount++;
            this.startX[i] = ax;
            this.startY[i] = ay;
            this.startZ[i] = az;
            this.endX[i] = bx;
            this.endY[i] = by;
            this.endZ[i] = bz;
            this.radius[i] = r;
         }
      }

      void finish() {
         if (this.capsuleCount != 0) {
            double sumX = 0.0;
            double sumY = 0.0;
            double sumZ = 0.0;

            for (int i = 0; i < this.capsuleCount; i++) {
               sumX += this.startX[i] + this.endX[i];
               sumY += this.startY[i] + this.endY[i];
               sumZ += this.startZ[i] + this.endZ[i];
            }

            double count = this.capsuleCount * 2.0;
            this.centreX = sumX / count;
            this.centreY = sumY / count;
            this.centreZ = sumZ / count;
            double furthest = 0.0;

            for (int i = 0; i < this.capsuleCount; i++) {
               furthest = Math.max(furthest, this.distanceTo(this.startX[i], this.startY[i], this.startZ[i]) + this.radius[i]);
               furthest = Math.max(furthest, this.distanceTo(this.endX[i], this.endY[i], this.endZ[i]) + this.radius[i]);
            }

            this.extent = furthest;
         }
      }

      private double distanceTo(double px, double py, double pz) {
         double dx = px - this.centreX;
         double dy = py - this.centreY;
         double dz = pz - this.centreZ;
         return Math.sqrt(dx * dx + dy * dy + dz * dz);
      }
   }
}

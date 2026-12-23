package top.npcpathfindinglegacy.pathfinding;

public final class TerrainSnapshot {
   public static final int BODY = 1;
   public static final int SUPPORT = 2;
   public static final int LADDER = 4;
   public static final int WATER = 8;
   public static final int WALL_NORTH = 16;
   public static final int WALL_SOUTH = 32;
   public static final int WALL_WEST = 64;
   public static final int WALL_EAST = 128;
   static final int[][] HORIZONTAL = new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
   private static final int[] WALL_FACES = new int[]{32, 16, 128, 64};
   private final GridPos minimum;
   private final int sizeX;
   private final int sizeY;
   private final int sizeZ;
   private final int bodyHeight;
   private final int bodyRadius;
   private final byte[] blocks;
   private final byte[] sightBlocked;
   private final short[] supportHeights;
   private final boolean swimming;
   private final double bodyWidth;
   private final double actualBodyHeight;

   public TerrainSnapshot(GridPos minimum, int sizeX, int sizeY, int sizeZ, int bodyHeight, int bodyRadius, boolean swimming, byte[] blocks) {
      this(minimum, sizeX, sizeY, sizeZ, bodyHeight, bodyRadius, swimming, blocks, bodyRadius * 2 + 0.6, bodyHeight);
   }

   public TerrainSnapshot(
      GridPos minimum,
      int sizeX,
      int sizeY,
      int sizeZ,
      int bodyHeight,
      int bodyRadius,
      boolean swimming,
      byte[] blocks,
      double bodyWidth,
      double actualBodyHeight
   ) {
      this(minimum, sizeX, sizeY, sizeZ, bodyHeight, bodyRadius, swimming, blocks, bodyWidth, actualBodyHeight, null);
   }

   public TerrainSnapshot(
      GridPos minimum,
      int sizeX,
      int sizeY,
      int sizeZ,
      int bodyHeight,
      int bodyRadius,
      boolean swimming,
      byte[] blocks,
      double bodyWidth,
      double actualBodyHeight,
      byte[] sightBlocked
   ) {
      this(minimum, sizeX, sizeY, sizeZ, bodyHeight, bodyRadius, swimming, blocks, bodyWidth, actualBodyHeight, sightBlocked, null);
   }

   public TerrainSnapshot(
      GridPos minimum,
      int sizeX,
      int sizeY,
      int sizeZ,
      int bodyHeight,
      int bodyRadius,
      boolean swimming,
      byte[] blocks,
      double bodyWidth,
      double actualBodyHeight,
      byte[] sightBlocked,
      short[] supportHeights
   ) {
      if (sizeX > 0 && sizeY > 0 && sizeZ > 0 && (long)sizeX * sizeY * sizeZ == blocks.length) {
         this.minimum = minimum;
         this.sizeX = sizeX;
         this.sizeY = sizeY;
         this.sizeZ = sizeZ;
         this.bodyHeight = bodyHeight;
         this.bodyRadius = bodyRadius;
         this.swimming = swimming;
         this.bodyWidth = bodyWidth;
         this.actualBodyHeight = actualBodyHeight;
         this.blocks = (byte[])blocks.clone();
         if (sightBlocked != null && sightBlocked.length != blocks.length) {
            throw new IllegalArgumentException("Invalid sight snapshot");
         }

         this.sightBlocked = sightBlocked == null ? null : (byte[])sightBlocked.clone();
         if (supportHeights != null && supportHeights.length != blocks.length) {
            throw new IllegalArgumentException("Invalid height snapshot");
         }

         this.supportHeights = supportHeights == null ? null : (short[])supportHeights.clone();
      } else {
         throw new IllegalArgumentException("Invalid snapshot dimensions");
      }
   }

   public boolean fullSupport(GridPos feet) {
      if (this.snowHeight(feet) > 0.0 || (this.flags(feet.below()) & 2) == 0) {
         return false;
      }

      if (this.supportHeights == null) {
         return true;
      }

      GridPos below = feet.below();
      int x = below.x() - this.minimum.x();
      int y = below.y() - this.minimum.y();
      int z = below.z() - this.minimum.z();
      return this.supportHeights[(y * this.sizeZ + z) * this.sizeX + x] == 1000;
   }

   static boolean hasSupportTop(double top) {
      return top > 0.0 && top <= 1.01;
   }

   public boolean groundLineClear(GridPos from, GridPos to) {
      if (from.y() != to.y()) {
         return false;
      }

      int samples = Math.max(1, (int)Math.ceil(Math.sqrt(from.distanceSquared(to)) * 10.0));

      for (int step = 0; step <= samples; step++) {
         double part = (double)step / samples;
         double x = from.x() + 0.5 + (to.x() - from.x()) * part;
         double z = from.z() + 0.5 + (to.z() - from.z()) * part;
         GridPos feet = new GridPos((int)Math.floor(x), from.y(), (int)Math.floor(z));
         if (!this.fullSupport(feet) || (this.flags(feet) & 12) != 0 || !this.jumpBodyClear(x, from.y(), z) || !this.shortcutCollisionClear(x, from.y(), z)) {
            return false;
         }
      }

      return true;
   }

   private boolean shortcutCollisionClear(double x, double y, double z) {
      if (this.sightBlocked == null) {
         return true;
      }

      double half = this.bodyWidth * 0.5;

      for (int py = (int)Math.floor(y + 1.0E-6); py <= (int)Math.floor(y + this.actualBodyHeight - 1.0E-6); py++) {
         for (int px = (int)Math.floor(x - half + 1.0E-6); px <= (int)Math.floor(x + half - 1.0E-6); px++) {
            for (int pz = (int)Math.floor(z - half + 1.0E-6); pz <= (int)Math.floor(z + half - 1.0E-6); pz++) {
               int sx = px - this.minimum.x();
               int sy = py - this.minimum.y();
               int sz = pz - this.minimum.z();
               if (sx < 0
                  || sy < 0
                  || sz < 0
                  || sx >= this.sizeX
                  || sy >= this.sizeY
                  || sz >= this.sizeZ
                  || this.sightBlocked[(sy * this.sizeZ + sz) * this.sizeX + sx] != 0) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   public boolean lineOfSight(GridPos from, GridPos target) {
      double dx = target.x() - from.x();
      double dy = target.y() - from.y();
      double dz = target.z() - from.z();
      int samples = Math.max(1, (int)Math.ceil(Math.sqrt(dx * dx + dy * dy + dz * dz) * 4.0));

      for (int step = 0; step <= samples; step++) {
         double part = (double)step / samples;
         GridPos point = new GridPos(
            (int)Math.floor(from.x() + 0.5 + dx * part),
            (int)Math.floor(from.y() + Math.min(1.5, this.actualBodyHeight * 0.85) + dy * part),
            (int)Math.floor(from.z() + 0.5 + dz * part)
         );
         if (this.sightBlocked == null) {
            if ((this.flags(point) & 1) == 0) {
               return false;
            }
         } else {
            int x = point.x() - this.minimum.x();
            int y = point.y() - this.minimum.y();
            int z = point.z() - this.minimum.z();
            if (x < 0
               || y < 0
               || z < 0
               || x >= this.sizeX
               || y >= this.sizeY
               || z >= this.sizeZ
               || this.sightBlocked[(y * this.sizeZ + z) * this.sizeX + x] != 0) {
               return false;
            }
         }
      }

      return true;
   }

   private double snowHeight(GridPos pos) {
      if (this.supportHeights == null) {
         return -1.0;
      } else {
         int x = pos.x() - this.minimum.x();
         int y = pos.y() - this.minimum.y();
         int z = pos.z() - this.minimum.z();
         if (x >= 0 && y >= 0 && z >= 0 && x < this.sizeX && y < this.sizeY && z < this.sizeZ) {
            short value = this.supportHeights[(y * this.sizeZ + z) * this.sizeX + x];
            return value < 0 ? (-value - 1) / 1000.0 : -1.0;
         } else {
            return -1.0;
         }
      }
   }

   public boolean jumpBodyClear(double x, double y, double z) {
      double halfWidth = this.bodyWidth * 0.5;
      int minX = (int)Math.floor(x - halfWidth + 1.0E-6);
      int maxX = (int)Math.floor(x + halfWidth - 1.0E-6);
      int minZ = (int)Math.floor(z - halfWidth + 1.0E-6);
      int maxZ = (int)Math.floor(z + halfWidth - 1.0E-6);
      int minY = (int)Math.floor(y + 1.0E-6);
      int maxY = (int)Math.floor(y + this.actualBodyHeight - 1.0E-6);

      for (int py = minY; py <= maxY; py++) {
         for (int px = minX; px <= maxX; px++) {
            for (int pz = minZ; pz <= maxZ; pz++) {
               GridPos pos = new GridPos(px, py, pz);
               double snow = this.snowHeight(pos);
               if ((this.flags(pos) & 1) == 0 || snow > 0.0 && py + snow > y + 1.0E-6) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   public int flags(GridPos pos) {
      int x = pos.x() - this.minimum.x();
      int y = pos.y() - this.minimum.y();
      int z = pos.z() - this.minimum.z();
      return x >= 0 && y >= 0 && z >= 0 && x < this.sizeX && y < this.sizeY && z < this.sizeZ
         ? Byte.toUnsignedInt(this.blocks[(y * this.sizeZ + z) * this.sizeX + x])
         : 0;
   }

   public boolean bodyClear(GridPos feet) {
      for (int y = 0; y < this.bodyHeight; y++) {
         for (int dx = -this.bodyRadius; dx <= this.bodyRadius; dx++) {
            for (int dz = -this.bodyRadius; dz <= this.bodyRadius; dz++) {
               if ((this.flags(feet.offset(dx, y, dz)) & 1) == 0) {
                  return false;
               }
            }
         }
      }

      double snow = this.snowHeight(feet);
      return this.supportHeights == null || this.jumpBodyClear(feet.x() + 0.5, feet.y() + Math.max(0.0, snow), feet.z() + 0.5);
   }

   public boolean standable(GridPos feet, boolean ladders) {
      return !this.bodyClear(feet)
         ? false
         : (this.flags(feet.below()) & 2) != 0 || this.swimming && (this.flags(feet) & 8) != 0 || ladders && this.ladder(feet);
   }

   public boolean ladder(GridPos feet) {
      return ((this.flags(feet) | this.flags(feet.below())) & 4) != 0;
   }

   public int wallDirection(GridPos feet) {
      for (int i = 0; i < HORIZONTAL.length; i++) {
         int[] d = HORIZONTAL[i];
         if ((this.flags(feet.offset(d[0], 0, d[1])) & WALL_FACES[i]) != 0 || (this.flags(feet.offset(d[0], 1, d[1])) & WALL_FACES[i]) != 0) {
            return i;
         }
      }

      return -1;
   }

   public boolean wallSupported(GridPos feet) {
      return this.bodyClear(feet) && this.wallDirection(feet) >= 0;
   }

   public double exposure(GridPos feet) {
      int exposed = 0;

      for (int[] d : HORIZONTAL) {
         if (!this.standable(feet.offset(d[0], 0, d[1]), false)) {
            exposed++;
         }
      }

      return exposed * 0.15 + ((this.flags(feet) & 8) != 0 ? 2.0 : 0.0);
   }
}

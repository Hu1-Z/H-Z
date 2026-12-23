package com.concorddeco.shape;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.phys.AABB;

public final class VoxelSet {
   private static final int OFFSET = 1024;
   private static final int MASK = 2097151;
   private final Set<Long> voxels = new HashSet<>();
   private int minX = Integer.MAX_VALUE;
   private int minY = Integer.MAX_VALUE;
   private int minZ = Integer.MAX_VALUE;
   private int maxX = Integer.MIN_VALUE;
   private int maxY = Integer.MIN_VALUE;
   private int maxZ = Integer.MIN_VALUE;

   public void add(int x, int y, int z) {
      if (this.voxels.add(key(x, y, z))) {
         this.minX = Math.min(this.minX, x);
         this.minY = Math.min(this.minY, y);
         this.minZ = Math.min(this.minZ, z);
         this.maxX = Math.max(this.maxX, x);
         this.maxY = Math.max(this.maxY, y);
         this.maxZ = Math.max(this.maxZ, z);
      }
   }

   public boolean contains(int x, int y, int z) {
      return this.voxels.contains(key(x, y, z));
   }

   public boolean isEmpty() {
      return this.voxels.isEmpty();
   }

   public List<AABB> toBoxes() {
      List<AABB> boxes = new ArrayList<>();
      Set<Long> used = new HashSet<>();

      for (int y = this.minY; y <= this.maxY; y++) {
         for (int z = this.minZ; z <= this.maxZ; z++) {
            for (int x = this.minX; x <= this.maxX; x++) {
               if (this.free(x, y, z, used)) {
                  int x2 = x;

                  while (x2 + 1 <= this.maxX && this.free(x2 + 1, y, z, used)) {
                     x2++;
                  }

                  int z2 = z;

                  while (z2 + 1 <= this.maxZ && this.rowFree(x, x2, y, z2 + 1, used)) {
                     z2++;
                  }

                  int y2 = y;

                  while (y2 + 1 <= this.maxY && this.layerFree(x, x2, y2 + 1, z, z2, used)) {
                     y2++;
                  }

                  for (int yy = y; yy <= y2; yy++) {
                     for (int zz = z; zz <= z2; zz++) {
                        for (int xx = x; xx <= x2; xx++) {
                           used.add(key(xx, yy, zz));
                        }
                     }
                  }

                  boxes.add(new AABB(x, y, z, x2 + 1, y2 + 1, z2 + 1));
               }
            }
         }
      }

      return boxes;
   }

   private boolean free(int x, int y, int z, Set<Long> used) {
      long key = key(x, y, z);
      return this.voxels.contains(key) && !used.contains(key);
   }

   private boolean rowFree(int x1, int x2, int y, int z, Set<Long> used) {
      for (int x = x1; x <= x2; x++) {
         if (!this.free(x, y, z, used)) {
            return false;
         }
      }

      return true;
   }

   private boolean layerFree(int x1, int x2, int y, int z1, int z2, Set<Long> used) {
      for (int z = z1; z <= z2; z++) {
         if (!this.rowFree(x1, x2, y, z, used)) {
            return false;
         }
      }

      return true;
   }

   private static long key(int x, int y, int z) {
      return (long)(x + 1024 & 2097151) << 42 | (long)(y + 1024 & 2097151) << 21 | z + 1024 & 2097151;
   }
}

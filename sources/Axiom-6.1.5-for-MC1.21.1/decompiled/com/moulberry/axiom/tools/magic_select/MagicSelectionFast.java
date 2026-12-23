package com.moulberry.axiom.tools.magic_select;

import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.utils.IntWrapper;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.shorts.ShortArrayFIFOQueue;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;

public class MagicSelectionFast {
   private static MagicSelectionFast.CalculatedSection calculateSection(class_1937 world, int cx, int cy, int cz, class_2248 block) {
      class_2818 chunk = world.method_8497(cx, cz);
      int sectionIndex = chunk.method_31603(cy);
      if (sectionIndex >= 0 && sectionIndex < chunk.method_32890()) {
         class_2826 section = chunk.method_38259(sectionIndex);
         if (section.method_38292()) {
            return new MagicSelectionFast.BooleanCalculatedSection(block == class_2246.field_10124, cx << 4, cy << 4, cz << 4);
         }

         if (!section.method_19523(state -> state.method_26204() == block)) {
            return new MagicSelectionFast.BooleanCalculatedSection(false, cx << 4, cy << 4, cz << 4);
         }

         int index = 0;
         int count = 0;
         boolean[] contains = new boolean[4096];

         for (int z = 0; z < 16; z++) {
            for (int y = 0; y < 16; y++) {
               for (int x = 0; x < 16; x++) {
                  class_2680 blockState = section.method_12254(x, y, z);
                  if (blockState.method_26204() == block) {
                     contains[index] = true;
                     count++;
                  }

                  index++;
               }
            }
         }

         if (count == 0) {
            return new MagicSelectionFast.BooleanCalculatedSection(false, cx << 4, cy << 4, cz << 4);
         } else {
            return count == 4096
               ? new MagicSelectionFast.BooleanCalculatedSection(true, cx << 4, cy << 4, cz << 4)
               : new MagicSelectionFast.ArrayCalculatedSection(contains, cx << 4, cy << 4, cz << 4);
         }
      } else {
         return new MagicSelectionFast.BooleanCalculatedSection(false, cx << 4, cy << 4, cz << 4);
      }
   }

   private record ArrayCalculatedSection(boolean[] contains, int chunkOriginX, int chunkOriginY, int chunkOriginZ)
      implements MagicSelectionFast.CalculatedSection {
      @Override
      public void check(
         ChunkedBooleanRegion region,
         IntWrapper count,
         int x,
         int y,
         int z,
         PositionSet alreadyChecked,
         LongArrayFIFOQueue toCheck,
         ShortArrayFIFOQueue sharedQueue
      ) {
         int localX = x & 15;
         int localY = y & 15;
         int localZ = z & 15;
         short index = (short)(localZ * 16 * 16 + localY * 16 + localX);
         if (this.contains[index]) {
            this.contains[index] = false;
            sharedQueue.enqueue(index);

            while (!sharedQueue.isEmpty()) {
               short packed = sharedQueue.dequeueShort();
               int locZ = packed >> 8 & 15;
               int locY = packed >> 4 & 15;
               int locX = packed & 15;
               region.add(this.chunkOriginX + locX, this.chunkOriginY + locY, this.chunkOriginZ + locZ);
               count.value++;

               for (int xo = -1; xo <= 1; xo++) {
                  for (int yo = -1; yo <= 1; yo++) {
                     for (int zo = -1; zo <= 1; zo++) {
                        int newLocX = locX + xo;
                        int newLocY = locY + yo;
                        int newLocZ = locZ + zo;
                        if (((newLocX | newLocY | newLocZ) & 16) != 0) {
                           if (alreadyChecked.add(this.chunkOriginX + newLocX, this.chunkOriginY + newLocY, this.chunkOriginZ + newLocZ)) {
                              toCheck.enqueue(class_2338.method_10064(this.chunkOriginX + newLocX, this.chunkOriginY + newLocY, this.chunkOriginZ + newLocZ));
                           }
                        } else {
                           short packedO = (short)(newLocZ * 16 * 16 + newLocY * 16 + newLocX);
                           if (this.contains[packedO]) {
                              this.contains[packedO] = false;
                              sharedQueue.enqueue(packedO);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static class BooleanCalculatedSection implements MagicSelectionFast.CalculatedSection {
      boolean contains;
      int chunkOriginX;
      int chunkOriginY;
      int chunkOriginZ;
      boolean alreadyChecked = false;

      public BooleanCalculatedSection(boolean contains, int chunkOriginX, int chunkOriginY, int chunkOriginZ) {
         this.contains = contains;
         this.chunkOriginX = chunkOriginX;
         this.chunkOriginY = chunkOriginY;
         this.chunkOriginZ = chunkOriginZ;
      }

      @Override
      public void check(
         ChunkedBooleanRegion region,
         IntWrapper count,
         int posX,
         int posY,
         int posZ,
         PositionSet alreadyChecked,
         LongArrayFIFOQueue toCheck,
         ShortArrayFIFOQueue sharedQueue
      ) {
         if (!this.alreadyChecked) {
            this.alreadyChecked = true;
            if (this.contains) {
               for (int x = this.chunkOriginX; x <= this.chunkOriginX + 15; x++) {
                  for (int y = this.chunkOriginY; y <= this.chunkOriginY + 15; y++) {
                     for (int z = this.chunkOriginZ; z <= this.chunkOriginZ + 15; z++) {
                        region.add(x, y, z);
                        alreadyChecked.add(x, y, z);
                     }
                  }
               }

               count.value += 4096;

               for (int y = this.chunkOriginY - 1; y <= this.chunkOriginY + 16; y++) {
                  for (int z = this.chunkOriginZ - 1; z <= this.chunkOriginZ + 16; z++) {
                     if (alreadyChecked.add(this.chunkOriginX - 1, y, z)) {
                        toCheck.enqueue(class_2338.method_10064(this.chunkOriginX - 1, y, z));
                     }

                     if (alreadyChecked.add(this.chunkOriginX + 16, y, z)) {
                        toCheck.enqueue(class_2338.method_10064(this.chunkOriginX + 16, y, z));
                     }
                  }
               }

               for (int x = this.chunkOriginX; x <= this.chunkOriginX + 15; x++) {
                  for (int z = this.chunkOriginZ - 1; z <= this.chunkOriginZ + 16; z++) {
                     if (alreadyChecked.add(x, this.chunkOriginY - 1, z)) {
                        toCheck.enqueue(class_2338.method_10064(x, this.chunkOriginY - 1, z));
                     }

                     if (alreadyChecked.add(x, this.chunkOriginY + 16, z)) {
                        toCheck.enqueue(class_2338.method_10064(x, this.chunkOriginY + 16, z));
                     }
                  }
               }

               for (int x = this.chunkOriginX; x <= this.chunkOriginX + 15; x++) {
                  for (int y = this.chunkOriginY; y <= this.chunkOriginY + 15; y++) {
                     if (alreadyChecked.add(x, y, this.chunkOriginZ - 1)) {
                        toCheck.enqueue(class_2338.method_10064(x, y, this.chunkOriginZ - 1));
                     }

                     if (alreadyChecked.add(x, y, this.chunkOriginZ - 1)) {
                        toCheck.enqueue(class_2338.method_10064(x, y, this.chunkOriginZ - 1));
                     }
                  }
               }
            }
         }
      }
   }

   private interface CalculatedSection {
      void check(ChunkedBooleanRegion var1, IntWrapper var2, int var3, int var4, int var5, PositionSet var6, LongArrayFIFOQueue var7, ShortArrayFIFOQueue var8);
   }

   public static class MagicSelectionTask {
      public Long2ObjectMap<MagicSelectionFast.CalculatedSection> calculatedSections;
      public PositionSet alreadyChecked = new PositionSet();
      public LongArrayFIFOQueue toCheck = new LongArrayFIFOQueue();
      public class_1937 world;
      public ChunkedBooleanRegion region;
      public class_2248 originalBlock;

      public MagicSelectionTask(ChunkedBooleanRegion region, class_1937 world, class_2338 position) {
         this.calculatedSections = new Long2ObjectOpenHashMap();
         this.originalBlock = world.method_8320(position).method_26204();
         this.region = region;
         this.world = world;
         this.toCheck.enqueue(class_2338.method_10064(position.method_10263(), position.method_10264(), position.method_10260()));
         this.alreadyChecked.add(position.method_10263(), position.method_10264(), position.method_10260());
      }

      public void fill(int until) {
         IntWrapper count = new IntWrapper();
         ShortArrayFIFOQueue sharedQueue = new ShortArrayFIFOQueue(64);

         while (!this.toCheck.isEmpty() && count.value < until) {
            long pos = this.toCheck.dequeueLong();
            int x = class_2338.method_10061(pos);
            int y = class_2338.method_10071(pos);
            int z = class_2338.method_10083(pos);
            int cx = x >> 4;
            int cy = y >> 4;
            int cz = z >> 4;
            MagicSelectionFast.CalculatedSection section = (MagicSelectionFast.CalculatedSection)this.calculatedSections
               .computeIfAbsent(class_2338.method_10064(cx, cy, cz), k -> MagicSelectionFast.calculateSection(this.world, cx, cy, cz, this.originalBlock));
            section.check(this.region, count, x, y, z, this.alreadyChecked, this.toCheck, sharedQueue);
         }
      }
   }
}

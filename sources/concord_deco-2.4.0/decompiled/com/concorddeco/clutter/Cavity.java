package com.concorddeco.clutter;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class Cavity {
   public static final int LIMIT = 8000;
   public static final int DUGOUT_ROOF = 4;
   public static final int ROOM_ROOF = 8;

   private Cavity() {
   }

   public static boolean isOpen(BlockGetter level, BlockPos pos, BlockState state) {
      return state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
   }

   public static boolean covered(Level level, BlockPos pos, int reach) {
      MutableBlockPos above = pos.mutable();

      for (int i = 1; i <= reach; i++) {
         above.move(Direction.UP);
         if (level.isOutsideBuildHeight(above)) {
            return false;
         }

         if (!isOpen(level, above, level.getBlockState(above))) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   public static Set<BlockPos> findCovered(Level level, BlockPos start, int reach) {
      if (level.isLoaded(start) && isOpen(level, start, level.getBlockState(start)) && covered(level, start, reach)) {
         Set<BlockPos> cells = new HashSet<>();
         Set<BlockPos> sky = new HashSet<>();
         Deque<BlockPos> queue = new ArrayDeque<>();
         cells.add(start.immutable());
         queue.add(start.immutable());

         while (!queue.isEmpty()) {
            BlockPos cell = queue.poll();

            for (Direction direction : Direction.values()) {
               BlockPos next = cell.relative(direction);
               if (!cells.contains(next) && !sky.contains(next) && !level.isOutsideBuildHeight(next)) {
                  if (!level.isLoaded(next)) {
                     return null;
                  }

                  if (isOpen(level, next, level.getBlockState(next))) {
                     if (!covered(level, next, reach)) {
                        sky.add(next);
                     } else {
                        if (cells.size() >= 8000) {
                           return null;
                        }

                        cells.add(next);
                        queue.add(next);
                     }
                  }
               }
            }
         }

         return cells;
      } else {
         return null;
      }
   }

   @Nullable
   public static Set<BlockPos> find(Level level, BlockPos start) {
      if (level.isLoaded(start) && isOpen(level, start, level.getBlockState(start))) {
         Set<BlockPos> cells = new HashSet<>();
         Deque<BlockPos> queue = new ArrayDeque<>();
         cells.add(start.immutable());
         queue.add(start.immutable());

         while (!queue.isEmpty()) {
            BlockPos cell = queue.poll();

            for (Direction direction : Direction.values()) {
               BlockPos next = cell.relative(direction);
               if (!cells.contains(next) && !level.isOutsideBuildHeight(next)) {
                  if (!level.isLoaded(next)) {
                     return null;
                  }

                  if (isOpen(level, next, level.getBlockState(next))) {
                     if (cells.size() >= 8000) {
                        return null;
                     }

                     cells.add(next);
                     queue.add(next);
                  }
               }
            }
         }

         return cells;
      } else {
         return null;
      }
   }
}

package com.vinlanx.explosionoverhaul;

import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;

public class DripstoneEffects {
   private static final Queue<DripstoneEffects.DripstoneFallTask> dripstoneQueue = new ConcurrentLinkedQueue<>();
   private static final int MAX_DRIPSTONE_TASKS_PER_LEVEL_PER_TICK = 25;

   public static void onServerTick(ServerLevel level) {
      long currentTick = level.getServer().getTickCount();
      int processedTasks = 0;

      while (processedTasks < 25) {
         DripstoneEffects.DripstoneFallTask task = dripstoneQueue.peek();
         if (task == null) {
            break;
         }

         if (task.level != level) {
            dripstoneQueue.poll();
            dripstoneQueue.add(task);
            processedTasks++;
         } else {
            if (task.triggerTick > currentTick) {
               break;
            }

            dripstoneQueue.poll();
            processedTasks++;
            BlockState state = level.getBlockState(task.pos);
            if (state.is(Blocks.POINTED_DRIPSTONE) && state.hasProperty(PointedDripstoneBlock.THICKNESS)) {
               Object thicknessVal = state.getValue(PointedDripstoneBlock.THICKNESS);
               if (thicknessVal != null && "tip".equalsIgnoreCase(String.valueOf(thicknessVal))) {
                  FallingBlockEntity falling = FallingBlockEntity.fall(level, task.pos, state);
                  if (falling != null) {
                  }

                  level.setBlock(task.pos, Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }
      }
   }

   public static void handleDripstoneFall(ServerLevel level, BlockPos center, int explosionPower, RandomSource random) {
      int radius = (Integer)Config.COMMON.dripstoneFallingSearchRadius.get();
      List<BlockPos> dripstones = BlockIndexManager.getNearby(level, center, radius, BlockIndexManager.BlockType.DRIPSTONE);
      if (!dripstones.isEmpty()) {
         int sampleLimit = 8;
         boolean anyPresent = false;

         for (int i = 0; i < Math.min(sampleLimit, dripstones.size()); i++) {
            BlockPos p = dripstones.get(i);
            if (level.isLoaded(p)) {
               BlockState s = level.getBlockState(p);
               if (s.is(Blocks.POINTED_DRIPSTONE)) {
                  anyPresent = true;
                  break;
               }
            }
         }

         if (anyPresent) {
            int percent = getFallPercent(explosionPower);
            int toFall = dripstones.size() * percent / 100;
            int maxFall = 200;
            Collections.shuffle(dripstones, new Random(random.nextLong()));
            List<BlockPos> selected = dripstones.subList(0, Math.min(Math.min(toFall, dripstones.size()), maxFall));
            long currentTick = level.getServer().getTickCount();

            for (BlockPos pos : selected) {
               int delayTicks = 5 + random.nextInt(16);
               dripstoneQueue.add(new DripstoneEffects.DripstoneFallTask(level, pos, currentTick + delayTicks));
            }
         }
      }
   }

   private static int getFallPercent(int power) {
      if (power < 10) {
         return 0;
      } else if (power < 20) {
         return 40;
      } else if (power < 30) {
         return 50;
      } else if (power < 40) {
         return 60;
      } else if (power < 50) {
         return 70;
      } else if (power < 60) {
         return 80;
      } else {
         return power < 70 ? 90 : 100;
      }
   }

   private static List<BlockPos> findDripstones(ServerLevel level, BlockPos center, int radius) {
      return BlockIndexManager.getNearby(level, center, radius, BlockIndexManager.BlockType.DRIPSTONE);
   }

   private static class DripstoneFallTask {
      public final ServerLevel level;
      public final BlockPos pos;
      public final long triggerTick;

      public DripstoneFallTask(ServerLevel level, BlockPos pos, long triggerTick) {
         this.level = level;
         this.pos = pos;
         this.triggerTick = triggerTick;
      }
   }
}

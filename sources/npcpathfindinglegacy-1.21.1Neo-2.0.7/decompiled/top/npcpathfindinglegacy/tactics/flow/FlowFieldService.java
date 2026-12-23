package top.npcpathfindinglegacy.tactics.flow;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import noppes.npcs.entity.EntityNPCInterface;
import top.npcpathfindinglegacy.NpcPathfindingConfig;
import top.npcpathfindinglegacy.pathfinding.GroundSurface;
import top.npcpathfindinglegacy.traffic.TrafficController;

public final class FlowFieldService {
   private static final int SIZE = 33;
   private static final Map<FlowFieldService.Key, FlowFieldService.Work> FIELDS = new LinkedHashMap<>(64, 0.75F, true);
   private static ThreadPoolExecutor executor;
   private static long budgetTick = Long.MIN_VALUE;
   private static int sampled;
   private static int nextField;

   private FlowFieldService() {
   }

   public static BlockPos waypoint(EntityNPCInterface npc, BlockPos destination, int squad) {
      return waypoint(npc, destination, squad, destination);
   }

   public static BlockPos waypoint(EntityNPCInterface npc, BlockPos destination, int squad, BlockPos fieldAnchor) {
      if (!(npc.level() instanceof ServerLevel level && level.getServer().isSameThread())) {
         return destination;
      } else {
         if (TrafficController.avoidsFlow(npc)) {
            return destination;
         }

         long time = level.getServer().getTickCount();
         if (budgetTick != time) {
            budgetTick = time;
            sampled = 0;
         }

         FIELDS.entrySet().removeIf(e -> {
            boolean expired = time - e.getValue().touched > 80L || e.getValue().field != null && time - e.getValue().created > 200L;
            if (expired && e.getValue().future != null) {
               e.getValue().future.cancel(true);
            }

            return expired;
         });
         int gx = Math.floorDiv(fieldAnchor.getX(), 4) * 4 + 2;
         int gz = Math.floorDiv(fieldAnchor.getZ(), 4) * 4 + 2;
         FlowFieldService.Key key = new FlowFieldService.Key(
            level.dimension().location(),
            npc.getFaction().id,
            squad,
            gx,
            fieldAnchor.getY(),
            gz,
            Math.max(1, (int)Math.ceil(npc.getBbWidth() * 10.0F)),
            Math.max(1, (int)Math.ceil(npc.getBbHeight() * 10.0F))
         );
         if (!(Math.abs(npc.getX() - gx) > 15.0) && !(Math.abs(npc.getZ() - gz) > 15.0)) {
            FlowFieldService.Work work = FIELDS.get(key);
            if (work == null) {
               if (FIELDS.size() >= 48) {
                  FlowFieldService.Key oldest = FIELDS.keySet().iterator().next();
                  FlowFieldService.Work removed = FIELDS.remove(oldest);
                  if (removed.future != null) {
                     removed.future.cancel(true);
                  }
               }

               work = new FlowFieldService.Work(time);
               FIELDS.put(key, work);
            }

            work.touched = time;
            if (work.cursor == work.heights.length && work.future == null && work.field == null) {
               if (executor == null) {
                  executor = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(16), r -> {
                     Thread thread = new Thread(r, "npc-flow-field");
                     thread.setDaemon(true);
                     return thread;
                  });
                  executor.allowCoreThreadTimeOut(true);
               }

               int[] frozen = (int[])work.heights.clone();
               int goal = nearestGoal(frozen);

               try {
                  work.future = executor.submit(() -> new FlowField(33, 33, frozen, goal));
               } catch (RejectedExecutionException full) {
                  return destination;
               }
            }

            if (work.future != null && work.future.isDone()) {
               try {
                  work.field = work.future.get();
                  work.created = time;
               } catch (InterruptedException interrupted) {
                  Thread.currentThread().interrupt();
               } catch (ExecutionException | CancellationException failed) {
                  FIELDS.remove(key);
               }

               work.future = null;
            }

            if (work.field == null) {
               return destination;
            }

            int x = (int)Math.floor(npc.getX()) - gx + 16;
            int z = (int)Math.floor(npc.getZ()) - gz + 16;
            int index = z * 33 + x;
            if (x >= 0 && x < 33 && z >= 0 && z < 33 && work.field.next(index) >= 0) {
               int initial = index;

               for (int step = 0; step < 5; step++) {
                  int next = work.field.next(index);
                  if (next < 0 || next == index) {
                     break;
                  }

                  index = next;
               }

               if (index != initial && !(work.field.distance(index) < 3.0)) {
                  BlockPos waypoint = new BlockPos(gx - 16 + index % 33, work.field.height(index), gz - 16 + index / 33);
                  return !fieldAnchor.equals(destination)
                        && waypoint.distSqr(destination) + 1.0 >= npc.position().distanceToSqr(Vec3.atBottomCenterOf(destination))
                     ? destination
                     : waypoint;
               } else {
                  return destination;
               }
            } else {
               return destination;
            }
         } else {
            return destination;
         }
      }
   }

   @SubscribeEvent
   public static void tick(Post event) {
      MinecraftServer server = event.getServer();
      if (server.isSameThread()) {
         long time = server.getTickCount();
         if (budgetTick != time) {
            budgetTick = time;
            sampled = 0;
         }

         List<Entry<FlowFieldService.Key, FlowFieldService.Work>> pending = new ArrayList<>(FIELDS.entrySet());
         int idle = 0;

         while (!pending.isEmpty() && sampled < 192 && idle < pending.size()) {
            Entry<FlowFieldService.Key, FlowFieldService.Work> entry = pending.get(Math.floorMod(nextField++, pending.size()));
            FlowFieldService.Key key = entry.getKey();
            FlowFieldService.Work work = entry.getValue();
            if (work.cursor >= work.heights.length) {
               idle++;
            } else {
               ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, key.dimension()));
               if (level != null && time - work.touched <= 80L) {
                  int cursor = work.cursor++;
                  work.heights[cursor] = sample(level, key.x() - 16 + cursor % 33, key.y(), key.z() - 16 + cursor / 33, key.width() / 10.0, key.height() / 10.0);
                  sampled++;
                  idle = 0;
               } else {
                  idle++;
               }
            }
         }
      }
   }

   private static int nearestGoal(int[] heights) {
      int best = -1;
      int score = Integer.MAX_VALUE;

      for (int z = 12; z <= 20; z++) {
         for (int x = 12; x <= 20; x++) {
            int index = z * 33 + x;
            int distance = (x - 16) * (x - 16) + (z - 16) * (z - 16);
            if (heights[index] != Integer.MIN_VALUE && distance < score) {
               best = index;
               score = distance;
            }
         }
      }

      return best;
   }

   private static int sample(ServerLevel level, int x, int desiredY, int z, double width, double height) {
      for (int d = 0; d <= 3; d++) {
         for (int sign : new int[]{1, -1}) {
            int y = desiredY + d * sign;
            BlockPos feet = new BlockPos(x, y, z);
            if (y > level.getMinBuildHeight() && !(y + height >= level.getMaxBuildHeight()) && level.hasChunkAt(feet)) {
               BlockPos below = feet.below();
               BlockState support = level.getBlockState(below);
               if (support.getFluidState().isEmpty()
                  && !support.getCollisionShape(level, below).isEmpty()
                  && support.isFaceSturdy(level, below, Direction.UP)
                  && !NpcPathfindingConfig.isBlacklisted(support.getBlock())
                  && !support.is(Blocks.MAGMA_BLOCK)
                  && !support.is(Blocks.CACTUS)
                  && !support.is(Blocks.CAMPFIRE)
                  && !support.is(Blocks.SOUL_CAMPFIRE)) {
                  double floor = GroundSurface.bodyY(level, feet);
                  AABB body = new AABB(
                     x + 0.5 - width / 2.0, floor + 1.0E-5, z + 0.5 - width / 2.0, x + 0.5 + width / 2.0, floor + height, z + 0.5 + width / 2.0
                  );
                  boolean loaded = true;

                  for (int px = (int)Math.floor(body.minX); px <= (int)Math.floor(body.maxX); px++) {
                     for (int pz = (int)Math.floor(body.minZ); pz <= (int)Math.floor(body.maxZ); pz++) {
                        if (!level.hasChunkAt(new BlockPos(px, y, pz))) {
                           loaded = false;
                        }
                     }
                  }

                  if (loaded && !level.getBlockCollisions(null, body).iterator().hasNext() && level.getFluidState(feet).isEmpty()) {
                     return y;
                  }
               }
            }
         }
      }

      return Integer.MIN_VALUE;
   }

   @SubscribeEvent
   public static void stopped(ServerStoppingEvent event) {
      for (FlowFieldService.Work work : FIELDS.values()) {
         if (work.future != null) {
            work.future.cancel(true);
         }
      }

      FIELDS.clear();
      if (executor != null) {
         executor.shutdownNow();
      }

      executor = null;
      budgetTick = Long.MIN_VALUE;
      sampled = 0;
      nextField = 0;
   }

   private record Key(ResourceLocation dimension, int faction, int squad, int x, int y, int z, int width, int height) {
   }

   private static final class Work {
      final int[] heights = new int[1089];
      int cursor;
      long touched;
      long created;
      Future<FlowField> future;
      FlowField field;

      Work(long time) {
         this.touched = this.created = time;
         Arrays.fill(this.heights, Integer.MIN_VALUE);
      }
   }
}

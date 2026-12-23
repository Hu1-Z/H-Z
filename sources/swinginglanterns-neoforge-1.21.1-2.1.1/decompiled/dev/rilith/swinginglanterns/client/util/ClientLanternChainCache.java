package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.client.addon.AddonBodies;
import dev.rilith.swinginglanterns.client.render.SwingingLanternRenderer;
import dev.rilith.swinginglanterns.registry.AddonPassThrough;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2IntMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class ClientLanternChainCache {
   private static final long REFRESH_INTERVAL_TICKS = 5L;
   private static final LongOpenHashSet EMPTY = new LongOpenHashSet(0);
   private static volatile LongOpenHashSet hiddenChains = EMPTY;
   private static final Long2IntOpenHashMap NO_HUNG_BODIES = new Long2IntOpenHashMap(0);
   private static volatile Long2IntOpenHashMap hungBodies = NO_HUNG_BODIES;
   private static ClientLevel cachedWorld = null;
   private static long lastUpdateTick = Long.MIN_VALUE;
   private static int lastCameraChunkX = Integer.MIN_VALUE;
   private static int lastCameraChunkZ = Integer.MIN_VALUE;
   private static int lastViewDistance = -1;

   private ClientLanternChainCache() {
   }

   public static boolean shouldHide(BlockPos pos) {
      return pos != null && hiddenChains.contains(pos.asLong());
   }

   public static boolean shouldHide(long packedPos) {
      return hiddenChains.contains(packedPos);
   }

   public static int hungBodyLinks(long packedPos) {
      return hungBodies.get(packedPos);
   }

   public static boolean isHungBody(int x, int y, int z) {
      Long2IntOpenHashMap bodies = hungBodies;
      return !bodies.isEmpty() && bodies.containsKey(BlockPos.asLong(x, y, z));
   }

   public static void update(ClientLevel world) {
      ClientFreeChains.tick(world);
      SwingingLanternRenderer.releaseLevelsLeftBehind(world);
      AddonPassThrough.setIntegratedServer(Minecraft.getInstance().hasSingleplayerServer());
      if (world == null) {
         clear(null);
      } else {
         if (world != cachedWorld) {
            clear(null);
            cachedWorld = world;
         }

         if (!LanternChainHelper.isChainAnimationEnabled()) {
            clear(world);
         } else {
            Minecraft client = Minecraft.getInstance();
            Entity camera = client != null ? client.getCameraEntity() : null;
            if (camera == null && client != null) {
               camera = client.player;
            }

            if (camera == null) {
               clear(world);
            } else {
               int viewDistance = client != null ? (Integer)client.options.renderDistance().get() : 0;
               int cameraChunkX = camera.getBlockX() >> 4;
               int cameraChunkZ = camera.getBlockZ() >> 4;
               long tick = world.getGameTime();
               boolean viewChanged = cameraChunkX != lastCameraChunkX || cameraChunkZ != lastCameraChunkZ || viewDistance != lastViewDistance;
               if (viewChanged || lastUpdateTick == Long.MIN_VALUE || tick < lastUpdateTick || tick - lastUpdateTick >= 5L) {
                  lastUpdateTick = tick;
                  lastCameraChunkX = cameraChunkX;
                  lastCameraChunkZ = cameraChunkZ;
                  lastViewDistance = viewDistance;
                  LongOpenHashSet previous = hiddenChains;
                  LongOpenHashSet next = new LongOpenHashSet(Math.max(16, previous.size()));
                  Long2IntOpenHashMap previousBodies = hungBodies;
                  Long2IntOpenHashMap nextBodies = new Long2IntOpenHashMap(Math.max(4, previousBodies.size()));
                  boolean anyAddons = AddonBodies.anyTypes();
                  int radius = Math.max(2, viewDistance);
                  int minX = cameraChunkX - radius;
                  int maxX = cameraChunkX + radius;
                  int minZ = cameraChunkZ - radius;
                  int maxZ = cameraChunkZ + radius;

                  for (int z = minZ; z <= maxZ; z++) {
                     for (int x = minX; x <= maxX; x++) {
                        LevelChunk chunk = world.getChunkSource().getChunk(x, z, ChunkStatus.FULL, false);
                        if (chunk != null) {
                           for (BlockEntity entity : chunk.getBlockEntities().values()) {
                              if (entity != null && !entity.isRemoved()) {
                                 BlockPos pos = entity.getBlockPos();
                                 BlockState state = world.getBlockState(pos);
                                 if (LanternChainHelper.isSupportedHangingLantern(state)) {
                                    int chainCount = LanternChainHelper.countChainAbove(world, pos);
                                    int chainX = pos.getX();
                                    int chainY = pos.getY();
                                    int chainZ = pos.getZ();

                                    for (int j = 1; j <= chainCount; j++) {
                                       next.add(BlockPos.asLong(chainX, chainY + j, chainZ));
                                    }
                                 } else if (anyAddons && AddonBodies.hangsFromChains(state)) {
                                    int links = LanternChainHelper.countChainAbove(world, pos);
                                    if (links > 0) {
                                       for (int j = 1; j <= links; j++) {
                                          next.add(BlockPos.asLong(pos.getX(), pos.getY() + j, pos.getZ()));
                                       }

                                       nextBodies.put(pos.asLong(), links);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  boolean bodiesChanged = !nextBodies.equals(previousBodies);
                  if (!next.equals(previous) || bodiesChanged) {
                     hiddenChains = next;
                     hungBodies = nextBodies;
                     scheduleRerenderChanges(world, previous, next);
                     if (bodiesChanged) {
                        scheduleBodyRerenders(world, previousBodies, nextBodies);
                     }
                  }
               }
            }
         }
      }
   }

   private static void scheduleBodyRerenders(ClientLevel world, Long2IntOpenHashMap previous, Long2IntOpenHashMap current) {
      ObjectIterator var3 = previous.long2IntEntrySet().iterator();

      while (var3.hasNext()) {
         Entry entry = (Entry)var3.next();
         if (current.get(entry.getLongKey()) != entry.getIntValue()) {
            scheduleRerender(world, entry.getLongKey());
         }
      }

      var3 = current.long2IntEntrySet().iterator();

      while (var3.hasNext()) {
         Entry entry = (Entry)var3.next();
         if (previous.get(entry.getLongKey()) != entry.getIntValue()) {
            scheduleRerender(world, entry.getLongKey());
         }
      }
   }

   public static void clear() {
      ClientFreeChains.tick(null);
      clear(null);
   }

   public static void clear(ClientLevel world) {
      LongOpenHashSet previous = hiddenChains;
      hiddenChains = EMPTY;
      Long2IntOpenHashMap previousBodies = hungBodies;
      hungBodies = NO_HUNG_BODIES;
      if (world != null && !previousBodies.isEmpty()) {
         LongIterator var3 = previousBodies.keySet().iterator();

         while (var3.hasNext()) {
            long body = (Long)var3.next();
            scheduleRerender(world, body);
         }
      }

      cachedWorld = world;
      lastUpdateTick = Long.MIN_VALUE;
      lastCameraChunkX = Integer.MIN_VALUE;
      lastCameraChunkZ = Integer.MIN_VALUE;
      lastViewDistance = -1;
      if (world != null && !previous.isEmpty()) {
         scheduleRerenders(world, previous);
      }
   }

   private static void scheduleRerenderChanges(ClientLevel world, LongOpenHashSet previous, LongOpenHashSet current) {
      LongIterator iterator = previous.iterator();

      while (iterator.hasNext()) {
         long packedPos = iterator.nextLong();
         if (!current.contains(packedPos)) {
            scheduleRerender(world, packedPos);
         }
      }

      iterator = current.iterator();

      while (iterator.hasNext()) {
         long packedPos = iterator.nextLong();
         if (!previous.contains(packedPos)) {
            scheduleRerender(world, packedPos);
         }
      }
   }

   private static void scheduleRerenders(ClientLevel world, LongOpenHashSet positions) {
      LongIterator iterator = positions.iterator();

      while (iterator.hasNext()) {
         scheduleRerender(world, iterator.nextLong());
      }
   }

   private static void scheduleRerender(ClientLevel world, long packedPos) {
      world.setSectionDirtyWithNeighbors(BlockPos.getX(packedPos) >> 4, BlockPos.getY(packedPos) >> 4, BlockPos.getZ(packedPos) >> 4);
   }
}

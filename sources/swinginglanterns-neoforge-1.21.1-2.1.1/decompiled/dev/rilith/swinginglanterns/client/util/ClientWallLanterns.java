package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.util.LanternStateFacts;
import dev.rilith.swinginglanterns.util.MacawsLightsBlocks;
import dev.rilith.swinginglanterns.util.StateFacts;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class ClientWallLanterns {
   private static ClientLevel trackedLevel;
   private static boolean active;
   private static long factsEpoch;
   private static final long FORGET_UNLOADED_INTERVAL_TICKS = 200L;

   private ClientWallLanterns() {
   }

   public static boolean isDriven(BlockState state) {
      if (state == null) {
         return false;
      } else {
         int facts = LanternStateFacts.of(state);
         if ((facts & 2048) != 0 && (facts & 128) == 0) {
            LanternConfig cfg = SwingingLanterns.CONFIG;
            return cfg != null && cfg.physicsMacawsWallLanterns;
         } else {
            return false;
         }
      }
   }

   public static boolean isDrivenIn(Level world, BlockState state) {
      return world != null && world == trackedLevel && isDriven(state);
   }

   public static boolean isSwung(BlockEntity entity) {
      if (active && entity.getLevel() == trackedLevel && (LanternStateFacts.of(entity.getBlockState()) & 2048) != 0) {
         BlockPos pos = entity.getBlockPos();
         return WallLanternPositions.contains(pos.getX(), pos.getY(), pos.getZ());
      } else {
         return false;
      }
   }

   public static void tick(ClientLevel level) {
      if (level != trackedLevel) {
         WallLanternPositions.clear();
         trackedLevel = level;
         active = false;
      }

      if (level != null) {
         LanternConfig cfg = SwingingLanterns.CONFIG;
         boolean wanted = cfg != null && cfg.physicsMacawsWallLanterns;
         long epoch = StateFacts.epoch();
         if (wanted != active || wanted && epoch != factsEpoch) {
            if (active) {
               forgetAll(level);
            }

            active = wanted;
            factsEpoch = epoch;
            if (wanted) {
               scanLoadedChunks(level);
            }
         } else {
            if (active && level.getGameTime() % 200L == 0L) {
               forgetUnloadedChunks(level);
            }
         }
      }
   }

   public static void onChunkLoaded(LevelChunk chunk) {
      if (active && chunk.getLevel() instanceof ClientLevel level && level == trackedLevel) {
         ChunkPos chunkPos = chunk.getPos();

         for (long packed : WallLanternPositions.forgetChunk(chunkPos.x, chunkPos.z)) {
            scheduleRerender(level, WallLanternPositions.unpackX(packed), WallLanternPositions.unpackY(packed), WallLanternPositions.unpackZ(packed));
         }

         scanChunk(level, chunk);
      }
   }

   public static void onBlockChanged(ClientLevel level, BlockPos pos, BlockState oldState, BlockState newState) {
      if (active && level == trackedLevel) {
         boolean recorded = WallLanternPositions.contains(pos.getX(), pos.getY(), pos.getZ());
         if (isDriven(newState)) {
            if (recorded) {
               refreshBlockEntityState(level, pos, newState);
            } else {
               take(level, pos);
            }
         } else if (recorded) {
            release(level, pos);
         }
      }
   }

   private static void forgetUnloadedChunks(ClientLevel level) {
      for (long packed : WallLanternPositions.all()) {
         int x = WallLanternPositions.unpackX(packed);
         int z = WallLanternPositions.unpackZ(packed);
         if (level.getChunkSource().getChunk(x >> 4, z >> 4, ChunkStatus.FULL, false) == null) {
            WallLanternPositions.remove(x, WallLanternPositions.unpackY(packed), z);
         }
      }
   }

   private static void scanLoadedChunks(ClientLevel level) {
      Minecraft client = Minecraft.getInstance();
      Entity camera = (Entity)(client.getCameraEntity() != null ? client.getCameraEntity() : client.player);
      if (camera != null) {
         int radius = Math.max(2, (Integer)client.options.renderDistance().get()) + 3;
         int centerX = camera.getBlockX() >> 4;
         int centerZ = camera.getBlockZ() >> 4;

         for (int cz = centerZ - radius; cz <= centerZ + radius; cz++) {
            for (int cx = centerX - radius; cx <= centerX + radius; cx++) {
               LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
               if (chunk != null) {
                  scanChunk(level, chunk);
               }
            }
         }
      }
   }

   private static void scanChunk(ClientLevel level, LevelChunk chunk) {
      ChunkPos chunkPos = chunk.getPos();
      int startX = chunkPos.getMinBlockX();
      int startZ = chunkPos.getMinBlockZ();
      int bottomY = chunk.getMinBuildHeight();
      LevelChunkSection[] sections = chunk.getSections();

      for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
         LevelChunkSection section = sections[sectionIndex];
         if (section != null && !section.hasOnlyAir() && section.maybeHas(ClientWallLanterns::isDriven)) {
            int sectionStartY = bottomY + (sectionIndex << 4);

            for (int localY = 0; localY < 16; localY++) {
               for (int localZ = 0; localZ < 16; localZ++) {
                  for (int localX = 0; localX < 16; localX++) {
                     if (isDriven(section.getBlockState(localX, localY, localZ))) {
                        BlockPos pos = new BlockPos(startX + localX, sectionStartY + localY, startZ + localZ);
                        if (!WallLanternPositions.contains(pos.getX(), pos.getY(), pos.getZ())) {
                           take(level, pos);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void take(ClientLevel level, BlockPos pos) {
      if (placeBlockEntity(level, pos)) {
         WallLanternPositions.add(pos.getX(), pos.getY(), pos.getZ());
         scheduleRerender(level, pos.getX(), pos.getY(), pos.getZ());
      }
   }

   private static void release(ClientLevel level, BlockPos pos) {
      if (WallLanternPositions.remove(pos.getX(), pos.getY(), pos.getZ())) {
         removeBlockEntity(level, pos);
         scheduleRerender(level, pos.getX(), pos.getY(), pos.getZ());
      }
   }

   private static void forgetAll(ClientLevel level) {
      for (long packed : WallLanternPositions.all()) {
         BlockPos pos = new BlockPos(WallLanternPositions.unpackX(packed), WallLanternPositions.unpackY(packed), WallLanternPositions.unpackZ(packed));
         WallLanternPositions.remove(pos.getX(), pos.getY(), pos.getZ());
         if (level.hasChunkAt(pos)) {
            removeBlockEntity(level, pos);
            scheduleRerender(level, pos.getX(), pos.getY(), pos.getZ());
         }
      }

      WallLanternPositions.clear();
   }

   private static boolean placeBlockEntity(ClientLevel level, BlockPos pos) {
      if (!level.hasChunkAt(pos)) {
         return false;
      }

      LevelChunk chunk = level.getChunkAt(pos);
      Map<BlockPos, BlockEntity> blockEntities = chunk.getBlockEntities();
      BlockEntity existing = blockEntities.get(pos);
      if (existing != null && !existing.isRemoved()) {
         return existing instanceof SwingingLanternBlockEntity;
      }

      BlockState state = chunk.getBlockState(pos);
      SwingingLanternBlockEntity entity = new SwingingLanternBlockEntity(pos.immutable(), state);
      entity.setLevel(level);
      blockEntities.put(entity.getBlockPos(), entity);
      entity.clearRemoved();
      FreeChainBlockEntityAnnouncer.announce(level, entity);
      return true;
   }

   private static void removeBlockEntity(ClientLevel level, BlockPos pos) {
      if (level.hasChunkAt(pos)) {
         LevelChunk chunk = level.getChunkAt(pos);
         BlockEntity existing = (BlockEntity)chunk.getBlockEntities().get(pos);
         if (existing instanceof SwingingLanternBlockEntity && MacawsLightsBlocks.isWallLantern(existing.getBlockState().getBlock())) {
            chunk.removeBlockEntity(pos);
         }
      }
   }

   private static void refreshBlockEntityState(ClientLevel level, BlockPos pos, BlockState state) {
      if (level.hasChunkAt(pos)) {
         BlockEntity existing = (BlockEntity)level.getChunkAt(pos).getBlockEntities().get(pos);
         if (existing == null || existing.isRemoved()) {
            placeBlockEntity(level, pos);
         } else if (existing instanceof SwingingLanternBlockEntity && existing.getBlockState() != state) {
            existing.setBlockState(state);
         }

         scheduleRerender(level, pos.getX(), pos.getY(), pos.getZ());
      }
   }

   private static void scheduleRerender(ClientLevel level, int x, int y, int z) {
      level.setSectionDirtyWithNeighbors(x >> 4, y >> 4, z >> 4);
   }
}

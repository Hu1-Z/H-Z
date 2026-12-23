package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.api.SwingingType;
import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.client.addon.AddonBodies;
import dev.rilith.swinginglanterns.client.compat.fwa.FancyWorldAnimationsCompat;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class ClientFreeChains {
   private static ClientLevel trackedLevel;
   private static boolean active;
   private static long enabledSignature;
   private static boolean fancyWorldAnimationsAsked;
   private static final long FORGET_UNLOADED_INTERVAL_TICKS = 200L;

   private ClientFreeChains() {
   }

   public static void tick(ClientLevel level) {
      ClientWallLanterns.tick(level);
      if (level != trackedLevel) {
         FreeChainColumns.clear();
         trackedLevel = level;
         active = false;
      }

      if (level != null) {
         boolean wanted = AddonRegistry.hasChainTypes() && LanternChainHelper.isChainAnimationEnabled();
         long signature = wanted ? AddonBodies.enabledChainTypesSignature() : 0L;
         if (wanted == active && signature == enabledSignature) {
            if (active && level.getGameTime() % 200L == 0L) {
               forgetUnloadedChunks(level);
            }
         } else {
            if (active) {
               forgetAll(level);
            }

            active = wanted;
            enabledSignature = signature;
            if (wanted) {
               if (!fancyWorldAnimationsAsked) {
                  fancyWorldAnimationsAsked = true;
                  FancyWorldAnimationsCompat.claimHangingChains();
               }

               scanLoadedChunks(level);
            }
         }
      }
   }

   public static void onChunkLoaded(LevelChunk chunk) {
      ClientWallLanterns.onChunkLoaded(chunk);
      if (active && chunk.getLevel() instanceof ClientLevel level && level == trackedLevel) {
         ChunkPos chunkPos = chunk.getPos();
         int[] stale = FreeChainColumns.forgetChunk(chunkPos.getMinBlockX() >> 4, chunkPos.getMinBlockZ() >> 4);

         for (int i = 0; i < stale.length; i += 4) {
            scheduleRerender(level, stale[i], stale[i + 1], stale[i + 2], stale[i + 3]);
         }

         scanChunk(level, chunk);
      }
   }

   public static void onBlockChanged(ClientLevel level, BlockPos pos, BlockState oldState, BlockState newState) {
      ClientWallLanterns.onBlockChanged(level, pos, oldState, newState);
      if (active && level == trackedLevel) {
         int x = pos.getX();
         int y = pos.getY();
         int z = pos.getZ();
         if (LanternChainHelper.isVerticalChain(oldState)
            || LanternChainHelper.isVerticalChain(newState)
            || isUprightChain(level, x, y + 1, z)
            || isUprightChain(level, x, y - 1, z)) {
            reconsider(level, x, y, z);
         }
      }
   }

   public static int linksAboveLowest(BlockEntity entity) {
      if (active && entity.getLevel() == trackedLevel) {
         BlockPos pos = entity.getBlockPos();
         return FreeChainColumns.recordedLinks(pos.getX(), pos.getY(), pos.getZ());
      } else {
         return -1;
      }
   }

   private static void reconsider(ClientLevel level, int x, int y, int z) {
      ClientFreeChains.View view = new ClientFreeChains.View(level, x, z);
      int[] previous = FreeChainColumns.recordedTouching(x, z, y - 1, y + 1);
      int[] lowest = new int[3];
      int[] links = new int[3];
      int found = 0;

      for (int dy = -1; dy <= 1; dy++) {
         int candidate = FreeChainColumns.lowestOfRun(view, y + dy);
         if (candidate != Integer.MIN_VALUE && !contains(lowest, found, candidate)) {
            int count = FreeChainColumns.linksAbove(view, candidate);
            if (count >= 0 && swings(level, x, candidate, z)) {
               lowest[found] = candidate;
               links[found] = count;
               found++;
            }
         }
      }

      for (int old : previous) {
         int at = indexOf(lowest, found, old);
         if (at < 0 || FreeChainColumns.recordedLinks(x, old, z) != links[at]) {
            release(level, x, old, z);
         }
      }

      for (int i = 0; i < found; i++) {
         if (FreeChainColumns.recordedLinks(x, lowest[i], z) == links[i]) {
            refreshBlockEntityState(level, x, lowest[i], z);
         } else {
            take(level, x, lowest[i], z, links[i]);
         }
      }
   }

   private static void forgetUnloadedChunks(ClientLevel level) {
      for (long chunkKey : FreeChainColumns.recordedChunks()) {
         int chunkX = FreeChainColumns.chunkKeyX(chunkKey);
         int chunkZ = FreeChainColumns.chunkKeyZ(chunkKey);
         if (level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false) == null) {
            FreeChainColumns.forgetChunk(chunkX, chunkZ);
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
      MutableBlockPos below = new MutableBlockPos();

      for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
         LevelChunkSection section = sections[sectionIndex];
         if (section != null && !section.hasOnlyAir() && section.maybeHas(LanternChainHelper::isVerticalChain)) {
            int sectionStartY = bottomY + (sectionIndex << 4);

            for (int localY = 0; localY < 16; localY++) {
               for (int localZ = 0; localZ < 16; localZ++) {
                  for (int localX = 0; localX < 16; localX++) {
                     if (LanternChainHelper.isVerticalChain(section.getBlockState(localX, localY, localZ))) {
                        int x = startX + localX;
                        int y = sectionStartY + localY;
                        int z = startZ + localZ;
                        BlockState under = localY > 0 ? section.getBlockState(localX, localY - 1, localZ) : chunk.getBlockState(below.set(x, y - 1, z));
                        if (under.isAir()) {
                           int links = FreeChainColumns.linksAbove(new ClientFreeChains.View(level, x, z), y);
                           if (links >= 0 && swings(level, x, y, z) && FreeChainColumns.recordedLinks(x, y, z) != links) {
                              take(level, x, y, z, links);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean swings(ClientLevel level, int x, int y, int z) {
      SwingingType<?> type = AddonBodies.activeChainType(level.getBlockState(new BlockPos(x, y, z)));
      return type != null;
   }

   private static void take(ClientLevel level, int x, int lowestY, int z, int links) {
      BlockPos pos = new BlockPos(x, lowestY, z);
      if (placeBlockEntity(level, pos)) {
         int previousLinks = FreeChainColumns.recordedLinks(x, lowestY, z);
         FreeChainColumns.record(x, lowestY, z, links);
         scheduleRerender(level, x, lowestY, z, Math.max(links, previousLinks));
      }
   }

   private static void release(ClientLevel level, int x, int lowestY, int z) {
      int links = FreeChainColumns.forget(x, lowestY, z);
      if (links >= 0) {
         removeBlockEntity(level, new BlockPos(x, lowestY, z));
         scheduleRerender(level, x, lowestY, z, links);
      }
   }

   private static void forgetAll(ClientLevel level) {
      int[] all = FreeChainColumns.recordedColumns();
      FreeChainColumns.clear();

      for (int i = 0; i < all.length; i += 4) {
         BlockPos pos = new BlockPos(all[i], all[i + 1], all[i + 2]);
         if (level.hasChunkAt(pos)) {
            removeBlockEntity(level, pos);
            scheduleRerender(level, all[i], all[i + 1], all[i + 2], all[i + 3]);
         }
      }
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
         if (existing instanceof SwingingLanternBlockEntity && LanternChainHelper.isVerticalChain(existing.getBlockState())) {
            chunk.removeBlockEntity(pos);
         }
      }
   }

   private static void refreshBlockEntityState(ClientLevel level, int x, int y, int z) {
      BlockPos pos = new BlockPos(x, y, z);
      if (level.hasChunkAt(pos)) {
         BlockEntity existing = (BlockEntity)level.getChunkAt(pos).getBlockEntities().get(pos);
         BlockState state = level.getBlockState(pos);
         if (existing == null || existing.isRemoved()) {
            placeBlockEntity(level, pos);
         } else if (existing instanceof SwingingLanternBlockEntity && existing.getBlockState() != state) {
            existing.setBlockState(state);
         }
      }
   }

   private static void scheduleRerender(ClientLevel level, int x, int lowestY, int z, int links) {
      int fromSection = lowestY >> 4;
      int toSection = lowestY + Math.max(0, links) >> 4;

      for (int section = fromSection; section <= toSection; section++) {
         level.setSectionDirtyWithNeighbors(x >> 4, section, z >> 4);
      }
   }

   private static boolean isUprightChain(ClientLevel level, int x, int y, int z) {
      return LanternChainHelper.isVerticalChain(level.getBlockState(new BlockPos(x, y, z)));
   }

   private static boolean contains(int[] values, int count, int value) {
      return indexOf(values, count, value) >= 0;
   }

   private static int indexOf(int[] values, int count, int value) {
      for (int i = 0; i < count; i++) {
         if (values[i] == value) {
            return i;
         }
      }

      return -1;
   }

   private static final class View implements FreeChainColumns.View {
      private final ClientLevel level;
      private final MutableBlockPos cursor = new MutableBlockPos();
      private final int x;
      private final int z;

      View(ClientLevel level, int x, int z) {
         this.level = level;
         this.x = x;
         this.z = z;
      }

      @Override
      public boolean isUprightChain(int y) {
         return LanternChainHelper.isVerticalChain(this.level.getBlockState(this.cursor.set(this.x, y, this.z)));
      }

      @Override
      public boolean isAir(int y) {
         return this.level.getBlockState(this.cursor.set(this.x, y, this.z)).isAir();
      }
   }
}

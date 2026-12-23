package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.util.LanternBlockEntityCreationGuard;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class ClientLanternBlockEntityRefresher {
   private ClientLanternBlockEntityRefresher() {
   }

   public static void backfillLanternBlockEntities(LevelChunk chunk) {
      ChunkPos chunkPos = chunk.getPos();
      int startX = chunkPos.getMinBlockX();
      int startZ = chunkPos.getMinBlockZ();
      int bottomY = chunk.getMinBuildHeight();
      MutableBlockPos mutablePos = new MutableBlockPos();
      LevelChunkSection[] sections = chunk.getSections();

      for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
         LevelChunkSection section = sections[sectionIndex];
         if (section != null && !section.hasOnlyAir() && section.maybeHas(ClientLanternBlockEntityRefresher::isSupportedHangingLantern)) {
            int sectionStartY = bottomY + (sectionIndex << 4);

            for (int localY = 0; localY < 16; localY++) {
               int worldY = sectionStartY + localY;

               for (int localX = 0; localX < 16; localX++) {
                  int worldX = startX + localX;

                  for (int localZ = 0; localZ < 16; localZ++) {
                     BlockState state = section.getBlockState(localX, localY, localZ);
                     if (isSupportedHangingLantern(state)) {
                        int worldZ = startZ + localZ;
                        mutablePos.set(worldX, worldY, worldZ);
                        BlockEntity existing = chunk.getBlockEntity(mutablePos);
                        if (existing == null && LanternChainHelper.mayOwnBlockEntity(state)) {
                           SwingingLanternBlockEntity lantern = new SwingingLanternBlockEntity(mutablePos.immutable(), state);
                           boolean nested = LanternBlockEntityCreationGuard.enter();

                           try {
                              chunk.addAndRegisterBlockEntity(lantern);
                           } finally {
                              LanternBlockEntityCreationGuard.exit(nested);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      ClientFreeChains.onChunkLoaded(chunk);
   }

   private static boolean isSupportedHangingLantern(BlockState state) {
      return LanternChainHelper.isSupportedHangingLantern(state);
   }
}

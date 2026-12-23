package dev.rilith.swinginglanterns.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class LanternBlockEntityRefresher {
   private LanternBlockEntityRefresher() {
   }

   public static void backfillLanternBlockEntities(LevelChunk chunk) {
      if (!SwingingLanterns.DEDICATED_SERVER) {
         ChunkPos chunkPos = chunk.getPos();
         int startX = chunkPos.getMinBlockX();
         int startZ = chunkPos.getMinBlockZ();
         int bottomY = chunk.getMinBuildHeight();
         MutableBlockPos mutablePos = new MutableBlockPos();
         LevelChunkSection[] sections = chunk.getSections();

         for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
            LevelChunkSection section = sections[sectionIndex];
            if (section != null && !section.hasOnlyAir() && section.maybeHas(LanternBlockEntityRefresher::isSupportedHangingLantern)) {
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
                                 chunk.setBlockEntity(lantern);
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
      }
   }

   private static boolean isSupportedHangingLantern(BlockState state) {
      return LanternChainHelper.isSupportedHangingLantern(state);
   }
}

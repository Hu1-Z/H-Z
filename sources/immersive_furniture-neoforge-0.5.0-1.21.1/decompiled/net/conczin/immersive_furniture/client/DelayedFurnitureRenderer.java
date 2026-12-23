package net.conczin.immersive_furniture.client;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import net.conczin.immersive_furniture.Client;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.block.BaseFurnitureBlock;
import net.conczin.immersive_furniture.client.model.DynamicAtlas;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;

public class DelayedFurnitureRenderer {
   public static final DelayedFurnitureRenderer INSTANCE = new DelayedFurnitureRenderer();
   private static final long ENTITY_ATLAS_RESET_COOLDOWN = TimeUnit.SECONDS.toNanos(10L);
   private boolean quickCheck = false;
   private long lastEntityAtlasReset = System.nanoTime() - ENTITY_ATLAS_RESET_COOLDOWN;
   private final Map<Long, Integer> attempts = new ConcurrentHashMap<>();
   private final Map<Long, Function<BlockPos, DelayedFurnitureRenderer.Status>> delayedRendering = new ConcurrentHashMap<>();

   public void delayRendering(BlockPos pos) {
      this.delayedRendering.put(pos.asLong(), this::getLoadedStatus);
      this.quickCheck = true;
   }

   public void tick() {
      this.resetScratchAtlasIfNeeded();
      this.resetEntityAtlasIfNeeded();
      Minecraft client = Minecraft.getInstance();
      if (client.level != null && (client.level.getDayTime() % 20L == 0L || this.quickCheck) && !this.delayedRendering.isEmpty()) {
         this.quickCheck = false;
         Iterator<Entry<Long, Function<BlockPos, DelayedFurnitureRenderer.Status>>> it = this.delayedRendering.entrySet().iterator();

         while (it.hasNext()) {
            Entry<Long, Function<BlockPos, DelayedFurnitureRenderer.Status>> entry = it.next();
            BlockPos pos = BlockPos.of(entry.getKey());
            DelayedFurnitureRenderer.Status status = entry.getValue().apply(pos);
            int a = this.attempts.getOrDefault(entry.getKey(), 0);
            Common.delayedRendersChecks++;
            if (status.data() != null) {
               Common.delayedRenders++;
               client.levelRenderer
                  .setSectionDirty(
                     SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getY()), SectionPos.blockToSectionCoord(pos.getZ())
                  );
            }

            if (!status.done() && a < 10) {
               this.attempts.put(entry.getKey(), a + 1);
            } else {
               it.remove();
               this.attempts.remove(entry.getKey());
            }
         }
      }
   }

   public void clear() {
      this.attempts.clear();
      this.delayedRendering.clear();
      this.lastEntityAtlasReset = System.nanoTime() - ENTITY_ATLAS_RESET_COOLDOWN;
   }

   private void resetScratchAtlasIfNeeded() {
      DynamicAtlas atlas = DynamicAtlas.SCRATCH;
      if (atlas.isFull() || !(atlas.getUsage() <= 0.9F)) {
         int size = atlas.getSize();
         if (size < Client.getMaxAtlasSize()) {
            if (DynamicAtlas.tryResizeScratch(size * 2)) {
               Common.logger.info("Resized scratch atlas to {}x{}", size * 2, size * 2);
            }
         } else {
            atlas.clear();
         }
      }
   }

   private void resetEntityAtlasIfNeeded() {
      DynamicAtlas atlas = DynamicAtlas.ENTITY;
      if (atlas.isFull() || !(atlas.getUsage() <= 0.9F)) {
         long now = System.nanoTime();
         if (atlas.isFull() && now - this.lastEntityAtlasReset < ENTITY_ATLAS_RESET_COOLDOWN) {
            int max = Client.getMaxAtlasSize();
            if (atlas.getSize() < max) {
               int size = Math.min(atlas.getSize() * 2, max);
               DynamicAtlas.resizeEntity(size);
               this.lastEntityAtlasReset = now;
               Common.logger.info("Resized entity atlas to {}x{}", size, size);
            }
         } else {
            atlas.clear();
            this.lastEntityAtlasReset = now;
         }
      }
   }

   public DelayedFurnitureRenderer.Status getLoadedStatus(BlockPos pos) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         return new DelayedFurnitureRenderer.Status(true, null);
      } else {
         BlockState state = level.getBlockState(pos);
         if (state.getBlock() instanceof BaseFurnitureBlock furnitureBlock) {
            FurnitureData data = furnitureBlock.getData(state, level, pos);
            return new DelayedFurnitureRenderer.Status(data != null, data);
         } else {
            return new DelayedFurnitureRenderer.Status(true, null);
         }
      }
   }

   public record Status(boolean done, FurnitureData data) {
   }
}

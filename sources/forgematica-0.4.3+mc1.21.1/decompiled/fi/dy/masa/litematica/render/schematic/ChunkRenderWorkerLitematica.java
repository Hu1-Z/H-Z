package fi.dy.masa.litematica.render.schematic;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import fi.dy.masa.litematica.Litematica;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import org.apache.logging.log4j.Logger;

public class ChunkRenderWorkerLitematica implements Runnable {
   private static final Logger LOGGER = Litematica.LOGGER;
   private final ChunkRenderDispatcherLitematica chunkRenderDispatcher;
   private final BufferAllocatorCache allocatorCache;
   private boolean shouldRun = true;

   public ChunkRenderWorkerLitematica(ChunkRenderDispatcherLitematica chunkRenderDispatcherIn) {
      this(chunkRenderDispatcherIn, null);
   }

   public ChunkRenderWorkerLitematica(ChunkRenderDispatcherLitematica chunkRenderDispatcherIn, @Nullable BufferAllocatorCache allocatorCache) {
      this.chunkRenderDispatcher = chunkRenderDispatcherIn;
      this.allocatorCache = allocatorCache;
   }

   @Override
   public void run() {
      Minecraft mc = Minecraft.getInstance();

      while (this.shouldRun) {
         try {
            this.processTask(this.chunkRenderDispatcher.getNextChunkUpdate(), mc.getProfiler());
         } catch (InterruptedException e) {
            LOGGER.debug("Stopping chunk worker due to interrupt");
            return;
         } catch (Throwable throwable) {
            CrashReport crashreport = CrashReport.forThrowable(throwable, "Batching chunks");
            mc.delayCrashRaw(mc.fillReport(crashreport));
            return;
         }
      }
   }

   protected void processTask(ChunkRenderTaskSchematic task, ProfilerFiller profiler) throws InterruptedException {
      task.getLock().lock();

      try {
         if (task.getStatus() != ChunkRenderTaskSchematic.Status.PENDING) {
            if (!task.isFinished()) {
               LOGGER.warn("Chunk render task was {} when I expected it to be pending; ignoring task", task.getStatus());
            }

            return;
         }

         task.setStatus(ChunkRenderTaskSchematic.Status.COMPILING);
      } finally {
         task.getLock().unlock();
      }

      Entity entity = Minecraft.getInstance().getCameraEntity();
      if (entity == null) {
         task.finish();
      } else {
         if (!task.setRegionRenderCacheBuilder(this.getRegionRenderAllocatorCache())) {
            throw new InterruptedException("No free Allocator Cache found");
         }

         ChunkRenderTaskSchematic.Type taskType = task.getType();
         if (taskType == ChunkRenderTaskSchematic.Type.REBUILD_CHUNK) {
            task.getRenderChunk().rebuildChunk(task, profiler);
         } else if (taskType == ChunkRenderTaskSchematic.Type.RESORT_TRANSPARENCY) {
            task.getRenderChunk().resortTransparency(task, profiler);
         }

         task.getLock().lock();

         try {
            if (task.getStatus() != ChunkRenderTaskSchematic.Status.COMPILING) {
               if (!task.isFinished()) {
                  LOGGER.warn("Chunk render task was {} when I expected it to be compiling; aborting task", task.getStatus());
               }

               this.resetRenderAllocators(task);
               return;
            }

            task.setStatus(ChunkRenderTaskSchematic.Status.UPLOADING);
         } finally {
            task.getLock().unlock();
         }

         final ChunkRenderDataSchematic chunkRenderData = task.getChunkRenderData();
         ArrayList futuresList = Lists.newArrayList();
         ChunkRendererSchematicVbo renderChunk = task.getRenderChunk();
         BufferAllocatorCache allocators = task.getAllocatorCache();
         if (taskType != ChunkRenderTaskSchematic.Type.REBUILD_CHUNK) {
            if (taskType == ChunkRenderTaskSchematic.Type.RESORT_TRANSPARENCY) {
               RenderType layer = RenderType.translucent();
               if (!chunkRenderData.isBlockLayerEmpty(layer)) {
                  futuresList.add(
                     this.chunkRenderDispatcher
                        .uploadChunkBlocks(RenderType.translucent(), allocators, renderChunk, chunkRenderData, task.getDistanceSq(), true, profiler)
                  );
               }

               if (!chunkRenderData.isOverlayTypeEmpty(OverlayRenderType.QUAD)) {
                  futuresList.add(
                     this.chunkRenderDispatcher
                        .uploadChunkOverlay(OverlayRenderType.QUAD, allocators, renderChunk, chunkRenderData, task.getDistanceSq(), true, profiler)
                  );
               }
            }
         } else {
            for (RenderType layer : ChunkRenderLayers.LAYERS) {
               if (!chunkRenderData.isBlockLayerEmpty(layer)) {
                  futuresList.add(
                     this.chunkRenderDispatcher.uploadChunkBlocks(layer, allocators, renderChunk, chunkRenderData, task.getDistanceSq(), false, profiler)
                  );
               }
            }

            for (OverlayRenderType type : ChunkRenderLayers.TYPES) {
               if (!chunkRenderData.isOverlayTypeEmpty(type)) {
                  futuresList.add(
                     this.chunkRenderDispatcher.uploadChunkOverlay(type, allocators, renderChunk, chunkRenderData, task.getDistanceSq(), false, profiler)
                  );
               }
            }
         }

         final ListenableFuture<List<Object>> listenablefuture = Futures.allAsList(futuresList);
         task.addFinishRunnable(new Runnable() {
            @Override
            public void run() {
               listenablefuture.cancel(false);
            }
         });
         Futures.addCallback(listenablefuture, new FutureCallback<List<Object>>() {
            public void onSuccess(@Nullable List<Object> list) {
               ChunkRenderWorkerLitematica.this.clearRenderAllocators(task);
               task.getLock().lock();

               try {
                  if (task.getStatus() != ChunkRenderTaskSchematic.Status.UPLOADING) {
                     if (!task.isFinished()) {
                        ChunkRenderWorkerLitematica.LOGGER.warn("Chunk render task was {} when I expected it to be uploading; aborting task", task.getStatus());
                     }

                     return;
                  }

                  task.setStatus(ChunkRenderTaskSchematic.Status.DONE);
               } finally {
                  task.getLock().unlock();
               }

               task.getRenderChunk().setChunkRenderData(chunkRenderData);
            }

            public void onFailure(Throwable throwable) {
               ChunkRenderWorkerLitematica.this.resetRenderAllocators(task);
               if (!(throwable instanceof CancellationException) && !(throwable instanceof InterruptedException)) {
                  Minecraft.getInstance().delayCrashRaw(CrashReport.forThrowable(throwable, "Rendering Litematica chunk"));
               }
            }
         }, MoreExecutors.directExecutor());
      }
   }

   @Nullable
   private BufferAllocatorCache getRegionRenderAllocatorCache() throws InterruptedException {
      return this.allocatorCache != null ? this.allocatorCache : this.chunkRenderDispatcher.allocateRenderAllocators();
   }

   private void clearRenderAllocators(ChunkRenderTaskSchematic generator) {
      BufferAllocatorCache bufferAllocatorCache = generator.getAllocatorCache();
      bufferAllocatorCache.clearAll();
      if (this.allocatorCache == null) {
         this.chunkRenderDispatcher.freeRenderAllocators(bufferAllocatorCache);
      }
   }

   private void resetRenderAllocators(ChunkRenderTaskSchematic generator) {
      BufferAllocatorCache bufferAllocatorCache = generator.getAllocatorCache();
      bufferAllocatorCache.resetAll();
      if (this.allocatorCache == null) {
         this.chunkRenderDispatcher.freeRenderAllocators(bufferAllocatorCache);
      }
   }

   public void notifyToStop() {
      this.shouldRun = false;
   }
}

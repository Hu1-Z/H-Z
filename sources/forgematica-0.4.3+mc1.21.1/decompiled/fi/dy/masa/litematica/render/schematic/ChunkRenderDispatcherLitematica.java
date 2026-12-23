package fi.dy.masa.litematica.render.schematic;

import com.google.common.collect.Queues;
import com.google.common.primitives.Doubles;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.vertex.ByteBufferBuilder.Result;
import com.mojang.blaze3d.vertex.MeshData.SortState;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.Logger;

public class ChunkRenderDispatcherLitematica {
   private static final Logger LOGGER = Litematica.LOGGER;
   private final List<Thread> listWorkerThreads = new ArrayList<>();
   private final List<ChunkRenderWorkerLitematica> listThreadedWorkers = new ArrayList<>();
   private final PriorityBlockingQueue<ChunkRenderTaskSchematic> queueChunkUpdates = Queues.newPriorityBlockingQueue();
   private final BlockingQueue<BufferAllocatorCache> queueFreeRenderAllocators;
   private final Queue<ChunkRenderDispatcherLitematica.PendingUpload> queueChunkUploads = Queues.newPriorityQueue();
   private final ChunkRenderWorkerLitematica renderWorker;
   private final int countRenderAllocators = 2;
   private Vec3 cameraPos = Vec3.ZERO;

   public ChunkRenderDispatcherLitematica(ProfilerFiller profiler) {
      LOGGER.info("Using {} total BufferAllocator caches", this.countRenderAllocators + 1);
      this.queueFreeRenderAllocators = Queues.newArrayBlockingQueue(this.countRenderAllocators);

      for (int i = 0; i < this.countRenderAllocators; i++) {
         this.queueFreeRenderAllocators.add(new BufferAllocatorCache());
      }

      this.renderWorker = new ChunkRenderWorkerLitematica(this, new BufferAllocatorCache());
   }

   protected void setCameraPosition(Vec3 cameraPos) {
      this.cameraPos = cameraPos;
   }

   public Vec3 getCameraPos() {
      return this.cameraPos;
   }

   protected String getDebugInfo() {
      return this.listWorkerThreads.isEmpty()
         ? String.format("pC: %03d, single-threaded", this.queueChunkUpdates.size())
         : String.format("pC: %03d, pU: %1d, aB: %1d", this.queueChunkUpdates.size(), this.queueChunkUploads.size(), this.queueFreeRenderAllocators.size());
   }

   protected boolean runChunkUploads(long finishTimeNano, ProfilerFiller profiler) {
      boolean ranTasks = false;
      profiler.push("run_chunk_uploads");

      boolean processedTask;
      do {
         processedTask = false;
         if (this.listWorkerThreads.isEmpty()) {
            ChunkRenderTaskSchematic generator = this.queueChunkUpdates.poll();
            if (generator != null) {
               try {
                  this.renderWorker.processTask(generator, profiler);
                  processedTask = true;
               } catch (InterruptedException e) {
                  LOGGER.warn("runChunkUploads(): Process Interrupted; error message: [{}]", e.getLocalizedMessage());
               }
            }
         }

         synchronized (this.queueChunkUploads) {
            if (!this.queueChunkUploads.isEmpty()) {
               this.queueChunkUploads.poll().uploadTask.run();
               processedTask = true;
               ranTasks = true;
            }
         }
      } while (finishTimeNano != 0L && processedTask && finishTimeNano >= System.nanoTime());

      profiler.pop();
      return ranTasks;
   }

   protected boolean updateChunkLater(ChunkRendererSchematicVbo renderChunk, ProfilerFiller profiler) {
      profiler.push("update_chunk_later");
      renderChunk.getLockCompileTask().lock();

      boolean flag1;
      try {
         final ChunkRenderTaskSchematic generator = renderChunk.makeCompileTaskChunkSchematic(this::getCameraPos);
         generator.addFinishRunnable(new Runnable() {
            @Override
            public void run() {
               ChunkRenderDispatcherLitematica.this.queueChunkUpdates.remove(generator);
            }
         });
         boolean flag = this.queueChunkUpdates.offer(generator);
         if (!flag) {
            generator.finish();
         }

         flag1 = flag;
      } finally {
         renderChunk.getLockCompileTask().unlock();
      }

      profiler.pop();
      return flag1;
   }

   protected boolean updateChunkNow(ChunkRendererSchematicVbo chunkRenderer, ProfilerFiller profiler) {
      profiler.push("update_chunk_now");
      chunkRenderer.getLockCompileTask().lock();

      boolean flag;
      try {
         ChunkRenderTaskSchematic generator = chunkRenderer.makeCompileTaskChunkSchematic(this::getCameraPos);

         try {
            this.renderWorker.processTask(generator, profiler);
         } catch (InterruptedException var9) {
         }

         flag = true;
      } finally {
         chunkRenderer.getLockCompileTask().unlock();
      }

      profiler.pop();
      return flag;
   }

   protected void stopChunkUpdates(@Nullable ProfilerFiller profiler) {
      if (profiler == null) {
         profiler = Minecraft.getInstance().getProfiler();
      }

      profiler.push("stop_chunk_updates");
      this.clearChunkUpdates();
      List<BufferAllocatorCache> list = new ArrayList<>();

      while (list.size() != this.countRenderAllocators) {
         this.runChunkUploads(Long.MAX_VALUE, profiler);

         try {
            list.add(this.allocateRenderAllocators());
         } catch (InterruptedException e) {
            LOGGER.warn("stopChunkUpdates(): Process Interrupted; error message: [{}]", e.getLocalizedMessage());
         }
      }

      this.queueFreeRenderAllocators.addAll(list);
      profiler.pop();
   }

   public void freeRenderAllocators(BufferAllocatorCache allocatorCache) {
      if (allocatorCache != null) {
         try {
            allocatorCache.close();
         } catch (Exception var3) {
         }
      }

      allocatorCache = new BufferAllocatorCache();
      this.queueFreeRenderAllocators.add(allocatorCache);
   }

   public BufferAllocatorCache allocateRenderAllocators() throws InterruptedException {
      return this.queueFreeRenderAllocators.take();
   }

   protected ChunkRenderTaskSchematic getNextChunkUpdate() throws InterruptedException {
      return this.queueChunkUpdates.take();
   }

   protected boolean updateTransparencyLater(ChunkRendererSchematicVbo renderChunk, ProfilerFiller profiler) {
      profiler.push("update_transparency_later");
      renderChunk.getLockCompileTask().lock();

      boolean flag;
      try {
         final ChunkRenderTaskSchematic generator = renderChunk.makeCompileTaskTransparencySchematic(this::getCameraPos);
         if (generator == null) {
            flag = true;
            profiler.pop();
            return flag;
         }

         generator.addFinishRunnable(new Runnable() {
            @Override
            public void run() {
               ChunkRenderDispatcherLitematica.this.queueChunkUpdates.remove(generator);
            }
         });
         flag = this.queueChunkUpdates.offer(generator);
      } finally {
         renderChunk.getLockCompileTask().unlock();
      }

      profiler.pop();
      return flag;
   }

   protected ListenableFuture<Object> uploadChunkBlocks(
      RenderType layer,
      BufferAllocatorCache allocators,
      ChunkRendererSchematicVbo renderChunk,
      ChunkRenderDataSchematic chunkRenderData,
      double distanceSq,
      boolean resortOnly,
      ProfilerFiller profiler
   ) {
      profiler.push("upload_chunk_blocks");
      if (Minecraft.getInstance().isSameThread()) {
         try {
            this.uploadVertexBufferByLayer(
               layer,
               allocators,
               renderChunk,
               chunkRenderData,
               renderChunk.createVertexSorter(this.getCameraPos(), renderChunk.getOrigin()),
               resortOnly,
               profiler
            );
         } catch (Exception e) {
            LOGGER.warn(
               "uploadChunkBlocks(): [Dispatch] Error uploading Vertex Buffer for layer [{}], Caught error: [{}]",
               ChunkRenderLayers.getFriendlyName(layer),
               e.toString()
            );
         }

         profiler.pop();
         return Futures.immediateFuture(null);
      } else {
         profiler.popPush("upload_chunk_blocks_later");
         ListenableFutureTask<Object> futureTask = ListenableFutureTask.create(new Runnable() {
            @Override
            public void run() {
               ChunkRenderDispatcherLitematica.this.uploadChunkBlocks(layer, allocators, renderChunk, chunkRenderData, distanceSq, resortOnly, profiler);
            }
         }, null);
         synchronized (this.queueChunkUploads) {
            this.queueChunkUploads.add(new ChunkRenderDispatcherLitematica.PendingUpload(futureTask, distanceSq));
            profiler.pop();
            return futureTask;
         }
      }
   }

   protected ListenableFuture<Object> uploadChunkOverlay(
      OverlayRenderType type,
      BufferAllocatorCache allocators,
      ChunkRendererSchematicVbo renderChunk,
      ChunkRenderDataSchematic compiledChunk,
      double distanceSq,
      boolean resortOnly,
      ProfilerFiller profiler
   ) {
      profiler.push("upload_chunk_overlay");
      if (Minecraft.getInstance().isSameThread()) {
         try {
            this.uploadVertexBufferByType(
               type, allocators, renderChunk, compiledChunk, renderChunk.createVertexSorter(this.getCameraPos(), renderChunk.getOrigin()), resortOnly, profiler
            );
         } catch (Exception e) {
            LOGGER.warn(
               "uploadChunkOverlay(): [Dispatch] Error uploading Vertex Buffer for overlay type [{}], Caught error: [{}]",
               type.getDrawMode().name(),
               e.toString()
            );
         }

         profiler.pop();
         return Futures.immediateFuture(null);
      } else {
         profiler.popPush("upload_chunk_overlay_later");
         ListenableFutureTask<Object> futureTask = ListenableFutureTask.create(new Runnable() {
            @Override
            public void run() {
               ChunkRenderDispatcherLitematica.this.uploadChunkOverlay(type, allocators, renderChunk, compiledChunk, distanceSq, resortOnly, profiler);
            }
         }, null);
         synchronized (this.queueChunkUploads) {
            this.queueChunkUploads.add(new ChunkRenderDispatcherLitematica.PendingUpload(futureTask, distanceSq));
            profiler.pop();
            return futureTask;
         }
      }
   }

   private void uploadVertexBufferByLayer(
      RenderType layer,
      @Nonnull BufferAllocatorCache allocators,
      @Nonnull ChunkRendererSchematicVbo renderChunk,
      @Nonnull ChunkRenderDataSchematic compiledChunk,
      @Nonnull VertexSorting sorter,
      boolean resortOnly,
      ProfilerFiller profiler
   ) throws InterruptedException {
      profiler.push("upload_vbo_layer_" + layer.toString());
      ByteBufferBuilder allocator = allocators.getBufferByLayer(layer);
      MeshData renderBuffer = compiledChunk.getBuiltBufferCache().getBuiltBufferByLayer(layer);
      if (allocator == null) {
         allocators.closeByLayer(layer);
         compiledChunk.setBlockLayerUnused(layer);
         profiler.pop();
         throw new InterruptedException("BufferAllocators are invalid");
      }

      if (renderBuffer == null) {
         compiledChunk.setBlockLayerUnused(layer);
         profiler.pop();
      } else {
         VertexBuffer vertexBuffer = renderChunk.getBlocksVertexBufferByLayer(layer);
         if (layer == RenderType.translucent() && Configs.Visuals.RENDER_ENABLE_TRANSLUCENT_RESORTING.getBooleanValue()) {
            SortState sorting = compiledChunk.getTransparentSortingData();
            if (sorting == null) {
               sorting = renderBuffer.sortQuads(allocator, sorter);
               if (sorting == null) {
                  profiler.pop();
                  throw new InterruptedException("Sort State failed to sortQuads()");
               }

               compiledChunk.setTransparentSortingData(sorting);
            }

            Result result = sorting.buildSortedIndexBuffer(allocator, sorter);
            if (result != null) {
               renderChunk.uploadSortingState(result, vertexBuffer);
               result.close();
            }
         }

         if (!resortOnly) {
            renderChunk.uploadBuiltBuffer(renderBuffer, vertexBuffer);
         }

         profiler.pop();
      }
   }

   private void uploadVertexBufferByType(
      OverlayRenderType type,
      @Nonnull BufferAllocatorCache allocators,
      @Nonnull ChunkRendererSchematicVbo renderChunk,
      @Nonnull ChunkRenderDataSchematic compiledChunk,
      @Nonnull VertexSorting sorter,
      boolean resortOnly,
      ProfilerFiller profiler
   ) throws InterruptedException {
      profiler.push("upload_vbo_overlay_" + type.name());
      ByteBufferBuilder allocator = allocators.getBufferByOverlay(type);
      MeshData renderBuffer = compiledChunk.getBuiltBufferCache().getBuiltBufferByType(type);
      if (allocator == null) {
         allocators.closeByType(type);
         compiledChunk.setOverlayTypeUnused(type);
         profiler.pop();
         throw new InterruptedException("BufferAllocators are invalid");
      }

      if (renderBuffer == null) {
         compiledChunk.setOverlayTypeUnused(type);
         profiler.pop();
      } else {
         VertexBuffer vertexBuffer = renderChunk.getOverlayVertexBuffer(type);
         if (!resortOnly) {
            renderChunk.uploadBuiltBuffer(renderBuffer, vertexBuffer);
         }

         profiler.pop();
      }
   }

   protected void clearChunkUpdates() {
      while (!this.queueChunkUpdates.isEmpty()) {
         ChunkRenderTaskSchematic generator = this.queueChunkUpdates.poll();
         if (generator != null) {
            generator.finish();
         }
      }
   }

   public boolean hasChunkUpdates() {
      return this.queueChunkUpdates.isEmpty() && this.queueChunkUploads.isEmpty();
   }

   protected void stopWorkerThreads() {
      this.clearChunkUpdates();

      for (ChunkRenderWorkerLitematica worker : this.listThreadedWorkers) {
         worker.notifyToStop();
      }

      for (Thread thread : this.listWorkerThreads) {
         try {
            thread.interrupt();
            thread.join();
         } catch (InterruptedException interruptedexception) {
            LOGGER.warn("Interrupted whilst waiting for worker to die", interruptedexception);
         }
      }

      this.queueFreeRenderAllocators.forEach(BufferAllocatorCache::close);
      this.queueFreeRenderAllocators.clear();
   }

   public boolean hasNoFreeRenderAllocators() {
      return this.queueFreeRenderAllocators.isEmpty();
   }

   protected static class PendingUpload implements Comparable<ChunkRenderDispatcherLitematica.PendingUpload> {
      private final ListenableFutureTask<Object> uploadTask;
      private final double distanceSq;

      public PendingUpload(ListenableFutureTask<Object> uploadTaskIn, double distanceSqIn) {
         this.uploadTask = uploadTaskIn;
         this.distanceSq = distanceSqIn;
      }

      public int compareTo(ChunkRenderDispatcherLitematica.PendingUpload other) {
         return Doubles.compare(this.distanceSq, other.distanceSq);
      }
   }
}

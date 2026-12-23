package fi.dy.masa.litematica.render.schematic;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BufferAllocatorCache implements AutoCloseable {
   protected static final List<RenderType> LAYERS = ChunkRenderLayers.LAYERS;
   protected static final List<OverlayRenderType> TYPES = ChunkRenderLayers.TYPES;
   protected static final int EXPECTED_TOTAL_SIZE = LAYERS.stream().mapToInt(RenderType::bufferSize).sum()
      + TYPES.stream().mapToInt(OverlayRenderType::getExpectedBufferSize).sum();
   private final ConcurrentHashMap<RenderType, ByteBufferBuilder> layerCache = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<OverlayRenderType, ByteBufferBuilder> overlayCache = new ConcurrentHashMap<>();
   private boolean clear = true;

   protected BufferAllocatorCache() {
   }

   protected void allocateCache() {
      for (RenderType layer : LAYERS) {
         if (this.layerCache.containsKey(layer)) {
            this.layerCache.get(layer).close();
         }

         synchronized (this.layerCache) {
            this.layerCache.put(layer, new ByteBufferBuilder(layer.bufferSize()));
         }
      }

      for (OverlayRenderType type : TYPES) {
         if (this.overlayCache.containsKey(type)) {
            this.overlayCache.get(type).close();
         }

         synchronized (this.overlayCache) {
            this.overlayCache.put(type, new ByteBufferBuilder(type.getExpectedBufferSize()));
         }
      }

      this.clear = true;
   }

   protected boolean hasBufferByLayer(RenderType layer) {
      return this.layerCache.containsKey(layer);
   }

   protected boolean hasBufferByOverlay(OverlayRenderType type) {
      return this.overlayCache.containsKey(type);
   }

   protected ByteBufferBuilder getBufferByLayer(RenderType layer) {
      this.clear = false;
      synchronized (this.layerCache) {
         return this.layerCache.computeIfAbsent(layer, l -> new ByteBufferBuilder(l.bufferSize()));
      }
   }

   protected ByteBufferBuilder getBufferByOverlay(OverlayRenderType type) {
      this.clear = false;
      synchronized (this.overlayCache) {
         return this.overlayCache.computeIfAbsent(type, t -> new ByteBufferBuilder(t.getExpectedBufferSize()));
      }
   }

   protected void closeByLayer(RenderType layer) {
      try {
         synchronized (this.layerCache) {
            this.layerCache.remove(layer).close();
         }
      } catch (Exception var5) {
      }
   }

   protected void closeByType(OverlayRenderType type) {
      try {
         synchronized (this.overlayCache) {
            this.overlayCache.remove(type).close();
         }
      } catch (Exception var5) {
      }
   }

   protected boolean isClear() {
      return this.clear;
   }

   protected void resetAll() {
      try {
         this.layerCache.values().forEach(ByteBufferBuilder::discard);
         this.overlayCache.values().forEach(ByteBufferBuilder::discard);
      } catch (Exception var2) {
      }

      this.clear = true;
   }

   protected void clearAll() {
      try {
         this.layerCache.values().forEach(ByteBufferBuilder::clear);
         this.overlayCache.values().forEach(ByteBufferBuilder::clear);
      } catch (Exception var2) {
      }

      this.clear = true;
   }

   protected void closeAll() {
      ArrayList<ByteBufferBuilder> allocators;
      synchronized (this.layerCache) {
         allocators = new ArrayList<>(this.layerCache.values());
         this.layerCache.clear();
      }

      synchronized (this.overlayCache) {
         allocators.addAll(this.overlayCache.values());
         this.overlayCache.clear();
      }

      allocators.forEach(ByteBufferBuilder::close);
      this.clear = true;
   }

   @Override
   public void close() {
      this.closeAll();
   }
}

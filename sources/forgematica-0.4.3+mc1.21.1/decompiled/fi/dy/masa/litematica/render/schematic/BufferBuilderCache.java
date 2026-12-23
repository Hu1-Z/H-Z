package fi.dy.masa.litematica.render.schematic;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import net.minecraft.client.renderer.RenderType;

public class BufferBuilderCache implements AutoCloseable {
   private final ConcurrentHashMap<RenderType, BufferBuilder> blockBufferBuilders = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<OverlayRenderType, BufferBuilder> overlayBufferBuilders = new ConcurrentHashMap<>();

   protected BufferBuilderCache() {
   }

   protected boolean hasBufferByLayer(RenderType layer) {
      return this.blockBufferBuilders.containsKey(layer);
   }

   protected boolean hasBufferByOverlay(OverlayRenderType type) {
      return this.overlayBufferBuilders.containsKey(type);
   }

   protected BufferBuilder getBufferByLayer(RenderType layer, @Nonnull BufferAllocatorCache allocators) {
      synchronized (this.blockBufferBuilders) {
         return this.blockBufferBuilders.computeIfAbsent(layer, key -> new BufferBuilder(allocators.getBufferByLayer(key), key.mode(), key.format()));
      }
   }

   protected BufferBuilder getBufferByOverlay(OverlayRenderType type, @Nonnull BufferAllocatorCache allocators) {
      synchronized (this.overlayBufferBuilders) {
         return this.overlayBufferBuilders
            .computeIfAbsent(type, key -> new BufferBuilder(allocators.getBufferByOverlay(key), key.getDrawMode(), key.getVertexFormat()));
      }
   }

   protected void clearAll() {
      ArrayList<BufferBuilder> buffers;
      synchronized (this.blockBufferBuilders) {
         buffers = new ArrayList<>(this.blockBufferBuilders.values());
         this.blockBufferBuilders.clear();
      }

      synchronized (this.overlayBufferBuilders) {
         buffers.addAll(this.overlayBufferBuilders.values());
         this.overlayBufferBuilders.clear();
      }

      for (BufferBuilder buffer : buffers) {
         if (buffer.building) {
            MeshData built = buffer.build();
            if (built != null) {
               built.close();
            }
         }
      }
   }

   @Override
   public void close() throws Exception {
      this.clearAll();
   }
}

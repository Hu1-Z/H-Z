package fi.dy.masa.litematica.render.schematic;

import com.mojang.blaze3d.vertex.MeshData;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.RenderType;

public class BuiltBufferCache implements AutoCloseable {
   private final ConcurrentHashMap<RenderType, MeshData> layerBuffers = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<OverlayRenderType, MeshData> overlayBuffers = new ConcurrentHashMap<>();

   protected BuiltBufferCache() {
   }

   protected boolean hasBuiltBufferByLayer(RenderType layer) {
      return this.layerBuffers.containsKey(layer);
   }

   protected boolean hasBuiltBufferByType(OverlayRenderType type) {
      return this.overlayBuffers.containsKey(type);
   }

   protected void storeBuiltBufferByLayer(RenderType layer, @Nonnull MeshData newBuffer) {
      if (this.hasBuiltBufferByLayer(layer)) {
         this.layerBuffers.get(layer).close();
      }

      synchronized (this.layerBuffers) {
         this.layerBuffers.put(layer, newBuffer);
      }
   }

   protected void storeBuiltBufferByType(OverlayRenderType type, @Nonnull MeshData newBuffer) {
      if (this.hasBuiltBufferByType(type)) {
         this.overlayBuffers.get(type).close();
      }

      synchronized (this.overlayBuffers) {
         this.overlayBuffers.put(type, newBuffer);
      }
   }

   @Nullable
   protected MeshData getBuiltBufferByLayer(RenderType layer) {
      return this.layerBuffers.get(layer);
   }

   @Nullable
   protected MeshData getBuiltBufferByType(OverlayRenderType type) {
      return this.overlayBuffers.get(type);
   }

   protected void closeAll() {
      ArrayList<MeshData> builtBuffers;
      synchronized (this.layerBuffers) {
         builtBuffers = new ArrayList<>(this.layerBuffers.values());
         this.layerBuffers.clear();
      }

      synchronized (this.overlayBuffers) {
         builtBuffers.addAll(this.overlayBuffers.values());
         this.overlayBuffers.clear();
      }

      try {
         builtBuffers.forEach(MeshData::close);
      } catch (Exception var5) {
      }
   }

   @Override
   public void close() throws Exception {
      this.closeAll();
   }
}

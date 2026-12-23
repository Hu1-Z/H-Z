package fi.dy.masa.litematica.render.schematic;

import fi.dy.masa.litematica.world.WorldSchematic;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import javax.annotation.Nullable;
import net.minecraft.world.level.ChunkPos;

public class ChunkRenderDispatcherSchematic {
   protected final Long2ObjectOpenHashMap<ChunkRendererSchematicVbo> chunkRenderers = new Long2ObjectOpenHashMap();
   protected final WorldRendererSchematic renderer;
   protected final IChunkRendererFactory chunkRendererFactory;
   protected final WorldSchematic world;
   protected int viewDistanceChunks;
   protected int viewDistanceBlocksSq;

   protected ChunkRenderDispatcherSchematic(WorldSchematic world, int viewDistanceChunks, WorldRendererSchematic worldRenderer, IChunkRendererFactory factory) {
      this.chunkRendererFactory = factory;
      this.renderer = worldRenderer;
      this.world = world;
      this.setViewDistanceChunks(viewDistanceChunks);
   }

   protected void setViewDistanceChunks(int viewDistanceChunks) {
      this.viewDistanceChunks = viewDistanceChunks;
      this.viewDistanceBlocksSq = viewDistanceChunks + 2 << 4;
      this.viewDistanceBlocksSq = this.viewDistanceBlocksSq * this.viewDistanceBlocksSq;
   }

   protected void delete() {
      ObjectIterator var1 = this.chunkRenderers.values().iterator();

      while (var1.hasNext()) {
         ChunkRendererSchematicVbo chunkRenderer = (ChunkRendererSchematicVbo)var1.next();
         chunkRenderer.deleteGlResources();
      }

      this.chunkRenderers.clear();
   }

   private boolean rendererOutOfRange(ChunkRendererSchematicVbo cr) {
      if (cr.getDistanceSq() > this.viewDistanceBlocksSq) {
         cr.deleteGlResources();
         return true;
      } else {
         return false;
      }
   }

   protected void removeOutOfRangeRenderers() {
      this.chunkRenderers.values().removeIf(this::rendererOutOfRange);
   }

   protected void scheduleChunkRender(int chunkX, int chunkZ) {
      this.getOrCreateChunkRenderer(chunkX, chunkZ).setNeedsUpdate(false);
   }

   protected int getRendererCount() {
      return this.chunkRenderers.size();
   }

   protected ChunkRendererSchematicVbo getOrCreateChunkRenderer(int chunkX, int chunkZ) {
      long index = ChunkPos.asLong(chunkX, chunkZ);
      ChunkRendererSchematicVbo renderer = (ChunkRendererSchematicVbo)this.chunkRenderers.get(index);
      if (renderer == null) {
         renderer = this.chunkRendererFactory.create(this.world, this.renderer);
         renderer.setPosition(chunkX << 4, this.world.getMinBuildHeight(), chunkZ << 4);
         this.chunkRenderers.put(index, renderer);
      }

      return renderer;
   }

   @Nullable
   protected ChunkRendererSchematicVbo getChunkRenderer(int chunkX, int chunkZ) {
      return this.getOrCreateChunkRenderer(chunkX, chunkZ);
   }
}

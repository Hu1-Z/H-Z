package fi.dy.masa.litematica.util;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.world.ChunkSchematic;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;
import fi.dy.masa.malilib.interfaces.IRangeChangeListener;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

public class SchematicWorldRefresher implements IRangeChangeListener {
   public static final SchematicWorldRefresher INSTANCE = new SchematicWorldRefresher();
   private final Minecraft mc = Minecraft.getInstance();

   public void updateAll() {
      WorldSchematic world = SchematicWorldHandler.getSchematicWorld();
      if (world != null && this.mc.level != null) {
         DataManager.getSchematicPlacementManager().setVisibleSubChunksNeedsUpdate();
         int minY = world.getMinBuildHeight();
         int maxY = world.getMaxBuildHeight() - 1;
         this.updateBetweenY(minY, maxY);
      }
   }

   public void updateBetweenX(int minX, int maxX) {
      WorldSchematic world = SchematicWorldHandler.getSchematicWorld();
      if (world != null && this.mc.level != null) {
         DataManager.getSchematicPlacementManager().setVisibleSubChunksNeedsUpdate();
         Long2ObjectMap<ChunkSchematic> schematicChunks = world.getChunkProvider().getLoadedChunks();
         int cxMin = Math.min(minX, maxX) >> 4;
         int cxMax = Math.max(minX, maxX) >> 4;
         ObjectIterator var7 = schematicChunks.values().iterator();

         while (var7.hasNext()) {
            ChunkSchematic chunk = (ChunkSchematic)var7.next();
            ChunkPos pos = chunk.getPos();
            if (pos.x >= cxMin && pos.x <= cxMax && !chunk.isEmpty() && WorldUtils.isClientChunkLoaded(this.mc.level, pos.x, pos.z)) {
               world.scheduleChunkRenders(pos.x, pos.z);
            }
         }
      }
   }

   public void updateBetweenY(int minY, int maxY) {
      WorldSchematic world = SchematicWorldHandler.getSchematicWorld();
      if (world != null && this.mc.level != null) {
         DataManager.getSchematicPlacementManager().setVisibleSubChunksNeedsUpdate();
         Long2ObjectMap<ChunkSchematic> schematicChunks = world.getChunkProvider().getLoadedChunks();
         ObjectIterator var5 = schematicChunks.values().iterator();

         while (var5.hasNext()) {
            ChunkSchematic chunk = (ChunkSchematic)var5.next();
            ChunkPos pos = chunk.getPos();
            if (!chunk.isEmpty() && WorldUtils.isClientChunkLoaded(this.mc.level, pos.x, pos.z)) {
               world.scheduleChunkRenders(pos.x, pos.z);
            }
         }
      }
   }

   public void updateBetweenZ(int minZ, int maxZ) {
      WorldSchematic world = SchematicWorldHandler.getSchematicWorld();
      if (world != null && this.mc.level != null) {
         DataManager.getSchematicPlacementManager().setVisibleSubChunksNeedsUpdate();
         Long2ObjectMap<ChunkSchematic> schematicChunks = world.getChunkProvider().getLoadedChunks();
         int czMin = Math.min(minZ, maxZ) >> 4;
         int czMax = Math.max(minZ, maxZ) >> 4;
         ObjectIterator var7 = schematicChunks.values().iterator();

         while (var7.hasNext()) {
            ChunkSchematic chunk = (ChunkSchematic)var7.next();
            ChunkPos pos = chunk.getPos();
            if (pos.z >= czMin && pos.z <= czMax && !chunk.isEmpty() && WorldUtils.isClientChunkLoaded(this.mc.level, pos.x, pos.z)) {
               world.scheduleChunkRenders(pos.x, pos.z);
            }
         }
      }
   }

   public void markSchematicChunksForRenderUpdate(int chunkX, int chunkZ) {
      WorldSchematic world = SchematicWorldHandler.getSchematicWorld();
      if (world != null
         && this.mc.level != null
         && world.getChunkProvider().hasChunk(chunkX, chunkZ)
         && WorldUtils.isClientChunkLoaded(this.mc.level, chunkX, chunkZ)) {
         world.scheduleChunkRenders(chunkX, chunkZ);
      }
   }

   public void markSchematicChunkForRenderUpdate(BlockPos pos) {
      WorldSchematic world = SchematicWorldHandler.getSchematicWorld();
      if (world != null && this.mc.level != null) {
         int chunkX = pos.getX() >> 4;
         int chunkZ = pos.getZ() >> 4;
         if (world.getChunkProvider().hasChunk(chunkX, chunkZ) && WorldUtils.isClientChunkLoaded(this.mc.level, chunkX, chunkZ)) {
            world.scheduleChunkRenders(chunkX, chunkZ);
         }
      }
   }
}

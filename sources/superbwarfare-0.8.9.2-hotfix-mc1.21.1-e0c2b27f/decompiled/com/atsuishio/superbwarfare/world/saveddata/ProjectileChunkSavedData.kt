package com.atsuishio.superbwarfare.world.saveddata

import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue
import it.unimi.dsi.fastutil.longs.LongCollection
import it.unimi.dsi.fastutil.longs.LongIterator
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import it.unimi.dsi.fastutil.longs.LongSet
import it.unimi.dsi.fastutil.longs.Long2IntMap.Entry
import it.unimi.dsi.fastutil.objects.ObjectIterator
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerChunkCache
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.TicketType
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.chunk.ProtoChunk
import net.minecraft.world.level.chunk.status.ChunkStatus
import net.minecraft.world.level.saveddata.SavedData
import net.minecraft.world.level.saveddata.SavedData.Factory
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post

public class ProjectileChunkSavedData private constructor(chunks: LongOpenHashSet) : SavedData {
   private final val chunks: LongOpenHashSet
   private final val queue: LongArrayFIFOQueue
   private final val inQueue: LongOpenHashSet
   private final val loaded: Long2IntOpenHashMap

   init {
      this.chunks = chunks
      this.queue = LongArrayFIFOQueue()
      this.inQueue = LongOpenHashSet(this.chunks as LongCollection)
      this.loaded = Long2IntOpenHashMap()
      val var10000: LongIterator = this.chunks.iterator()
      val iter: LongIterator = var10000

      while (iter.hasNext()) {
         this.queue.enqueue(iter.nextLong())
      }
   }

   public open fun save(tag: CompoundTag, registry: Provider): CompoundTag {
      tag.putLongArray("LoadedChunks", this.chunks.toLongArray())
      return tag
   }

   public fun queueForceLoad(chunkPos: ChunkPos) {
      val chunkLong: Long = chunkPos.toLong()
      if (this.inQueue.add(chunkLong)) {
         this.queue.enqueue(chunkLong)
         this.chunks.add(chunkLong)
         this.setDirty(true)
      }
   }

   public fun tick(level: ServerLevel) {
      val var10000: LongSet = level.getForcedChunks()
      val forcedChunks: LongSet = var10000
      var chunkAge: Int = ProjectileConfig.PROJECTILE_MAX_CHUNKS_FORCE_LOADED.get() as Int
      val maxForceLoaded: Int = if (chunkAge <= 0) Integer.MAX_VALUE else chunkAge
      val maxEachTick: Int = ProjectileConfig.PROJECTILE_MAX_CHUNKS_LOADED_EACH_TICK.get() as Int
      chunkAge = ProjectileConfig.PROJECTILE_CHUNK_AGE.get() as Int
      val var20: Int = -chunkAge - 1
      val toRemove: LongOpenHashSet = LongOpenHashSet()
      val entryIter: ObjectIterator = this.loaded.long2IntEntrySet().fastIterator()

      while (entryIter.hasNext()) {
         val removalCount: Entry = entryIter.next() as Entry
         val capacity: Long = removalCount.getLongKey()
         var toLoad: Int = removalCount.getIntValue()
         if (toLoad <= -1) {
            val removalIter: ChunkPos = ChunkPos(capacity)
            if (level.isPositionEntityTicking(BlockPos(SectionPos.sectionToBlockCoord(removalIter.x), 0, SectionPos.sectionToBlockCoord(removalIter.z)))) {
               toLoad = chunkAge
            }
         }

         val var24: Int = toLoad - 1
         removalCount.setValue(toLoad - 1)
         if (var24 == 0 || var24 <= var20) {
            toRemove.add(capacity)
         }
      }

      val var22: Int = maxForceLoaded - this.loaded.size() + toRemove.size()
      val qSize: Int = this.queue.size()
      val var23: Int = Math.min(maxEachTick, Math.min(RangesKt.coerceAtLeast(var22, 0), qSize))

      repeat(var23) { itx ->
         if (!this.queue.isEmpty()) {
            val chunkPos: Long = this.queue.dequeueLong()
            this.inQueue.remove(chunkPos)
            val chunkPosx: ChunkPos = ChunkPos(chunkPos)
            if (this.loaded.containsKey(chunkPos) && this.loaded.get(chunkPos) > -1) {
               val var29: Long2IntOpenHashMap = this.loaded
               var29.put(chunkPos, chunkAge)
               toRemove.remove(chunkPos)
            } else if (!forcedChunks.contains(chunkPos) && this.loadChunkNoGenerate(level, chunkPosx)) {
               this.loaded.put(chunkPos, -1)
               level.getChunkSource().updateChunkForced(chunkPosx, true)
            } else {
               this.chunks.remove(chunkPos)
            }
         }
      }

      val var30: LongIterator = toRemove.iterator()
      val var26: LongIterator = var30

      while (var26.hasNext()) {
         val var27: Long = var26.nextLong()
         level.getChunkSource().updateChunkForced(ChunkPos(var27), false)
         this.loaded.remove(var27)
         if (!this.inQueue.contains(var27)) {
            this.chunks.remove(var27)
         }
      }

      this.loaded.trim()
      this.inQueue.trim()
      this.queue.trim()
      this.chunks.trim()
      this.setDirty(true)
   }

   private fun loadChunkNoGenerate(level: ServerLevel, chunkPos: ChunkPos): Boolean {
      val source: ServerChunkCache = level.getChunkSource()
      if (source.getChunkNow(chunkPos.x, chunkPos.z) != null) {
         return true
      } else {
         var access: ChunkAccess = source.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.EMPTY, true)
         if (access is ProtoChunk) {
            source.removeRegionTicket(TicketType.UNKNOWN, chunkPos, -11, chunkPos)
            access = source.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.FULL, true)
         }

         return access is LevelChunk
      }
   }

   @EventBusSubscriber
   public companion object {
      private const val FILE_ID: String = "superbwarfare_projectile_chunks"
      private const val KEY_LOADED_CHUNKS: String = "LoadedChunks"

      public fun get(level: ServerLevel): ProjectileChunkSavedData {
         val var10000: SavedData = level.getDataStorage().computeIfAbsent(Factory({ 
            ProjectileChunkSavedData(LongOpenHashSet(), null)
         }, { tag: CompoundTag, var1: Provider ->
            val var10000: ProjectileChunkSavedData.Companion = ProjectileChunkSavedData.Companion
            var10000.load(tag)
         }, null), "superbwarfare_projectile_chunks")
         return var10000 as ProjectileChunkSavedData
      }

      public fun queueForceLoad(level: ServerLevel, chunkPos: ChunkPos) {
         this.get(level).queueForceLoad(chunkPos)
      }

      public fun tickLevel(level: ServerLevel) {
         this.get(level).tick(level)
      }

      private fun load(tag: CompoundTag): ProjectileChunkSavedData {
         return ProjectileChunkSavedData(LongOpenHashSet(tag.getLongArray("LoadedChunks")), null)
      }

      @SubscribeEvent
      public fun onChunkLoadLevelTick(event: Post) {
         if (ProjectileConfig.PROJECTILE_CHUNK_LOADING.get() as java.lang.Boolean) {
            val var3: Level = event.getLevel()
            val var10000: ServerLevel = var3 as? ServerLevel
            if ((var3 as? ServerLevel) != null) {
               this.tickLevel(var10000)
            }
         }
      }
   }
}

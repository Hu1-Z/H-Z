package com.atsuishio.superbwarfare.client.map

import com.atsuishio.superbwarfare.Mod
import com.mojang.blaze3d.platform.NativeImage
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Arrays
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.PriorityQueue
import java.util.Map.Entry
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.Deflater
import java.util.zip.Inflater
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.client.server.IntegratedServer
import net.minecraft.core.BlockPos
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.FluidTags
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.MapColor.Brightness
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nTacticalMapCache.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TacticalMapCache.kt\ncom/atsuishio/superbwarfare/client/map/TacticalMapCache\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,1021:1\n1056#2:1022\n1056#2:1031\n1056#2:1032\n1056#2:1033\n1#3:1023\n382#4,7:1024\n*S KotlinDebug\n*F\n+ 1 TacticalMapCache.kt\ncom/atsuishio/superbwarfare/client/map/TacticalMapCache\n*L\n252#1:1022\n790#1:1031\n908#1:1032\n1001#1:1033\n601#1:1024,7\n*E\n"])
public object TacticalMapCache {
   public const val TILE_SIZE: Int = 256
   private const val TILE_SIZE_BITS: Int = 8
   private const val CHUNK_SIZE: Int = 16
   private const val CHUNK_BYTES: Int = 1024
   private final val BRIGHTNESS_MODIFIERS: IntArray = intArrayOf(180, 220, 255, 135)
   private final val tileImages: ConcurrentHashMap<com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos, NativeImage> = ConcurrentHashMap()
   private final val tileTextures: ConcurrentHashMap<com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos, DynamicTexture> = ConcurrentHashMap()
   private final val dirtyTiles: MutableSet<com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos> = LinkedHashSet() as java.util.Set
   private final val tileLoadedChunks: ConcurrentHashMap<com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos, Int> = ConcurrentHashMap()
   private final val tileExpectedChunks: ConcurrentHashMap<com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos, Int> = ConcurrentHashMap()
   private final val lodTileImages: ConcurrentHashMap<com.atsuishio.superbwarfare.client.map.TacticalMapCache.LodTileKey, NativeImage> = ConcurrentHashMap()
   private final val lodTileTextures: ConcurrentHashMap<com.atsuishio.superbwarfare.client.map.TacticalMapCache.LodTileKey, DynamicTexture> =
      ConcurrentHashMap()
      private const val LOD_SAMPLE_SIZE: Int = 128
   private final val lodDirtyBaseTiles: MutableSet<com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos> = LinkedHashSet() as java.util.Set
   private final val chunkUpdateQueue: ConcurrentHashMap<Long, LevelChunk> = ConcurrentHashMap()
   public final val chunkHeights: ConcurrentHashMap<Long, ShortArray> = ConcurrentHashMap()
   private const val MAX_UPDATES_PER_FRAME: Int = 256
   private final val drawnChunks: MutableSet<Long> = LinkedHashSet() as java.util.Set
   private final val pendingChunkQueue: MutableSet<Long> = LinkedHashSet() as java.util.Set
   private final val preloadedChunkData: ConcurrentHashMap<Long, ByteArray> = ConcurrentHashMap()
   private final var lastRescanTick: Long
   private final var lastCloseRefresh: Long
   private final var refreshWaveIndex: Int
   private final var cachedViewDist: Int = -1
   private final var cachedOffsets: List<Pair<Int, Int>> = CollectionsKt.emptyList()
   private const val RESCAN_INTERVAL: Long = 5L
   private const val RESCAN_PER_BATCH: Int = 512
   private final val pendingDiskChunks: ConcurrentHashMap<Long, ByteArray> = ConcurrentHashMap()
   private final var lastDiskFlush: Long
   private const val DISK_FLUSH_INTERVAL_MS: Long = 25000L
   private final var currentWorldId: String?
   private final var currentDimension: String?
   private final var cacheDir: File?
   private const val HEIGHT_BYTES: Int = 512
   private const val TOTAL_BYTES: Int = 1536
   private const val CHUNKS_PER_TILE_BITS: Int = 4

   public fun getWorldIdentifier(): String {
      val mc: Minecraft = mc
      if (mc.hasSingleplayerServer() && mc.getSingleplayerServer() != null) {
         val var10000: IntegratedServer = mc.getSingleplayerServer()
         return "${var10000.getWorldData().getLevelName()}_${var10000.overworld().getSeed()}"
      } else {
         val server: ServerData = mc.getCurrentServer()
         if (server != null) {
            val digest: MessageDigest = MessageDigest.getInstance("SHA-256")
            val var10001: java.lang.String = server.ip
            val var9: ByteArray = var10001.getBytes(Charsets.UTF_8)
            val hash: ByteArray = digest.digest(var9)
            return CollectionsKt.joinToString$default(ArraysKt.take(hash, 8), "", null, null, 0, null, { it: Byte ->
               val var3: Array<Any> = arrayOf(it)
               val var10000: java.lang.String = java.lang.String.format("%02x", Arrays.copyOf(var3, var3.length))
               var10000 as java.lang.CharSequence
            }, 30, null)
         } else {
            return "unknown"
         }
      }
   }

   public fun computeLodMergeFactor(zoom: Double): Int {
      if (zoom >= 2.0) {
         return 1
      } else {
         val tileScreenPixels: Double = 256 * zoom / 5.0
         if (256 * zoom / 5.0 >= 128.0) {
            return 1
         } else {
            var factor: Int = 1

            while (factor * tileScreenPixels < 128.0 && factor < 64) {
               factor <<= 1
            }

            return factor
         }
      }
   }

   public fun initForDimension(dimension: String, worldId: String) {
      if (!(worldId == currentWorldId) || !(dimension == currentDimension)) {
         currentWorldId = worldId
         currentDimension = dimension
         cacheDir = null
         this.loadAllChunks()
      }
   }

   public fun clear() {
      tileImages.clear()
      tileTextures.clear()
      dirtyTiles.clear()
      chunkUpdateQueue.clear()
      chunkHeights.clear()
      drawnChunks.clear()
      pendingChunkQueue.clear()
      preloadedChunkData.clear()
      tileLoadedChunks.clear()
      tileExpectedChunks.clear()
      lastRescanTick = 0L
      lastCloseRefresh = 0L
      refreshWaveIndex = 0
      cachedViewDist = -1
      cachedOffsets = CollectionsKt.emptyList()
      pendingDiskChunks.clear()
      lastDiskFlush = 0L
      currentWorldId = null
      currentDimension = null
      cacheDir = null
      val var1: java.util.Iterator = lodTileTextures.entrySet().iterator()

      while (var1.hasNext()) {
         val key: TacticalMapCache.LodTileKey = (var1.next() as Entry).getKey() as TacticalMapCache.LodTileKey

         try {
            mc.getTextureManager().release(Mod.Companion.loc("map_lod_${key.factor}_${key.rx}_${key.rz}"))
         } catch (var4: Exception) {
         }
      }

      lodTileImages.clear()
      lodTileTextures.clear()
      lodDirtyBaseTiles.clear()
   }

   private fun ensureInit(level: Level) {
      val worldId: java.lang.String = this.getWorldIdentifier()
      val var10000: java.lang.String = level.dimension().location().toString()
      if (!(worldId == currentWorldId) || !(var10000 == currentDimension)) {
         this.initForDimension(var10000, worldId)
      }
   }

   public fun queueChunkUpdate(chunk: LevelChunk) {
      chunkUpdateQueue.put(chunk.getPos().toLong(), chunk)
   }

   public fun processChunkUpdates(level: Level, playerX: Double, playerZ: Double) {
      this.ensureInit(level)
      if (level is ClientLevel) {
         if (!chunkUpdateQueue.isEmpty()) {
            val pcx: Int = (int)(playerX / 16)
            val pcz: Int = (int)(playerZ / 16)
            val var10000: java.util.Set = chunkUpdateQueue.entrySet()
            val sorted: java.util.List = CollectionsKt.sortedWith(var10000, TacticalMapCache$processChunkUpdates$$inlined$sortedBy$1(pcx, pcz))
            var var14: Int = 0

            for (var16 in sorted) {
               val var11: Entry = var16 as Entry
               var var17: Any = (var16 as Entry).getKey()
               val key: java.lang.Long = var17 as java.lang.Long
               var17 = var11.getValue()
               val chunk: LevelChunk = var17 as LevelChunk
               if (var14 >= 256) {
                  break
               }

               chunkUpdateQueue.remove(key)
               this.updateChunk(chunk, level)
               drawnChunks.add(key)
               var14++
            }
         }
      }
   }

   public fun getPendingUpdateCount(): Int {
      return chunkUpdateQueue.size()
   }

   public fun periodicRescan(level: Level, playerX: Double, playerZ: Double) {
      if (level is ClientLevel) {
         this.ensureInit(level)
         val now: Long = System.currentTimeMillis()
         if (now - lastRescanTick >= 250L) {
            lastRescanTick = now
            val viewDist: Int = mc.options.renderDistance().get() as Int
            val pcx: Int = (int)(playerX / 16)
            val pcz: Int = (int)(playerZ / 16)
            val offsets: Int = cachedViewDist
            if (viewDist == null || viewDist != offsets || cachedOffsets.isEmpty()) {
               cachedViewDist = viewDist
               val var27: java.util.List = CollectionsKt.createListBuilder()
               val scanned: java.util.List = var27
               var refreshed: Int = 0
               val refreshBudget: Int = viewDist
               if (0 <= refreshBudget) {
                  while (true) {
                     var n: Int = -refreshed
                     if (-refreshed <= refreshed) {
                        while (true) {
                           var steps: Int = -refreshed
                           if (-refreshed <= refreshed) {
                              while (true) {
                                 if (n == refreshed || n == -refreshed || steps == refreshed || steps == -refreshed) {
                                    scanned.add(TuplesKt.to(n, steps))
                                 }

                                 if (steps == refreshed) {
                                    break
                                 }

                                 steps++
                              }
                           }

                           if (n == refreshed) {
                              break
                           }

                           n++
                        }
                     }

                     if (refreshed == refreshBudget) {
                        break
                     }

                     refreshed++
                  }
               }

               cachedOffsets = CollectionsKt.build(var27)
            }

            val var28: java.util.List = cachedOffsets
            if (!cachedOffsets.isEmpty()) {
               var var29: Int = 0
               val var30: Int = 256

               for (var33 in var28) {
                  val var35: Int = (var33.component1() as java.lang.Number).intValue()
                  val var37: Int = (var33.component2() as java.lang.Number).intValue()
                  if (var29 >= var30) {
                     break
                  }

                  val dx: Int = pcx + var35
                  val dz: Int = pcz + var37
                  val cx: Long = this.chunkPosKey(dx, pcz + var37)
                  if (!chunkUpdateQueue.containsKey(cx) && !drawnChunks.contains(cx) && (level as ClientLevel).hasChunk(dx, dz)) {
                     val key: LevelChunk = level.getChunk(dx, dz)
                     if (key != null && !key.isEmpty()) {
                        this.queueChunkUpdate(key)
                        var29++
                     }
                  }
               }

               var var32: Int = 0
               val var34: Int = 512 - var29
               val var36: Int = var28.size()
               if (var36 != 0) {
                  if (0 > refreshWaveIndex || refreshWaveIndex >= var36) {
                     refreshWaveIndex = 0
                  }

                  val var39: Int = Math.min(var34, var36)

                  repeat(var39) { var40 ->
                     val var42: Pair = var28.get(refreshWaveIndex) as Pair
                     val cz: Int = (var42.component2() as java.lang.Number).intValue()
                     val var47: Int = pcx + (var42.component1() as java.lang.Number).intValue()
                     val czx: Int = pcz + cz
                     val chunk: Long = this.chunkPosKey(var47, pcz + cz)
                     if (drawnChunks.contains(chunk) && !chunkUpdateQueue.containsKey(chunk) && (level as ClientLevel).hasChunk(var47, czx)) {
                        val chunkx: LevelChunk = level.getChunk(var47, czx)
                        if (chunkx != null && !chunkx.isEmpty()) {
                           this.queueChunkUpdate(chunkx)
                           var32++
                        }
                     }

                     val var50: Int = refreshWaveIndex++
                     if (refreshWaveIndex >= var36) {
                        refreshWaveIndex = 0
                     }
                  }

                  if (now - lastCloseRefresh >= 5000L) {
                     lastCloseRefresh = now

                     for (var41 in -1..1) {
                        for (var43 in -1..1) {
                           val var45: Int = pcx + var41
                           val var46: Int = pcz + var43
                           val var48: Long = this.chunkPosKey(var45, pcz + var43)
                           if (drawnChunks.contains(var48) && !chunkUpdateQueue.containsKey(var48) && (level as ClientLevel).hasChunk(var45, var46)) {
                              val var49: LevelChunk = level.getChunk(var45, var46)
                              if (var49 != null && !var49.isEmpty()) {
                                 this.queueChunkUpdate(var49)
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

   private fun updateChunk(chunk: LevelChunk, level: Level) {
      this.ensureInit(level)
      val minX: Int = chunk.getPos().getMinBlockX()
      val minZ: Int = chunk.getPos().getMinBlockZ()

      repeat(15) { heights ->
         var z: Int = 0
         var x: Boolean = false

         repeat(15) { xx ->
            val worldX: Int = minX + xx
            val worldZ: Int = minZ + heights
            val surfaceY: Int = chunk.getHeight(Types.WORLD_SURFACE, xx, heights)
            var y: Int = surfaceY
            if (surfaceY < level.getMinBuildHeight()) {
               z = level.getMinBuildHeight()
               x = true
            } else {
               val mutablePos: MutableBlockPos = MutableBlockPos(worldX, surfaceY, worldZ)

               // $VF: Unable to resugar Kotlin loop from Java for loop
               state = chunk.getBlockState(mutablePos as BlockPos)
               while (true) {
                  if (y > level.getMinBuildHeight() && state.getMapColor(level as BlockGetter, mutablePos as BlockPos) == MapColor.NONE) break
                  mutablePos.setY(--y)

                  state = chunk.getBlockState(mutablePos as BlockPos)
               }

               val mapColor: MapColor = state.getMapColor(level as BlockGetter, mutablePos as BlockPos)
               if (mapColor == MapColor.NONE) {
                  z = y
                  x = true
               } else {
                  var actualColor: MapColor = mapColor
                  var actualY: Int = y
                  if (!state.getFluidState().isEmpty()) {
                     actualColor = if (state.getFluidState().is(FluidTags.LAVA)) MapColor.COLOR_ORANGE else MapColor.WATER
                     actualY = surfaceY
                  }

                  val brightness: Brightness = if (!x) Brightness.NORMAL else this.computeBrightness(actualY, z, worldX, worldZ)
                  z = actualY
                  x = true
                  if (!(actualColor == MapColor.NONE)) {
                     val abgr: Int = this.calculateABGR(actualColor, brightness)
                     val var27: Int = worldX shr 8
                     val tileRZ: Int = worldZ shr 8
                     this.getOrCreateTile(var27, worldZ shr 8).setPixelRGBA(worldX and 255, worldZ and 255, abgr)
                     dirtyTiles.add(TacticalMapCache.RegionPos(var27, tileRZ))
                     this.invalidateLodTilesForBaseTile(var27, tileRZ)
                  }
               }
            }
         }
      }

      val var24: ShortArray = ShortArray(256)

      repeat(15) { var25 ->
         repeat(15) { var26 ->
            var24[var25 * 16 + var26] = (short)chunk.getHeight(Types.WORLD_SURFACE, var26, var25)
         }
      }

      chunkHeights.put(this.chunkPosKey(chunk.getPos().x, chunk.getPos().z), var24)
      this.saveChunkToDisk(chunk.getPos().x, chunk.getPos().z)
   }

   private fun computeBrightness(currentY: Int, prevY: Int, worldX: Int, worldZ: Int): Brightness {
      return if ((currentY - prevY) * 0.8 + ((worldX + worldZ and 1) - 0.5) * 0.4 > 0.6)
         Brightness.HIGH
         else
         (if ((currentY - prevY) * 0.8 + ((worldX + worldZ and 1) - 0.5) * 0.4 < -0.6) Brightness.LOW else Brightness.NORMAL)
      }

   private fun calculateABGR(mapColor: MapColor, brightness: Brightness): Int {
      return if (mapColor == MapColor.NONE)
         0
         else
         -16777216 or (mapColor.col and 255) * BRIGHTNESS_MODIFIERS[brightness.id] / 255 shl 16 or (mapColor.col shr 8 and 255)
            * BRIGHTNESS_MODIFIERS[brightness.id]
            / 255 shl 8 or (mapColor.col shr 16 and 255) * BRIGHTNESS_MODIFIERS[brightness.id] / 255
      }

   private fun getCacheDir(): File? {
      if (currentDimension == null) {
         return null
      } else {
         val dim: java.lang.String = currentDimension
         if (currentWorldId == null) {
            return null
         } else {
            val worldId: java.lang.String = currentWorldId
            if (cacheDir != null) {
               val it: File = cacheDir
               if (cacheDir.exists()) {
                  return it
               }
            }

            val dir: File = File(mc.gameDirectory, "superbwarfare/tactical_map_cache/$worldId/${StringsKt.replace$default(dim, ":", "_", false, 4, null)}")
            dir.mkdirs()
            cacheDir = dir
            return dir
         }
      }
   }

   private fun tileFile(tileRX: Int, tileRZ: Int): File? {
      val var10000: File = this.getCacheDir()
      return if (var10000 == null) null else File(var10000, "$tileRX_$tileRZ.bin")
   }

   private fun readTileFile(tileRX: Int, tileRZ: Int): Map<Long, ByteArray> {
      val var10000: File = this.tileFile(tileRX, tileRZ)
      if (var10000 == null) {
         return MapsKt.emptyMap()
      } else {
         val file: File = var10000
         if (!var10000.exists()) {
            return MapsKt.emptyMap()
         } else {
            val result: java.util.Map = LinkedHashMap()

            try {
               val buf: ByteBuffer = ByteBuffer.wrap(FilesKt.readBytes(file)).order(ByteOrder.LITTLE_ENDIAN)
               if (buf.remaining() < 4) {
                  return MapsKt.emptyMap()
               }

               val count: Int = buf.getInt()

               // $VF: Unable to resugar Kotlin loop from Java for loop
               var i: Int = 0
               while (true) {
                  if (i < count && buf.remaining() >= 12) break
                  val key: Long = buf.getLong()
                  val len: Int = buf.getInt()
                  if (buf.remaining() < len) {
                     break
                  }

                  val data: ByteArray = ByteArray(len)
                  buf.get(data)
                  result.put(key, data)

                  i++
               }
            } catch (var14: Exception) {
            }

            return result
         }
      }
   }

   private fun writeTileFile(tileRX: Int, tileRZ: Int, chunks: Map<Long, ByteArray>) {
      val var10000: File = this.tileFile(tileRX, tileRZ)
      if (var10000 != null) {
         val file: File = var10000

         try {
            val e: java.lang.Iterable = chunks.entrySet()
            var tmp: Int = 0

            for (key in e) {
               tmp += 12 + ((key as Entry).getValue() as ByteArray).length
            }

            val var16: ByteBuffer = ByteBuffer.allocate(4 + tmp).order(ByteOrder.LITTLE_ENDIAN)
            var16.putInt(chunks.size())

            for (var19 in chunks.entrySet()) {
               val var20: Long = (var19.getKey() as java.lang.Number).longValue()
               val var21: ByteArray = var19.getValue() as ByteArray
               var16.putLong(var20)
               var16.putInt(var21.length)
               var16.put(var21)
            }

            val var18: File = File(file.getParentFile(), "${file.getName()}.tmp")
            file.delete()
            val var10001: ByteArray = var16.array()
            FilesKt.writeBytes(var18, var10001)
            var18.renameTo(file)
         } catch (var15: Exception) {
            Mod.LOGGER.warn("Failed to write tile $tileRX,$tileRZ: ${var15.getMessage()}")
         }
      }
   }

   private fun saveChunkToDisk(cx: Int, cz: Int) {
      val minBlockX: Int = cx * 16
      val minBlockZ: Int = cz * 16
      val var10000: NativeImage = tileImages.get(TacticalMapCache.RegionPos(minBlockX shr 8, cz * 16 shr 8))
      if (var10000 != null) {
         val tile: NativeImage = var10000
         val tileX: Int = minBlockX and 255
         val tileZ: Int = minBlockZ and 255
         val raw: ByteArray = ByteArray(1536)
         val buf: ByteBuffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)

         repeat(15) { heights ->
            repeat(15) { compressed ->
               buf.putInt(tile.getPixelRGBA(tileX + compressed, tileZ + heights))
            }
         }

         val var18: ShortArray = chunkHeights.get(this.chunkPosKey(cx, cz))

         repeat(15) { var19 ->
            repeat(15) { e ->
               buf.putShort(if (var18 != null) var18[var19 * 16 + e] else 0)
            }
         }

         var var21: ByteArray
         try {
            val var22: Deflater = Deflater(1)
            var22.setInput(raw)
            var22.finish()
            val tmp: ByteArray = ByteArray(raw.length)
            val size: Int = var22.deflate(tmp)
            var22.end()
            val var23: ByteArray = Arrays.copyOf(tmp, size)
            var21 = var23
         } catch (var17: Exception) {
            Mod.LOGGER.warn("Failed to compress chunk $cx,$cz: ${var17.getMessage()}")
            return
         }

         pendingDiskChunks.put(this.chunkPosKey(cx, cz), var21)
      }
   }

   public fun flushPendingDiskWrites() {
      if (!pendingDiskChunks.isEmpty()) {
         val byTile: java.util.Map = LinkedHashMap()

         for (var3 in pendingDiskChunks.entrySet()) {
            val tilePos: Long = (var3.getKey() as java.lang.Number).longValue()
            val existing: ByteArray = var3.getValue() as ByteArray
            val `key$iv`: Any = TuplesKt.to((int)(tilePos shr 32) shr 4, (int)tilePos shr 4)
            val `value$iv`: Any = byTile.get(`key$iv`)
            val var10000: Any
            if (`value$iv` == null) {
               val var23: Any = LinkedHashMap()
               byTile.put(`key$iv`, var23)
               var10000 = var23
            } else {
               var10000 = `value$iv`
            }

            (var10000 as java.util.Map).put(tilePos, existing)
         }

         pendingDiskChunks.clear()

         for (var18 in byTile.entrySet()) {
            val var19: Pair = var18.getKey() as Pair
            val chunks: java.util.Map = var18.getValue() as java.util.Map

            try {
               val var20: java.util.Map = MapsKt.toMutableMap(
                  this.readTileFile((var19.getFirst() as java.lang.Number).intValue(), (var19.getSecond() as java.lang.Number).intValue())
               )
               var20.putAll(chunks)
               this.writeTileFile((var19.getFirst() as java.lang.Number).intValue(), (var19.getSecond() as java.lang.Number).intValue(), var20)
            } catch (var16: Exception) {
            }
         }
      }
   }

   public fun flushPendingDiskWritesIfNeeded() {
      if (!pendingDiskChunks.isEmpty()) {
         val now: Long = System.currentTimeMillis()
         if (now - lastDiskFlush >= 25000L) {
            lastDiskFlush = now
            this.flushPendingDiskWrites()
         }
      }
   }

   private fun loadChunkFromDisk(cx: Int, cz: Int): com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos? {
      val key: Long = this.chunkPosKey(cx, cz)
      val raw: ByteArray = preloadedChunkData.remove(key)
      if (raw != null) {
         return this.applyChunkData(cx, cz, raw)
      } else {
         var var10000: ByteArray = this.readTileFile(cx shr 4, cz shr 4).get(key)
         label21@
         if (var10000 == null) {
            return null
         } else {
            var10000 = this.decompressChunkData(var10000)
            return if (var10000 == null) null else this.applyChunkData(cx, cz, var10000)
         }
      }
   }

   private fun applyChunkData(cx: Int, cz: Int, raw: ByteArray): com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos {
      val minBlockX: Int = cx * 16
      val minBlockZ: Int = cz * 16
      val imgTileRX: Int = minBlockX shr 8
      val imgTileRZ: Int = minBlockZ shr 8
      val tileX: Int = minBlockX and 255
      val tileZ: Int = minBlockZ and 255
      val tile: NativeImage = this.getOrCreateTile(imgTileRX, imgTileRZ)
      val buf: ByteBuffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
      val heights: ShortArray = ShortArray(256)

      repeat(15) { tilePos ->
         repeat(15) { newCount ->
            val expected: Int = buf.getInt()
            if (expected != 0) {
               tile.setPixelRGBA(tileX + newCount, tileZ + tilePos, expected)
            }
         }
      }

      if (raw.length >= 1536) {
         repeat(15) { var17 ->
            repeat(15) { var19 ->
               heights[var17 * 16 + var19] = buf.getShort()
            }
         }

         chunkHeights.put(this.chunkPosKey(cx, cz), heights)
      }

      val var18: TacticalMapCache.RegionPos = TacticalMapCache.RegionPos(imgTileRX, imgTileRZ)
      val var20: Int = tileLoadedChunks.getOrDefault(var18, 0).intValue() + 1
      tileLoadedChunks.put(var18, var20)
      val var10000: Any = tileExpectedChunks.getOrDefault(var18, Integer.MAX_VALUE)
      if (var20 == 1 || var20 >= (var10000 as java.lang.Number).intValue()) {
         dirtyTiles.add(var18)
      }

      drawnChunks.add(this.chunkPosKey(cx, cz))
      return var18
   }

   private fun invalidateLodTilesBatch(affectedTiles: Set<com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos>) {
      for (tile in affectedTiles) {
         this.invalidateLodTilesForBaseTile(tile.rx, tile.rz)
      }
   }

   private fun loadAllChunks() {
      val var10000: File = this.getCacheDir()
      if (var10000 != null) {
         val var19: Array<File> = var10000.listFiles()
         if (var19 != null) {
            for (file in var19) {
               if (file.isFile()) {
                  val var20: java.lang.String = file.getName()
                  if (StringsKt.endsWith$default(var20, ".bin", false, 2, null)) {
                     val parts: java.util.List = StringsKt.split$default(FilesKt.getNameWithoutExtension(file), arrayOf("_"), false, 0, 6, null)
                     if (parts.size() == 2) {
                        try {
                           val var18: Int = Integer.parseInt(parts.get(0) as java.lang.String)
                           val tileRZ: Int = Integer.parseInt(parts.get(1) as java.lang.String)
                           val chunks: java.util.Map = this.readTileFile(var18, tileRZ)
                           tileExpectedChunks.put(TacticalMapCache.RegionPos(var18, tileRZ), chunks.size())

                           for (var11 in chunks.entrySet()) {
                              val key: Long = (var11.getKey() as java.lang.Number).longValue()
                              val var22: ByteArray = this.decompressChunkData(var11.getValue() as ByteArray)
                              if (var22 != null) {
                                 preloadedChunkData.put(key, var22)
                                 pendingChunkQueue.add(key)
                              }
                           }
                        } catch (var17: Exception) {
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private fun decompressChunkData(compressed: ByteArray): ByteArray? {
      var inflater: ByteArray
      try {
         val var6: Inflater = Inflater()
         var6.setInput(compressed)
         val var3: ByteArray = ByteArray(1536)
         val size: Int = var6.inflate(var3)
         var6.end()
         val var10000: ByteArray
         if (size == 1024) {
            var10000 = Arrays.copyOf(var3, size)
         } else {
            var10000 = if (size >= 1536) var3 else null
         }

         inflater = var10000
      } catch (var5: Exception) {
         inflater = null
      }

      return inflater
   }

   public fun processPendingChunks(px: Double, pz: Double, maxCount: Int) {
      if (!pendingChunkQueue.isEmpty()) {
         val queueSize: Int = pendingChunkQueue.size()
         val adaptiveMax: Int = if (queueSize > 2000) maxCount * 4 else (if (queueSize > 500) maxCount * 2 else maxCount)
         val pcx: Int = (int)(px / 16)
         val pcz: Int = (int)(pz / 16)
         val nearest: PriorityQueue = PriorityQueue(adaptiveMax, TacticalMapCache$processPendingChunks$$inlined$compareByDescending$1())
         val affectedTiles: java.util.Iterator = pendingChunkQueue.iterator()

         while (affectedTiles.hasNext()) {
            val key: Long = (affectedTiles.next() as java.lang.Number).longValue()
            nearest.offer(TuplesKt.to(key, (long)((int)(key shr 32) - pcx) * (long)((int)(key shr 32) - pcx) + (long)((int)key - pcz) * (long)((int)key - pcz)))
            if (nearest.size() > adaptiveMax) {
               nearest.poll()
            }
         }

         val var23: java.util.Set = LinkedHashSet()
         val var24: java.util.Iterator = CollectionsKt.sortedWith(nearest, TacticalMapCache$processPendingChunks$$inlined$sortedBy$1()).iterator()

         while (var24.hasNext()) {
            val var26: Long = ((var24.next() as Pair).component1() as java.lang.Number).longValue()
            pendingChunkQueue.remove(var26)
            val var27: Int = (int)(var26 shr 32)
            val var28: Int = (int)var26

            try {
               val var10000: TacticalMapCache.RegionPos = this.loadChunkFromDisk(var27, var28)
               if (var10000 != null) {
                  var23.add(var10000)
               }
            } catch (var22: Exception) {
            }
         }

         this.invalidateLodTilesBatch(var23)
      }
   }

   private fun createLodTile(factor: Int, lodRX: Int, lodRZ: Int): NativeImage {
      val sample: NativeImage = NativeImage(128, 128, true)
      val subStep: Int = 256 / factor
      val sampleStep: Int = 2

      repeat(127) { full ->
         val scale: Int = lodRZ * factor + full * sampleStep / subStep
         val py: Int = full * sampleStep % subStep * factor + factor / 2

         repeat(127) { srcY ->
            val px: Int = lodRX * factor + srcY * sampleStep / subStep
            val srcX: Int = srcY * sampleStep % subStep * factor + factor / 2
            val var10000: NativeImage = tileImages.get(TacticalMapCache.RegionPos(px, scale))
            if (var10000 != null) {
               val pixel: Int = var10000.getPixelRGBA(srcX, py)
               if (pixel != 0) {
                  sample.setPixelRGBA(srcY, full, pixel)
               }
            }
         }
      }

      val var15: NativeImage = NativeImage(256, 256, true)
      val var16: Int = 2

      repeat(255) { var17 ->
         val var18: Int = var17 / var16

         repeat(255) { var19 ->
            var15.setPixelRGBA(var19, var17, sample.getPixelRGBA(var19 / var16, var18))
         }
      }

      return var15
   }

   public fun getLodTileTexture(factor: Int, lodRX: Int, lodRZ: Int): ResourceLocation {
      val key: TacticalMapCache.LodTileKey = TacticalMapCache.LodTileKey(factor, lodRX, lodRZ)
      val loc: ResourceLocation = Mod.Companion.loc("map_lod_$factor_$lodRX_$lodRZ")
      if (lodTileTextures.get(key) != null) {
         return loc
      } else {
         val texture: Any = lodTileImages.computeIfAbsent(key, { p0: Any ->
            `$tmp0`(p0) as NativeImage
         })

         try {
            mc.getTextureManager().release(loc)
         } catch (var10: Exception) {
         }

         val var11: DynamicTexture = DynamicTexture(texture as NativeImage)
         mc.getTextureManager().register(loc, var11 as AbstractTexture)
         lodTileTextures.put(key, var11)
         return loc
      }
   }

   public fun getVisibleLodTiles(centerBlockX: Int, centerBlockZ: Int, blockRadius: Int, factor: Int): List<
         com.atsuishio.superbwarfare.client.map.TacticalMapCache.LodTileKey
      > {
      val lodSize: Int = 256 * factor
      val halfSize: Int = 256 * factor / 2
      val minRX: Int = Math.floorDiv(centerBlockX - blockRadius - 256 * factor / 2, 256 * factor)
      val maxRX: Int = Math.floorDiv(centerBlockX + blockRadius + 256 * factor / 2, lodSize)
      val minRZ: Int = Math.floorDiv(centerBlockZ - blockRadius - halfSize, lodSize)
      val maxRZ: Int = Math.floorDiv(centerBlockZ + blockRadius + halfSize, lodSize)
      val `$this$sortedBy$iv`: java.util.List = CollectionsKt.createListBuilder()
      val `$i$f$sortedBy`: java.util.List = `$this$sortedBy$iv`
      var rx: Int = minRX
      if (minRX <= maxRX) {
         while (true) {
            var rz: Int = minRZ
            if (minRZ <= maxRZ) {
               while (true) {
                  `$i$f$sortedBy`.add(TacticalMapCache.LodTileKey(factor, rx, rz))
                  if (rz == maxRZ) {
                     break
                  }

                  rz++
               }
            }

            if (rx == maxRX) {
               break
            }

            rx++
         }
      }

      return CollectionsKt.sortedWith(
         CollectionsKt.build(`$this$sortedBy$iv`), TacticalMapCache$getVisibleLodTiles$$inlined$sortedBy$1(lodSize, halfSize, centerBlockX, centerBlockZ)
      )
   }

   private fun invalidateLodTilesForBaseTile(rx: Int, rz: Int) {
      lodDirtyBaseTiles.add(TacticalMapCache.RegionPos(rx, rz))
   }

   public fun processDirtyLodTiles() {
      if (!lodDirtyBaseTiles.isEmpty()) {
         val snapshot: java.util.List = CollectionsKt.toList(lodDirtyBaseTiles)
         lodDirtyBaseTiles.clear()

         for (pos in snapshot) {
            // $VF: Unable to resugar Kotlin loop from Java for loop
            var var12: Int = 2
            while (true) {
               if (var12 <= 64) break
               val lodRX: Int = Math.floorDiv(pos.rx, var12)
               val lodRZ: Int = Math.floorDiv(pos.rz, var12)
               val key: TacticalMapCache.LodTileKey = TacticalMapCache.LodTileKey(var12, lodRX, lodRZ)
               lodTileImages.remove(key)
               if (lodTileTextures.remove(key) != null) {
                  try {
                     mc.getTextureManager().release(Mod.Companion.loc("map_lod_$var12_$lodRX_$lodRZ"))
                  } catch (var11: Exception) {
                  }
               }

               var12 <<= 1
            }
         }
      }
   }

   private fun getOrCreateTile(rx: Int, rz: Int): NativeImage {
      val var10000: Any = tileImages.computeIfAbsent(TacticalMapCache.RegionPos(rx, rz), { p0: Any ->
         `$tmp0`(p0) as NativeImage
      })
      return var10000 as NativeImage
   }

   public fun getTileTexture(rx: Int, rz: Int): ResourceLocation? {
      if (!tileImages.containsKey(TacticalMapCache.RegionPos(rx, rz))) {
         return null
      } else {
         tileTextures.computeIfAbsent(TacticalMapCache.RegionPos(rx, rz), { p0: Any ->
            `$tmp0`(p0) as DynamicTexture
         })
         return Mod.Companion.loc("map_tile_$rx_$rz")
      }
   }

   public fun uploadDirtyTextures() {
      this.processDirtyLodTiles()

      for (pos in CollectionsKt.toList(dirtyTiles)) {
         val var10000: DynamicTexture = tileTextures.get(pos)
         if (var10000 != null) {
            var10000.upload()
         }
      }

      dirtyTiles.clear()
   }

   public fun getVisibleTiles(centerBlockX: Int, centerBlockZ: Int, blockRadius: Int): List<com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos> {
      val minRX: Int = centerBlockX - blockRadius shr 8
      val maxRX: Int = centerBlockX + blockRadius shr 8
      val minRZ: Int = centerBlockZ - blockRadius shr 8
      val maxRZ: Int = centerBlockZ + blockRadius shr 8
      val `$this$sortedBy$iv`: java.util.List = CollectionsKt.createListBuilder()
      val `$i$f$sortedBy`: java.util.List = `$this$sortedBy$iv`
      var rx: Int = minRX
      if (minRX <= maxRX) {
         while (true) {
            var rz: Int = minRZ
            if (minRZ <= maxRZ) {
               while (true) {
                  `$i$f$sortedBy`.add(TacticalMapCache.RegionPos(rx, rz))
                  if (rz == maxRZ) {
                     break
                  }

                  rz++
               }
            }

            if (rx == maxRX) {
               break
            }

            rx++
         }
      }

      return CollectionsKt.sortedWith(
         CollectionsKt.build(`$this$sortedBy$iv`), TacticalMapCache$getVisibleTiles$$inlined$sortedBy$1(centerBlockX, centerBlockZ)
      )
   }

   private fun chunkPosKey(cx: Int, cz: Int): Long {
      return (long)cx shl 32 or cz and 4294967295L
   }

   public fun getCachedHeight(worldX: Int, worldZ: Int): Short? {
      val var10000: ShortArray = chunkHeights.get(this.chunkPosKey(worldX shr 4, worldZ shr 4))
      return if (var10000 == null) null else var10000[(worldZ and 15) * 16 + (worldX and 15)]
   }

   public data class LodTileKey(factor: Int, rx: Int, rz: Int) {
      public final val factor: Int
      public final val rx: Int
      public final val rz: Int

      init {
         this.factor = factor
         this.rx = rx
         this.rz = rz
      }

      public operator fun component1(): Int {
         return this.factor
      }

      public operator fun component2(): Int {
         return this.rx
      }

      public operator fun component3(): Int {
         return this.rz
      }

      public fun copy(factor: Int = this.factor, rx: Int = this.rx, rz: Int = this.rz): com.atsuishio.superbwarfare.client.map.TacticalMapCache.LodTileKey {
         return TacticalMapCache.LodTileKey(factor, rx, rz)
      }

      public override fun toString(): String {
         return "LodTileKey(factor=${this.factor}, rx=${this.rx}, rz=${this.rz})"
      }

      public override fun hashCode(): Int {
         return (Integer.hashCode(this.factor) * 31 + Integer.hashCode(this.rx)) * 31 + Integer.hashCode(this.rz)
      }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is TacticalMapCache.LodTileKey
               && this.factor == (other as TacticalMapCache.LodTileKey).factor
               && this.rx == (other as TacticalMapCache.LodTileKey).rx
               && this.rz == (other as TacticalMapCache.LodTileKey).rz
            }
      }
   }

   public data class RegionPos(rx: Int, rz: Int) {
      public final val rx: Int
      public final val rz: Int

      init {
         this.rx = rx
         this.rz = rz
      }

      public operator fun component1(): Int {
         return this.rx
      }

      public operator fun component2(): Int {
         return this.rz
      }

      public fun copy(rx: Int = this.rx, rz: Int = this.rz): com.atsuishio.superbwarfare.client.map.TacticalMapCache.RegionPos {
         return TacticalMapCache.RegionPos(rx, rz)
      }

      public override fun toString(): String {
         return "RegionPos(rx=${this.rx}, rz=${this.rz})"
      }

      public override fun hashCode(): Int {
         return Integer.hashCode(this.rx) * 31 + Integer.hashCode(this.rz)
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is TacticalMapCache.RegionPos
               && this.rx == (other as TacticalMapCache.RegionPos).rx
               && this.rz == (other as TacticalMapCache.RegionPos).rz
            }
      }
   }
}

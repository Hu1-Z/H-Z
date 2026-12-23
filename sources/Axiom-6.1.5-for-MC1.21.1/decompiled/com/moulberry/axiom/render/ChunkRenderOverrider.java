package com.moulberry.axiom.render;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.StaticValues;
import com.moulberry.axiom.collections.Position2ObjectMap;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.core_rendering.AxiomBufferUsage;
import com.moulberry.axiom.core_rendering.AxiomDraw;
import com.moulberry.axiom.core_rendering.AxiomDrawBuffer;
import com.moulberry.axiom.core_rendering.AxiomRenderPipeline;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.utils.IrisApiWrapper;
import com.moulberry.axiom.utils.NamedDaemonThreadFactory;
import com.moulberry.axiom.utils.NvidiumApiWrapper;
import com.moulberry.axiom.utils.RenderHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.fabric.api.blockview.v2.FabricBlockView;
import net.fabricmc.fabric.api.rendering.data.v1.RenderAttachedBlockView;
import net.minecraft.class_1059;
import net.minecraft.class_1920;
import net.minecraft.class_1921;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_276;
import net.minecraft.class_2791;
import net.minecraft.class_2806;
import net.minecraft.class_2841;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3568;
import net.minecraft.class_3610;
import net.minecraft.class_4076;
import net.minecraft.class_638;
import net.minecraft.class_6539;
import net.minecraft.class_750;
import net.minecraft.class_8251;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class ChunkRenderOverrider {
   private static final Position2ObjectMap<class_2680> blocksOverride = new Position2ObjectMap<>(k -> new class_2680[4096]);
   private static final AtomicBoolean stopBuilding = new AtomicBoolean(false);
   private static final ExecutorService executor = Executors.newSingleThreadExecutor(new NamedDaemonThreadFactory("AxiomChunkRenderOverrider"));
   private static final Lock lock = new ReentrantLock();
   private static String lockedBy = null;
   private static ChunkRenderOverrider.BooleanCutoutMode pendingBooleanCutoutMode = null;
   private static boolean pendingClear;
   private static final class_750 chunkBufferBuilderPack = new class_750();
   private static final Long2ObjectMap<ChunkRenderOverrider.RenderedChunkData> chunkData = new Long2ObjectOpenHashMap();
   private static LongSet dirtyChunks = new LongOpenHashSet();
   private static Future<ChunkRenderOverrider.CompileData> compileFuture = null;
   private static final EnumSet<ChunkRenderOverrider.AxiomChunkOverrideLayer> globalHasBlocks = EnumSet.noneOf(
      ChunkRenderOverrider.AxiomChunkOverrideLayer.class
   );
   private static int lastPackReloadIndex = StaticValues.staticPackReloadIndex;
   private static long lastSortMillis;
   private static float lastSortX;
   private static float lastSortY;
   private static float lastSortZ;
   private static int lastSortChunkX;
   private static int lastSortChunkY;
   private static int lastSortChunkZ;
   private static boolean overridenChunksChanged = false;
   private static boolean overridenChunksChangedLast = false;
   private static boolean disabled = false;
   private static final List<ChunkRenderOverrider.RenderedChunkData> sortedChunkData = new ArrayList<>();

   private static class_2680[] loadBlocks(long k) {
      class_2680[] array = new class_2680[4096];
      if (class_310.method_1551().field_1687 != null) {
         class_2338 pos = class_2338.method_10092(k);
         class_2791 chunk = class_310.method_1551().field_1687.method_8402(pos.method_10263(), pos.method_10260(), class_2806.field_12803, false);
         if (chunk != null) {
            int sectionIndex = chunk.method_31603(pos.method_10264());
            class_2841<class_2680> states = chunk.method_38259(sectionIndex).method_12265();
            int index = 0;

            for (int z = 0; z < 16; z++) {
               for (int y = 0; y < 16; y++) {
                  for (int x = 0; x < 16; x++) {
                     array[index++] = (class_2680)states.method_12321(x, y, z);
                  }
               }
            }

            return array;
         }
      }

      Arrays.fill(array, class_2246.field_10124.method_9564());
      return array;
   }

   public static void acquire(String identifier) {
      if (lockedBy == null && lock.tryLock()) {
         lockedBy = identifier;
      } else {
         throw new Error(
            "ChunkRenderOverrider: '"
               + identifier
               + "' tried to acquire() when it shouldn't have OR '"
               + lockedBy
               + "' forgot to call release()... naughty naughty"
         );
      }
   }

   public static void release(String identifier) {
      if (!identifier.equals(lockedBy)) {
         throw new Error("ChunkRenderOverrider: '" + identifier + "' tried to release() even though '" + lockedBy + "' owns it");
      }

      lockedBy = null;
      clear();
      lock.unlock();
   }

   public static void invalidateChunkSection(int x, int y, int z) {
      if (!chunkData.isEmpty()) {
         long key = class_2338.method_10064(x, y, z);
         if (chunkData.containsKey(key)) {
            dirtyChunks.add(key);
         }
      }
   }

   public static void clear() {
      if (compileFuture != null) {
         stopBuilding.set(true);
      }

      blocksOverride.clear();
      dirtyChunks.clear();
      pendingBooleanCutoutMode = null;
      pendingClear = true;
      overridenChunksChanged = true;
   }

   private static void unhideAllNvidium() {
      LongIterator longIterator = chunkData.keySet().longIterator();

      while (longIterator.hasNext()) {
         long pos = longIterator.nextLong();
         NvidiumApiWrapper.showSection(class_2338.method_10061(pos), class_2338.method_10071(pos), class_2338.method_10083(pos));
      }
   }

   public static boolean isOverridingSection(int sx, int sy, int sz) {
      return !disabled && chunkData.containsKey(class_2338.method_10064(sx, sy, sz));
   }

   public static boolean hasOverridenChunksChanged() {
      return overridenChunksChanged || overridenChunksChangedLast;
   }

   public static void afterRenderLevel() {
      overridenChunksChangedLast = overridenChunksChanged;
      overridenChunksChanged = false;
   }

   public static boolean willRender() {
      if (!Axiom.configuration.internal.disableChunkRenderOverrider && !IrisApiWrapper.isUsingShaders()) {
         disabled = false;
         return !sortedChunkData.isEmpty();
      } else {
         disabled = true;
         return false;
      }
   }

   public static void render(
      ChunkRenderOverrider.AxiomChunkOverrideLayer layer, class_276 target, Matrix4f modelViewMatrix, double cameraX, double cameraY, double cameraZ
   ) {
      if (!Axiom.configuration.internal.disableChunkRenderOverrider && !IrisApiWrapper.isUsingShaders()) {
         disabled = false;
         if (!sortedChunkData.isEmpty()) {
            if (globalHasBlocks.contains(layer)) {
               AxiomRenderPipeline pipeline = switch (layer) {
                  case SOLID -> AxiomRenderPipelines.TERRAIN_SOLID_PIPELINE;
                  case CUTOUT_MIPPED -> AxiomRenderPipelines.TERRAIN_CUTOUT_MIPPED_PIPELINE;
                  case TRIPWIRE -> AxiomRenderPipelines.TERRAIN_TRIPWIRE_PIPELINE;
                  case CUTOUT -> AxiomRenderPipelines.TERRAIN_CUTOUT_PIPELINE;
                  case TRANSLUCENT -> AxiomRenderPipelines.TERRAIN_TRANSLUCENT_PIPELINE;
               };
               List<AxiomDraw> axiomDraws = new ArrayList<>(sortedChunkData.size());
               if (layer.needsSorting) {
                  for (int i = sortedChunkData.size() - 1; i >= 0; i--) {
                     ChunkRenderOverrider.RenderedChunkData chunkDatum = sortedChunkData.get(i);
                     AxiomDrawBuffer buffer = chunkDatum.buffers.get(layer);
                     if (buffer != null) {
                        Vector3f modelOffset = new Vector3f(
                           (float)(chunkDatum.offsetX - cameraX), (float)(chunkDatum.offsetY - cameraY), (float)(chunkDatum.offsetZ - cameraZ)
                        );
                        axiomDraws.add(new AxiomDraw(buffer, null, modelOffset, new class_2338(chunkDatum.offsetX, chunkDatum.offsetY, chunkDatum.offsetZ)));
                     }
                  }
               } else {
                  for (ChunkRenderOverrider.RenderedChunkData chunkDatum : sortedChunkData) {
                     AxiomDrawBuffer buffer = chunkDatum.buffers.get(layer);
                     if (buffer != null) {
                        Vector3f modelOffset = new Vector3f(
                           (float)(chunkDatum.offsetX - cameraX), (float)(chunkDatum.offsetY - cameraY), (float)(chunkDatum.offsetZ - cameraZ)
                        );
                        axiomDraws.add(new AxiomDraw(buffer, null, modelOffset, new class_2338(chunkDatum.offsetX, chunkDatum.offsetY, chunkDatum.offsetZ)));
                     }
                  }
               }

               RenderHelper.pushModelViewMatrix(modelViewMatrix);
               AxiomRenderer.setMainTexture(class_1059.field_5275);
               AxiomRenderer.renderPipeline(pipeline, target, axiomDraws);
               RenderHelper.popModelViewStack();
            }
         }
      } else {
         disabled = true;
      }
   }

   public static void revertBlock(int x, int y, int z) {
      if (!Axiom.configuration.internal.disableChunkRenderOverrider) {
         class_638 level = class_310.method_1551().field_1687;
         if (level != null && y >= level.method_31607() && y <= level.method_31600() - 1) {
            int cx = x >> 4;
            int cy = y >> 4;
            int cz = z >> 4;
            blocksOverride.put(x, y, z, null);
            dirtyChunks.add(class_2338.method_10064(cx, cy, cz));
            int px = x + 1 >> 4;
            if (px != cx) {
               long pos = class_2338.method_10064(px, cy, cz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int mx = x - 1 >> 4;
            if (mx != cx) {
               long pos = class_2338.method_10064(mx, cy, cz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int py = y + 1 >> 4;
            if (py != cy && py <= level.method_31597() - 1) {
               long pos = class_2338.method_10064(cx, py, cz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int my = y - 1 >> 4;
            if (my != cy && my >= level.method_32891()) {
               long pos = class_2338.method_10064(cx, my, cz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int pz = z + 1 >> 4;
            if (pz != cz) {
               long pos = class_2338.method_10064(cx, cy, pz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int mz = z - 1 >> 4;
            if (mz != cz) {
               long pos = class_2338.method_10064(cx, cy, mz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }
         }
      }
   }

   public static void setBlock(int x, int y, int z, class_2680 block) {
      if (!Axiom.configuration.internal.disableChunkRenderOverrider) {
         class_638 level = class_310.method_1551().field_1687;
         if (level != null && y >= level.method_31607() && y <= level.method_31600() - 1) {
            int cx = x >> 4;
            int cy = y >> 4;
            int cz = z >> 4;
            blocksOverride.put(x, y, z, block);
            dirtyChunks.add(class_2338.method_10064(cx, cy, cz));
            int px = x + 1 >> 4;
            if (px != cx) {
               long pos = class_2338.method_10064(px, cy, cz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int mx = x - 1 >> 4;
            if (mx != cx) {
               long pos = class_2338.method_10064(mx, cy, cz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int py = y + 1 >> 4;
            if (py != cy && py <= level.method_31597() - 1) {
               long pos = class_2338.method_10064(cx, py, cz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int my = y - 1 >> 4;
            if (my != cy && my >= level.method_32891()) {
               long pos = class_2338.method_10064(cx, my, cz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int pz = z + 1 >> 4;
            if (pz != cz) {
               long pos = class_2338.method_10064(cx, cy, pz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }

            int mz = z - 1 >> 4;
            if (mz != cz) {
               long pos = class_2338.method_10064(cx, cy, mz);
               blocksOverride.getOrCreateChunk(pos);
               dirtyChunks.add(pos);
            }
         }
      }
   }

   public static void uploadDirty(double sortX, double sortY, double sortZ) {
      if (Axiom.configuration.internal.disableChunkRenderOverrider) {
         dirtyChunks.clear();
      } else {
         if (lastPackReloadIndex != StaticValues.staticPackReloadIndex) {
            lastPackReloadIndex = StaticValues.staticPackReloadIndex;
            dirtyChunks.addAll(chunkData.keySet());
         }

         if (compileFuture != null && compileFuture.isDone()) {
            ChunkRenderOverrider.CompileData asyncCompileChunkData;
            try {
               asyncCompileChunkData = compileFuture.get();
            } catch (Exception e) {
               throw new RuntimeException(e);
            }

            if (asyncCompileChunkData != null && !stopBuilding.get()) {
               boolean hasNvidium = NvidiumApiWrapper.isNvidiumAvailable();
               if (asyncCompileChunkData.clear()) {
                  if (hasNvidium) {
                     unhideAllNvidium();
                  }

                  overridenChunksChanged = overridenChunksChanged | !chunkData.isEmpty();
                  sortedChunkData.forEach(data -> data.buffers.forEach((type, buffer) -> buffer.close()));
                  sortedChunkData.clear();
                  chunkData.clear();
               }

               ChunkRenderOverrider.AxiomChunkOverrideLayer[] layers = ChunkRenderOverrider.AxiomChunkOverrideLayer.values();

               for (ChunkRenderOverrider.CompiledChunkData compiled : asyncCompileChunkData.compiledChunks()) {
                  long pos = class_2338.method_10064(compiled.offsetX >> 4, compiled.offsetY >> 4, compiled.offsetZ >> 4);
                  ChunkRenderOverrider.RenderedChunkData chunkDatum = (ChunkRenderOverrider.RenderedChunkData)chunkData.get(pos);
                  if (chunkDatum == null) {
                     chunkDatum = new ChunkRenderOverrider.RenderedChunkData(compiled.offsetX, compiled.offsetY, compiled.offsetZ);
                     chunkData.put(pos, chunkDatum);
                     overridenChunksChanged = true;
                     if (hasNvidium) {
                        NvidiumApiWrapper.hideSection(compiled.offsetX >> 4, compiled.offsetY >> 4, compiled.offsetZ >> 4);
                     }

                     float dx = lastSortChunkX * 16 - chunkDatum.offsetX;
                     float dy = lastSortChunkY * 16 - chunkDatum.offsetY;
                     float dz = lastSortChunkZ * 16 - chunkDatum.offsetZ;
                     chunkDatum.distanceSqToCamera = dx * dx + dy * dy + dz * dz;
                     int min = 0;
                     int max = sortedChunkData.size();

                     int pivot;
                     for (pivot = (min + max) / 2; min != max; pivot = (min + max) / 2) {
                        ChunkRenderOverrider.RenderedChunkData pivotElement = sortedChunkData.get(pivot);
                        if (chunkDatum.distanceSqToCamera < pivotElement.distanceSqToCamera) {
                           max = pivot;
                        } else {
                           min = pivot + 1;
                        }
                     }

                     sortedChunkData.add(pivot, chunkDatum);
                  }

                  assert chunkDatum.offsetX == compiled.offsetX;
                  assert chunkDatum.offsetY == compiled.offsetY;
                  assert chunkDatum.offsetZ == compiled.offsetZ;
                  chunkDatum.hasBlocks.clear();
                  chunkDatum.hasBlocks.addAll(compiled.buffers.keySet());
                  chunkDatum.sortState = compiled.sortState;

                  for (ChunkRenderOverrider.AxiomChunkOverrideLayer layer : layers) {
                     class_9801 meshData = compiled.buffers.get(layer);
                     if (meshData == null) {
                        AxiomDrawBuffer drawBuffer = chunkDatum.buffers.remove(layer);
                        if (drawBuffer != null) {
                           drawBuffer.close();
                        }
                     } else {
                        AxiomDrawBuffer buffer = chunkDatum.buffers.computeIfAbsent(layer, k -> new AxiomDrawBuffer(AxiomBufferUsage.STATIC_WRITE));
                        buffer.upload(meshData);
                     }
                  }

                  globalHasBlocks.addAll(chunkDatum.hasBlocks);
               }

               chunkBufferBuilderPack.method_22705();
            } else {
               chunkBufferBuilderPack.method_23501();
            }

            compileFuture = null;
            stopBuilding.set(false);
         }

         if (compileFuture == null) {
            if (!dirtyChunks.isEmpty()) {
               pendingBooleanCutoutMode = null;
            } else if (pendingBooleanCutoutMode != null) {
               blocksOverride.clear();
               class_2338 offset = pendingBooleanCutoutMode.offset();
               int offsetX = offset.method_10263();
               int offsetY = offset.method_10264();
               int offsetZ = offset.method_10260();
               pendingBooleanCutoutMode.positionSet()
                  .forEach((x, y, z) -> setBlock(x + offsetX, y + offsetY, z + offsetZ, class_2246.field_10124.method_9564()));
            }

            if (!dirtyChunks.isEmpty()) {
               class_1937 level = class_310.method_1551().field_1687;
               if (level == null) {
                  throw new IllegalStateException();
               }

               LongSet chunksToUpload = dirtyChunks;
               dirtyChunks = new LongOpenHashSet();
               boolean clear = pendingBooleanCutoutMode != null || pendingClear;
               Position2ObjectMap<class_2680> copied = new Position2ObjectMap<>(ChunkRenderOverrider::loadBlocks);
               LongSet chunksToUploadAndNeighbors = new LongOpenHashSet();
               LongIterator iter = chunksToUpload.iterator();

               while (iter.hasNext()) {
                  long l = iter.nextLong();
                  int cx = class_2338.method_10061(l);
                  int cy = class_2338.method_10071(l);
                  int cz = class_2338.method_10083(l);
                  chunksToUploadAndNeighbors.add(l);
                  int minY = cy > level.method_32891() ? -1 : 0;
                  int maxY = cy < level.method_31597() - 1 ? 1 : 0;

                  for (int oy = minY; oy <= maxY; oy++) {
                     for (int ox = -1; ox <= 1; ox++) {
                        for (int oz = -1; oz <= 1; oz++) {
                           chunksToUploadAndNeighbors.add(class_2338.method_10064(cx + ox, cy + oy, cz + oz));
                        }
                     }
                  }
               }

               copied.mergeAllFrom(blocksOverride, chunksToUploadAndNeighbors);
               class_1920 blockAndTintGetter = new ChunkRenderOverrider.MappedBlockAndTintGetter(copied, class_310.method_1551().field_1687);
               compileFuture = executor.submit(
                  () -> {
                     List<ChunkRenderOverrider.CompiledChunkData> list = new ArrayList<>(chunksToUpload.size());
                     class_2339 blockPos = new class_2339();
                     BlockTessellator blockTessellator = new BlockTessellator(true, false);
                     LongIterator var13x = chunksToUpload.iterator();

                     while (var13x.hasNext()) {
                        long pos = (Long)var13x.next();
                        if (stopBuilding.compareAndSet(true, false)) {
                           for (ChunkRenderOverrider.CompiledChunkData compiled : list) {
                              for (class_9801 meshData : compiled.buffers.values()) {
                                 meshData.close();
                              }
                           }

                           return null;
                        }

                        int offsetX = class_2338.method_10061(pos) * 16;
                        int offsetY = class_2338.method_10071(pos) * 16;
                        int offsetZ = class_2338.method_10083(pos) * 16;
                        ChunkRenderOverrider.CompiledChunkData compiled = new ChunkRenderOverrider.CompiledChunkData(offsetX, offsetY, offsetZ);
                        EnumMap<ChunkRenderOverrider.AxiomChunkOverrideLayer, class_287> bufferBuilderMap = new EnumMap<>(
                           ChunkRenderOverrider.AxiomChunkOverrideLayer.class
                        );
                        class_2680[] blocks = copied.getChunk(pos);
                        if (blocks != null) {
                           int index = 0;

                           for (int z = 0; z < 16; z++) {
                              for (int y = 0; y < 16; y++) {
                                 for (int x = 0; x < 16; x++) {
                                    class_2680 blockState = blocks[index++];
                                    blockPos.method_10103(offsetX + x, offsetY + y, offsetZ + z);
                                    blockTessellator.tessellateBlockAndLiquidOffsetMod16WithBuffers(
                                       layerxx -> {
                                          if (bufferBuilderMap.containsKey(layerxx)) {
                                             return bufferBuilderMap.get(layerxx);
                                          }

                                          class_9799 byteBufferBuilder = chunkBufferBuilderPack.method_3154(
                                             ChunkRenderOverrider.AxiomChunkOverrideLayer.toVanilla(layerxx)
                                          );
                                          class_287 bufferBuilderx = new class_287(byteBufferBuilder, class_5596.field_27382, class_290.field_1590);
                                          bufferBuilderMap.put(layerxx, bufferBuilderx);
                                          return bufferBuilderx;
                                       },
                                       blockPos,
                                       blockAndTintGetter,
                                       blockState
                                    );
                                 }
                              }
                           }

                           for (Entry<ChunkRenderOverrider.AxiomChunkOverrideLayer, class_287> entry : bufferBuilderMap.entrySet()) {
                              ChunkRenderOverrider.AxiomChunkOverrideLayer layerx = entry.getKey();
                              class_287 builder = entry.getValue();
                              if (layerx.needsSorting) {
                                 MeshDataHelper.MeshDataAndSortState meshDataAndSortState = MeshDataHelper.buildAndSort(
                                    builder,
                                    class_8251.method_49906(
                                       (float)(sortX - compiled.offsetX), (float)(sortY - compiled.offsetY), (float)(sortZ - compiled.offsetZ)
                                    )
                                 );
                                 if (meshDataAndSortState != null) {
                                    compiled.buffers.put(layerx, meshDataAndSortState.meshData());
                                    compiled.sortState = meshDataAndSortState.sortStateWrapper();
                                 }
                              } else {
                                 class_9801 meshData = builder.method_60794();
                                 if (meshData != null) {
                                    compiled.buffers.put(layerx, meshData);
                                 }
                              }
                           }

                           list.add(compiled);
                        }
                     }

                     return new ChunkRenderOverrider.CompileData(list, clear);
                  }
               );
            } else if (pendingClear) {
               compileFuture = executor.submit(() -> new ChunkRenderOverrider.CompileData(List.of(), true));
            }

            pendingBooleanCutoutMode = null;
            pendingClear = false;
         }

         boolean hasLayerWithSorting = false;

         for (ChunkRenderOverrider.AxiomChunkOverrideLayer layer : globalHasBlocks) {
            if (layer.needsSorting) {
               hasLayerWithSorting = true;
               break;
            }
         }

         if (hasLayerWithSorting) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastSortMillis >= 200L) {
               lastSortMillis = currentTime;
               double dX = sortX - lastSortX;
               double dY = sortY - lastSortY;
               double dZ = sortZ - lastSortZ;
               if (dX * dX + dY * dY + dZ * dZ > 1.0) {
                  lastSortX = (float)sortX;
                  lastSortY = (float)sortY;
                  lastSortZ = (float)sortZ;
                  int chunkX = class_4076.method_32204(sortX);
                  int chunkY = class_4076.method_32204(sortY);
                  int chunkZ = class_4076.method_32204(sortZ);
                  boolean resortChunkList = chunkX != lastSortChunkX || chunkY != lastSortChunkY || chunkZ != lastSortChunkZ;
                  VertexConsumerProvider provider = VertexConsumerProvider.shared();

                  for (ChunkRenderOverrider.RenderedChunkData chunkDatum : sortedChunkData) {
                     for (Entry<ChunkRenderOverrider.AxiomChunkOverrideLayer, AxiomDrawBuffer> entry : chunkDatum.buffers.entrySet()) {
                        if (entry.getKey().needsSorting) {
                           float relSortX = (float)(sortX - chunkDatum.offsetX);
                           float relSortY = (float)(sortY - chunkDatum.offsetY);
                           float relSortZ = (float)(sortZ - chunkDatum.offsetZ);
                           class_287 bufferBuilder = provider.begin(class_5596.field_27382, class_290.field_1590);
                           AxiomDrawBuffer vertexBuffer = entry.getValue();
                           if (vertexBuffer != null && chunkDatum.sortState != null) {
                              chunkDatum.sortState = MeshDataHelper.resort(
                                 bufferBuilder, chunkDatum.sortState, vertexBuffer, class_8251.method_49906(relSortX, relSortY, relSortZ)
                              );
                           }
                        }
                     }

                     if (resortChunkList) {
                        float dx = chunkX * 16 - chunkDatum.offsetX;
                        float dy = chunkY * 16 - chunkDatum.offsetY;
                        float dz = chunkZ * 16 - chunkDatum.offsetZ;
                        chunkDatum.distanceSqToCamera = dx * dx + dy * dy + dz * dz;
                     }
                  }

                  if (resortChunkList) {
                     lastSortChunkX = chunkX;
                     lastSortChunkY = chunkY;
                     lastSortChunkZ = chunkZ;
                     sortedChunkData.sort(Comparator.comparingDouble(c -> -c.distanceSqToCamera));
                  }
               }
            }
         }
      }
   }

   public static void cutoutBoolean(PositionSet set, class_2338 offset) {
      if (!Axiom.configuration.internal.disableChunkRenderOverrider) {
         if (!set.isEmpty()) {
            pendingBooleanCutoutMode = new ChunkRenderOverrider.BooleanCutoutMode(set, offset);
         }
      }
   }

   public enum AxiomChunkOverrideLayer {
      SOLID(false, false),
      CUTOUT_MIPPED(false, false),
      TRIPWIRE(false, false),
      CUTOUT(false, false),
      TRANSLUCENT(true, true);

      public final boolean needsSorting;
      public final boolean isTranslucent;

      AxiomChunkOverrideLayer(boolean needsSorting, boolean isTranslucent) {
         this.needsSorting = needsSorting;
         this.isTranslucent = isTranslucent;
      }

      public static ChunkRenderOverrider.AxiomChunkOverrideLayer fromVanilla(class_1921 layer) {
         if (layer == class_1921.method_23577()) {
            return SOLID;
         } else if (layer == class_1921.method_23579()) {
            return CUTOUT_MIPPED;
         } else if (layer == class_1921.method_23581()) {
            return CUTOUT;
         } else {
            return layer == class_1921.method_29997() ? TRIPWIRE : TRANSLUCENT;
         }
      }

      public static class_1921 toVanilla(ChunkRenderOverrider.AxiomChunkOverrideLayer layer) {
         return switch (layer) {
            case SOLID -> class_1921.method_23577();
            case CUTOUT_MIPPED -> class_1921.method_23579();
            case TRIPWIRE -> class_1921.method_29997();
            case CUTOUT -> class_1921.method_23581();
            case TRANSLUCENT -> class_1921.method_23583();
         };
      }
   }

   private record BooleanCutoutMode(PositionSet positionSet, class_2338 offset) {
   }

   private record CompileData(List<ChunkRenderOverrider.CompiledChunkData> compiledChunks, boolean clear) {
   }

   private static final class CompiledChunkData {
      EnumMap<ChunkRenderOverrider.AxiomChunkOverrideLayer, class_9801> buffers = new EnumMap<>(ChunkRenderOverrider.AxiomChunkOverrideLayer.class);
      SortStateWrapper sortState = null;
      int offsetX;
      int offsetY;
      int offsetZ;

      public CompiledChunkData(int offsetX, int offsetY, int offsetZ) {
         this.offsetX = offsetX;
         this.offsetY = offsetY;
         this.offsetZ = offsetZ;
      }
   }

   private static final class MappedBlockAndTintGetter implements FabricBlockView, class_1920, RenderAttachedBlockView {
      private final Position2ObjectMap<class_2680> map;
      private final class_1920 level;

      private MappedBlockAndTintGetter(Position2ObjectMap<class_2680> map, class_1920 level) {
         this.map = map;
         this.level = level;
      }

      public float method_24852(class_2350 direction, boolean hasShade) {
         return this.level.method_24852(direction, hasShade);
      }

      @NotNull
      public class_3568 method_22336() {
         throw new UnsupportedOperationException();
      }

      public int method_8314(@NotNull class_1944 lightLayer, @NotNull class_2338 blockPos) {
         return lightLayer == class_1944.field_9282 ? 0 : 15;
      }

      public int method_22335(@NotNull class_2338 blockPos, int i) {
         return 15;
      }

      public int method_23752(@NotNull class_2338 blockPos, @NotNull class_6539 colorResolver) {
         return this.level.method_23752(blockPos, colorResolver);
      }

      @Nullable
      public class_2586 method_8321(@NotNull class_2338 blockPos) {
         return null;
      }

      @NotNull
      public class_2680 method_8320(class_2338 blockPos) {
         class_2680 mapped = this.map.get(blockPos.method_10263(), blockPos.method_10264(), blockPos.method_10260());
         return Objects.requireNonNullElse(mapped, class_2246.field_10124.method_9564());
      }

      @NotNull
      public class_3610 method_8316(@NotNull class_2338 blockPos) {
         return this.method_8320(blockPos).method_26227();
      }

      public int method_31605() {
         return this.level.method_31605();
      }

      public int method_31607() {
         return this.level.method_31607();
      }
   }

   private static final class RenderedChunkData {
      EnumMap<ChunkRenderOverrider.AxiomChunkOverrideLayer, AxiomDrawBuffer> buffers = new EnumMap<>(ChunkRenderOverrider.AxiomChunkOverrideLayer.class);
      EnumSet<ChunkRenderOverrider.AxiomChunkOverrideLayer> hasBlocks = EnumSet.noneOf(ChunkRenderOverrider.AxiomChunkOverrideLayer.class);
      SortStateWrapper sortState = null;
      int offsetX;
      int offsetY;
      int offsetZ;
      float distanceSqToCamera;

      public RenderedChunkData(int offsetX, int offsetY, int offsetZ) {
         this.offsetX = offsetX;
         this.offsetY = offsetY;
         this.offsetZ = offsetZ;
      }
   }
}

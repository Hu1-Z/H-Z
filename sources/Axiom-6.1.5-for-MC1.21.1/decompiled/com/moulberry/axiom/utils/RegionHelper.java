package com.moulberry.axiom.utils;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ServerConfig;
import com.moulberry.axiom.collections.Position2ObjectMap;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.ClientBlockEntitySerializer;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.moulberry.axiom.world_modification.HistoryEntry;
import com.moulberry.axiom.world_modification.undo.AdditionalUndoOperation;
import it.unimi.dsi.fastutil.longs.Long2LongFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2818.class_2819;

public class RegionHelper {
   public static void pushBlockRegionChange(ChunkedBlockRegion blockRegion, String historyDescription) {
      pushBlockRegionChange(blockRegion, historyDescription, 0);
   }

   public static void pushBlockRegionChange(ChunkedBlockRegion blockRegion, String historyDescription, int modifiers) {
      pushBlockRegionChange(blockRegion, null, historyDescription, modifiers);
   }

   public static void pushBlockRegionChange(
      ChunkedBlockRegion blockRegion, Long2ObjectMap<CompressedBlockEntity> blockEntities, String historyDescription, int modifiers
   ) {
      pushBlockRegionChange(blockRegion, blockEntities, historyDescription, modifiers, null);
   }

   public static void pushBlockRegionChange(
      ChunkedBlockRegion blockRegion,
      Long2ObjectMap<CompressedBlockEntity> blockEntities,
      String historyDescription,
      int modifiers,
      AdditionalUndoOperation additionalUndoOperation
   ) {
      if (!blockRegion.isEmpty()) {
         class_638 world = class_310.method_1551().field_1687;
         if (world != null) {
            class_2338 center = blockRegion.getCenter();
            LongSet needNbt = new LongOpenHashSet();
            LongSet needChunks = new LongOpenHashSet();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            class_2339 mutable = new class_2339();
            BlockBuffer forwards = new BlockBuffer();
            BlockBuffer backwards = new BlockBuffer();
            boolean keepExisting = (modifiers & HistoryEntry.MODIFIER_KEEP_EXISTING) != 0;
            if (keepExisting) {
               modifiers &= ~HistoryEntry.MODIFIER_KEEP_EXISTING;
            }

            int modifiersFinal = modifiers;
            Long2ObjectMap<class_2841<class_2680>> containers = new Long2ObjectOpenHashMap();
            LongIterator longIterator = blockRegion.chunkKeySet().longIterator();

            while (longIterator.hasNext()) {
               long pos = longIterator.nextLong();
               int cx = class_2338.method_10061(pos);
               int cy = class_2338.method_10071(pos);
               int cz = class_2338.method_10083(pos);
               int sectionIndex = world.method_31603(cy);
               if (sectionIndex >= 0 && sectionIndex < world.method_32890()) {
                  class_2818 chunk = (class_2818)world.method_8402(cx, cz, class_2806.field_12803, false);
                  if (chunk == null) {
                     needChunks.add(pos);
                  } else {
                     class_2826 section = chunk.method_38259(sectionIndex);
                     containers.put(pos, section.method_12265());
                  }
               }
            }

            ServerConfig serverConfig = AxiomClient.serverConfig;
            containers.forEach((cpos, container) -> {
               int cx = class_2338.method_10061(cpos);
               int cy = class_2338.method_10071(cpos);
               int czx = class_2338.method_10083(cpos);
               class_2680[] blocks = blockRegion.getChunk(cx, cy, czx);
               if (blocks != null) {
                  class_2841<class_2680> forwardsContainer = forwards.getOrCreateSection(cpos);
                  class_2841<class_2680> backwardsContainer = backwards.getOrCreateSection(cpos);
                  int index = 0;

                  for (int zx = 0; zx < 16; zx++) {
                     for (int yx = 0; yx < 16; yx++) {
                        for (int xx = 0; xx < 16; xx++) {
                           class_2680 pasteState = blocks[index++];
                           if (pasteState != null) {
                              class_2680 existingState = (class_2680)container.method_12321(xx, yx, zx);
                              if (!keepExisting || existingState.method_26215()) {
                                 int toX = xx + cx * 16;
                                 int toY = yx + cy * 16;
                                 int toZ = zx + czx * 16;
                                 forwardsContainer.method_16678(xx, yx, zx, pasteState);
                                 backwardsContainer.method_16678(xx, yx, zx, existingState);
                                 if (serverConfig.blocksWithCustomData().contains(existingState.method_26204())) {
                                    needNbt.add(class_2338.method_10064(toX, toY, toZ));
                                 } else if (existingState.method_31709()) {
                                    class_2586 blockEntity = world.method_8321(mutable.method_10103(toX, toY, toZ));
                                    if (blockEntity != null) {
                                       class_2487 nbt = ClientBlockEntitySerializer.serialize(blockEntity, world.method_30349());
                                       if (nbt != null) {
                                          if (!nbt.method_33133()) {
                                             CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.compress(nbt, baos);
                                             backwards.putBlockEntity(toX, toY, toZ, compressedBlockEntity);
                                          }
                                       } else {
                                          needNbt.add(mutable.method_10063());
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            });
            if (needNbt.isEmpty() && needChunks.isEmpty()) {
               if (blockEntities != null) {
                  ObjectIterator var26 = blockEntities.long2ObjectEntrySet().iterator();

                  while (var26.hasNext()) {
                     Entry<CompressedBlockEntity> entry = (Entry<CompressedBlockEntity>)var26.next();
                     long pos = entry.getLongKey();
                     int x = class_2338.method_10061(pos);
                     int y = class_2338.method_10071(pos);
                     int z = class_2338.method_10083(pos);
                     if (forwards.get(x, y, z) != BlockBuffer.EMPTY_STATE) {
                        forwards.putBlockEntity(x, y, z, (CompressedBlockEntity)entry.getValue());
                     }
                  }
               }

               Dispatcher.push(new HistoryEntry<>(forwards, backwards, center, historyDescription, modifiers, additionalUndoOperation));
            } else {
               Position2ObjectMap<class_2680> copiedBlocks = blockRegion.copyBlockData();
               Dispatcher.requestChunkData(needNbt, needChunks, true, (compressedBlockEntities, chunkSections) -> {
                  class_2680 air = class_2246.field_10124.method_9564();
                  Long2ObjectMap<CompressedBlockEntity> copiedBlockEntities = blockEntities == null ? null : new Long2ObjectOpenHashMap(blockEntities);
                  chunkSections.forEach((cpos, container) -> {
                     int cx = class_2338.method_10061(cpos);
                     int cy = class_2338.method_10071(cpos);
                     int czx = class_2338.method_10083(cpos);
                     class_2680[] blocks = copiedBlocks.getChunk(cx, cy, czx);
                     if (blocks != null) {
                        class_2841<class_2680> forwardsContainer = forwards.getOrCreateSection(cpos);
                        class_2841<class_2680> backwardsContainer = backwards.getOrCreateSection(cpos);
                        int index = 0;

                        for (int zxx = 0; zxx < 16; zxx++) {
                           for (int yxx = 0; yxx < 16; yxx++) {
                              for (int xxx = 0; xxx < 16; xxx++) {
                                 class_2680 pasteState = blocks[index++];
                                 if (pasteState != null) {
                                    class_2680 existingState = container == null ? air : (class_2680)container.method_12321(xxx, yxx, zxx);
                                    if (!keepExisting || existingState.method_26215()) {
                                       forwardsContainer.method_16678(xxx, yxx, zxx, pasteState);
                                       backwardsContainer.method_16678(xxx, yxx, zxx, existingState);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  });
                  compressedBlockEntities.forEach((posxx, compressedBlockEntity) -> {
                     int xxx = class_2338.method_10061(posxx);
                     int yxx = class_2338.method_10071(posxx);
                     int zxx = class_2338.method_10083(posxx);
                     if (backwards.get(xxx, yxx, zxx) != BlockBuffer.EMPTY_STATE) {
                        backwards.putBlockEntity(xxx, yxx, zxx, compressedBlockEntity);
                     }
                  });
                  if (copiedBlockEntities != null) {
                     ObjectIterator var13x = copiedBlockEntities.long2ObjectEntrySet().iterator();

                     while (var13x.hasNext()) {
                        Entry<CompressedBlockEntity> entryx = (Entry<CompressedBlockEntity>)var13x.next();
                        long posx = entryx.getLongKey();
                        int xx = class_2338.method_10061(posx);
                        int yx = class_2338.method_10071(posx);
                        int zx = class_2338.method_10083(posx);
                        if (forwards.get(xx, yx, zx) != BlockBuffer.EMPTY_STATE) {
                           forwards.putBlockEntity(xx, yx, zx, (CompressedBlockEntity)entryx.getValue());
                        }
                     }
                  }

                  Dispatcher.push(new HistoryEntry<>(forwards, backwards, center, historyDescription, modifiersFinal, additionalUndoOperation));
               });
            }
         }
      }
   }

   public static void pushBlockBufferChange(BlockBuffer forwards, class_2338 center, String historyDescription, AdditionalUndoOperation additionalUndoOperation) {
      pushBlockBufferChange(forwards, center, historyDescription, 0, additionalUndoOperation);
   }

   public static void pushBlockBufferChange(
      BlockBuffer forwards, class_2338 center, String historyDescription, int modifiers, AdditionalUndoOperation additionalUndoOperation
   ) {
      class_638 world = class_310.method_1551().field_1687;
      if (world != null) {
         LongSet needNbt = new LongOpenHashSet();
         LongSet needChunks = new LongOpenHashSet();
         ByteArrayOutputStream baos = new ByteArrayOutputStream();
         class_2339 mutable = new class_2339();
         BlockBuffer backwards = new BlockBuffer();
         Long2ObjectMap<class_2841<class_2680>> containers = new Long2ObjectOpenHashMap();
         LongIterator longIterator = forwards.keySet().longIterator();

         while (longIterator.hasNext()) {
            long pos = longIterator.nextLong();
            int cx = class_2338.method_10061(pos);
            int cy = class_2338.method_10071(pos);
            int cz = class_2338.method_10083(pos);
            int sectionIndex = world.method_31603(cy);
            if (sectionIndex >= 0 && sectionIndex < world.method_32890()) {
               class_2818 chunk = (class_2818)world.method_8402(cx, cz, class_2806.field_12803, false);
               if (chunk == null) {
                  needChunks.add(pos);
               } else {
                  class_2826 section = chunk.method_38259(sectionIndex);
                  containers.put(pos, section.method_12265());
               }
            }
         }

         ServerConfig serverConfig = AxiomClient.serverConfig;
         containers.forEach((cpos, container) -> {
            int cxx = class_2338.method_10061(cpos);
            int cyx = class_2338.method_10071(cpos);
            int czx = class_2338.method_10083(cpos);
            class_2841<class_2680> blocks = forwards.getSection(cxx, cyx, czx);
            if (blocks != null) {
               class_2841<class_2680> backwardsContainer = backwards.getOrCreateSection(cpos);

               for (int z = 0; z < 16; z++) {
                  for (int y = 0; y < 16; y++) {
                     for (int x = 0; x < 16; x++) {
                        class_2680 pasteState = (class_2680)blocks.method_12321(x, y, z);
                        if (pasteState != BlockBuffer.EMPTY_STATE) {
                           class_2680 existingState = (class_2680)container.method_12321(x, y, z);
                           int toX = x + cxx * 16;
                           int toY = y + cyx * 16;
                           int toZ = z + czx * 16;
                           backwardsContainer.method_16678(x, y, z, existingState);
                           if (serverConfig.blocksWithCustomData().contains(existingState.method_26204())) {
                              needNbt.add(class_2338.method_10064(toX, toY, toZ));
                           } else if (existingState.method_31709()) {
                              class_2586 blockEntity = world.method_8321(mutable.method_10103(toX, toY, toZ));
                              if (blockEntity != null) {
                                 class_2487 nbt = ClientBlockEntitySerializer.serialize(blockEntity, world.method_30349());
                                 if (nbt != null) {
                                    if (!nbt.method_33133()) {
                                       CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.compress(nbt, baos);
                                       backwards.putBlockEntity(toX, toY, toZ, compressedBlockEntity);
                                    }
                                 } else {
                                    needNbt.add(mutable.method_10063());
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         });
         if (needNbt.isEmpty() && needChunks.isEmpty()) {
            Dispatcher.push(new HistoryEntry<>(forwards, backwards, center, historyDescription, modifiers, additionalUndoOperation));
         } else {
            Dispatcher.requestChunkData(needNbt, needChunks, true, (compressedBlockEntities, chunkSections) -> {
               class_2680 air = class_2246.field_10124.method_9564();
               chunkSections.forEach((cpos, container) -> {
                  int cxx = class_2338.method_10061(cpos);
                  int cyx = class_2338.method_10071(cpos);
                  int czx = class_2338.method_10083(cpos);
                  class_2841<class_2680> blocks = forwards.getSection(cxx, cyx, czx);
                  if (blocks != null) {
                     class_2841<class_2680> backwardsContainer = backwards.getOrCreateSection(cpos);

                     for (int z = 0; z < 16; z++) {
                        for (int y = 0; y < 16; y++) {
                           for (int x = 0; x < 16; x++) {
                              class_2680 pasteState = (class_2680)blocks.method_12321(x, y, z);
                              if (pasteState != BlockBuffer.EMPTY_STATE) {
                                 class_2680 existingState = container == null ? air : (class_2680)container.method_12321(x, y, z);
                                 backwardsContainer.method_16678(x, y, z, existingState);
                              }
                           }
                        }
                     }
                  }
               });
               compressedBlockEntities.forEach((pos, compressedBlockEntity) -> {
                  int x = class_2338.method_10061(pos);
                  int y = class_2338.method_10071(pos);
                  int z = class_2338.method_10083(pos);
                  if (backwards.get(x, y, z) != BlockBuffer.EMPTY_STATE) {
                     backwards.putBlockEntity(x, y, z, compressedBlockEntity);
                  }
               });
               Dispatcher.push(new HistoryEntry<>(forwards, backwards, center, historyDescription, modifiers, additionalUndoOperation));
            });
         }
      }
   }

   public static void pushBlockRegionChangeOffset(ChunkedBlockRegion blockRegion, class_2338 offset, String historyDescription, int modifiers) {
      pushBlockRegionChangeOffset(blockRegion, null, offset, historyDescription, modifiers);
   }

   public static void pushBlockRegionChangeOffset(
      ChunkedBlockRegion blockRegion, Long2ObjectMap<CompressedBlockEntity> blockEntities, class_2338 offset, String historyDescription, int modifiers
   ) {
      pushBlockRegionChangeOffset(blockRegion, blockEntities, offset, historyDescription, modifiers, null);
   }

   public static void pushBlockRegionChangeOffset(
      ChunkedBlockRegion blockRegion,
      Long2ObjectMap<CompressedBlockEntity> blockEntities,
      class_2338 offset,
      String historyDescription,
      int modifiers,
      AdditionalUndoOperation additionalUndoOperation
   ) {
      if (!blockRegion.isEmpty()) {
         if (offset.method_10263() == 0 && offset.method_10264() == 0 && offset.method_10260() == 0) {
            pushBlockRegionChange(blockRegion, blockEntities, historyDescription, modifiers, additionalUndoOperation);
         } else {
            class_638 world = class_310.method_1551().field_1687;
            if (world != null) {
               class_2338 center = blockRegion.getCenter();
               int minX = blockRegion.min().method_10263();
               int minY = blockRegion.min().method_10264();
               int minZ = blockRegion.min().method_10260();
               int maxX = blockRegion.max().method_10263();
               int maxY = blockRegion.max().method_10264();
               int maxZ = blockRegion.max().method_10260();
               int worldMinX = minX + offset.method_10263();
               int worldMinY = minY + offset.method_10264();
               int worldMinZ = minZ + offset.method_10260();
               int worldMaxX = maxX + offset.method_10263();
               int worldMaxY = maxY + offset.method_10264();
               int worldMaxZ = maxZ + offset.method_10260();
               LongSet needNbt = new LongOpenHashSet();
               LongSet needChunks = new LongOpenHashSet();
               ByteArrayOutputStream baos = new ByteArrayOutputStream();
               class_2339 mutable = new class_2339();
               BlockBuffer forwards = new BlockBuffer();
               BlockBuffer backwards = new BlockBuffer();
               boolean keepExisting = (modifiers & HistoryEntry.MODIFIER_KEEP_EXISTING) != 0;
               if (keepExisting) {
                  modifiers &= ~HistoryEntry.MODIFIER_KEEP_EXISTING;
               }

               int modifiersFinal = modifiers;
               Long2ObjectMap<class_2841<class_2680>> containers = new Long2ObjectOpenHashMap();
               int chunkOffsetX = offset.method_10263() >> 4;
               int chunkOffsetY = offset.method_10264() >> 4;
               int chunkOffsetZ = offset.method_10260() >> 4;
               LongIterator longIterator = blockRegion.chunkKeySet().longIterator();

               while (longIterator.hasNext()) {
                  long regionPos = longIterator.nextLong();
                  int cx = class_2338.method_10061(regionPos) + chunkOffsetX;
                  int cy = class_2338.method_10071(regionPos) + chunkOffsetY;
                  int cz = class_2338.method_10083(regionPos) + chunkOffsetZ;

                  for (int cxo = 0; cxo <= 1; cxo++) {
                     for (int cyo = 0; cyo <= 1; cyo++) {
                        for (int czo = 0; czo <= 1; czo++) {
                           int ncx = cx + cxo;
                           int ncy = cy + cyo;
                           int ncz = cz + czo;
                           long chunkPos = class_2338.method_10064(ncx, ncy, ncz);
                           if (!containers.containsKey(chunkPos)
                              && !needChunks.contains(chunkPos)
                              && ncx * 16 + 15 >= worldMinX
                              && ncy * 16 + 15 >= worldMinY
                              && ncz * 16 + 15 >= worldMinZ
                              && ncx * 16 <= worldMaxX
                              && ncy * 16 <= worldMaxY
                              && ncz * 16 <= worldMaxZ) {
                              int sectionIndex = world.method_31603(ncy);
                              if (sectionIndex >= 0 && sectionIndex < world.method_32890()) {
                                 class_2818 chunk = (class_2818)world.method_8402(ncx, ncz, class_2806.field_12803, false);
                                 if (chunk == null) {
                                    needChunks.add(chunkPos);
                                 } else {
                                    class_2826 section = chunk.method_38259(sectionIndex);
                                    containers.put(chunkPos, section.method_12265());
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               ServerConfig serverConfig = AxiomClient.serverConfig;
               containers.forEach((cpos, container) -> {
                  int cx = class_2338.method_10061(cpos);
                  int cy = class_2338.method_10071(cpos);
                  int czx = class_2338.method_10083(cpos);
                  int xo = cx * 16 - offset.method_10263();
                  int yo = cy * 16 - offset.method_10264();
                  int zo = czx * 16 - offset.method_10260();
                  class_2841<class_2680> forwardsContainer = forwards.getOrCreateSection(cpos);
                  class_2841<class_2680> backwardsContainer = backwards.getOrCreateSection(cpos);

                  for (int zx = 0; zx < 16; zx++) {
                     for (int yx = 0; yx < 16; yx++) {
                        for (int xx = 0; xx < 16; xx++) {
                           class_2680 pasteState = blockRegion.getBlockStateOrNull(xx + xo, yx + yo, zx + zo);
                           if (pasteState != null) {
                              class_2680 existingState = (class_2680)container.method_12321(xx, yx, zx);
                              if (!keepExisting || existingState.method_26215()) {
                                 int toX = xx + cx * 16;
                                 int toY = yx + cy * 16;
                                 int toZ = zx + czx * 16;
                                 forwardsContainer.method_16678(xx, yx, zx, pasteState);
                                 backwardsContainer.method_16678(xx, yx, zx, existingState);
                                 if (serverConfig.blocksWithCustomData().contains(existingState.method_26204())) {
                                    needNbt.add(class_2338.method_10064(toX, toY, toZ));
                                 } else if (existingState.method_31709()) {
                                    class_2586 blockEntity = world.method_8321(mutable.method_10103(toX, toY, toZ));
                                    if (blockEntity != null) {
                                       class_2487 nbt = ClientBlockEntitySerializer.serialize(blockEntity, world.method_30349());
                                       if (nbt != null) {
                                          if (!nbt.method_33133()) {
                                             CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.compress(nbt, baos);
                                             backwards.putBlockEntity(toX, toY, toZ, compressedBlockEntity);
                                          }
                                       } else {
                                          needNbt.add(mutable.method_10063());
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               });
               if (needNbt.isEmpty() && needChunks.isEmpty()) {
                  if (blockEntities != null) {
                     ObjectIterator var50 = blockEntities.long2ObjectEntrySet().iterator();

                     while (var50.hasNext()) {
                        Entry<CompressedBlockEntity> entry = (Entry<CompressedBlockEntity>)var50.next();
                        long pos = entry.getLongKey();
                        int x = class_2338.method_10061(pos);
                        int y = class_2338.method_10071(pos);
                        int z = class_2338.method_10083(pos);
                        if (forwards.get(x + offset.method_10263(), y + offset.method_10264(), z + offset.method_10260()) != BlockBuffer.EMPTY_STATE) {
                           forwards.putBlockEntity(
                              x + offset.method_10263(), y + offset.method_10264(), z + offset.method_10260(), (CompressedBlockEntity)entry.getValue()
                           );
                        }
                     }
                  }

                  Dispatcher.push(new HistoryEntry<>(forwards, backwards, center.method_10081(offset), historyDescription, modifiers, additionalUndoOperation));
               } else {
                  Position2ObjectMap<class_2680> copiedBlocks = blockRegion.copyBlockData();
                  Long2ObjectMap<CompressedBlockEntity> copiedBlockEntities = blockEntities == null ? null : new Long2ObjectOpenHashMap(blockEntities);
                  Dispatcher.requestChunkData(
                     needNbt,
                     needChunks,
                     true,
                     (compressedBlockEntities, chunkSections) -> {
                        class_2680 air = class_2246.field_10124.method_9564();
                        chunkSections.forEach((cpos, container) -> {
                           int cx = class_2338.method_10061(cpos);
                           int cy = class_2338.method_10071(cpos);
                           int czx = class_2338.method_10083(cpos);
                           int xo = cx * 16 - offset.method_10263();
                           int yo = cy * 16 - offset.method_10264();
                           int zo = czx * 16 - offset.method_10260();
                           class_2841<class_2680> forwardsContainer = forwards.getOrCreateSection(cpos);
                           class_2841<class_2680> backwardsContainer = backwards.getOrCreateSection(cpos);

                           for (int zxx = 0; zxx < 16; zxx++) {
                              for (int yxx = 0; yxx < 16; yxx++) {
                                 for (int xxx = 0; xxx < 16; xxx++) {
                                    class_2680 pasteState = copiedBlocks.get(xxx + xo, yxx + yo, zxx + zo);
                                    if (pasteState != null) {
                                       class_2680 existingState = container == null ? air : (class_2680)container.method_12321(xxx, yxx, zxx);
                                       if (!keepExisting || existingState.method_26215()) {
                                          forwardsContainer.method_16678(xxx, yxx, zxx, pasteState);
                                          backwardsContainer.method_16678(xxx, yxx, zxx, existingState);
                                       }
                                    }
                                 }
                              }
                           }
                        });
                        compressedBlockEntities.forEach((posxx, compressedBlockEntity) -> {
                           int xxx = class_2338.method_10061(posxx);
                           int yxx = class_2338.method_10071(posxx);
                           int zxx = class_2338.method_10083(posxx);
                           if (backwards.get(xxx, yxx, zxx) != BlockBuffer.EMPTY_STATE) {
                              backwards.putBlockEntity(xxx, yxx, zxx, compressedBlockEntity);
                           }
                        });
                        if (copiedBlockEntities != null) {
                           ObjectIterator var13x = copiedBlockEntities.long2ObjectEntrySet().iterator();

                           while (var13x.hasNext()) {
                              Entry<CompressedBlockEntity> entry = (Entry<CompressedBlockEntity>)var13x.next();
                              long posx = entry.getLongKey();
                              int xx = class_2338.method_10061(posx);
                              int yx = class_2338.method_10071(posx);
                              int zx = class_2338.method_10083(posx);
                              if (forwards.get(xx + offset.method_10263(), yx + offset.method_10264(), zx + offset.method_10260()) != BlockBuffer.EMPTY_STATE) {
                                 forwards.putBlockEntity(
                                    xx + offset.method_10263(), yx + offset.method_10264(), zx + offset.method_10260(), (CompressedBlockEntity)entry.getValue()
                                 );
                              }
                           }
                        }

                        Dispatcher.push(
                           new HistoryEntry<>(forwards, backwards, center.method_10081(offset), historyDescription, modifiersFinal, additionalUndoOperation)
                        );
                     }
                  );
               }
            }
         }
      }
   }

   public static void pushBlockRegionChangeWithNBT(
      ChunkedBlockRegion blockRegion, String historyDescription, int modifiers, Long2LongFunction nbtLocationFunction
   ) {
      pushBlockRegionChangeWithNBT(blockRegion, historyDescription, modifiers, nbtLocationFunction, null);
   }

   public static void pushBlockRegionChangeWithNBT(
      ChunkedBlockRegion blockRegion,
      String historyDescription,
      int modifiers,
      Long2LongFunction nbtLocationFunction,
      AdditionalUndoOperation additionalUndoOperation
   ) {
      if (!blockRegion.isEmpty()) {
         class_638 world = class_310.method_1551().field_1687;
         if (world != null) {
            class_2338 center = blockRegion.getCenter();
            BlockBuffer setOperation = new BlockBuffer();
            BlockBuffer previousBlocksForUndo = new BlockBuffer();
            Long2ObjectMap<List<RegionHelper.NbtTarget>> nbtMap = new Long2ObjectOpenHashMap();
            boolean keepExisting = (modifiers & HistoryEntry.MODIFIER_KEEP_EXISTING) != 0;
            if (keepExisting) {
               modifiers &= ~HistoryEntry.MODIFIER_KEEP_EXISTING;
            }

            blockRegion.forEachChunk(
               (cx, cy, cz, data) -> {
                  if (cy >= world.method_32891() && cy <= world.method_31597() - 1) {
                     class_2818 chunk = (class_2818)world.method_8402(cx, cz, class_2806.field_12803, false);
                     if (chunk != null) {
                        class_2826 section = chunk.method_38259(chunk.method_31603(cy));
                        class_2841<class_2680> container = section.method_12265();
                        int wcx = cx * 16;
                        int wcy = cy * 16;
                        int wcz = cz * 16;
                        int index = 0;

                        for (int z = 0; z < 16; z++) {
                           for (int y = 0; y < 16; y++) {
                              for (int x = 0; x < 16; x++) {
                                 class_2680 state = data[index++];
                                 if (state != null) {
                                    class_2680 oldState = (class_2680)container.method_12321(x, y, z);
                                    if (!keepExisting || oldState.method_26215()) {
                                       setOperation.set(wcx + x, wcy + y, wcz + z, state);
                                       previousBlocksForUndo.set(wcx + x, wcy + y, wcz + z, oldState);
                                       long pos = class_2338.method_10064(wcx + x, wcy + y, wcz + z);
                                       if (oldState.method_31709()) {
                                          ((List)nbtMap.computeIfAbsent(pos, k -> new ArrayList()))
                                             .add(new RegionHelper.NbtTarget(false, wcx + x, wcy + y, wcz + z));
                                       }

                                       if (state.method_31709() && nbtLocationFunction != null) {
                                          long fromPos = nbtLocationFunction.applyAsLong(pos);
                                          ((List)nbtMap.computeIfAbsent(fromPos, k -> new ArrayList()))
                                             .add(new RegionHelper.NbtTarget(true, wcx + x, wcy + y, wcz + z));
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            );
            pushBlockBufferChangeWithNBT(
               world, setOperation, previousBlocksForUndo, center, historyDescription, modifiers, nbtMap, true, additionalUndoOperation
            );
         }
      }
   }

   public static void pushBlockBufferChangeWithNBT(
      class_1937 world,
      BlockBuffer forwards,
      BlockBuffer backwards,
      class_2338 center,
      String historyDescription,
      int modifiers,
      Long2ObjectMap<List<RegionHelper.NbtTarget>> nbtMap,
      boolean tryResolve
   ) {
      pushBlockBufferChangeWithNBT(world, forwards, backwards, center, historyDescription, modifiers, nbtMap, tryResolve, null);
   }

   public static void pushBlockBufferChangeWithNBT(
      class_1937 world,
      BlockBuffer forwards,
      BlockBuffer backwards,
      class_2338 center,
      String historyDescription,
      int modifiers,
      Long2ObjectMap<List<RegionHelper.NbtTarget>> nbtMap,
      boolean tryResolve,
      AdditionalUndoOperation additionalUndoOperation
   ) {
      if (tryResolve) {
         class_2339 mutableBlockPos = new class_2339();
         ByteArrayOutputStream baos = new ByteArrayOutputStream();
         ObjectIterator<Entry<List<RegionHelper.NbtTarget>>> iterator = nbtMap.long2ObjectEntrySet().iterator();

         while (iterator.hasNext()) {
            Entry<List<RegionHelper.NbtTarget>> element = (Entry<List<RegionHelper.NbtTarget>>)iterator.next();
            long pos = element.getLongKey();
            mutableBlockPos.method_16363(pos);
            class_2586 blockEntity = world.method_8500(mutableBlockPos).method_12201(mutableBlockPos, class_2819.field_12859);
            if (blockEntity != null) {
               class_2487 nbt = ClientBlockEntitySerializer.serialize(blockEntity, world.method_30349());
               if (nbt != null) {
                  if (!nbt.method_33133()) {
                     CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.compress(nbt, baos);

                     for (RegionHelper.NbtTarget target : (List)element.getValue()) {
                        if (target.forwards) {
                           if (forwards.get(target.x, target.y, target.z) != BlockBuffer.EMPTY_STATE) {
                              forwards.putBlockEntity(target.x, target.y, target.z, compressedBlockEntity);
                           }
                        } else if (backwards.get(target.x, target.y, target.z) != BlockBuffer.EMPTY_STATE) {
                           backwards.putBlockEntity(target.x, target.y, target.z, compressedBlockEntity);
                        }
                     }
                  }

                  iterator.remove();
               }
            }
         }
      }

      if (nbtMap.isEmpty()) {
         Dispatcher.push(new HistoryEntry<>(forwards, backwards, center, historyDescription, modifiers, additionalUndoOperation));
      } else {
         Dispatcher.requestChunkData(nbtMap.keySet(), null, false, (compressedBlockEntities, chunkSections) -> {
            try {
               ObjectIterator e = compressedBlockEntities.long2ObjectEntrySet().iterator();

               while (e.hasNext()) {
                  Entry<CompressedBlockEntity> entry = (Entry<CompressedBlockEntity>)e.next();
                  List<RegionHelper.NbtTarget> targets = (List<RegionHelper.NbtTarget>)nbtMap.get(entry.getLongKey());
                  if (targets != null) {
                     for (RegionHelper.NbtTarget targetx : targets) {
                        if (targetx.forwards) {
                           if (forwards.get(targetx.x, targetx.y, targetx.z) != BlockBuffer.EMPTY_STATE) {
                              forwards.putBlockEntity(targetx.x, targetx.y, targetx.z, (CompressedBlockEntity)entry.getValue());
                           }
                        } else if (backwards.get(targetx.x, targetx.y, targetx.z) != BlockBuffer.EMPTY_STATE) {
                           backwards.putBlockEntity(targetx.x, targetx.y, targetx.z, (CompressedBlockEntity)entry.getValue());
                        }
                     }
                  }
               }

               Dispatcher.push(new HistoryEntry<>(forwards, backwards, center, historyDescription, modifiers, additionalUndoOperation));
            } catch (Exception e) {
               e.printStackTrace();
            }
         });
      }
   }

   public static void pushBooleanRegionChange(ChunkedBooleanRegion booleanRegion, class_2680 fillState, String historyDescription) {
      pushPositionSetRegionChange(booleanRegion.unsafeGetPositionSet(), fillState, booleanRegion.getCenter(), historyDescription, 0);
   }

   public static void pushPositionSetRegionChange(PositionSet positionSet, class_2680 fillState, class_2338 center, String historyDescription, int modifiers) {
      if (positionSet.count() > 0) {
         class_638 world = class_310.method_1551().field_1687;
         if (world != null) {
            class_2339 mutableBlockPos = new class_2339();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Long2ObjectMap<List<RegionHelper.NbtTarget>> nbtMap = new Long2ObjectOpenHashMap();
            BlockBuffer forwards = new BlockBuffer();
            BlockBuffer backwards = new BlockBuffer();
            boolean keepExisting = (modifiers & HistoryEntry.MODIFIER_KEEP_EXISTING) != 0;
            if (keepExisting) {
               modifiers &= ~HistoryEntry.MODIFIER_KEEP_EXISTING;
            }

            positionSet.forEachChunk(
               (cx, cy, cz, data) -> {
                  if (cy >= world.method_32891() && cy <= world.method_31597() - 1) {
                     class_2818 chunk = (class_2818)world.method_8402(cx, cz, class_2806.field_12803, false);
                     if (chunk != null) {
                        class_2826 section = chunk.method_38259(world.method_31603(cy));
                        class_2841<class_2680> container = section.method_12265();
                        int wcx = cx * 16;
                        int wcy = cy * 16;
                        int wcz = cz * 16;
                        int index = 0;

                        for (int z = 0; z < 16; z++) {
                           for (int y = 0; y < 16; y++) {
                              short line = data[index++];
                              if (line != 0) {
                                 for (int x = 0; x < 16; x++) {
                                    if ((line & 1 << x) != 0) {
                                       class_2680 oldState = (class_2680)container.method_12321(x, y, z);
                                       if (!keepExisting || oldState.method_26215()) {
                                          forwards.set(wcx + x, wcy + y, wcz + z, fillState);
                                          backwards.set(wcx + x, wcy + y, wcz + z, oldState);
                                          if (oldState.method_31709()) {
                                             mutableBlockPos.method_10103(wcx + x, wcy + y, wcz + z);
                                             class_2586 blockEntity = chunk.method_12201(mutableBlockPos, class_2819.field_12859);
                                             if (blockEntity != null) {
                                                class_2487 nbt = ClientBlockEntitySerializer.serialize(blockEntity, world.method_30349());
                                                if (nbt != null) {
                                                   if (!nbt.method_33133()) {
                                                      CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.compress(nbt, baos);
                                                      backwards.putBlockEntity(wcx + x, wcy + y, wcz + z, compressedBlockEntity);
                                                   }
                                                } else {
                                                   ((List)nbtMap.computeIfAbsent(mutableBlockPos.method_10063(), k -> new ArrayList()))
                                                      .add(new RegionHelper.NbtTarget(false, wcx + x, wcy + y, wcz + z));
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
                  }
               }
            );
            pushBlockBufferChangeWithNBT(world, forwards, backwards, center, historyDescription, modifiers, nbtMap, false);
         }
      }
   }

   public static void pushPositionSetRegionChangeWithNBT(
      PositionSet positionSet, class_2680 fillState, class_2338 center, String historyDescription, int modifiers, Long2LongFunction nbtLocationFunction
   ) {
      if (positionSet.count() > 0) {
         class_638 world = class_310.method_1551().field_1687;
         if (world != null) {
            BlockBuffer setOperation = new BlockBuffer();
            BlockBuffer previousBlocksForUndo = new BlockBuffer();
            Long2ObjectMap<List<RegionHelper.NbtTarget>> nbtMap = new Long2ObjectOpenHashMap();
            positionSet.forEachChunk(
               (cx, cy, cz, data) -> {
                  if (cy >= world.method_32891() && cy <= world.method_31597() - 1) {
                     class_2818 chunk = (class_2818)world.method_8402(cx, cz, class_2806.field_12803, false);
                     if (chunk != null) {
                        class_2826 section = chunk.method_38259(world.method_31603(cy));
                        class_2841<class_2680> container = section.method_12265();
                        int wcx = cx * 16;
                        int wcy = cy * 16;
                        int wcz = cz * 16;
                        int index = 0;

                        for (int z = 0; z < 16; z++) {
                           for (int y = 0; y < 16; y++) {
                              short line = data[index++];
                              if (line != 0) {
                                 for (int x = 0; x < 16; x++) {
                                    if ((line & 1 << x) != 0) {
                                       class_2680 oldState = (class_2680)container.method_12321(x, y, z);
                                       setOperation.set(wcx + x, wcy + y, wcz + z, fillState);
                                       previousBlocksForUndo.set(wcx + x, wcy + y, wcz + z, oldState);
                                       long pos = class_2338.method_10064(wcx + x, wcy + y, wcz + z);
                                       if (oldState.method_31709()) {
                                          ((List)nbtMap.computeIfAbsent(pos, k -> new ArrayList()))
                                             .add(new RegionHelper.NbtTarget(false, wcx + x, wcy + y, wcz + z));
                                       }

                                       if (fillState.method_31709() && nbtLocationFunction != null) {
                                          long fromPos = nbtLocationFunction.applyAsLong(pos);
                                          ((List)nbtMap.computeIfAbsent(fromPos, k -> new ArrayList()))
                                             .add(new RegionHelper.NbtTarget(true, wcx + x, wcy + y, wcz + z));
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            );
            pushBlockBufferChangeWithNBT(world, setOperation, previousBlocksForUndo, center, historyDescription, modifiers, nbtMap, true);
         }
      }
   }

   public record NbtTarget(boolean forwards, int x, int y, int z) {
   }
}

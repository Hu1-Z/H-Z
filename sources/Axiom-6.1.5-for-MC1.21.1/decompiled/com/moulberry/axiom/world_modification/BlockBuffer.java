package com.moulberry.axiom.world_modification;

import com.mojang.serialization.Codec;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.collections.PositionConsumer;
import com.moulberry.axiom.utils.DFUHelper;
import com.moulberry.axiom.utils.PositionUtils;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2359;
import net.minecraft.class_2361;
import net.minecraft.class_2487;
import net.minecraft.class_2509;
import net.minecraft.class_2540;
import net.minecraft.class_2680;
import net.minecraft.class_2814;
import net.minecraft.class_2816;
import net.minecraft.class_2834;
import net.minecraft.class_2837;
import net.minecraft.class_2841;
import net.minecraft.class_3508;
import net.minecraft.class_6490;
import net.minecraft.class_6502;
import net.minecraft.class_6564;
import net.minecraft.class_2841.class_6561;
import net.minecraft.class_2841.class_6563;
import org.jetbrains.annotations.Nullable;

public class BlockBuffer implements BlockOrBiomeBuffer {
   public static final class_2680 EMPTY_STATE = class_2246.field_10243.method_9564();
   private static final Map<class_2680, Codec<class_2841<class_2680>>> BLOCK_STATE_CODECS = new HashMap<>();
   private static final Map<class_2680, class_2359<class_2680>> ID_MAPPERS = new HashMap<>();
   private static int lastBlockStateRegistrySize = 0;
   private final Long2ObjectMap<class_2841<class_2680>> values;
   private class_2841<class_2680> last = null;
   private long lastId = PositionUtils.MIN_POSITION_LONG;
   private final Long2ObjectMap<Short2ObjectMap<CompressedBlockEntity>> blockEntities = new Long2ObjectOpenHashMap();

   public static class_2841<class_2680> createPalettedContainerForEmptyBlockState(class_2680 emptyBlockState) {
      return DFUHelper.createPalettedContainer(getIdMapForEmptyBlockState(emptyBlockState), emptyBlockState);
   }

   private static void clearIfRegistryChanged() {
      if (lastBlockStateRegistrySize != class_2248.field_10651.method_10204()) {
         lastBlockStateRegistrySize = class_2248.field_10651.method_10204();
         BLOCK_STATE_CODECS.clear();
         ID_MAPPERS.clear();
      }
   }

   public static class_2359<class_2680> getIdMapForEmptyBlockState(class_2680 empty) {
      if (empty == EMPTY_STATE) {
         return class_2248.field_10651;
      }

      clearIfRegistryChanged();
      return ID_MAPPERS.computeIfAbsent(empty, emptyState -> {
         class_2361<class_2680> mapper = new class_2361(class_2248.field_10651.method_10204());

         for (class_2680 blockState : class_2248.field_10651) {
            mapper.method_10203(blockState, class_2248.field_10651.method_10206(blockState));
         }

         mapper.method_10203(EMPTY_STATE, class_2248.field_10651.method_10206(emptyState));
         mapper.method_10203(EMPTY_STATE, class_2248.field_10651.method_10206(EMPTY_STATE));
         return mapper;
      });
   }

   public static Codec<class_2841<class_2680>> getCodecForEmptyBlockState(class_2680 empty) {
      clearIfRegistryChanged();
      return BLOCK_STATE_CODECS.computeIfAbsent(empty, emptyState -> {
         class_2359<class_2680> mapping = getIdMapForEmptyBlockState(emptyState);
         Codec<class_2680> blockStateCodec;
         if (emptyState == EMPTY_STATE) {
            blockStateCodec = class_2680.field_24734;
         } else {
            Function<class_2680, class_2680> mapFunction = blockState -> blockState == emptyState ? EMPTY_STATE : blockState;
            blockStateCodec = class_2680.field_24734.xmap(mapFunction, mapFunction);
         }

         return class_2841.method_44343(mapping, blockStateCodec, class_6563.field_34569, EMPTY_STATE);
      });
   }

   public BlockBuffer() {
      this.values = new Long2ObjectOpenHashMap();
   }

   public BlockBuffer(Long2ObjectMap<class_2841<class_2680>> values) {
      this.values = values;
   }

   public void saveRaw(class_2540 friendlyByteBuf) {
      ObjectIterator var2 = this.entrySet().iterator();

      while (var2.hasNext()) {
         Entry<class_2841<class_2680>> entry = (Entry<class_2841<class_2680>>)var2.next();
         friendlyByteBuf.method_52974(entry.getLongKey());
         ((class_2841)entry.getValue()).method_12325(friendlyByteBuf);
         Short2ObjectMap<CompressedBlockEntity> blockEntities = (Short2ObjectMap<CompressedBlockEntity>)this.blockEntities.get(entry.getLongKey());
         if (blockEntities != null) {
            friendlyByteBuf.method_10804(blockEntities.size());
            ObjectIterator var5 = blockEntities.short2ObjectEntrySet().iterator();

            while (var5.hasNext()) {
               it.unimi.dsi.fastutil.shorts.Short2ObjectMap.Entry<CompressedBlockEntity> entry2 = (it.unimi.dsi.fastutil.shorts.Short2ObjectMap.Entry<CompressedBlockEntity>)var5.next();
               friendlyByteBuf.method_52998(entry2.getShortKey());
               ((CompressedBlockEntity)entry2.getValue()).write(friendlyByteBuf);
            }
         } else {
            friendlyByteBuf.method_10804(0);
         }
      }

      friendlyByteBuf.method_52974(PositionUtils.MIN_POSITION_LONG);
   }

   public static BlockBuffer loadRaw(class_2540 friendlyByteBuf) {
      BlockBuffer buffer = new BlockBuffer();

      while (true) {
         long index = friendlyByteBuf.readLong();
         if (index == PositionUtils.MIN_POSITION_LONG) {
            return buffer;
         }

         class_2841<class_2680> palettedContainer = buffer.getOrCreateSection(index);
         palettedContainer.method_12326(friendlyByteBuf);
         int blockEntitySize = Math.min(4096, friendlyByteBuf.method_10816());
         if (blockEntitySize > 0) {
            Short2ObjectMap<CompressedBlockEntity> map = new Short2ObjectOpenHashMap(blockEntitySize);

            for (int i = 0; i < blockEntitySize; i++) {
               short offset = friendlyByteBuf.readShort();
               CompressedBlockEntity blockEntity = CompressedBlockEntity.read(friendlyByteBuf);
               map.put(offset, blockEntity);
            }

            buffer.blockEntities.put(index, map);
         }
      }
   }

   public void saveNBT(class_2540 friendlyByteBuf, class_2680 emptyState) {
      ObjectIterator var3 = this.entrySet().iterator();

      while (var3.hasNext()) {
         Entry<class_2841<class_2680>> entry = (Entry<class_2841<class_2680>>)var3.next();
         friendlyByteBuf.method_52974(entry.getLongKey());
         Codec<class_2841<class_2680>> codec = getCodecForEmptyBlockState(emptyState);
         class_2487 encoded = VersionUtils.getOrThrow(codec.encodeStart(class_2509.field_11560, (class_2841)entry.getValue()));
         friendlyByteBuf.method_10794(encoded);
         Short2ObjectMap<CompressedBlockEntity> blockEntities = (Short2ObjectMap<CompressedBlockEntity>)this.blockEntities.get(entry.getLongKey());
         if (blockEntities != null) {
            friendlyByteBuf.method_10804(blockEntities.size());
            ObjectIterator var8 = blockEntities.short2ObjectEntrySet().iterator();

            while (var8.hasNext()) {
               it.unimi.dsi.fastutil.shorts.Short2ObjectMap.Entry<CompressedBlockEntity> entry2 = (it.unimi.dsi.fastutil.shorts.Short2ObjectMap.Entry<CompressedBlockEntity>)var8.next();
               friendlyByteBuf.method_52998(entry2.getShortKey());
               ((CompressedBlockEntity)entry2.getValue()).write(friendlyByteBuf);
            }
         } else {
            friendlyByteBuf.method_10804(0);
         }
      }

      friendlyByteBuf.method_52974(PositionUtils.MIN_POSITION_LONG);
   }

   public static BlockBuffer loadNBT(class_2540 friendlyByteBuf, int dataVersion, class_2680 emptyState) {
      BlockBuffer buffer = new BlockBuffer();

      while (true) {
         long index = friendlyByteBuf.readLong();
         if (index == PositionUtils.MIN_POSITION_LONG) {
            return buffer;
         }

         class_2487 tag = friendlyByteBuf.method_10798();
         if (tag != null && !tag.method_33133()) {
            Codec<class_2841<class_2680>> codec = getCodecForEmptyBlockState(emptyState);
            tag = DFUHelper.updatePalettedContainer(tag, dataVersion);
            class_2841<class_2680> palettedContainer = VersionUtils.getOrThrow(codec.parse(class_2509.field_11560, tag));
            buffer.putSection(index, palettedContainer);
         }

         int blockEntitySize = Math.min(4096, friendlyByteBuf.method_10816());
         if (blockEntitySize > 0) {
            Short2ObjectMap<CompressedBlockEntity> map = new Short2ObjectOpenHashMap(blockEntitySize);

            for (int i = 0; i < blockEntitySize; i++) {
               short offset = friendlyByteBuf.readShort();
               CompressedBlockEntity blockEntity = CompressedBlockEntity.read(friendlyByteBuf);
               map.put(offset, blockEntity);
            }

            buffer.blockEntities.put(index, map);
         }
      }
   }

   public void putBlockEntity(int x, int y, int z, CompressedBlockEntity blockEntity) {
      long cpos = class_2338.method_10064(x >> 4, y >> 4, z >> 4);
      Short2ObjectMap<CompressedBlockEntity> chunkMap = (Short2ObjectMap<CompressedBlockEntity>)this.blockEntities
         .computeIfAbsent(cpos, k -> new Short2ObjectOpenHashMap());
      int key = x & 15 | (y & 15) << 4 | (z & 15) << 8;
      chunkMap.put((short)key, blockEntity);
   }

   @Nullable
   public CompressedBlockEntity getBlockEntity(int x, int y, int z) {
      long cpos = class_2338.method_10064(x >> 4, y >> 4, z >> 4);
      Short2ObjectMap<CompressedBlockEntity> chunkMap = (Short2ObjectMap<CompressedBlockEntity>)this.blockEntities.get(cpos);
      if (chunkMap == null) {
         return null;
      }

      int key = x & 15 | (y & 15) << 4 | (z & 15) << 8;
      return (CompressedBlockEntity)chunkMap.get((short)key);
   }

   @Nullable
   public Short2ObjectMap<CompressedBlockEntity> getBlockEntityChunkMap(long cpos) {
      return (Short2ObjectMap<CompressedBlockEntity>)this.blockEntities.get(cpos);
   }

   public class_2680 get(int x, int y, int z) {
      class_2841<class_2680> container = this.getSectionForCoord(x, y, z);
      if (container == null) {
         return null;
      }

      class_2680 state = (class_2680)container.method_12321(x & 15, y & 15, z & 15);
      return state == EMPTY_STATE ? null : state;
   }

   public int getSectionCount() {
      return this.values.size();
   }

   public void set(int x, int y, int z, class_2680 state) {
      Objects.requireNonNull(state);
      class_2841<class_2680> container = this.getOrCreateSectionForCoord(x, y, z);
      container.method_16678(x & 15, y & 15, z & 15, state);
   }

   public class_2680 remove(int x, int y, int z) {
      class_2841<class_2680> container = this.getSectionForCoord(x, y, z);
      if (container == null) {
         return null;
      }

      class_2680 state = (class_2680)container.method_12321(x & 15, y & 15, z & 15);
      if (state == EMPTY_STATE) {
         return null;
      }

      container.method_35321(x & 15, y & 15, z & 15, EMPTY_STATE);
      return state;
   }

   public void forEach(PositionConsumer<class_2680> consumer) {
      ObjectIterator var2 = this.values.long2ObjectEntrySet().iterator();

      while (var2.hasNext()) {
         Entry<class_2841<class_2680>> entry = (Entry<class_2841<class_2680>>)var2.next();
         int cx = class_2338.method_10061(entry.getLongKey()) * 16;
         int cy = class_2338.method_10071(entry.getLongKey()) * 16;
         int cz = class_2338.method_10083(entry.getLongKey()) * 16;
         class_2841<class_2680> container = (class_2841<class_2680>)entry.getValue();

         for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
               for (int z = 0; z < 16; z++) {
                  class_2680 block = (class_2680)container.method_12321(x, y, z);
                  if (block != EMPTY_STATE) {
                     consumer.accept(cx + x, cy + y, cz + z, block);
                  }
               }
            }
         }
      }
   }

   public LongSet keySet() {
      return this.values.keySet();
   }

   public ObjectSet<Entry<class_2841<class_2680>>> entrySet() {
      return this.values.long2ObjectEntrySet();
   }

   public void resetCachedLast() {
      this.lastId = PositionUtils.MIN_POSITION_LONG;
      this.last = null;
   }

   public class_2841<class_2680> getSection(int cx, int cy, int cz) {
      long id = class_2338.method_10064(cx, cy, cz);
      if (id != this.lastId) {
         this.lastId = id;
         this.last = (class_2841<class_2680>)this.values.get(id);
      }

      return this.last;
   }

   public class_2841<class_2680> getSectionForCoord(int x, int y, int z) {
      return this.getSection(x >> 4, y >> 4, z >> 4);
   }

   public class_2841<class_2680> getOrCreateSectionForCoord(int x, int y, int z) {
      long id = class_2338.method_10064(x >> 4, y >> 4, z >> 4);
      return this.getOrCreateSection(id);
   }

   public class_2841<class_2680> getOrCreateSection(long id) {
      if (this.last == null || id != this.lastId) {
         this.lastId = id;
         this.last = (class_2841<class_2680>)this.values.computeIfAbsent(id, k -> DFUHelper.createPalettedContainer(class_2248.field_10651, EMPTY_STATE));
      }

      return this.last;
   }

   public void putSection(long id, class_2841<class_2680> palettedContainer) {
      if (this.last != null && id == this.lastId) {
         this.last = palettedContainer;
      }

      this.values.put(id, palettedContainer);
   }

   private static int pad8(int in) {
      return in + 7 & -8;
   }

   public int estimateSizeInRAM() {
      int size = 32;
      size += 64;
      int mapArrayLength = HashCommon.arraySize(this.values.size(), 0.75F);
      size += 16 + 8 * mapArrayLength;
      size += pad8(16 + 4 * mapArrayLength);
      size += 16;
      size += 16;
      ObjectIterator var3 = this.values.values().iterator();

      while (var3.hasNext()) {
         class_2841<class_2680> palettedContainer = (class_2841<class_2680>)var3.next();
         size += 32;
         size += 128;
         size += 24;
         size += 24;
         class_6561<class_2680> data = palettedContainer.field_34560;
         class_6490 bitStorage = data.comp_118();
         if (bitStorage instanceof class_6502) {
            size += 16;
         } else if (bitStorage instanceof class_3508 simpleBitStorage) {
            size += 48;
            size += 16 + 8 * simpleBitStorage.method_15212().length;
         }

         class_2837<class_2680> palette = data.comp_119();
         if (palette instanceof class_6564) {
            size += 32;
         } else if (palette instanceof class_2834) {
            size += 32;
            size += 80;
         } else if (palette instanceof class_2816) {
            size += 16;
         } else if (palette instanceof class_2814<class_2680> hashMapPalette) {
            size += 32;
            size += 32;
            size += 3 * pad8(16 + 4 * (int)((1 << hashMapPalette.field_12822) / 0.8F));
         }
      }

      size += 64;
      mapArrayLength = HashCommon.arraySize(this.blockEntities.size(), 0.75F);
      size += 16 + 8 * mapArrayLength;
      size += pad8(16 + 4 * mapArrayLength);
      size += 16;
      size += 16;
      var3 = this.blockEntities.long2ObjectEntrySet().iterator();

      while (var3.hasNext()) {
         Entry<Short2ObjectMap<CompressedBlockEntity>> entry = (Entry<Short2ObjectMap<CompressedBlockEntity>>)var3.next();
         size += 64;
         mapArrayLength = HashCommon.arraySize(((Short2ObjectMap)entry.getValue()).size(), 0.75F);
         size += 16 + 2 * mapArrayLength;
         size += pad8(16 + 4 * mapArrayLength);
         size += 16;
         size += 16;
         ObjectIterator var36 = ((Short2ObjectMap)entry.getValue()).short2ObjectEntrySet().iterator();

         while (var36.hasNext()) {
            it.unimi.dsi.fastutil.shorts.Short2ObjectMap.Entry<CompressedBlockEntity> entry2 = (it.unimi.dsi.fastutil.shorts.Short2ObjectMap.Entry<CompressedBlockEntity>)var36.next();
            size += 4;
            size = ++size + ((CompressedBlockEntity)entry2.getValue()).compressed().length;
         }
      }

      return size;
   }
}

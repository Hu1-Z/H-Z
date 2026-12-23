package com.moulberry.axiom.blueprint;

import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2487;
import net.minecraft.class_2540;
import net.minecraft.class_2680;
import net.minecraft.class_2841;

public record RawBlueprint(
   BlueprintHeader header,
   byte[] thumbnail,
   Long2ObjectMap<class_2841<class_2680>> blocks,
   Long2ObjectMap<CompressedBlockEntity> blockEntities,
   List<class_2487> entities
) {
   public static void writeHeader(class_2540 friendlyByteBuf, RawBlueprint rawBlueprint) {
      rawBlueprint.header.write(friendlyByteBuf);
      friendlyByteBuf.method_10813(rawBlueprint.thumbnail);
   }

   public static RawBlueprint readHeader(class_2540 friendlyByteBuf) {
      BlueprintHeader header = BlueprintHeader.read(friendlyByteBuf);
      byte[] thumbnail = friendlyByteBuf.method_10795();
      return new RawBlueprint(header, thumbnail, null, null, null);
   }

   public static void write(class_2540 friendlyByteBuf, RawBlueprint rawBlueprint) {
      rawBlueprint.header.write(friendlyByteBuf);
      friendlyByteBuf.method_10813(rawBlueprint.thumbnail);
      LongSet chunkKeys = rawBlueprint.blocks.keySet();
      friendlyByteBuf.method_10804(chunkKeys.size());
      LongIterator longIterator = chunkKeys.longIterator();

      while (longIterator.hasNext()) {
         long pos = longIterator.nextLong();
         friendlyByteBuf.method_52974(pos);
         ((class_2841)rawBlueprint.blocks.get(pos)).method_12325(friendlyByteBuf);
      }

      LongSet blockEntityKeys = rawBlueprint.blockEntities.keySet();
      friendlyByteBuf.method_10804(blockEntityKeys.size());
      longIterator = blockEntityKeys.longIterator();

      while (longIterator.hasNext()) {
         long pos = longIterator.nextLong();
         friendlyByteBuf.method_52974(pos);
         ((CompressedBlockEntity)rawBlueprint.blockEntities.get(pos)).write(friendlyByteBuf);
      }

      friendlyByteBuf.method_10804(rawBlueprint.entities.size());

      for (class_2487 entity : rawBlueprint.entities) {
         friendlyByteBuf.method_10794(entity);
      }
   }

   public static RawBlueprint read(class_2540 friendlyByteBuf) {
      BlueprintHeader header = BlueprintHeader.read(friendlyByteBuf);
      byte[] thumbnail = friendlyByteBuf.method_10795();
      Long2ObjectMap<class_2841<class_2680>> blocks = new Long2ObjectOpenHashMap();
      class_2680 emptyBlockState = header.emptyBlockState();
      int chunkCount = friendlyByteBuf.method_10816();

      for (int i = 0; i < chunkCount; i++) {
         long pos = friendlyByteBuf.readLong();
         class_2841<class_2680> palettedContainer = BlockBuffer.createPalettedContainerForEmptyBlockState(emptyBlockState);
         palettedContainer.method_12326(friendlyByteBuf);
         blocks.put(pos, palettedContainer);
      }

      Long2ObjectMap<CompressedBlockEntity> blockEntities = new Long2ObjectOpenHashMap();
      int blockEntityCount = friendlyByteBuf.method_10816();

      for (int i = 0; i < blockEntityCount; i++) {
         long pos = friendlyByteBuf.readLong();
         CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.read(friendlyByteBuf);
         blockEntities.put(pos, compressedBlockEntity);
      }

      List<class_2487> entities = new ArrayList<>();
      int entityCount = friendlyByteBuf.method_10816();

      for (int i = 0; i < entityCount; i++) {
         entities.add(friendlyByteBuf.method_10798());
      }

      return new RawBlueprint(header, thumbnail, blocks, blockEntities, entities);
   }
}

package com.concorddeco.clutter;

import com.concorddeco.network.ClutterNetwork;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public class ClutterData extends SavedData {
   private static final String NAME = "concord_deco_clutter";
   private final Map<Long, List<Decal>> chunks = new HashMap<>();
   private final ServerLevel level;

   private ClutterData(ServerLevel level) {
      this.level = level;
   }

   public static ClutterData get(ServerLevel level) {
      return (ClutterData)level.getDataStorage()
         .computeIfAbsent(new Factory(() -> new ClutterData(level), (tag, registries) -> load(level, tag), null), "concord_deco_clutter");
   }

   public List<Decal> in(ChunkPos chunk) {
      return this.chunks.getOrDefault(chunk.toLong(), List.of());
   }

   public void replace(Set<BlockPos> cavity, List<Decal> decals) {
      Set<Long> touched = this.removeWhere(decalx -> cavity.contains(decalx.anchor()), chunksOf(cavity));

      for (Decal decal : decals) {
         long chunk = ChunkPos.asLong(decal.anchor().getX() >> 4, decal.anchor().getZ() >> 4);
         this.chunks.computeIfAbsent(chunk, key -> new ArrayList<>()).add(decal);
         touched.add(chunk);
      }

      this.changed(touched);
   }

   public int clear(Set<BlockPos> cavity) {
      int before = this.count(chunksOf(cavity));
      Set<Long> touched = this.removeWhere(decal -> cavity.contains(decal.anchor()), chunksOf(cavity));
      this.changed(touched);
      return before - this.count(chunksOf(cavity));
   }

   public void filled(BlockPos pos) {
      this.changed(this.removeWhere(decal -> decal.anchor().equals(pos), Set.of(chunkOf(pos))));
   }

   public void broken(BlockPos pos) {
      Set<Long> chunks = new HashSet<>();

      for (Direction direction : Direction.values()) {
         chunks.add(chunkOf(pos.relative(direction)));
      }

      this.changed(this.removeWhere(decal -> {
         for (Direction directionx : Direction.values()) {
            if (decal.restsOn(directionx) && decal.anchor().relative(directionx).equals(pos)) {
               return true;
            }
         }

         return false;
      }, chunks));
   }

   private int count(Collection<Long> chunks) {
      return chunks.stream().mapToInt(chunk -> this.chunks.getOrDefault(chunk, List.of()).size()).sum();
   }

   private Set<Long> removeWhere(Predicate<Decal> condition, Collection<Long> chunks) {
      Set<Long> touched = new HashSet<>();

      for (long chunk : chunks) {
         List<Decal> decals = this.chunks.get(chunk);
         if (decals != null && decals.removeIf(condition)) {
            touched.add(chunk);
            if (decals.isEmpty()) {
               this.chunks.remove(chunk);
            }
         }
      }

      return touched;
   }

   private void changed(Set<Long> chunks) {
      if (!chunks.isEmpty()) {
         this.setDirty();

         for (long chunk : chunks) {
            ChunkPos pos = new ChunkPos(chunk);
            if (this.level.hasChunk(pos.x, pos.z)) {
               ClutterNetwork.sendChunk(this.level.getChunk(pos.x, pos.z), this.in(pos));
            }
         }
      }
   }

   private static long chunkOf(BlockPos pos) {
      return ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
   }

   private static Set<Long> chunksOf(Set<BlockPos> cells) {
      Set<Long> chunks = new HashSet<>();

      for (BlockPos cell : cells) {
         chunks.add(chunkOf(cell));
      }

      return chunks;
   }

   private static ClutterData load(ServerLevel level, CompoundTag tag) {
      ClutterData data = new ClutterData(level);

      for (Tag entry : tag.getList("Chunks", 10)) {
         CompoundTag chunk = (CompoundTag)entry;
         List<Decal> decals = new ArrayList<>();

         for (Tag decal : chunk.getList("Decals", 10)) {
            decals.add(Decal.load((CompoundTag)decal));
         }

         if (!decals.isEmpty()) {
            data.chunks.put(chunk.getLong("Pos"), decals);
         }
      }

      return data;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      ListTag chunks = new ListTag();
      this.chunks.forEach((pos, decals) -> {
         CompoundTag chunk = new CompoundTag();
         chunk.putLong("Pos", pos);
         ListTag list = new ListTag();
         decals.forEach(decal -> list.add(decal.save()));
         chunk.put("Decals", list);
         chunks.add(chunk);
      });
      tag.put("Chunks", chunks);
      return tag;
   }
}

package com.concorddeco.dugout;

import com.concorddeco.network.DugoutNetwork;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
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

public class DugoutData extends SavedData {
   private static final String NAME = "concord_deco_dugouts";
   private final Map<Long, Map<BlockPos, Lining>> chunks = new HashMap<>();
   private final ServerLevel level;

   private DugoutData(ServerLevel level) {
      this.level = level;
   }

   public static DugoutData get(ServerLevel level) {
      return (DugoutData)level.getDataStorage()
         .computeIfAbsent(new Factory(() -> new DugoutData(level), (tag, registries) -> load(level, tag), null), "concord_deco_dugouts");
   }

   public List<Lining> in(ChunkPos chunk) {
      Map<BlockPos, Lining> cells = this.chunks.get(chunk.toLong());
      return cells == null ? List.of() : List.copyOf(cells.values());
   }

   public boolean isEmpty() {
      return this.chunks.isEmpty();
   }

   @Nullable
   public Lining at(BlockPos cell) {
      Map<BlockPos, Lining> cells = this.chunks.get(chunkOf(cell));
      return cells == null ? null : cells.get(cell);
   }

   public void replace(Set<BlockPos> cavity, List<Lining> linings) {
      Set<Long> touched = this.removeAll(cavity);

      for (Lining lining : linings) {
         long chunk = chunkOf(lining.cell());
         this.chunks.computeIfAbsent(chunk, key -> new LinkedHashMap<>()).put(lining.cell(), lining);
         touched.add(chunk);
      }

      this.changed(touched);
   }

   public int clear(Set<BlockPos> cavity) {
      int count = 0;

      for (BlockPos cell : cavity) {
         if (this.at(cell) != null) {
            count++;
         }
      }

      this.changed(this.removeAll(cavity));
      return count;
   }

   public void broken(BlockPos pos) {
      Set<Long> touched = new HashSet<>();

      for (Direction direction : Direction.values()) {
         BlockPos cell = pos.relative(direction);
         Lining lining = this.at(cell);
         if (lining != null && lining.lined(direction.getOpposite())) {
            Lining left = lining.without(direction.getOpposite());
            Map<BlockPos, Lining> cells = this.chunks.get(chunkOf(cell));
            if (left == null) {
               cells.remove(cell);
            } else {
               cells.put(cell, left);
            }

            touched.add(chunkOf(cell));
         }
      }

      this.changed(touched);
   }

   private Set<Long> removeAll(Collection<BlockPos> cells) {
      Set<Long> touched = new HashSet<>();

      for (BlockPos cell : cells) {
         long chunk = chunkOf(cell);
         Map<BlockPos, Lining> linings = this.chunks.get(chunk);
         if (linings != null && linings.remove(cell) != null) {
            touched.add(chunk);
            if (linings.isEmpty()) {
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
               DugoutNetwork.sendChunk(this.level.getChunk(pos.x, pos.z), this.in(pos));
            }
         }
      }
   }

   private static long chunkOf(BlockPos pos) {
      return ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
   }

   private static DugoutData load(ServerLevel level, CompoundTag tag) {
      DugoutData data = new DugoutData(level);

      for (Tag entry : tag.getList("Chunks", 10)) {
         CompoundTag chunk = (CompoundTag)entry;
         Map<BlockPos, Lining> cells = new LinkedHashMap<>();

         for (Tag lining : chunk.getList("Cells", 10)) {
            Lining loaded = Lining.load((CompoundTag)lining);
            cells.put(loaded.cell(), loaded);
         }

         if (!cells.isEmpty()) {
            data.chunks.put(chunk.getLong("Pos"), cells);
         }
      }

      return data;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      ListTag chunks = new ListTag();
      this.chunks.forEach((pos, cells) -> {
         CompoundTag chunk = new CompoundTag();
         chunk.putLong("Pos", pos);
         ListTag list = new ListTag();
         cells.values().forEach(lining -> list.add(lining.save()));
         chunk.put("Cells", list);
         chunks.add(chunk);
      });
      tag.put("Chunks", chunks);
      return tag;
   }
}

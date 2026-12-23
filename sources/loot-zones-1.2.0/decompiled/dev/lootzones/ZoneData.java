package dev.lootzones;

import com.mojang.logging.LogUtils;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

final class ZoneData extends SavedData {
   private static final Factory<ZoneData> FACTORY = new Factory(ZoneData::new, ZoneData::load);
   final Map<UUID, Zone> zones = new LinkedHashMap<>();
   final CompoundTag presets = new CompoundTag();
   long epoch;
   long presetRevision;
   final Set<BlockPos> markers = new LinkedHashSet<>();
   final Set<ChunkPos> pending = new LinkedHashSet<>();
   private final Queue<BlockPos> removal = new ArrayDeque<>();
   private final ListTag unavailable = new ListTag();
   private final ArrayDeque<Placement> jobs = new ArrayDeque<>();

   static ZoneData get(ServerLevel var0) {
      return (ZoneData)var0.getDataStorage().computeIfAbsent(FACTORY, "lootzones");
   }

   private static ZoneData load(CompoundTag var0, Provider var1) {
      ZoneData var2 = new ZoneData();
      var2.presetRevision = var0.getLong("presetRevision");
      var2.presets.merge(var0.getCompound("presets"));
      var2.epoch = var0.getLong("epoch");

      for (Tag var4 : var0.getList("zones", 10)) {
         CompoundTag var5 = (CompoundTag)var4;
         Zone var6 = Zone.read(var5, var1);
         if (var6 == null) {
            var2.unavailable.add(var5);
         } else {
            for (long var10 : var5.getLongArray("anchors")) {
               BlockPos var12 = BlockPos.of(var10);
               if (var6.contains(var12)) {
                  var6.anchors.add(var12);
               }
            }

            var2.zones.put(var6.id, var6);
         }
      }

      return var2;
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      ListTag var3 = this.unavailable.copy();

      for (Zone var5 : this.zones.values()) {
         CompoundTag var6 = var5.write(var2);
         var6.putLongArray("anchors", var5.anchors.stream().mapToLong(BlockPos::asLong).toArray());
         var3.add(var6);
      }

      var1.put("zones", var3);
      var1.putLong("presetRevision", this.presetRevision);
      var1.put("presets", this.presets.copy());
      var1.putLong("epoch", this.epoch);
      return var1;
   }

   boolean running(UUID var1) {
      return this.jobs.stream().anyMatch(var1x -> var1x.zone.id.equals(var1));
   }

   void start(ServerLevel var1, Zone var2, ServerPlayer var3, boolean var4) {
      this.jobs.add(new Placement(var1, var2, var3, var4));
   }

   void purge() {
      this.jobs.clear();
      this.epoch++;

      for (Zone var2 : this.zones.values()) {
         var2.anchors.clear();
         var2.loot.enabled = false;
         var2.revision++;
      }

      for (Tag var5 : this.unavailable) {
         CompoundTag var3 = (CompoundTag)var5;
         var3.remove("anchors");
         var3.getCompound("loot").putBoolean("enabled", false);
      }

      this.removal.addAll(this.markers);
      this.setDirty();
   }

   private void updateMarkers(ServerLevel var1) {
      Iterator var2 = this.pending.iterator();

      for (int var3 = 0; var3 < 16 && var2.hasNext(); var3++) {
         ChunkPos var4 = (ChunkPos)var2.next();
         var2.remove();
         LevelChunk var5 = var1.getChunkSource().getChunkNow(var4.x, var4.z);
         if (var5 != null) {
            for (BlockPos var7 : var5.getBlockEntitiesPos()) {
               BlockEntity var8 = var5.getBlockEntity(var7);
               if (var8 != null && var8.getPersistentData().hasUUID("lootzones:owner")) {
                  this.markers.add(var7);
                  if (var8.getPersistentData().getLong("lootzones:birth") < this.epoch) {
                     this.removal.add(var7);
                  }
               }
            }
         }
      }

      for (int var9 = 0; var9 < 16 && !this.removal.isEmpty(); var9++) {
         BlockPos var10 = this.removal.remove();
         if (var1.hasChunkAt(var10)) {
            BlockEntity var11 = var1.getBlockEntity(var10);
            if (var11 != null && var11.getPersistentData().hasUUID("lootzones:owner") && var11.getPersistentData().getLong("lootzones:birth") < this.epoch) {
               var1.removeBlockEntity(var10);
               var1.removeBlock(var10, false);
               this.markers.remove(var10);
            }
         }
      }
   }

   long[] visible(ServerPlayer var1) {
      ServerLevel var2 = var1.serverLevel();
      return this.markers.stream().filter(var2x -> var2x.closerThan(var1.blockPosition(), 256.0) && var2.hasChunkAt(var2x)).filter(var1x -> {
         BlockEntity var2x = var2.getBlockEntity(var1x);
         return var2x != null && var2x.getPersistentData().hasUUID("lootzones:owner");
      }).limit(16384L).mapToLong(BlockPos::asLong).toArray();
   }

   void tick(ServerLevel var1) {
      this.updateMarkers(var1);
      long var2 = var1.getGameTime();
      if (var2 % 20L == 0L) {
         for (Zone var5 : this.zones.values()) {
            if (var5.loot.enabled && var2 >= var5.loot.nextTick && !this.running(var5.id)) {
               this.start(var1, var5, null, true);
            }
         }
      }

      Placement var11 = this.jobs.poll();
      if (var11 != null) {
         label67: {
            try {
               if (var11.step(var1)) {
                  break label67;
               }

               this.jobs.add(var11);
            } catch (RuntimeException var9) {
               LogUtils.getLogger().warn("Loot placement failed for {}", var11.zone.id, var9);
               var11.error = "Контейнер несовместим. Подробности в журнале.";
               break label67;
            } finally {
               this.setDirty();
            }

            return;
         }

         var11.zone.loot.resetClock(var2);
         var11.report(var1);
      }
   }
}

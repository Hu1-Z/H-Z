package dev.lootchest.admin;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

final class SoundPadLoops extends SavedData {
   static final int RADIUS = 16;
   private static final Factory<SoundPadLoops> FACTORY = new Factory(SoundPadLoops::new, SoundPadLoops::load, null);
   private static final Map<ServerPlayer, SoundPadLoops.Hearing> HEARING = new WeakHashMap<>();
   private final Map<Long, Map<BlockPos, SoundPadLoops.Loop>> byChunk = new HashMap<>();

   static SoundPadLoops get(ServerLevel var0) {
      return (SoundPadLoops)var0.getDataStorage().computeIfAbsent(FACTORY, "lootchestadmin_sound_loops");
   }

   void place(BlockPos var1, SoundPadLoops.Loop var2) {
      this.put(var1, var2);
      this.setDirty();
   }

   private void put(BlockPos var1, SoundPadLoops.Loop var2) {
      this.byChunk.computeIfAbsent(ChunkPos.asLong(var1), var0 -> new HashMap<>()).put(var1.immutable(), var2);
   }

   boolean remove(BlockPos var1) {
      long var2 = ChunkPos.asLong(var1);
      Map var4 = this.byChunk.get(var2);
      if (var4 != null && var4.remove(var1) != null) {
         if (var4.isEmpty()) {
            this.byChunk.remove(var2);
         }

         this.setDirty();
         return true;
      } else {
         return false;
      }
   }

   private Map<BlockPos, SoundPadLoops.Loop> near(ServerPlayer var1) {
      if (this.byChunk.isEmpty()) {
         return Map.of();
      }

      ChunkPos var2 = var1.chunkPosition();
      HashMap var3 = new HashMap();

      for (int var4 = var2.x - 1; var4 <= var2.x + 1; var4++) {
         for (int var5 = var2.z - 1; var5 <= var2.z + 1; var5++) {
            Map var6 = this.byChunk.get(ChunkPos.asLong(var4, var5));
            if (var6 != null) {
               var6.forEach((var2x, var3x) -> {
                  if (var3x.volume() > 0 && var1.distanceToSqr(Vec3.atCenterOf(var2x)) <= 256.0) {
                     var3.put(var2x, var3x);
                  }
               });
            }
         }
      }

      return var3;
   }

   static void sync(ServerPlayer var0) {
      ServerLevel var1 = var0.serverLevel();
      ResourceKey var2 = var1.dimension();
      Map var3 = get(var1).near(var0);
      SoundPadLoops.Hearing var4 = HEARING.remove(var0);
      if (var4 != null && !var4.dimension().equals(var2)) {
         var4.loops().keySet().forEach(var2x -> send(var0, var4.dimension(), var2x, null));
      }

      Map var5 = var4 != null && var4.dimension().equals(var2) ? var4.loops() : Map.of();
      var5.keySet().forEach(var3x -> {
         if (!var3.containsKey(var3x)) {
            send(var0, var2, var3x, null);
         }
      });
      var3.forEach((var3x, var4x) -> {
         if (!var4x.equals(var5.get(var3x))) {
            send(var0, var2, var3x, var4x);
         }
      });
      if (!var3.isEmpty()) {
         HEARING.put(var0, new SoundPadLoops.Hearing(var2, var3));
      }
   }

   private static void send(ServerPlayer var0, ResourceKey<Level> var1, BlockPos var2, SoundPadLoops.Loop var3) {
      CompoundTag var4 = new CompoundTag();
      var4.putString("screen", "sound_loop");
      var4.putString("dimension", var1.location().toString());
      var4.putLong("pos", var2.asLong());
      if (var3 != null) {
         var4.putString("sound", var3.sound().toString());
         var4.putInt("volume", var3.volume());
      }

      PacketDistributor.sendToPlayer(var0, new LootPackets.Reply(var4), new CustomPacketPayload[0]);
   }

   private static SoundPadLoops load(CompoundTag var0, Provider var1) {
      SoundPadLoops var2 = new SoundPadLoops();

      for (Tag var4 : var0.getList("loops", 10)) {
         CompoundTag var5 = (CompoundTag)var4;
         ResourceLocation var6 = ResourceLocation.tryParse(var5.getString("sound"));
         if (var6 != null && var5.contains("pos", 4)) {
            var2.put(BlockPos.of(var5.getLong("pos")), new SoundPadLoops.Loop(var6, Math.clamp(var5.getInt("volume"), 0, 300)));
         }
      }

      return var2;
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      ListTag var3 = new ListTag();
      this.byChunk.values().forEach(var1x -> var1x.forEach((var1xx, var2x) -> {
         CompoundTag var3x = new CompoundTag();
         var3x.putLong("pos", var1xx.asLong());
         var3x.putString("sound", var2x.sound().toString());
         var3x.putInt("volume", var2x.volume());
         var3.add(var3x);
      }));
      var1.put("loops", var3);
      return var1;
   }

   private record Hearing(ResourceKey<Level> dimension, Map<BlockPos, SoundPadLoops.Loop> loops) {
   }

   record Loop(ResourceLocation sound, int volume) {
   }
}

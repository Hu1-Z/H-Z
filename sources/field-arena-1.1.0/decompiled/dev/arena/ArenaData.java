package dev.arena;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

final class ArenaData extends SavedData {
   final Map<BlockPos, Arena> matches = new LinkedHashMap<>();
   private final CompoundTag drafts = new CompoundTag();
   private final Map<UUID, BlockPos> returns = new LinkedHashMap<>();

   static ArenaData get(ServerLevel var0) {
      return (ArenaData)var0.getDataStorage().computeIfAbsent(new Factory(ArenaData::new, ArenaData::load), "fieldarena");
   }

   private static ArenaData load(CompoundTag var0, Provider var1) {
      ArenaData var2 = new ArenaData();

      for (Tag var4 : var0.getList("matches", 10)) {
         Arena var5 = Arena.load((CompoundTag)var4);
         var2.matches.put(var5.center, var5);
      }

      var2.drafts.merge(var0.getCompound("drafts"));

      for (Tag var7 : var0.getList("returns", 10)) {
         CompoundTag var8 = (CompoundTag)var7;
         var2.returns.put(var8.getUUID("player"), BlockPos.of(var8.getLong("base")));
      }

      return var2;
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      ListTag var3 = new ListTag();
      this.matches.values().forEach(var1x -> var3.add(var1x.write()));
      var1.put("matches", var3);
      var1.put("drafts", this.drafts.copy());
      ListTag var4 = new ListTag();
      this.returns.forEach((var1x, var2x) -> {
         CompoundTag var3x = new CompoundTag();
         var3x.putUUID("player", var1x);
         var3x.putLong("base", var2x.asLong());
         var4.add(var3x);
      });
      var1.put("returns", var4);
      return var1;
   }

   CompoundTag draft(BlockPos var1, ServerPlayer var2) {
      return this.drafts.getCompound(Long.toString(var1.asLong())).getCompound(var2.getStringUUID());
   }

   void storeDraft(BlockPos var1, ServerPlayer var2, CompoundTag var3) {
      ListTag var4 = var3.getList("fields", 8);
      if (var4.size() == 10) {
         for (int var5 = 0; var5 < var4.size(); var5++) {
            if (!var4.getString(var5).matches("-?[0-9]{0,9}|[0-9]{10}")) {
               return;
            }
         }

         CompoundTag var8 = new CompoundTag();
         var8.put("fields", var4.copy());
         var8.putBoolean("cp", var3.getBoolean("cp"));
         var8.putLong("revision", var3.getLong("revision"));
         String var6 = Long.toString(var1.asLong());
         CompoundTag var7 = this.drafts.getCompound(var6);
         var7.put(var2.getStringUUID(), var8);
         this.drafts.put(var6, var7);
         this.setDirty();
      }
   }

   void keepDrafts(BlockPos var1, long var2) {
      CompoundTag var4 = this.drafts.getCompound(Long.toString(var1.asLong()));

      for (String var6 : var4.getAllKeys()) {
         CompoundTag var7 = var4.getCompound(var6);
         if (var7.getLong("revision") == var2 - 1L) {
            var7.putLong("revision", var2);
         }
      }
   }

   void clearDrafts(BlockPos var1) {
      this.drafts.remove(Long.toString(var1.asLong()));
      this.setDirty();
   }

   void returnTeam(ServerLevel var1, Arena var2) {
      var2.players.forEach((var3, var4) -> {
         int var5 = var4.getInt("team");
         if (var5 != 0) {
            this.returns.put(var3, var5 == 1 ? var2.redSpawn : var2.blueSpawn);
            ServerPlayer var6 = var1.getServer().getPlayerList().getPlayer(var3);
            if (var6 != null) {
               this.returnPending(var1, var6);
            }
         }
      });
      this.setDirty();
   }

   boolean returnPending(ServerLevel var1, ServerPlayer var2) {
      if (!var2.isAlive()) {
         return false;
      }

      BlockPos var3 = this.returns.get(var2.getUUID());
      if (var3 == null) {
         return false;
      }

      var2.stopRiding();
      var2.teleportTo(var1, var3.getX() + 0.5, var3.getY(), var3.getZ() + 0.5, var2.getYRot(), 0.0F);
      var2.fallDistance = 0.0F;
      this.returns.remove(var2.getUUID());
      this.setDirty();
      return true;
   }

   void clearFlags(ServerLevel var1, Arena var2) {
      List var3 = List.copyOf(var2.flags.keySet());
      var2.flags.clear();

      for (BlockPos var5 : var3) {
         if (var1.getBlockState(var5).is((Block)FieldArena.FLAG.get())) {
            var1.removeBlock(var5, false);
         }
      }

      this.setDirty();
   }

   void remove(ServerLevel var1, Arena var2) {
      this.matches.remove(var2.center);
      var2.finish(var1);
      this.clearFlags(var1, var2);
      this.clearDrafts(var2.center);
   }
}

package dev.arena;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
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
   private final Map<UUID, CompoundTag> inventories = new LinkedHashMap<>();

   static ArenaData get(ServerLevel var0) {
      return (ArenaData)var0.getDataStorage().computeIfAbsent(new Factory<>(ArenaData::new, ArenaData::load), "fieldarena");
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

      for (Tag tag : var0.getList("inventories", 10)) {
         CompoundTag entry = (CompoundTag)tag;
         var2.inventories.put(entry.getUUID("player"), entry.getCompound("backup"));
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
      ListTag saved = new ListTag();
      inventories.forEach((id, backup) -> {
         CompoundTag entry = new CompoundTag();
         entry.putUUID("player", id);
         entry.put("backup", backup.copy());
         saved.add(entry);
      });
      var1.put("inventories", saved);
      return var1;
   }

   CompoundTag draft(BlockPos var1, ServerPlayer var2) {
      return this.drafts.getCompound(Long.toString(var1.asLong())).getCompound(var2.getStringUUID());
   }

   void storeDraft(BlockPos var1, ServerPlayer var2, CompoundTag var3) {
      ListTag var4 = var3.getList("fields", 8);
      if (var4.size() == 4) {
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

   private static ICuriosItemHandler curios(ServerPlayer player) {
      return CuriosApi.getCuriosInventory(player).orElseThrow(() -> new IllegalStateException("Curios inventory unavailable"));
   }

   boolean reserveInventories(ServerLevel level, List<ServerPlayer> participants) {
      Map<UUID, CompoundTag> prepared = new LinkedHashMap<>();
      // Refuse to overwrite any existing archive, including one in another dimension.
      for (ServerPlayer player : participants) {
         for (ServerLevel world : level.getServer().getAllLevels()) {
            ArenaData data = get(world);
            if (data.inventories.containsKey(player.getUUID()) || data.returns.containsKey(player.getUUID())
               || data.matches.values().stream().anyMatch(match -> match.stage == Arena.Stage.RUNNING && match.players.containsKey(player.getUUID()))) return false;
         }
         if (CuriosApi.getCuriosInventory(player).isEmpty()) return false;
      }
      for (ServerPlayer player : participants) {
         player.closeContainer();
         curios(player).handleInvalidStacks();
         CompoundTag backup = new CompoundTag();
         backup.put("inventory", player.getInventory().save(new ListTag()));
         backup.putInt("selected", player.getInventory().selected);
         backup.put("curios", curios(player).saveInventory(false));
         prepared.put(player.getUUID(), backup);
      }
      inventories.putAll(prepared);
      setDirty();
      // Persist the snapshots BEFORE any item is removed.
      level.getDataStorage().save();
      for (ServerPlayer player : participants) {
         clearInventory(player);
      }
      level.getServer().getPlayerList().saveAll();
      return true;
   }

   private static void clearInventory(ServerPlayer player) {
      player.closeContainer();
      ICuriosItemHandler handler = curios(player);
      handler.saveInventory(true);
      // Flush any queued invalid stacks before clearing vanilla slots.
      handler.handleInvalidStacks();
      player.getInventory().clearContent();
      player.inventoryMenu.setCarried(ItemStack.EMPTY);
      player.inventoryMenu.broadcastChanges();
      player.getInventory().setChanged();
   }

   void returnTeam(ServerLevel level, Arena arena) {
      arena.players.forEach((id, entry) -> {
         int team = entry.getInt("team");
         if (team != 0) {
            BlockPos pos = team == 1 ? arena.redSpawn : arena.blueSpawn;
            returns.put(id, pos == null ? arena.center.above() : pos);
         }
      });
      // Restore only from a later player tick/respawn, not inside LivingDeathEvent.
      setDirty();
   }

   boolean returnPending(ServerLevel level, ServerPlayer player) {
      if (!player.isAlive() || player.getHealth() <= 0) return false;
      UUID id = player.getUUID();
      BlockPos pos = returns.get(id);
      CompoundTag backup = inventories.get(id);
      if (pos == null) {
         // Recovery for a saved archive whose match no longer exists (e.g. interrupted start).
         if (backup == null || matches.values().stream().anyMatch(a -> a.stage == Arena.Stage.RUNNING && a.players.containsKey(id))) return false;
      }
      if (backup != null) {
         if (CuriosApi.getCuriosInventory(player).isEmpty()) return false;
         ICuriosItemHandler handler = curios(player);
         // Decode the entire archive before touching the current inventory.
         ListTag savedCurios = backup.getList("curios", 10);
         for (Tag tag : savedCurios) {
            CompoundTag entry = (CompoundTag)tag;
            decodeStacks(player, entry.getCompound("Stacks"));
            decodeStacks(player, entry.getCompound("Cosmetics"));
         }
         clearInventory(player);
         player.getInventory().load(backup.getList("inventory", 10));
         player.getInventory().selected = backup.getInt("selected");
         for (Tag tag : savedCurios) {
            CompoundTag entry = (CompoundTag)tag;
            var slots = handler.getStacksHandler(entry.getString("Identifier")).orElse(null);
            restoreStacks(player, decodeStacks(player, entry.getCompound("Stacks")), slots == null ? null : slots.getStacks());
            restoreStacks(player, decodeStacks(player, entry.getCompound("Cosmetics")), slots == null ? null : slots.getCosmeticStacks());
         }
         player.getInventory().setChanged();
         player.inventoryMenu.broadcastChanges();
      }
      if (pos != null) {
         player.stopRiding();
         player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), 0.0F);
         player.fallDistance = 0.0F;
      }
      level.getServer().getPlayerList().saveAll();
      returns.remove(id);
      inventories.remove(id);
      setDirty();
      level.getDataStorage().save();
      return true;
   }

   private static ItemStackHandler decodeStacks(ServerPlayer player, CompoundTag data) {
      ItemStackHandler decoded = new ItemStackHandler();
      if (!data.isEmpty()) decoded.deserializeNBT(player.registryAccess(), data);
      return decoded;
   }

   private static void restoreStacks(ServerPlayer player, ItemStackHandler saved, IItemHandlerModifiable target) {
      for (int i = 0; i < saved.getSlots(); i++) {
         ItemStack item = saved.getStackInSlot(i).copy();
         if (item.isEmpty()) continue;
         if (target != null && i < target.getSlots() && target.getStackInSlot(i).isEmpty()) {
            target.setStackInSlot(i, item);
         } else if (!player.addItem(item)) {
            // Preserve originals if a Curios slot is no longer available.
            player.drop(item, false);
         }
      }
   }

   void clearMarkers(ServerLevel level, Arena arena) {
      BlockPos red = arena.redSpawn, blue = arena.blueSpawn;
      arena.redSpawn = arena.blueSpawn = null;
      if (red != null && level.getBlockState(red).is(FieldArena.RED_SPAWN.get())) level.removeBlock(red, false);
      if (blue != null && level.getBlockState(blue).is(FieldArena.BLUE_SPAWN.get())) level.removeBlock(blue, false);
      setDirty();
   }

   void clearFlags(ServerLevel var1, Arena var2) {
      List<BlockPos> var3 = List.copyOf(var2.flags.keySet());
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
      this.clearMarkers(var1, var2);
      this.clearDrafts(var2.center);
   }
}

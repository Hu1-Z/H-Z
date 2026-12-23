package dev.arena;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

final class Arena {
   static final int RED = 1;
   static final int BLUE = 2;
   final BlockPos center;
   BlockPos redSpawn;
   BlockPos blueSpawn;
   final boolean cp;
   final int radius;
   final int seconds;
   final int points;
   final int reward;
   final Map<UUID, CompoundTag> players = new LinkedHashMap<>();
   final Map<BlockPos, CompoundTag> flags = new LinkedHashMap<>();
   Set<BlockPos> restoreFlags;
   Arena.Stage stage = Arena.Stage.READY;
   int red;
   int blue;
   int ticks;
   long revision;

   Arena(CompoundTag var1) {
      this.center = BlockPos.of(var1.getLong("center"));
      this.redSpawn = var1.contains("redSpawn") ? BlockPos.of(var1.getLong("redSpawn")) : null;
      this.blueSpawn = var1.contains("blueSpawn") ? BlockPos.of(var1.getLong("blueSpawn")) : null;
      this.cp = var1.getBoolean("cp");
      this.radius = var1.getInt("radius");
      this.seconds = var1.getInt("seconds");
      this.points = var1.getInt("points");
      this.reward = var1.getInt("reward");
      this.red = this.blue = this.cp ? 0 : this.points;
      this.ticks = this.seconds * 20;
   }

   static Arena load(CompoundTag var0) {
      Arena var1 = new Arena(var0);
      var1.red = var0.getInt("red");
      var1.blue = var0.getInt("blue");
      var1.ticks = var0.getInt("ticks");
      var1.revision = var0.getLong("revision");
      var1.stage = Arena.Stage.valueOf(var0.getString("stage"));

      for (Tag var3 : var0.getList("players", 10)) {
         CompoundTag var4 = (CompoundTag)var3;
         var1.players.put(var4.getUUID("id"), var4);
      }

      for (Tag var6 : var0.getList("flags", 10)) {
         CompoundTag var7 = (CompoundTag)var6;
         var1.flags.put(BlockPos.of(var7.getLong("pos")), var7);
      }

      if (!var1.flags.isEmpty()) {
         var1.restoreFlags = new HashSet<>(var1.flags.keySet());
      }

      return var1;
   }

   CompoundTag write() {
      CompoundTag var1 = new CompoundTag();
      var1.putLong("center", this.center.asLong());
      if (this.redSpawn != null) var1.putLong("redSpawn", this.redSpawn.asLong());
      if (this.blueSpawn != null) var1.putLong("blueSpawn", this.blueSpawn.asLong());
      var1.putBoolean("cp", this.cp);
      var1.putInt("radius", this.radius);
      var1.putInt("seconds", this.seconds);
      var1.putInt("points", this.points);
      var1.putInt("reward", this.reward);
      var1.putString("stage", this.stage.name());
      var1.putInt("red", this.red);
      var1.putInt("blue", this.blue);
      var1.putInt("ticks", this.ticks);
      var1.putLong("revision", this.revision);
      ListTag var2 = new ListTag();
      this.players.values().forEach(var1x -> var2.add(var1x.copy()));
      var1.put("players", var2);
      ListTag var3 = new ListTag();
      this.flags.values().forEach(var1x -> var3.add(var1x.copy()));
      var1.put("flags", var3);
      return var1;
   }

   boolean contains(Vec3 var1) {
      double var2 = var1.x - this.center.getX() - 0.5;
      double var4 = var1.z - this.center.getZ() - 0.5;
      return var2 * var2 + var4 * var4 <= (double)this.radius * this.radius;
   }

   boolean overlaps(Arena var1) {
      double var2 = (double)this.center.getX() - var1.center.getX();
      double var4 = (double)this.center.getZ() - var1.center.getZ();
      return Math.hypot(var2, var4) <= this.radius + var1.radius;
   }

   boolean validSpawn(ServerLevel var1, BlockPos var2) {
      return var2 != null && var1.hasChunkAt(var2) && this.contains(Vec3.atCenterOf(var2))
         && var1.isInWorldBounds(var2.above())
         && var1.getWorldBorder().isWithinBounds(var2)
         && var1.getBlockState(var2.below()).isFaceSturdy(var1, var2.below(), Direction.UP)
         && var1.getBlockState(var2).getCollisionShape(var1, var2).isEmpty()
         && var1.getBlockState(var2.above()).getCollisionShape(var1, var2.above()).isEmpty()
         && var1.getFluidState(var2).isEmpty();
   }

   boolean validSettings() {
      return this.radius >= 4
         && this.radius <= 2048
         && this.seconds >= 1
         && this.seconds <= 86400
         && this.points >= (this.cp ? 1 : 0)
         && this.points <= 10000000
         && this.reward >= 0
         && this.reward <= 10000;
   }

   boolean validMarker(ServerLevel level, BlockPos pos, int team) {
      return validSpawn(level, pos) && level.getBlockState(pos).is(team == RED ? FieldArena.RED_SPAWN.get() : FieldArena.BLUE_SPAWN.get());
   }

   boolean valid(ServerLevel level) {
      return validSettings() && validMarker(level, redSpawn, RED) && validMarker(level, blueSpawn, BLUE) && !redSpawn.equals(blueSpawn);
   }

   void addFlag(BlockPos var1) {
      CompoundTag var2 = new CompoundTag();
      var2.putLong("pos", var1.asLong());
      this.flags.put(var1.immutable(), var2);
      int var3 = 0;

      for (CompoundTag var5 : this.flags.values()) {
         var5.putString("label", String.valueOf((char)(65 + var3++)));
      }
   }

   List<ServerPlayer> inside(ServerLevel var1) {
      return var1.players().stream().filter(var1x -> var1x.isAlive() && !var1x.isSpectator() && this.contains(var1x.position())).toList();
   }

   int team(ServerPlayer var1) {
      CompoundTag var2 = this.players.get(var1.getUUID());
      return var2 == null ? 0 : var2.getInt("team");
   }

   void assign(ServerLevel var1, boolean var2) {
      this.clear(var1);
      this.players.clear();
      ArrayList<ServerPlayer> var3 = new ArrayList<>(this.inside(var1));
      Collections.shuffle(var3);
      this.stage = var2 ? Arena.Stage.CHOOSING : Arena.Stage.READY;

      for (ServerPlayer var5 : var3) {
         CompoundTag var6 = new CompoundTag();
         var6.putUUID("id", var5.getUUID());
         var6.putString("name", var5.getGameProfile().getName());
         var6.putInt("team", var2 ? 0 : 1 + this.players.size() % 2);
         this.players.put(var5.getUUID(), var6);
         if (var2) {
            FieldArena.send(var5, "choose", this.write());
         }
      }
   }

   void spawn(ServerPlayer var1, ServerLevel var2) {
      if (this.team(var1) != 0) {
         BlockPos var3 = this.team(var1) == 1 ? this.redSpawn : this.blueSpawn;
         if (var3 == null) return;
         var1.stopRiding();
         var1.teleportTo(var2, var3.getX() + 0.5, var3.getY(), var3.getZ() + 0.5, var1.getYRot(), 0.0F);
         var1.fallDistance = 0.0F;
      }
   }

   boolean start(ServerLevel level) {
      List<ServerPlayer> participants = inside(level);
      if (!valid(level) || participants.isEmpty()) return false;
      if (cp && (flags.isEmpty() || flags.keySet().stream().anyMatch(pos -> !level.getBlockState(pos).is(FieldArena.FLAG.get())))) return false;
      // A lone player can start immediately, or retain their manually chosen side.
      if (participants.size() == 1 && (players.size() != 1 || team(participants.getFirst()) == 0)) {
         ServerPlayer p = participants.getFirst();
         players.clear();
         CompoundTag entry = new CompoundTag();
         entry.putUUID("id", p.getUUID());
         entry.putString("name", p.getGameProfile().getName());
         entry.putInt("team", RED);
         players.put(p.getUUID(), entry);
      }
      if (participants.size() != players.size() || participants.stream().anyMatch(p -> team(p) == 0)) return false;
      if (participants.size() > 1 && (participants.stream().noneMatch(p -> team(p) == RED) || participants.stream().noneMatch(p -> team(p) == BLUE))) return false;
      ArenaData data = ArenaData.get(level);
      if (!data.reserveInventories(level, participants)) return false;
      stage = Stage.RUNNING;
      data.setDirty();
      level.getDataStorage().save();
      participants.forEach(p -> spawn(p, level));
      broadcast(level);
      return true;
   }

   void award(int var1, int var2) {
      if (var1 == 1) {
         this.red += var2;
      }

      if (var1 == 2) {
         this.blue += var2;
      }
   }

   void death(ServerLevel var1, ServerPlayer var2, ServerPlayer var3) {
      if (this.stage == Arena.Stage.RUNNING && this.team(var2) != 0 && this.contains(var2.position())) {
         CompoundTag var4 = this.players.get(var2.getUUID());
         var4.putInt("deaths", var4.getInt("deaths") + 1);
         if (var3 != null && this.team(var3) != 0 && this.team(var3) != this.team(var2) && this.contains(var3.position())) {
            CompoundTag var5 = this.players.get(var3.getUUID());
            var5.putInt("kills", var5.getInt("kills") + 1);
            this.award(this.team(var3), 10);
            ItemStack var6 = new ItemStack(Items.DIAMOND);
            if (!var3.addItem(var6)) {
               var3.drop(var6, false);
            }
         }

         if (this.won()) {
            this.finish(var1);
         } else {
            this.broadcast(var1);
         }
      }
   }

   private boolean won() {
      return this.cp && Math.max(this.red, this.blue) >= this.points;
   }

   private void capture(ServerLevel var1) {
      for (Entry<BlockPos, CompoundTag> var3 : this.flags.entrySet()) {
         CompoundTag var4 = (CompoundTag)var3.getValue();
         Vec3 var5 = Vec3.atCenterOf((Vec3i)var3.getKey());
         int var6 = 0;

         for (ServerPlayer var8 : var1.players()) {
            if (var8.isAlive() && !var8.isSpectator() && var5.distanceToSqr(var8.position()) <= 9.0) {
               var6 |= this.team(var8);
            }
         }

         int var9 = var4.getInt("owner");
         if (var6 != 3) {
            if (var6 != 0 && var6 != var9) {
               int var10 = var4.getInt("challenger") == var6 ? var4.getInt("progress") + 1 : 1;
               var4.putInt("challenger", var6);
               if (var10 >= 100) {
                  var9 = var6;
                  var4.putInt("owner", var9);
                  FlagBlock.setOwner(var1, (BlockPos)var3.getKey(), var9);
                  var4.putInt("held", -1);
                  var10 = 0;
               }

               var4.putInt("progress", var10);
            } else {
               var4.putInt("progress", 0);
            }
         }

         if (var9 > 0) {
            int var11 = var4.getInt("held") + 1;
            if (var11 == 100) {
               this.award(var9, this.reward);
            }

            var4.putInt("held", var11 % 100);
         }
      }
   }

   void tick(ServerLevel var1) {
      if (this.stage == Arena.Stage.RUNNING) {
         if (this.cp) {
            this.capture(var1);
         }

         if (--this.ticks <= 0 || this.won()) {
            this.finish(var1);
         } else if (this.ticks % 20 == 0) {
            this.broadcast(var1);
         }
      }
   }

   void broadcast(ServerLevel var1) {
      CompoundTag var2 = this.write();

      for (ServerPlayer var4 : var1.players()) {
         if (this.players.containsKey(var4.getUUID())) {
            FieldArena.send(var4, "hud", var2);
         }
      }
   }

   void clear(ServerLevel var1) {
      for (ServerPlayer var3 : var1.players()) {
         if (this.players.containsKey(var3.getUUID())) {
            FieldArena.send(var3, "clear", new CompoundTag());
         }
      }
   }

   void finish(ServerLevel var1) {
      if (this.stage == Arena.Stage.RUNNING) {
         this.stage = Arena.Stage.ENDED;
         ArenaData.get(var1).returnTeam(var1, this);
         String var2 = this.red == this.blue ? "Ничья" : (this.red > this.blue ? "Победили красные" : "Победили синие");

         for (ServerPlayer var4 : var1.players()) {
            if (this.players.containsKey(var4.getUUID()) || FieldArena.admin(var4)) {
               var4.sendSystemMessage(Component.literal(var2 + "   " + this.red + " : " + this.blue));
            }
         }
      }

      this.stage = Arena.Stage.ENDED;
      this.revision++;
      this.clear(var1);
   }

   enum Stage {
      FLAGS,
      READY,
      CHOOSING,
      RUNNING,
      ENDED;
   }
}

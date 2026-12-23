package dev.lootchest.admin;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;

final class SoundPad {
   private static final int USE_COOLDOWN = 8;
   private static final Map<ServerPlayer, SoundPad.Session> SESSIONS = new WeakHashMap<>();

   static void handle(ServerPlayer var0, CompoundTag var1) {
      if (!LootChestAdmin.holdsTool(var0)) {
         if (!var1.getString("action").equals("sound_target")) {
            message(var0, "hold_tool");
         }
      } else {
         SoundPad.Session var2 = session(var0);
         String var3 = var1.getString("action");
         if (var3.equals("sound_target")) {
            if ((var2.armed != null || var2.removeMode) && var1.contains("pos", 4)) {
               BlockPos var8 = BlockPos.of(var1.getLong("pos"));
               ServerLevel var9 = var0.serverLevel();
               if (var9.isInWorldBounds(var8) && var9.hasChunkAt(var8) && !var9.getBlockState(var8).isAir() && var9.mayInteract(var0, var8)) {
                  useArmed(var0, var8);
               } else {
                  message(var0, "target_unavailable");
               }
            }
         } else if (var3.equals("sound_open")) {
            open(var0, var2);
         } else if (var3.equals("sound_stop")) {
            var2.scheduled = null;
            stop(var0);
            sendStatus(var0, "sound_stopped");
         } else if (var3.equals("sound_disarm")) {
            var2.armed = null;
            var2.removeMode = false;
            var2.scheduled = null;
            SoundPadData.get(var0.server).select(var0.getUUID(), null, false);
            sync(var0);
            open(var0, var2);
         } else if (var3.equals("sound_remove_arm")) {
            var2.removeMode = true;
            sync(var0);
            sendStatus(var0, "sound_armed");
            message(var0, "remove_hint");
         } else {
            String var4 = var1.getString("id");
            SoundPadCatalog.Clip var5 = SoundPadCatalog.read().stream().filter(var1x -> var1x.id().toString().equals(var4)).findFirst().orElse(null);
            if (var5 == null) {
               message(var0, "missing");
            } else {
               SoundPadData.Settings var6 = SoundPadData.Settings.read(var1);
               SoundPadData.get(var0.server).set(var4, var6);
               if (!var3.equals("sound_arm") && !var3.equals("sound_arm_loop")) {
                  sendStatus(var0, "sound_saved");
               } else {
                  boolean var7 = var3.equals("sound_arm_loop");
                  var2.armed = new SoundPad.Armed(var5.id(), var5.name(), var7);
                  var2.removeMode = false;
                  SoundPadData.get(var0.server).select(var0.getUUID(), var4, var7);
                  sync(var0);
                  sendStatus(var0, "sound_armed");
                  message(var0, var7 ? "loop_hint" : "armed_hint", var5.name());
               }
            }
         }
      }
   }

   static void onLogin(PlayerLoggedInEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1 && var1.hasPermissions(2)) {
         sync(var1);
      }
   }

   static void syncTools(MinecraftServer var0) {
      for (ServerPlayer var2 : var0.getPlayerList().getPlayers()) {
         if (var2.hasPermissions(2)) {
            sync(var2);
         }
      }
   }

   private static SoundPad.Session session(ServerPlayer var0) {
      return SESSIONS.computeIfAbsent(
         var0,
         var0x -> {
            SoundPad.Session var1 = new SoundPad.Session();
            SoundPadData var2 = SoundPadData.get(var0x.server);
            String var3 = var2.selection(var0x.getUUID());
            if (!var3.isEmpty()) {
               SoundPadCatalog.read()
                  .stream()
                  .filter(var1x -> var1x.id().toString().equals(var3))
                  .findFirst()
                  .ifPresent(var3x -> var1.armed = new SoundPad.Armed(var3x.id(), var3x.name(), var2.isLoopSelected(var0x.getUUID())));
            }

            return var1;
         }
      );
   }

   private static void sync(ServerPlayer var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putString("screen", "sound_state");
      ResourceLocation var2 = ToolData.get(var0.server).item;
      if (var2 != null) {
         var1.putString("tool", var2.toString());
      }

      SoundPad.Armed var3 = session(var0).armed;
      var1.putBoolean("armed", var3 != null || session(var0).removeMode);
      send(var0, var1);
   }

   private static void open(ServerPlayer var0, SoundPad.Session var1) {
      SoundPadData var2 = SoundPadData.get(var0.server);
      CompoundTag var3 = new CompoundTag();
      var3.putString("screen", "soundpad");
      var3.putString("tool", ToolData.get(var0.server).item.toString());
      if (var1.armed != null) {
         var3.putString("armed", var1.armed.clip().toString());
         var3.putBoolean("loop", var1.armed.looping());
      }

      var3.putBoolean("removeMode", var1.removeMode);
      ListTag var4 = new ListTag();

      for (SoundPadCatalog.Clip var6 : SoundPadCatalog.read()) {
         String var7 = var6.id().toString();
         CompoundTag var8 = var2.get(var7).write();
         var8.putString("id", var7);
         var8.putString("name", var6.name());
         if (var6.file() != null) {
            var8.putString("filename", var6.file().getFileName().toString());
         }

         var4.add(var8);
      }

      var3.put("clips", var4);
      send(var0, var3);
   }

   static boolean useArmed(ServerPlayer var0, BlockPos var1) {
      SoundPad.Session var2 = session(var0);
      if (var2.armed == null && !var2.removeMode) {
         return false;
      }

      long var3 = var0.server.overworld().getGameTime();
      if (var3 < var2.nextUseTick) {
         return true;
      }

      var2.nextUseTick = var3 + 8L;
      if (var2.removeMode) {
         boolean var10 = removeLoop(var0.serverLevel(), var1);
         message(var0, var10 ? "loop_removed" : "loop_missing", var1.toShortString());
         return true;
      }

      if (var2.scheduled != null) {
         message(var0, "pending");
         return true;
      }

      SoundPad.Armed var5 = var2.armed;
      SoundPadData.Settings var6 = SoundPadData.get(var0.server).get(var5.clip().toString());
      long var7 = var3 + var6.delay() * 20L;
      SoundPad.Scheduled var9 = new SoundPad.Scheduled(var5, var6, var0.serverLevel().dimension(), var1.immutable(), var7);
      if (var6.delay() == 0) {
         activate(var0, var9);
      } else {
         var2.scheduled = var9;
         message(var0, "queued", var5.label(), var6.delay());
      }

      return true;
   }

   static void tick(Post var0) {
      MinecraftServer var1 = var0.getServer();
      long var2 = var1.overworld().getGameTime();

      for (ServerPlayer var5 : var1.getPlayerList().getPlayers()) {
         if (var2 % 10L == 0L) {
            SoundPadLoops.sync(var5);
         }

         SoundPad.Session var6 = SESSIONS.get(var5);
         if (var6 != null && var6.scheduled != null && var2 >= var6.scheduled.tick()) {
            SoundPad.Scheduled var7 = var6.scheduled;
            var6.scheduled = null;
            if (var5.hasPermissions(2)) {
               activate(var5, var7);
            }
         }
      }
   }

   private static void activate(ServerPlayer var0, SoundPad.Scheduled var1) {
      ServerLevel var2 = var0.server.getLevel(var1.dimension());
      if (var2 != null) {
         if (var1.sound().looping()) {
            placeLoop(var2, var1.position(), var1.sound(), var1.settings());
            message(var0, "loop_placed", var1.sound().label(), var1.position().toShortString());
         } else {
            CompoundTag var3 = new CompoundTag();
            var3.putString("screen", "sound_play");
            var3.putString("sound", var1.sound().clip().toString());
            var3.putInt("volume", var1.settings().volume());
            var3.putUUID("owner", var0.getUUID());
            var3.putLong("pos", var1.position().asLong());
            Vec3 var4 = Vec3.atCenterOf(var1.position());

            for (ServerPlayer var6 : var2.players()) {
               if (var6.distanceToSqr(var4) <= 256.0) {
                  send(var6, var3);
               }
            }

            message(var0, "played", var1.sound().label(), var1.position().toShortString());
         }
      }
   }

   private static void placeLoop(ServerLevel var0, BlockPos var1, SoundPad.Armed var2, SoundPadData.Settings var3) {
      SoundPadLoops.get(var0).place(var1, new SoundPadLoops.Loop(var2.clip(), var3.volume()));
   }

   private static boolean removeLoop(ServerLevel var0, BlockPos var1) {
      boolean var2 = SoundPadLoops.get(var0).remove(var1);

      for (SoundPad.Session var4 : SESSIONS.values()) {
         SoundPad.Scheduled var5 = var4.scheduled;
         if (var5 != null && var5.sound().looping() && var5.dimension().equals(var0.dimension()) && var5.position().equals(var1)) {
            var4.scheduled = null;
            var2 = true;
         }
      }

      return var2;
   }

   static void registerCommands(RegisterCommandsEvent var0) {
      var0.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("soundpad").requires(var0x -> var0x.hasPermission(2)))
               .then(
                  ((LiteralArgumentBuilder)Commands.literal("loop")
                        .then(Commands.literal("set").then(Commands.argument("position", BlockPosArgument.blockPos()).executes(var0x -> {
                           ServerPlayer var1 = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                           SoundPad.Armed var2 = session(var1).armed;
                           if (var2 == null) {
                              message(var1, "select_hint");
                              return 0;
                           } else {
                              BlockPos var3 = BlockPosArgument.getLoadedBlockPos(var0x, "position");
                              placeLoop(var1.serverLevel(), var3, var2, SoundPadData.get(var1.server).get(var2.clip().toString()));
                              message(var1, "loop_placed", var2.label(), var3.toShortString());
                              return 1;
                           }
                        }))))
                     .then(
                        Commands.literal("remove")
                           .then(
                              Commands.argument("position", BlockPosArgument.blockPos())
                                 .executes(
                                    var0x -> {
                                       BlockPos var1 = BlockPosArgument.getBlockPos(var0x, "position");
                                       boolean var2 = removeLoop(((CommandSourceStack)var0x.getSource()).getLevel(), var1);
                                       String var3 = var2 ? "sound.loop_removed" : "sound.loop_missing";
                                       ((CommandSourceStack)var0x.getSource())
                                          .sendSuccess(() -> Component.translatable("lootchestadmin." + var3, new Object[]{var1.toShortString()}), false);
                                       return var2 ? 1 : 0;
                                    }
                                 )
                           )
                     )
               )
         );
   }

   private static void stop(ServerPlayer var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putString("screen", "sound_stop");
      UUID var2 = var0.getUUID();
      var1.putUUID("owner", var2);

      for (ServerPlayer var4 : var0.server.getPlayerList().getPlayers()) {
         send(var4, var1);
      }

      message(var0, "stopped");
   }

   private static void send(ServerPlayer var0, CompoundTag var1) {
      PacketDistributor.sendToPlayer(var0, new LootPackets.Reply(var1), new CustomPacketPayload[0]);
   }

   private static void sendStatus(ServerPlayer var0, String var1) {
      CompoundTag var2 = new CompoundTag();
      var2.putString("screen", var1);
      send(var0, var2);
   }

   private static void message(ServerPlayer var0, String var1, Object... var2) {
      var0.displayClientMessage(Component.translatable("lootchestadmin.sound." + var1, var2), true);
   }

   private record Armed(ResourceLocation clip, String label, boolean looping) {
   }

   private record Scheduled(SoundPad.Armed sound, SoundPadData.Settings settings, ResourceKey<Level> dimension, BlockPos position, long tick) {
   }

   private static final class Session {
      SoundPad.Armed armed;
      SoundPad.Scheduled scheduled;
      boolean removeMode;
      long nextUseTick;
   }
}

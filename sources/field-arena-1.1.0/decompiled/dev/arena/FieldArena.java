package dev.arena;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

@Mod("fieldarena")
public final class FieldArena {
   public static final String MOD_ID = "fieldarena";
   private static final Blocks BLOCKS = DeferredRegister.createBlocks("fieldarena");
   private static final Items ITEMS = DeferredRegister.createItems("fieldarena");
   static final DeferredBlock<ArenaBlock> CONTROL = BLOCKS.register("controller", () -> new ArenaBlock(false));
   static final DeferredBlock<FlagBlock> FLAG = BLOCKS.register("flag", FlagBlock::new);
   static final DeferredBlock<SpawnMarkerBlock> RED_SPAWN = BLOCKS.register("red_spawn", () -> new SpawnMarkerBlock(Arena.RED));
   static final DeferredBlock<SpawnMarkerBlock> BLUE_SPAWN = BLOCKS.register("blue_spawn", () -> new SpawnMarkerBlock(Arena.BLUE));
   private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "fieldarena");
   public static final Supplier<BlockEntityType<FlagEntity>> FLAG_ENTITY = ENTITIES.register(
      "flag", () -> Builder.of(FlagEntity::new, new Block[]{(Block)FLAG.get()}).build(null)
   );
   private static final Map<ServerPlayer, FieldArena.Position> lastInside = new WeakHashMap<>();

   public FieldArena(IEventBus var1) {
      DeferredItem var2 = ITEMS.registerSimpleBlockItem(CONTROL);
      DeferredItem var3 = ITEMS.registerSimpleBlockItem(FLAG);
      ITEMS.registerSimpleBlockItem(RED_SPAWN);
      ITEMS.registerSimpleBlockItem(BLUE_SPAWN);
      BLOCKS.register(var1);
      ENTITIES.register(var1);
      ITEMS.register(var1);
      var1.addListener(ArenaPackets::register);
      var1.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent var2x) -> {
         if (var2x.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            var2x.accept(var2);
            var2x.accept(var3);
            var2x.accept(RED_SPAWN.get());
            var2x.accept(BLUE_SPAWN.get());
         }
      });
      IEventBus var4 = NeoForge.EVENT_BUS;
      var4.addListener(FieldArena::tick);
      var4.addListener(FieldArena::boundary);
      var4.addListener(EventPriority.LOWEST, FieldArena::death);
      var4.addListener(
         (net.neoforged.neoforge.event.level.BlockEvent.BreakEvent var0) -> {
            if ((var0.getState().is((Block)CONTROL.get()) || var0.getState().is((Block)FLAG.get()) || var0.getState().is(RED_SPAWN.get()) || var0.getState().is(BLUE_SPAWN.get()))
               && var0.getPlayer() instanceof ServerPlayer var1x
               && !admin(var1x)) {
               var0.setCanceled(true);
            }
         }
      );
      var4.addListener((net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent var0) -> {
         if (var0.getEntity() instanceof ServerPlayer var1x && !admin(var1x) && confined(var1x) != null && var1x.isAlive()) {
            var0.setCanceled(true);
         }
      });
      var4.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent var0) -> {
         if (var0.getEntity() instanceof ServerPlayer var1x) {
            restore(var1x, true);
         }
      });
      var4.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent var0) -> {
         if (var0.getEntity() instanceof ServerPlayer var1x) {
            restore(var1x, false);
         }
      });
      var4.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent var0) -> {
         if (var0.getEntity() instanceof ServerPlayer var1x) {
            send(var1x, "clear", new CompoundTag());
         }
      });
   }

   static boolean admin(ServerPlayer var0) {
      return var0.hasPermissions(2) || var0.serverLevel().getServer().isSingleplayerOwner(var0.getGameProfile());
   }

   private static void restore(ServerPlayer var0, boolean var1) {
      for (ServerLevel var3 : var0.serverLevel().getServer().getAllLevels()) {
         if (ArenaData.get(var3).returnPending(var3, var0)) {
            return;
         }
      }

      for (ServerLevel var7 : var0.serverLevel().getServer().getAllLevels()) {
         for (Arena var5 : ArenaData.get(var7).matches.values()) {
            if (var5.players.containsKey(var0.getUUID())) {
               if (var5.stage == Arena.Stage.RUNNING) {
                  if (var1 || var7 != var0.serverLevel() || !var5.contains(var0.position())) {
                     var5.spawn(var0, var7);
                  }

                  send(var0, "hud", var5.write());
                  return;
               }

               if (var5.stage == Arena.Stage.CHOOSING && var5.team(var0) == 0 && var7 == var0.serverLevel()) {
                  send(var0, "choose", var5.write());
                  return;
               }
            }
         }
      }
   }

   private static Arena active(ServerPlayer var0) {
      for (Arena var2 : ArenaData.get(var0.serverLevel()).matches.values()) {
         if (var2.stage == Arena.Stage.RUNNING && var2.team(var0) > 0) {
            return var2;
         }
      }

      return null;
   }

   private static Arena confined(ServerPlayer var0) {
      FieldArena.Position var1 = lastInside.get(var0);

      for (Arena var3 : ArenaData.get(var0.serverLevel()).matches.values()) {
         if (var3.stage == Arena.Stage.RUNNING && (var3.team(var0) != 0 || var3.contains(var0.position()) || var1 != null && var1.match() == var3)) {
            return var3;
         }
      }

      return null;
   }

   private static void boundary(Post var0) {
      if (var0.getEntity() instanceof ServerPlayer player && player.isAlive()) {
         for (ServerLevel world : player.serverLevel().getServer().getAllLevels()) {
            if (ArenaData.get(world).returnPending(world, player)) { send(player, "clear", new CompoundTag()); return; }
         }
      }
      if (var0.getEntity() instanceof ServerPlayer var1 && var1.isAlive() && !admin(var1)) {
         Arena var5 = confined(var1);
         if (var5 == null) {
            lastInside.remove(var1);
         } else if (var5.contains(var1.position())) {
            lastInside.put(var1, new FieldArena.Position(var5, var1.position()));
         } else {
            FieldArena.Position var3 = lastInside.get(var1);
            if (var3 == null || var3.match() != var5) {
               var5.spawn(var1, var1.serverLevel());
               return;
            }

            Vec3 var4 = var3.point();
            var1.stopRiding();
            var1.teleportTo(var4.x, var4.y, var4.z);
            var1.setDeltaMovement(Vec3.ZERO);
         }
      }
   }

   private static void death(LivingDeathEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         Arena var5 = active(var1);
         if (var5 != null) {
            Object var3 = var0.getSource().getEntity();
            if (var3 == null) {
               var3 = var1.getKillCredit();
            }

            var5.death(var1.serverLevel(), var1, var3 instanceof ServerPlayer var4 ? var4 : null);
            ArenaData.get(var1.serverLevel()).setDirty();
         }
      }
   }

   private static void tick(net.neoforged.neoforge.event.tick.LevelTickEvent.Post var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         ArenaData var10 = ArenaData.get(var1);

         for (Arena var4 : var10.matches.values()) {
            if (var4.restoreFlags != null) {
               var4.restoreFlags.removeIf(var2 -> {
                  if (!var1.hasChunkAt(var2)) {
                     return false;
                  }

                  CompoundTag var3 = var4.flags.get(var2);
                  if (var3 != null) {
                     FlagBlock.setOwner(var1, var2, var3.getInt("owner"));
                  }

                  return true;
               });
               if (var4.restoreFlags.isEmpty()) {
                  var4.restoreFlags = null;
               }
            }

            if (var4.stage != Arena.Stage.ENDED) {
               if (var1.getGameTime() % 20L == 0L) {
                  for (ServerPlayer var6 : var1.players()) {
                     if (var4.stage != Arena.Stage.RUNNING || var4.team(var6) == 0) {
                        double var7 = Math.hypot(var6.getX() - var4.center.getX() - 0.5, var6.getZ() - var4.center.getZ() - 0.5);
                        if (!(Math.abs(var7 - var4.radius) > 20.0)) {
                           CompoundTag var9 = new CompoundTag();
                           var9.putLong("center", var4.center.asLong());
                           var9.putInt("radius", var4.radius);
                           send(var6, "edge", var9);
                        }
                     }
                  }
               }

               if (var4.stage == Arena.Stage.RUNNING) {
                  var4.tick(var1);
                  var10.setDirty();
               }
            }
         }
      }
   }

   static void send(ServerPlayer var0, String var1, CompoundTag var2) {
      var2.putString("kind", var1);
      var2.putString("dimension", var0.serverLevel().dimension().location().toString());
      PacketDistributor.sendToPlayer(var0, new ArenaPackets.Reply(var2), new CustomPacketPayload[0]);
   }

   static void menu(ServerPlayer var0, BlockPos var1, Arena var2, boolean var3, String var4) {
      CompoundTag var5 = var2 == null ? new CompoundTag() : var2.write();
      var5.putLong("center", var1.asLong());
      var5.putString("warning", var4);
      if (var3) {
         CompoundTag var6 = ArenaData.get(var0.serverLevel()).draft(var1, var0);
         if (var6.getLong("revision") == var5.getLong("revision") && var6.contains("fields")) {
            var5.put("fields", var6.get("fields").copy());
            var5.putBoolean("cp", var6.getBoolean("cp"));
         }
      }

      send(var0, var3 ? "edit" : "menu", var5);
   }

   static void handleRequest(ServerPlayer var0, CompoundTag var1) {
      ServerLevel var2 = var0.serverLevel();
      if (var1.getString("dimension").equals(var2.dimension().location().toString())) {
         BlockPos var3 = BlockPos.of(var1.getLong("center"));
         ArenaData var4 = ArenaData.get(var2);
         Arena var5 = var4.matches.get(var3);
         String var6 = var1.getString("action");
         if (var6.equals("join")) {
            int var11 = var1.getInt("team");
            if (var5 != null
               && var5.stage == Arena.Stage.CHOOSING
               && var5.players.containsKey(var0.getUUID())
               && var5.team(var0) == 0
               && var5.contains(var0.position())
               && var11 >= 1
               && var11 <= 2) {
               var5.players.get(var0.getUUID()).putInt("team", var11);
               var4.setDirty();
               send(var0, "clear", new CompoundTag());
            } else {
               send(var0, "clear", new CompoundTag());
            }
         } else if (admin(var0) && var0.canInteractWithBlock(var3, 0.0) && var2.hasChunkAt(var3) && var2.getBlockState(var3).is((Block)CONTROL.get())) {
            if (var6.equals("draft")) {
               if ((var5 == null || var5.stage == Arena.Stage.ENDED) && (var5 == null ? 0L : var5.revision) == var1.getLong("revision")) {
                  var4.storeDraft(var3, var0, var1);
               }
            } else if ((var5 == null ? 0L : var5.revision) != var1.getLong("revision")) {
               menu(var0, var3, var5, var5 == null, "Настройки обновлены другим игроком");
            } else if (var6.equals("save")) {
               Arena var10 = new Arena(var1);
               var10.redSpawn = var10.blueSpawn = null;
               if (var5 == null || var5.stage != Arena.Stage.RUNNING) {
                  if (var10.validSettings() && !var4.matches.values().stream().anyMatch(var2x -> var2x != var5 && var2x.overlaps(var10))) {
                     var10.revision = var5 == null ? 1L : var5.revision + 1L;
                     if (var5 != null) {
                        var5.clear(var2);
                        if (var10.validMarker(var2, var5.redSpawn, Arena.RED)) { var10.redSpawn = var5.redSpawn; var5.redSpawn = null; }
                        if (var10.validMarker(var2, var5.blueSpawn, Arena.BLUE)) { var10.blueSpawn = var5.blueSpawn; var5.blueSpawn = null; }
                        var4.clearMarkers(var2, var5);

                        for (BlockPos var14 : new ArrayList<>(var5.flags.keySet())) {
                           var5.flags.remove(var14);
                           if (var2.getBlockState(var14).is((Block)FLAG.get())) {
                              if (var10.cp && var10.contains(Vec3.atCenterOf(var14))) {
                                 var10.addFlag(var14);
                                 FlagBlock.setOwner(var2, var14, 0);
                              } else {
                                 var2.removeBlock(var14, false);
                              }
                           }
                        }
                     }

                     var4.clearDrafts(var3);
                     var4.matches.put(var3, var10);
                     var10.stage = Arena.Stage.FLAGS;

                     var4.setDirty();
                     menu(var0, var3, var10, false, "");
                  } else {
                     send(var0, "invalid", new CompoundTag());
                  }
               }
            } else if (var5 != null) {
               String var7 = "";
               switch (var6) {
                  case "manage":
                     menu(var0, var3, var5, false, "");
                     return;
                  case "clear_flags":
                     if (var5.stage == Arena.Stage.RUNNING || !var5.cp) {
                        return;
                     }

                     var4.clearFlags(var2, var5);
                     var5.clear(var2);
                     var5.stage = Arena.Stage.ENDED;
                     break;
                  case "remove":
                     var4.remove(var2, var5);
                     send(var0, "close", new CompoundTag());
                     return;
                  case "restart":
                     if (var5.stage != Arena.Stage.ENDED) {
                        var5.finish(var2);
                     }

                     var4.setDirty();
                     menu(var0, var3, var5, true, "");
                     return;
                  case "end":
                     var5.finish(var2);
                     break;
                  case "placement":
                     if (var5.stage != Arena.Stage.FLAGS) return;
                     giveMarkers(var0, var5, var2);
                     send(var0, "close", new CompoundTag());
                     return;
                  case "confirm":
                     if (var5.stage != Arena.Stage.FLAGS) {
                        return;
                     }

                     if (!var5.valid(var2)) {
                        var7 = "Установите обе плиты спавна на безопасной поверхности";
                     } else if (var5.cp && var5.flags.isEmpty()) {
                        var7 = "Сначала поставьте флаги";
                     } else {
                        var5.stage = Arena.Stage.READY;
                     }
                     break;
                  case "random":
                  case "choose":
                  case "start":
                     if (var5.stage != Arena.Stage.READY && var5.stage != Arena.Stage.CHOOSING) {
                        return;
                     }

                     if (var6.equals("start")) {
                        if (var5.start(var2)) {
                           var5.revision++;
                           var4.setDirty();
                           send(var0, "started", new CompoundTag());
                           return;
                        }

                        var7 = "Проверьте команды, спавны и флаги";
                     } else {
                        var5.assign(var2, var6.equals("choose"));
                        if (var6.equals("choose") && var5.players.containsKey(var0.getUUID())) {
                           var5.revision++;
                           var4.setDirty();
                           return;
                        }
                     }
                     break;
                  default:
                     return;
               }

               var5.revision++;
               if (var6.equals("clear_flags")) {
                  var4.keepDrafts(var3, var5.revision);
               }

               var4.setDirty();
               menu(var0, var3, var5, false, var7);
            }
         }
      }
   }

   private static void giveMarkers(ServerPlayer player, Arena arena, ServerLevel level) {
      if (!arena.validMarker(level, arena.redSpawn, Arena.RED)) giveMissing(player, RED_SPAWN.get(), 1);
      if (!arena.validMarker(level, arena.blueSpawn, Arena.BLUE)) giveMissing(player, BLUE_SPAWN.get(), 1);
      if (arena.cp) giveMissing(player, FLAG.get(), Math.max(0, 10 - arena.flags.size()));
   }

   private static void giveMissing(ServerPlayer player, Block block, int count) {
      int missing = count - player.getInventory().countItem(block.asItem());
      if (missing > 0) {
         ItemStack stack = new ItemStack(block, missing);
         if (!player.addItem(stack)) player.drop(stack, false);
      }
   }

   private record Position(Arena match, Vec3 point) {
   }
}

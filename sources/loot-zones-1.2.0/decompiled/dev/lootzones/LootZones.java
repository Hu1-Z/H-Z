package dev.lootzones;

import dev.lootchest.admin.LootChestAdmin;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod("lootzones")
public final class LootZones {
   public static final String MOD_ID = "lootzones";

   public LootZones(IEventBus var1) {
      var1.addListener(LootPackets::register);
      LootChestAdmin.zoneTemplate = var0 -> {
         if (var0.getLevel() instanceof ServerLevel var1x && var0.getPersistentData().hasUUID("lootzones:owner")) {
            Zone var3 = ZoneData.get(var1x).zones.get(var0.getPersistentData().getUUID("lootzones:owner"));
            return var3 == null ? null : var3.loot.write(var1x.registryAccess());
         } else {
            return null;
         }
      };
      NeoForge.EVENT_BUS.addListener(var0 -> {
         if (var0.getLevel() instanceof ServerLevel var1x) {
            ChunkPos var3 = var0.getChunk().getPos();
            var1x.getServer().execute(() -> ZoneData.get(var1x).pending.add(var3));
         }
      });
      NeoForge.EVENT_BUS.addListener(var0 -> {
         if (var0.getLevel() instanceof ServerLevel var1x) {
            ChunkAccess var3 = var0.getChunk();
            ZoneData.get(var1x).markers.removeAll(var3.getBlockEntitiesPos());
         }
      });
      NeoForge.EVENT_BUS.addListener(var0 -> {
         if (var0.getLevel() instanceof ServerLevel var1x) {
            ZoneData.get(var1x).tick(var1x);
         }
      });
   }

   static void handleRequest(ServerPlayer var0, CompoundTag var1) {
      ServerLevel var2 = var0.serverLevel();
      if (!var0.hasPermissions(2) && !var2.getServer().isSingleplayerOwner(var0.getGameProfile())) {
         message(var0, "Управление территориями доступно оператору.");
      } else {
         String var3 = var2.dimension().location().toString();
         if (var3.equals(var1.getString("dimension"))) {
            ZoneData var4 = ZoneData.get(var2);
            String var5 = var1.getString("action");
            if (var5.equals("list")) {
               list(var0, var4);
            } else if (var5.equals("markers")) {
               CompoundTag var9 = new CompoundTag();
               var9.putLongArray("markers", var4.visible(var0));
               send(var0, var9);
            } else if (var5.equals("purge")) {
               var4.purge();
               list(var0, var4);
            } else if (var5.equals("preset") || var5.equals("apply") || var5.equals("erase_preset") || var5.equals("replace_preset")) {
               preset(var0, var4, var1, var5.equals("apply"));
               list(var0, var4);
            } else if (var1.hasUUID("id")) {
               UUID var6 = var1.getUUID("id");
               Zone var7 = var4.zones.get(var6);
               if (var5.equals("edit") && var7 != null) {
                  send(var0, var7.write(var2.registryAccess()));
               } else if ((var7 == null ? 0L : var7.revision) != var1.getLong("revision")) {
                  message(var0, "Настройки изменились. Откройте запись заново.");
                  list(var0, var4);
               } else if (var4.running(var6)) {
                  message(var0, "Идёт расстановка сундуков. Дождитесь отчёта.");
               } else {
                  if (var5.equals("save")) {
                     Zone var8 = Zone.read(var1, var2.registryAccess());
                     if (var8 == null
                        || !var2.isInWorldBounds(var8.min)
                        || !var2.isInWorldBounds(var8.max)
                        || !var2.getWorldBorder().isWithinBounds(var8.min)
                        || !var2.getWorldBorder().isWithinBounds(var8.max)
                        || !var8.block.isEnabled(var2.enabledFeatures())) {
                        message(var0, "Проверьте границы, тип контейнера и настройки лута.");
                        return;
                     }

                     if (var7 == null && var4.zones.size() >= 64) {
                        message(var0, "В этом измерении уже 64 правила.");
                        return;
                     }

                     if (var7 != null) {
                        if (!var7.min.equals(var8.min) || !var7.max.equals(var8.max) || var7.block != var8.block || var7.paired != var8.paired) {
                           return;
                        }

                        var8.anchors.addAll(var7.anchors.subList(0, Math.min(var8.count, var7.anchors.size())));
                     }

                     var8.revision++;
                     var8.loot.resetClock(var2.getGameTime());
                     var4.zones.put(var6, var8);
                     var4.setDirty();
                     var4.start(var2, var8, var0, false);
                  } else if (var7 != null && var5.equals("generate")) {
                     var4.start(var2, var7, var0, true);
                  } else {
                     if (var7 == null || !var5.equals("delete")) {
                        return;
                     }

                     var4.zones.remove(var6);
                     var4.setDirty();
                  }

                  list(var0, var4);
               }
            }
         }
      }
   }

   private static void preset(ServerPlayer var0, ZoneData var1, CompoundTag var2, boolean var3) {
      String var4 = var2.getString("name").strip();
      if (!var4.isBlank() && var4.length() <= 32) {
         ServerLevel var5 = var0.serverLevel();
         String var6 = var2.getString("action");
         if (var2.getLong("presetRevision") != var1.presetRevision) {
            message(var0, "Пресеты изменились. Повторите выбор.");
         } else if (var6.equals("erase_preset") && var1.presets.contains(var4)) {
            var1.presets.remove(var4);
            var1.presetRevision++;
            var1.setDirty();
         } else if (var3) {
            ListTag var13 = var1.presets.getList(var4, 10);
            if (!var13.isEmpty() && var2.contains("a") && var2.contains("b")) {
               if (var13.size() + var1.zones.size() > 64) {
                  message(var0, "Недостаточно места для всех правил. Максимум 64.");
               } else {
                  ArrayList var14 = new ArrayList();

                  for (Tag var17 : var13) {
                     CompoundTag var19 = ((CompoundTag)var17).copy();
                     var19.putUUID("id", UUID.randomUUID());
                     var19.putLong("a", var2.getLong("a"));
                     var19.putLong("b", var2.getLong("b"));
                     Zone var12 = Zone.read(var19, var5.registryAccess());
                     if (var12 == null
                        || !var5.isInWorldBounds(var12.min)
                        || !var5.isInWorldBounds(var12.max)
                        || !var5.getWorldBorder().isWithinBounds(var12.min)
                        || !var5.getWorldBorder().isWithinBounds(var12.max)
                        || !var12.block.isEnabled(var5.enabledFeatures())) {
                        message(var0, "Недоступный контейнер или неверные границы.");
                        return;
                     }

                     var12.revision = 1L;
                     var12.loot.resetClock(var5.getGameTime());
                     var14.add(var12);
                  }

                  for (Zone var18 : var14) {
                     var1.zones.put(var18.id, var18);
                     var1.start(var5, var18, var0, false);
                  }

                  var1.setDirty();
               }
            }
         } else if (var2.hasUUID("id")) {
            Zone var7 = var1.zones.get(var2.getUUID("id"));
            boolean var8 = var6.equals("replace_preset");
            if (var7 != null && var8 == var1.presets.contains(var4) && (var8 || var1.presets.size() < 64)) {
               ListTag var9 = new ListTag();

               for (Zone var11 : var1.zones.values()) {
                  if (var11.min.equals(var7.min) && var11.max.equals(var7.max)) {
                     var9.add(var11.write(var5.registryAccess()));
                  }
               }

               var1.presets.put(var4, var9);
               var1.presetRevision++;
               var1.setDirty();
               message(var0, "Сохранён пресет «" + var4 + "», правил " + var9.size());
            } else {
               message(var0, "Проверьте имя и область. Лимит — 64 пресета.");
            }
         }
      }
   }

   private static void list(ServerPlayer var0, ZoneData var1) {
      CompoundTag var2 = new CompoundTag();
      ListTag var3 = new ListTag();
      var1.zones.values().forEach(var1x -> var3.add(var1x.summary()));
      var2.put("zones", var3);
      ListTag var4 = new ListTag();
      var1.presets.getAllKeys().stream().sorted().forEach(var1x -> var4.add(StringTag.valueOf(var1x)));
      var2.put("names", var4);
      var2.putLong("presetRevision", var1.presetRevision);
      send(var0, var2);
   }

   private static void send(ServerPlayer var0, CompoundTag var1) {
      var1.putString("dimension", var0.serverLevel().dimension().location().toString());
      PacketDistributor.sendToPlayer(var0, new LootPackets.Reply(var1), new CustomPacketPayload[0]);
   }

   static void message(ServerPlayer var0, String var1) {
      var0.sendSystemMessage(Component.literal("[Loot Zones] " + var1));
   }
}

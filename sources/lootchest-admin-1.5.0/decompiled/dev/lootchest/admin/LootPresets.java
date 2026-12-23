package dev.lootchest.admin;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.neoforged.neoforge.network.PacketDistributor;

final class LootPresets extends SavedData {
   private final CompoundTag entries = new CompoundTag();
   private long revision;

   private static LootPresets read(CompoundTag var0, Provider var1) {
      LootPresets var2 = new LootPresets();
      var2.entries.merge(var0.getCompound("presets"));
      var2.revision = var0.getLong("revision");
      return var2;
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      var1.put("presets", this.entries.copy());
      var1.putLong("revision", this.revision);
      return var1;
   }

   static void handle(ServerPlayer var0, CompoundTag var1) {
      DimensionDataStorage var2 = var0.server.overworld().getDataStorage();
      LootPresets var3 = (LootPresets)var2.computeIfAbsent(new Factory(LootPresets::new, LootPresets::read), "lootchest_presets");
      CompoundTag var4 = new CompoundTag();
      var4.putString("screen", "loot_presets");
      var4.putLong("session", var1.getLong("session"));
      var4.putString("message", var3.execute(var0, var1, var4));
      var4.putLong("revision", var3.revision);
      ListTag var5 = new ListTag();
      var3.entries.getAllKeys().stream().sorted(String.CASE_INSENSITIVE_ORDER).forEach(var1x -> var5.add(StringTag.valueOf(var1x)));
      var4.put("names", var5);
      PacketDistributor.sendToPlayer(var0, new LootPackets.Reply(var4), new CustomPacketPayload[0]);
   }

   private String execute(ServerPlayer var1, CompoundTag var2, CompoundTag var3) {
      String var4 = var2.getString("op");
      if (var4.equals("list")) {
         return "";
      }

      if (var2.getLong("revision") != this.revision) {
         return "Список изменился. Повторите выбор.";
      }

      String var5 = var2.getString("name").strip();
      if (!var5.isBlank() && var5.length() <= 32 && !var5.chars().anyMatch(Character::isISOControl)) {
         boolean var6 = this.entries.contains(var5);
         if (!var6 && !var4.equals("create")) {
            return "Пресет уже удалён";
         }

         switch (var4) {
            case "apply":
               LootRule var11 = LootRule.read(this.entries.getCompound(var5), var1.registryAccess()).orElse(null);
               if (var11 != null && !var11.entries.isEmpty()) {
                  var3.put("rule", var11.write(var1.registryAccess()));
                  return "";
               }

               return "Проверьте моды предметов";
            case "create":
            case "replace":
               if (var4.equals("create") && var6) {
                  return "Это имя уже занято";
               }

               if (!var6 && this.entries.size() >= 128) {
                  return "Достигнут лимит в 128 пресетов";
               }

               LootRule var9 = LootRule.read(var2.getCompound("rule"), var1.registryAccess()).orElse(null);
               if (var9 == null || var9.entries.isEmpty()) {
                  return "Заполните список лута";
               }

               CompoundTag var10 = var9.write(var1.registryAccess());
               var10.remove("nextTick");
               this.entries.put(var5, var10);
               var3.putString("selected", var5);
               break;
            case "delete":
               this.entries.remove(var5);
               break;
            default:
               return "Неизвестная операция";
         }

         this.revision++;
         this.setDirty();
         return var4.equals("delete") ? "Пресет удалён" : "Пресет сохранён";
      } else {
         return "Проверьте имя пресета";
      }
   }
}

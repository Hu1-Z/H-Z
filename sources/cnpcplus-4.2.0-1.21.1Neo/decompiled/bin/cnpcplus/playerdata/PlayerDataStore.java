package bin.cnpcplus.playerdata;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.PlayerScriptData;

public final class PlayerDataStore {
   private static final Map<UUID, PlayerData> BY_UUID = new ConcurrentHashMap<>();

   private PlayerDataStore() {
   }

   public static PlayerData get(Player player) {
      UUID id = player.getUUID();
      PlayerData data = BY_UUID.get(id);
      if (data != null) {
         if (data.player != player) {
            data.player = player;
         }

         return data;
      } else {
         data = new PlayerData();
         data.player = player;
         data.playerLevel = player.experienceLevel;
         data.scriptData = new PlayerScriptData(player);
         CompoundTag compound = PlayerData.loadPlayerData(id.toString());
         data.setNBT(player.registryAccess(), compound);
         BY_UUID.put(id, data);
         return data;
      }
   }

   public static void unload(Player player) {
      PlayerData data = BY_UUID.remove(player.getUUID());
      if (data != null) {
         data.player = player;
         data.save(false);
      }
   }
}

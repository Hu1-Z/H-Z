package bin.cnpcplus.playerdata;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.config.CnpcPlusConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import noppes.npcs.controllers.data.PlayerData;

public final class PlayerAutoSave {
   private static int tickCounter = 0;

   private PlayerAutoSave() {
   }

   @SubscribeEvent
   public static void onServerTick(Post event) {
      int seconds = (Integer)CnpcPlusConfig.PLAYER_AUTOSAVE_SECONDS.get();
      if (seconds > 0) {
         tickCounter++;
         if (tickCounter >= seconds * 20) {
            tickCounter = 0;
            MinecraftServer server = event.getServer();
            if (server != null) {
               for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                  try {
                     PlayerData.get(player).save(false);
                  } catch (Exception e) {
                     CnpcPlus.LOGGER.warn("自动保存玩家 {} 的 CNPC 数据失败", player.getGameProfile().getName(), e);
                  }
               }
            }
         }
      }
   }
}

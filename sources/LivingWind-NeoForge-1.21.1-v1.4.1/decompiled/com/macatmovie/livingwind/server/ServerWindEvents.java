package com.macatmovie.livingwind.server;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.compat.CreateAtmosphericsWindCompat;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.network.WindNetworking;
import com.macatmovie.livingwind.wind.BeyondEndWindCompat;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;

public final class ServerWindEvents {
   private ServerWindEvents() {
   }

   public static void onLevelTick(Post event) {
      if (event.getLevel() instanceof ServerLevel level) {
         refreshBeyondSettings();
         WindSavedData var4 = WindSavedData.get(level);
         if (!WindDimensionBlacklist.contains(level)) {
            var4.tick(level);
         }

         CreateAtmosphericsWindCompat.serverTick(level);
         int interval = (Integer)WindConfig.SYNC_INTERVAL_TICKS.get();
         if (interval > 0 && level.getGameTime() % interval == 0L && !level.players().isEmpty()) {
            WindNetworking.sendToLevel(level, WindApi.get(level));
         }
      }
   }

   private static void refreshBeyondSettings() {
      BeyondEndWindCompat.configure(
         ModList.get().isLoaded("the_beyond") && (Boolean)WindConfig.BEYOND_END_WIND_ENABLED.get(),
         ((Double)WindConfig.BEYOND_BIOME_WIND_MULTIPLIER.get()).floatValue(),
         ((Double)WindConfig.BEYOND_STORM_WIND_MULTIPLIER.get()).floatValue()
      );
   }

   public static void onPlayerLogin(PlayerLoggedInEvent event) {
      refreshBeyondSettings();
      if (event.getEntity() instanceof ServerPlayer player) {
         ServerLevel level = player.serverLevel();
         WindSavedData data = WindSavedData.get(level);
         WindNetworking.sendToPlayer(player, WindApi.get(level));
      }
   }

   public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
      refreshBeyondSettings();
      if (event.getEntity() instanceof ServerPlayer player) {
         ServerLevel level = player.serverLevel();
         WindSavedData data = WindSavedData.get(level);
         WindNetworking.sendToPlayer(player, WindApi.get(level));
      }
   }
}

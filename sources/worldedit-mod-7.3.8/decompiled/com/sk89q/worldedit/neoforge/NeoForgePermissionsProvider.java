package com.sk89q.worldedit.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public interface NeoForgePermissionsProvider {
   boolean hasPermission(ServerPlayer player, String permission);

   void registerPermission(String permission);

   class VanillaPermissionsProvider implements NeoForgePermissionsProvider {
      private final NeoForgePlatform platform;

      public VanillaPermissionsProvider(NeoForgePlatform platform) {
         this.platform = platform;
      }

      @Override
      public boolean hasPermission(ServerPlayer player, String permission) {
         NeoForgeConfiguration configuration = this.platform.getConfiguration();
         return configuration.cheatMode
            || ServerLifecycleHooks.getCurrentServer().getPlayerList().isOp(player.getGameProfile())
            || configuration.creativeEnable && player.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
      }

      @Override
      public void registerPermission(String permission) {
      }
   }
}

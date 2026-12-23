package top.cnpcplus.smithing;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

public final class SmithingRecipeBootstrap {
   private SmithingRecipeBootstrap() {
   }

   @SubscribeEvent
   public static void onServerStarted(ServerStartedEvent event) {
      SmithingRecipeManager.injectAll(event.getServer().getRecipeManager());
   }

   @SubscribeEvent
   public static void onDatapackSync(OnDatapackSyncEvent event) {
      MinecraftServer server = event.getPlayerList().getServer();
      if (event.getPlayer() == null) {
         SmithingRecipeManager.injectAll(server.getRecipeManager());

         for (ServerPlayer player : event.getPlayerList().getPlayers()) {
            if (player.containerMenu instanceof SmithingMenuAccess menu) {
               menu.cnpcplus$refreshRecipes();
               player.containerMenu.broadcastChanges();
            }
         }

         SmithingRecipeManager.syncToPlayers(server);
      } else {
         SmithingRecipeManager.syncToPlayers(server, event.getPlayer());
      }
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      SmithingRecipeRegistry.awaitDiskPending();
      SmithingRecipeRegistry.clearCache();
   }
}

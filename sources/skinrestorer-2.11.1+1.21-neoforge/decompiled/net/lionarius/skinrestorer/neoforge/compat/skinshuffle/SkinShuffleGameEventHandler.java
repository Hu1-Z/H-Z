package net.lionarius.skinrestorer.neoforge.compat.skinshuffle;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

public final class SkinShuffleGameEventHandler {
   private SkinShuffleGameEventHandler() {
   }

   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      net.lionarius.skinrestorer.compat.skinshuffle.SkinShuffleCompatibility.onPlayerJoin((ServerPlayer)event.getEntity());
   }
}

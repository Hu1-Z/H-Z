package com.zigythebird.playeranim.neoforge.event;

import com.zigythebird.playeranim.animation.PlayerAnimManager;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.bus.api.Event;

public class PlayerAnimationRegisterEvent extends Event {
   private final AbstractClientPlayer player;
   private final PlayerAnimManager manager;

   public PlayerAnimationRegisterEvent(AbstractClientPlayer player, PlayerAnimManager manager) {
      this.player = player;
      this.manager = manager;
   }

   public AbstractClientPlayer getClientPlayer() {
      return this.player;
   }

   public PlayerAnimManager getAnimManager() {
      return this.manager;
   }
}

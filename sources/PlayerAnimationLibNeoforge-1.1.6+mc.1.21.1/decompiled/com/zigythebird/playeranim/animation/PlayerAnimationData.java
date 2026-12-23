package com.zigythebird.playeranim.animation;

import com.zigythebird.playeranimcore.animation.AnimationData;
import net.minecraft.client.player.AbstractClientPlayer;

public class PlayerAnimationData extends AnimationData {
   private final AbstractClientPlayer player;

   public PlayerAnimationData(AbstractClientPlayer player, float velocity, float partialTick) {
      super(velocity, partialTick);
      this.player = player;
   }

   public AbstractClientPlayer getPlayer() {
      return this.player;
   }

   public PlayerAnimManager getPlayerAnimManager() {
      return this.getPlayer().playerAnimLib$getAnimManager();
   }

   public PlayerAnimationData copy() {
      return new PlayerAnimationData(this.getPlayer(), this.getVelocity(), this.getPartialTick());
   }
}

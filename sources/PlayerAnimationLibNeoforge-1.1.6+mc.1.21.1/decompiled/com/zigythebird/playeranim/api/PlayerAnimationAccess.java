package com.zigythebird.playeranim.api;

import com.zigythebird.playeranim.accessors.IAnimatedPlayer;
import com.zigythebird.playeranim.animation.PlayerAnimManager;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.event.Event;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PlayerAnimationAccess {
   public static final Event<PlayerAnimationAccess.AnimationRegister> REGISTER_ANIMATION_EVENT = new Event<>(listeners -> (player, animationStack) -> {
      for (PlayerAnimationAccess.AnimationRegister listener : listeners) {
         listener.registerAnimation(player, animationStack);
      }
   });

   public static PlayerAnimManager getPlayerAnimManager(AbstractClientPlayer player) throws IllegalArgumentException {
      if (player instanceof IAnimatedPlayer) {
         return player.playerAnimLib$getAnimManager();
      } else {
         throw new IllegalArgumentException(player + " is not a player or library mixins failed");
      }
   }

   @Nullable
   public static IAnimation getPlayerAnimationLayer(@NotNull AbstractClientPlayer player, @NotNull ResourceLocation id) {
      if (player instanceof IAnimatedPlayer animatedPlayer) {
         return animatedPlayer.playerAnimLib$getAnimation(id);
      } else {
         throw new IllegalArgumentException(player + " is not a player or library mixins failed");
      }
   }

   @FunctionalInterface
   public interface AnimationRegister {
      void registerAnimation(@NotNull AbstractClientPlayer var1, @NotNull PlayerAnimManager var2);
   }
}

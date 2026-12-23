package dev.rilith.swinginglanterns.client.util;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;

public final class CameraViewEffects {
   private CameraViewEffects() {
   }

   public static boolean isWobbling(LocalPlayer player) {
      return player.spinningEffectIntensity > 0.0F || player.oSpinningEffectIntensity > 0.0F || player.hasEffect(MobEffects.CONFUSION);
   }
}

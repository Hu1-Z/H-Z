package eu.ha3.presencefootsteps.mixins;

import eu.ha3.presencefootsteps.sound.player.ImmediateSoundPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
abstract class MSoundSystem {
   @Shadow
   protected abstract float getVolume(@Nullable SoundSource var1);

   @Inject(method = "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F", at = @At("HEAD"), cancellable = true)
   private void onGetAdjustedVolume(SoundInstance sound, CallbackInfoReturnable<Float> info) {
      if (sound instanceof ImmediateSoundPlayer.UncappedSoundInstance t) {
         info.setReturnValue(Mth.clamp(t.getVolume() * this.getVolume(t.getSource()), 0.0F, t.getMaxVolume()));
      }
   }
}

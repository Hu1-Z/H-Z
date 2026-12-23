package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "explosionoverhaul", value = Dist.CLIENT)
public class ConcussionSoundManager {
   private static FadingMusicInstance currentLowSound = null;

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.player != null) {
         if (!mc.isPaused()) {
            boolean deafness = DeafnessConcussionEffect.isActive();
            boolean lowpass = LowPassConcussionEffect.isActive();
            boolean blur = Blur.isActive();
            float targetVolume = 0.0F;
            if (blur) {
               if (deafness) {
                  targetVolume = 1.0F;
               } else if (lowpass) {
                  targetVolume = 0.4F;
               }
            }

            if (targetVolume > 0.0F) {
               if (currentLowSound == null || !mc.getSoundManager().isActive(currentLowSound)) {
                  currentLowSound = new FadingMusicInstance(ModSounds.LOW_SOUND.get(), 0.01F, SoundSource.MASTER);
                  currentLowSound.fadeTo(targetVolume, 1.0F);
                  mc.getSoundManager().play(currentLowSound);
               } else if (Math.abs(currentLowSound.getCurrentVolume() - targetVolume) > 0.01F && !currentLowSound.hasFinishedFading()) {
                  currentLowSound.fadeTo(targetVolume, 0.5F);
               }
            } else if (currentLowSound != null && mc.getSoundManager().isActive(currentLowSound) && !currentLowSound.hasFinishedFading()) {
               currentLowSound.fadeOutAndStop(1.0F);
            }
         }
      } else {
         if (currentLowSound != null) {
            mc.getSoundManager().stop(currentLowSound);
            currentLowSound = null;
         }
      }
   }
}

package com.mrcrayfish.furniture.refurbished.client.audio;

import com.mrcrayfish.furniture.refurbished.blockentity.ILevelAudio;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import java.lang.ref.WeakReference;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class AudioManager {
   private static AudioManager instance;
   private final Map<ILevelAudio, WeakReference<AudioWorldSound>> playingSounds = new Object2ObjectOpenCustomHashMap(new ILevelAudio.Strategy());

   public static AudioManager get() {
      if (instance == null) {
         instance = new AudioManager();
      }

      return instance;
   }

   private AudioManager() {
   }

   public void update() {
      this.playingSounds.entrySet().removeIf(entry -> {
         WeakReference<AudioWorldSound> soundRef = entry.getValue();
         AudioWorldSound sound = soundRef.get();
         return sound == null || sound.isStopped();
      });
   }

   private boolean isPlaying(ILevelAudio audio) {
      WeakReference<AudioWorldSound> soundRef = this.playingSounds.get(audio);
      if (soundRef == null) {
         return false;
      }

      AudioWorldSound sound = soundRef.get();
      return sound != null && !sound.isStopped();
   }

   public void playLevelAudio(ILevelAudio audio) {
      if (audio.getSound() != null) {
         if (audio.canPlayAudio()) {
            if (!this.isPlaying(audio)) {
               Minecraft mc = Minecraft.getInstance();
               if (mc.player != null && mc.level != null) {
                  Vec3 pos = audio.getAudioPosition();
                  Vec3 eye = mc.player.getEyePosition();
                  if (eye.distanceToSqr(pos) > audio.getAudioRadiusSqr()) {
                     return;
                  }

                  AudioWorldSound sound = new AudioWorldSound(audio);
                  mc.getSoundManager().play(sound);
                  this.playingSounds.put(audio, new WeakReference<>(sound));
               }
            }
         }
      }
   }

   public void resetSounds() {
      this.playingSounds.forEach((audio, soundRef) -> {
         AudioWorldSound sound = soundRef.get();
         if (sound != null) {
            sound.cancel();
         }
      });
      this.playingSounds.clear();
   }

   public void updateSound(ILevelAudio audio, AudioWorldSound sound) {
      if (this.playingSounds.containsKey(audio)) {
         this.playingSounds.put(audio, new WeakReference<>(sound));
      }
   }
}

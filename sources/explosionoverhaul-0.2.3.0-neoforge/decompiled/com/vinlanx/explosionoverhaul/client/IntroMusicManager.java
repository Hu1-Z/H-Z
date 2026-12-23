package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.ExplosionOverhaul;
import com.vinlanx.explosionoverhaul.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;

public class IntroMusicManager {
   private static IntroMusicManager INSTANCE;
   private static final float FADE_OUT_DURATION = 3.0F;
   private FadingMusicInstance musicInstance;
   private SimpleSoundInstance boomInstance;
   private boolean isPlaying = false;
   private boolean isFadingOut = false;
   private boolean vanillaMusicBlocked = false;

   private IntroMusicManager() {
   }

   public static IntroMusicManager getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new IntroMusicManager();
      }

      return INSTANCE;
   }

   public void start() {
      if (!this.isPlaying) {
         SoundManager soundManager = Minecraft.getInstance().getSoundManager();
         this.musicInstance = new FadingMusicInstance(ModSounds.INTRO_MUSIC.get(), 0.25F, SoundSource.MASTER);
         soundManager.play(this.musicInstance);
         ExplosionOverhaul.LOGGER.info("Started intro music with FadingMusicInstance");
         this.boomInstance = SimpleSoundInstance.forUI(ModSounds.INTRO_BOOM.get(), 1.0F, 1.0F);
         soundManager.play(this.boomInstance);
         this.isPlaying = true;
         this.vanillaMusicBlocked = true;
         this.stopVanillaMusic();
      }
   }

   public void startFadeOut() {
      ExplosionOverhaul.LOGGER.info("startFadeOut called. isPlaying={}, isFadingOut={}", this.isPlaying, this.isFadingOut);
      if (this.isPlaying && !this.isFadingOut) {
         if (this.musicInstance != null) {
            this.musicInstance.fadeOutAndStop(3.0F);
            ExplosionOverhaul.LOGGER.info("Started smooth fade out over {} seconds", 3.0F);
         }

         this.isFadingOut = true;
      } else {
         ExplosionOverhaul.LOGGER.warn("Cannot start fade out - already fading or not playing");
      }
   }

   public void stopBoomSound() {
      if (this.boomInstance != null) {
         try {
            SoundManager soundManager = Minecraft.getInstance().getSoundManager();
            soundManager.stop(this.boomInstance);
            this.boomInstance = null;
            ExplosionOverhaul.LOGGER.info("Boom sound stopped.");
         } catch (Exception e) {
            ExplosionOverhaul.LOGGER.warn("Failed to stop boom sound: {}", e.toString());
         }
      }
   }

   public void stop() {
      ExplosionOverhaul.LOGGER.info("stop() called! Stack trace:", new Exception("Music stop trace"));
      SoundManager soundManager = Minecraft.getInstance().getSoundManager();
      if (this.musicInstance != null) {
         soundManager.stop(this.musicInstance);
         this.musicInstance = null;
      }

      if (this.boomInstance != null) {
         soundManager.stop(this.boomInstance);
         this.boomInstance = null;
      }

      this.isPlaying = false;
      this.isFadingOut = false;
      this.vanillaMusicBlocked = false;
      ExplosionOverhaul.LOGGER.info("Music stopped completely.");
   }

   public void tick(float deltaTime) {
      if (this.isPlaying) {
         if (this.isFadingOut && this.musicInstance != null) {
            if (this.musicInstance.hasFinishedFading()) {
               ExplosionOverhaul.LOGGER.info("Music fade out complete!");
               this.stop();
               return;
            }

            float currentVolume = this.musicInstance.getCurrentVolume();
            if (currentVolume % 0.1F < 0.05F) {
               ExplosionOverhaul.LOGGER.info("Fade out progress - volume: {}", currentVolume);
            }
         }

         if (this.vanillaMusicBlocked) {
            this.stopVanillaMusic();
         }
      }
   }

   private void stopVanillaMusic() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.getMusicManager() != null) {
         mc.getMusicManager().stopPlaying();
      }
   }

   public boolean isPlaying() {
      return this.isPlaying;
   }

   public boolean isFadingOut() {
      return this.isFadingOut;
   }

   public boolean isVanillaMusicBlocked() {
      return this.vanillaMusicBlocked;
   }

   public float getFadeProgress() {
      return this.isFadingOut && this.musicInstance != null ? 1.0F - this.musicInstance.getCurrentVolume() : 0.0F;
   }
}

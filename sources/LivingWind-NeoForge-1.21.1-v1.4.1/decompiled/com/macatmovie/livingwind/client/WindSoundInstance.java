package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.LivingWind;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

final class WindSoundInstance extends AbstractTickableSoundInstance {
   private final String eventName;
   private final int durationTicks;
   private final int fadeTicks;
   private final long playbackStartTick;
   private int ageTicks;
   private boolean stopRequested;
   private float stopEnvelope = 1.0F;
   private float requestedGain;
   private float shelterMultiplier = 1.0F;
   private float smoothedGain;
   private float unmutedVolume = 0.001F;
   private boolean fluidMuted;
   private boolean windDirectional;
   private boolean gustSweep;
   private boolean debugAudible = true;
   private float debugGate = 1.0F;

   WindSoundInstance(String event, float pitch, float seconds, int fadeTicks, long playbackStartTick) {
      super(SoundEvent.createVariableRangeEvent(LivingWind.id(event)), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
      this.eventName = event;
      this.playbackStartTick = playbackStartTick;
      this.pitch = pitch;
      this.durationTicks = Math.max(20, Math.round(seconds * 20.0F / pitch));
      this.fadeTicks = Math.max(1, fadeTicks);
      this.volume = 0.001F;
      this.looping = false;
      this.relative = true;
      this.attenuation = Attenuation.NONE;
   }

   void positionAt(BlockPos pos) {
      this.relative = false;
      this.attenuation = Attenuation.LINEAR;
      this.x = pos.getX() + 0.5;
      this.y = pos.getY() + 0.5;
      this.z = pos.getZ() + 0.5;
   }

   void enableDirectionalWind(boolean sweepPastListener) {
      this.windDirectional = true;
      this.gustSweep = sweepPastListener;
      this.relative = false;
      this.attenuation = Attenuation.NONE;
   }

   void updateWindPosition(double listenerX, double listenerY, double listenerZ, float directionDegrees) {
      if (this.windDirectional) {
         double angle = Math.toRadians(directionDegrees);
         double windX = -Math.sin(angle);
         double windZ = Math.cos(angle);
         float progress = Mth.clamp((float)this.ageTicks / this.durationTicks, 0.0F, 1.0F);
         float smoothProgress = Mth.clamp((progress - 0.08F) / 0.84F, 0.0F, 1.0F);
         smoothProgress = smoothProgress * smoothProgress * (3.0F - 2.0F * smoothProgress);
         double distance = this.gustSweep ? -5.5 + 9.0 * smoothProgress : -5.5;
         this.x = listenerX + windX * distance;
         this.y = listenerY;
         this.z = listenerZ + windZ * distance;
      }
   }

   public boolean canStartSilent() {
      return true;
   }

   void setGain(float gain) {
      this.requestedGain = Mth.clamp(gain, 0.0F, 3.25F);
      if (this.ageTicks == 0 && this.smoothedGain == 0.0F) {
         this.smoothedGain = this.requestedGain;
      }
   }

   void setDebugAudible(boolean audible) {
      this.debugAudible = audible;
   }

   boolean isDirectionalWind() {
      return this.windDirectional;
   }

   void setFluidMuted(boolean muted) {
      if (this.fluidMuted != muted) {
         this.fluidMuted = muted;
         this.volume = muted ? 0.0F : this.unmutedVolume;
      }
   }

   void setShelterMultiplier(float value) {
      this.shelterMultiplier = Mth.clamp(value, 0.0F, 1.0F);
   }

   void stopImmediately() {
      this.requestedGain = 0.0F;
      this.smoothedGain = 0.0F;
      this.volume = 0.0F;
      this.stop();
   }

   void fadeOut() {
      this.stopRequested = true;
   }

   void cancelFadeOut() {
      this.stopRequested = false;
   }

   boolean fadingOut() {
      return this.stopRequested;
   }

   int remainingTicks() {
      return this.durationTicks - this.ageTicks;
   }

   long playbackStartTick() {
      return this.playbackStartTick;
   }

   String debugEventName() {
      return this.eventName;
   }

   float debugPitch() {
      return this.pitch;
   }

   float debugRequestedGain() {
      return this.requestedGain;
   }

   public void tick() {
      this.ageTicks++;
      if (this.ageTicks >= this.durationTicks) {
         this.stop();
      } else {
         this.smoothedGain = Mth.lerp(0.15F, this.smoothedGain, this.requestedGain);
         float fadeStep = 1.0F / this.fadeTicks;
         this.stopEnvelope = Mth.clamp(this.stopEnvelope + (this.stopRequested ? -fadeStep : fadeStep), 0.0F, 1.0F);
         if (this.stopRequested && this.stopEnvelope <= 0.0F) {
            this.stop();
         } else {
            float fadeIn = Mth.clamp((float)this.ageTicks / this.fadeTicks, 0.0F, 1.0F);
            float fadeOut = Mth.clamp((float)(this.durationTicks - this.ageTicks) / this.fadeTicks, 0.0F, 1.0F);
            this.debugGate = Mth.lerp(0.35F, this.debugGate, this.debugAudible ? 1.0F : 0.0F);
            this.unmutedVolume = Math.max(1.0E-4F, this.smoothedGain * this.shelterMultiplier * fadeIn * fadeOut * this.stopEnvelope * this.debugGate);
            this.volume = this.fluidMuted ? 0.0F : this.unmutedVolume;
         }
      }
   }
}

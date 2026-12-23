package com.mrh0.createaddition.sound;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class CAContinuousSound extends AbstractTickableSoundInstance {
   private final float sharedPitch;
   private final CASoundScape soundScape;
   private final float relativeVolume;

   protected CAContinuousSound(SoundEvent event, CASoundScape soundScape, float sharedPitch, float relativeVolume) {
      super(event, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
      this.soundScape = soundScape;
      this.sharedPitch = sharedPitch;
      this.relativeVolume = relativeVolume;
      this.looping = true;
      this.delay = 0;
      this.relative = false;
   }

   public void remove() {
      this.stop();
   }

   public float getVolume() {
      return this.soundScape.getVolume() * this.relativeVolume;
   }

   public float getPitch() {
      return this.sharedPitch;
   }

   public double getX() {
      return this.soundScape.getMeanPos().x;
   }

   public double getY() {
      return this.soundScape.getMeanPos().y;
   }

   public double getZ() {
      return this.soundScape.getMeanPos().z;
   }

   public void tick() {
   }
}

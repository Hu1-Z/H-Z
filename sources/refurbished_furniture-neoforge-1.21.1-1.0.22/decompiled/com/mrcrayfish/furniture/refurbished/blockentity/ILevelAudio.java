package com.mrcrayfish.furniture.refurbished.blockentity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public interface ILevelAudio {
   double MAX_DISTANCE = Mth.square(5);

   SoundEvent getSound();

   SoundSource getSource();

   Vec3 getAudioPosition();

   boolean canPlayAudio();

   default double getAudioRadiusSqr() {
      return MAX_DISTANCE;
   }

   default float getAudioVolume() {
      return 1.0F;
   }

   default float getAudioPitch() {
      return 1.0F;
   }

   int getAudioHash();

   boolean isAudioEqual(ILevelAudio var1);

   final class Strategy implements it.unimi.dsi.fastutil.Hash.Strategy<ILevelAudio> {
      public int hashCode(ILevelAudio o) {
         return o.getAudioHash();
      }

      public boolean equals(ILevelAudio a, ILevelAudio b) {
         return a.isAudioEqual(b);
      }
   }
}

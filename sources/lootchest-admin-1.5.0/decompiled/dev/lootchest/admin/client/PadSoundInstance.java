package dev.lootchest.admin.client;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

class PadSoundInstance extends SimpleSoundInstance {
   protected final float gain;

   PadSoundInstance(ResourceLocation var1, float var2, Vec3 var3, boolean var4) {
      super(
         var1,
         var3 == null ? SoundSource.MASTER : SoundSource.BLOCKS,
         Math.min(1.0F, var2),
         1.0F,
         RandomSource.create(),
         var4,
         0,
         var3 == null ? Attenuation.NONE : Attenuation.LINEAR,
         var3 == null ? 0.0 : var3.x,
         var3 == null ? 0.0 : var3.y,
         var3 == null ? 0.0 : var3.z,
         var3 == null
      );
      this.gain = var2;
   }

   public WeighedSoundEvents resolve(SoundManager var1) {
      WeighedSoundEvents var2 = super.resolve(var1);
      if (this.gain > 1.0F && this.sound != SoundManager.EMPTY_SOUND && this.sound != SoundManager.INTENTIONALLY_EMPTY_SOUND && !this.sound.shouldStream()) {
         this.sound = new Sound(
            this.sound.getLocation(),
            this.sound.getVolume(),
            this.sound.getPitch(),
            this.sound.getWeight(),
            this.sound.getType(),
            true,
            false,
            this.sound.getAttenuationDistance()
         );
      }

      return var2;
   }

   public CompletableFuture<AudioStream> getStream(SoundBufferLibrary var1, Sound var2, boolean var3) {
      return var1.getStream(var2.getPath(), var3).thenApply(var1x -> PcmGainStream.apply(var1x, this.gain));
   }
}

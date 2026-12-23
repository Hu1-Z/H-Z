package net.mehvahdjukaar.supplementaries.client;

import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public class RopeSlideSoundInstance extends AbstractTickableSoundInstance {
   private final Player player;
   private int ropeTicks;
   private boolean stopToggle = false;

   public RopeSlideSoundInstance(Player player) {
      super(ModSounds.ROPE_SLIDE.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
      this.player = player;
      this.x = this.player.getX();
      this.y = this.player.getY();
      this.z = this.player.getZ();
      this.looping = true;
      this.delay = 1;
      this.volume = 0.0F;
      this.ropeTicks = 0;
   }

   public void tick() {
      if (Minecraft.getInstance().player != null) {
         this.stopToggle = false;
         this.x = this.player.getX();
         this.y = this.player.getY();
         this.z = this.player.getZ();
         if (this.player.onClimbable()) {
            BlockState b = this.player.getBlockStateOn();
            if (b.is(ModTags.FAST_FALL_ROPES)) {
               float downwardSpeed = -((float)this.player.getDeltaMovement().y);
               float minPitch = 0.7F;
               float maxPitch = 2.0F;
               float speedScaling = 0.5F;
               float newPitch = Mth.clamp(0.5F + downwardSpeed * speedScaling, 0.0F, maxPitch);
               if (newPitch >= minPitch) {
                  this.ropeTicks++;
                  float minVolume = 0.0F;
                  float maxVolume = 1.0F;
                  float volumeScaling = 0.07F;
                  this.pitch = newPitch;
                  this.volume = Mth.clamp(this.ropeTicks * volumeScaling, minVolume, maxVolume);
                  return;
               }
            }
         }

         this.stop();
         this.pitch = 0.0F;
         this.volume = 0.0F;
         this.ropeTicks = 0;
      }
   }

   public boolean canStartSilent() {
      return true;
   }

   public boolean canPlaySound() {
      return !this.player.isRemoved() && !this.player.isSilent();
   }

   protected void stop() {
      this.stopToggle = true;
   }

   public boolean isStopped() {
      return this.stopToggle;
   }
}

package com.raiiiden.packengine.client.sound;

import com.mojang.blaze3d.audio.Channel;
import com.raiiiden.packengine.runtime.SoundGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public class PackEngineItemSoundInstance extends AbstractTickableSoundInstance {
   private final int ownerId;
   private final int boundId;
   private final SoundGroup group;
   private boolean everResolved;
   @Nullable
   private volatile Channel channel;

   public PackEngineItemSoundInstance(SoundEvent sound, float volume, float pitch, int ownerId, int boundId, double x, double y, double z, SoundGroup group) {
      super(sound, SoundSource.PLAYERS, RandomSource.create());
      this.volume = volume;
      this.pitch = pitch;
      this.x = x;
      this.y = y;
      this.z = z;
      this.looping = false;
      this.delay = 0;
      this.ownerId = ownerId;
      this.boundId = boundId;
      this.group = group;
   }

   public int ownerId() {
      return this.ownerId;
   }

   public SoundGroup group() {
      return this.group;
   }

   public void requestStop() {
      this.stop();
   }

   public void tick() {
      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         this.stop();
      } else {
         Entity bound = level.getEntity(this.boundId);
         if (bound == null) {
            if (this.everResolved) {
               this.stop();
            }
         } else {
            this.everResolved = true;
            if (!bound.isRemoved() && !(bound instanceof LivingEntity living && !living.isAlive())) {
               this.x = bound.getX();
               this.y = bound.getY();
               this.z = bound.getZ();
            } else {
               this.stop();
            }
         }
      }
   }

   void attachChannel(Channel channel) {
      this.channel = channel;
   }

   void releaseChannel() {
      this.channel = null;
   }

   void setPaused(boolean paused) {
      Channel active = this.channel;
      if (active != null) {
         if (paused) {
            active.pause();
         } else {
            active.unpause();
         }
      }
   }
}

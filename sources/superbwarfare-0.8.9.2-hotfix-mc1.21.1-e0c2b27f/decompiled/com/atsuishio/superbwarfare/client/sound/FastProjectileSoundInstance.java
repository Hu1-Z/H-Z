package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class FastProjectileSoundInstance extends AbstractTickableSoundInstance {
   private final Minecraft client;
   private final FastThrowableProjectile entity;
   private double lastDistance;
   private int fade = 0;
   private boolean die = false;

   public FastProjectileSoundInstance(SoundEvent sound, Minecraft client, FastThrowableProjectile entity) {
      super(sound, SoundSource.AMBIENT, entity.getCommandSenderWorld().getRandom());
      this.client = client;
      this.entity = entity;
      this.looping = true;
      this.delay = 0;
   }

   protected abstract boolean canPlay(FastThrowableProjectile var1);

   protected abstract float getPitch(FastThrowableProjectile var1);

   protected abstract float getVolume(FastThrowableProjectile var1);

   public void tick() {
      LocalPlayer player = this.client.player;
      if (!this.entity.isRemoved() && player != null) {
         if (!this.canPlay(this.entity)) {
            this.die = true;
         }

         if (this.die) {
            if (this.fade > 0) {
               this.fade--;
            } else if (this.fade == 0) {
               this.stop();
               return;
            }
         } else if (this.fade < 3) {
            this.fade++;
         }

         this.volume = this.getVolume(this.entity) * this.fade;
         this.x = this.entity.getX();
         this.y = this.entity.getY();
         this.z = this.entity.getZ();
         this.pitch = this.getPitch(this.entity);
         Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
         if (player.getVehicle() != this.entity) {
            double distance = this.entity.position().subtract(cameraPos).length();
            this.pitch = this.pitch + (float)(0.16 * Math.atan(this.lastDistance - distance));
            this.lastDistance = distance;
         } else {
            this.lastDistance = 0.0;
         }
      } else {
         this.stop();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class FlySound extends FastProjectileSoundInstance {
      public FlySound(FastThrowableProjectile entity) {
         super(entity.getSound(), Minecraft.getInstance(), entity);
      }

      @Override
      protected boolean canPlay(FastThrowableProjectile entity) {
         return entity.isFastMoving();
      }

      @Override
      protected float getPitch(FastThrowableProjectile entity) {
         return 1.0F;
      }

      @Override
      protected float getVolume(FastThrowableProjectile entity) {
         return (float)Math.min(entity.getVolume() * 0.1 * entity.getDeltaMovement().length(), 1.5);
      }
   }
}

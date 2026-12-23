package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.VectorTool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public abstract class VehicleSoundInstance extends AbstractTickableSoundInstance {
   private final Minecraft client;
   private final VehicleEntity mobileVehicle;
   private double lastDistance;
   private int fade = 0;
   private boolean die = false;

   public VehicleSoundInstance(SoundEvent sound, Minecraft client, VehicleEntity mobileVehicle) {
      super(sound, SoundSource.AMBIENT, mobileVehicle.getCommandSenderWorld().getRandom());
      this.client = client;
      this.mobileVehicle = mobileVehicle;
      this.looping = true;
      this.delay = 0;
   }

   protected abstract boolean canPlay(VehicleEntity var1);

   protected abstract float getPitch(VehicleEntity var1);

   protected abstract float getVolume(VehicleEntity var1);

   public void tick() {
      LocalPlayer player = this.client.player;
      if (!this.mobileVehicle.isRemoved() && player != null) {
         if (!this.canPlay(this.mobileVehicle)) {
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

         this.volume = this.getVolume(this.mobileVehicle) * this.fade * Mth.clamp(0.01F * player.tickCount, 0.0F, 1.0F);
         this.x = this.mobileVehicle.getX();
         this.y = this.mobileVehicle.getY();
         this.z = this.mobileVehicle.getZ();
         this.pitch = this.getPitch(this.mobileVehicle);
         Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
         if (player.getVehicle() != this.mobileVehicle) {
            double distance = this.mobileVehicle.position().subtract(cameraPos).length();
            this.pitch = this.pitch + (float)(0.16 * Math.atan(this.lastDistance - distance));
            this.lastDistance = distance;
         } else {
            this.lastDistance = 0.0;
         }

         if (this.mobileVehicle instanceof DroneEntity drone
            && Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(drone.position()) < 0.0625) {
            this.pitch = 1.0F;
         }
      } else {
         this.stop();
      }
   }

   public static class EngineSound extends VehicleSoundInstance {
      public EngineSound(VehicleEntity mobileVehicle) {
         super(mobileVehicle.getEngineSound(), Minecraft.getInstance(), mobileVehicle);
      }

      @Override
      protected boolean canPlay(VehicleEntity mobileVehicle) {
         return mobileVehicle.engineRunning();
      }

      @Override
      protected float getPitch(VehicleEntity mobileVehicle) {
         if (mobileVehicle.getVehicleType() == VehicleType.HELICOPTER) {
            return 1.0F;
         }

         float power = mobileVehicle.getPower();
         float pitch;
         if (power < 0.5) {
            pitch = 0.6F + power * 0.4F;
         } else if (power <= 1.0F) {
            pitch = 0.8F + (power - 0.5F) * 0.4F;
         } else {
            pitch = Math.min(power, 1.5F);
         }

         if (mobileVehicle.getVehicleType() == VehicleType.AIRSHIP) {
            if (power < 0.5) {
               pitch = 0.8F + power * 0.2F;
            } else if (power <= 1.0F) {
               pitch = 0.9F + (power - 0.5F) * 0.2F;
            } else {
               pitch = Math.min(power, 1.5F);
            }
         }

         return Mth.abs(pitch);
      }

      @Override
      protected float getVolume(VehicleEntity mobileVehicle) {
         return mobileVehicle.getEngineSoundVolume();
      }
   }

   public static class HeliCrashSound extends VehicleSoundInstance {
      public HeliCrashSound(VehicleEntity mobileVehicle) {
         super((SoundEvent)ModSounds.HELI_CRASH.get(), Minecraft.getInstance(), mobileVehicle);
      }

      @Override
      protected boolean canPlay(VehicleEntity mobileVehicle) {
         return mobileVehicle.engineRunning() && mobileVehicle.heliCrash();
      }

      @Override
      protected float getPitch(VehicleEntity mobileVehicle) {
         return 0.85F + (float)Mth.clamp((mobileVehicle.getDeltaMovement().y + 0.3) * -0.5, 0.0, 0.5);
      }

      @Override
      protected float getVolume(VehicleEntity mobileVehicle) {
         return (float)Mth.clamp((mobileVehicle.getDeltaMovement().y + 0.3) * -0.25, 0.0, 5.0);
      }
   }

   public static class SkipSound extends VehicleSoundInstance {
      public SkipSound(VehicleEntity mobileVehicle) {
         super(
            mobileVehicle.getEngineInfo() instanceof EngineInfo.Track
               ? (SoundEvent)ModSounds.TRACK_VEHICLE_SKIP.get()
               : (SoundEvent)ModSounds.WHEEL_VEHICLE_SKIP.get(),
            Minecraft.getInstance(),
            mobileVehicle
         );
      }

      @Override
      protected boolean canPlay(VehicleEntity mobileVehicle) {
         return mobileVehicle.engineRunning() && mobileVehicle.vehicleSkip();
      }

      @Override
      protected float getPitch(VehicleEntity mobileVehicle) {
         return 1.0F;
      }

      @Override
      protected float getVolume(VehicleEntity mobileVehicle) {
         return (float)Mth.clamp(mobileVehicle.getDeltaMovement().length(), 0.0, 1.0);
      }
   }

   public static class StukaSound extends VehicleSoundInstance {
      public StukaSound(VehicleEntity mobileVehicle) {
         super((SoundEvent)ModSounds.STUKA.get(), Minecraft.getInstance(), mobileVehicle);
      }

      @Override
      protected boolean canPlay(VehicleEntity mobileVehicle) {
         return mobileVehicle.engineRunning() && mobileVehicle.stuka();
      }

      @Override
      protected float getPitch(VehicleEntity mobileVehicle) {
         return 1.0F;
      }

      @Override
      protected float getVolume(VehicleEntity mobileVehicle) {
         float angle = Math.max((float)VectorTool.calculateAngle(mobileVehicle.getLookAngle(), new Vec3(0.0, 1.0, 0.0)) - 95.0F, 0.0F) / 85.0F;
         return (float)Mth.clamp((-mobileVehicle.getDeltaMovement().y - 0.4) * angle * 0.2, 0.0, 5.0);
      }
   }

   public static class SwimSound extends VehicleSoundInstance {
      public SwimSound(VehicleEntity mobileVehicle) {
         super((SoundEvent)ModSounds.VEHICLE_SWIM.get(), Minecraft.getInstance(), mobileVehicle);
      }

      @Override
      protected boolean canPlay(VehicleEntity mobileVehicle) {
         return mobileVehicle.engineRunning() && mobileVehicle.isInWater();
      }

      @Override
      protected float getPitch(VehicleEntity mobileVehicle) {
         return 1.0F;
      }

      @Override
      protected float getVolume(VehicleEntity mobileVehicle) {
         return (float)Mth.lerp(
            Mth.clamp(mobileVehicle.getDeltaMovement().horizontalDistance() * (mobileVehicle.isInWater() ? 1.2 : 0.0), 0.0, 0.6F), 0.0, 0.6F
         );
      }
   }

   public static class TrackSound extends VehicleSoundInstance {
      public TrackSound(VehicleEntity mobileVehicle) {
         super((SoundEvent)ModSounds.TRACK_VEHICLE_STEP.get(), Minecraft.getInstance(), mobileVehicle);
      }

      @Override
      protected boolean canPlay(VehicleEntity mobileVehicle) {
         return mobileVehicle.engineRunning();
      }

      @Override
      protected float getPitch(VehicleEntity mobileVehicle) {
         return 1.0F;
      }

      @Override
      protected float getVolume(VehicleEntity mobileVehicle) {
         return (float)Mth.lerp(Mth.clamp(mobileVehicle.getDeltaMovement().horizontalDistance(), 0.0, 0.3F), 0.0, 0.3F) * 1.4F;
      }
   }
}

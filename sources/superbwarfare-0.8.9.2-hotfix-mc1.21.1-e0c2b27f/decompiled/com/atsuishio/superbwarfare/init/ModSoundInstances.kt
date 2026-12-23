package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.client.sound.FastProjectileSoundInstance
import com.atsuishio.superbwarfare.client.sound.HornSoundInstance
import com.atsuishio.superbwarfare.client.sound.SteelCoilMoveSoundInstance
import com.atsuishio.superbwarfare.client.sound.VehicleFireSoundInstance
import com.atsuishio.superbwarfare.client.sound.VehicleSoundInstance
import com.atsuishio.superbwarfare.entity.living.SteelCoilEntity
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.client.resources.sounds.SoundInstance
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object ModSoundInstances {
   public fun init() {
      VehicleEntity.playTrackSound = { it: VehicleEntity ->
         mc.getSoundManager().play(VehicleSoundInstance.TrackSound(it) as SoundInstance)
      }
      VehicleEntity.playEngineSound = { it: VehicleEntity ->
         mc.getSoundManager().play(VehicleSoundInstance.EngineSound(it) as SoundInstance)
      }
      VehicleEntity.playSwimSound = { it: VehicleEntity ->
         mc.getSoundManager().play(VehicleSoundInstance.SwimSound(it) as SoundInstance)
      }
      VehicleEntity.playHornSound = { it: VehicleEntity ->
         mc.getSoundManager().play(HornSoundInstance.VehicleHornSound(it) as SoundInstance)
      }
      VehicleEntity.playStukaSound = { it: VehicleEntity ->
         mc.getSoundManager().play(VehicleSoundInstance.StukaSound(it) as SoundInstance)
      }
      VehicleEntity.playHeliCrashSound = { it: VehicleEntity ->
         mc.getSoundManager().play(VehicleSoundInstance.HeliCrashSound(it) as SoundInstance)
      }
      VehicleEntity.playVehicleSkipSound = { it: VehicleEntity ->
         mc.getSoundManager().play(VehicleSoundInstance.SkipSound(it) as SoundInstance)
      }
      VehicleEntity.playFireSound = { vehicle: VehicleEntity, weaponName: java.lang.String ->
         mc.getSoundManager().play(VehicleFireSoundInstance.VehicleFireSound(vehicle, weaponName) as SoundInstance)
      }
      FastThrowableProjectile.Companion.playFlySound = { it: FastThrowableProjectile ->
         mc.getSoundManager().play(FastProjectileSoundInstance.FlySound(it) as SoundInstance)
      }
      SteelCoilEntity.Companion.playMoveSound = { it: SteelCoilEntity ->
         mc.getSoundManager().play(SteelCoilMoveSoundInstance.SteelCoilMoveSound(it) as SoundInstance)
      }
   }
}

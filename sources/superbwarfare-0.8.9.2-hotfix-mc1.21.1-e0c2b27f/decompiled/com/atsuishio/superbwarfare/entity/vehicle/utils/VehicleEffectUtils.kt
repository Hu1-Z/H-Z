package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.client.lighting.VehicleLightingHandler
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareOption
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Vector4d

public object VehicleEffectUtils {
   @JvmStatic
   public fun addRandomParticle(vehicle: VehicleEntity, particleOptions: ParticleOptions, pos: Vec3, randomPos: Float, level: Level, speed: Float, count: Int) {
      val randomX: Float = 2 * (vehicle.getRandom().nextFloat() - 0.5F)
      val randomY: Float = 2 * (vehicle.getRandom().nextFloat() - 0.5F)
      val randomZ: Float = 2 * (vehicle.getRandom().nextFloat() - 0.5F)

      repeat(count) { var10 ->
         level.addAlwaysVisibleParticle(
            particleOptions,
            true,
            pos.x + (double)(randomPos * randomX),
            pos.y + (double)(randomPos * randomY),
            pos.z + (double)(randomPos * randomZ),
            (double)(randomX * speed),
            (double)(randomY * speed),
            (double)(randomZ * speed)
         )
      }
   }

   @JvmStatic
   public fun addRandomParticle(vehicle: VehicleEntity, particleOptions: ParticleOptions, pos: Vec3, randomPos: Float, level: Level, count: Int, vec3: Vec3) {
      val randomX: Float = 2 * (vehicle.getRandom().nextFloat() - 0.5F)
      val randomY: Float = 2 * (vehicle.getRandom().nextFloat() - 0.5F)
      val randomZ: Float = 2 * (vehicle.getRandom().nextFloat() - 0.5F)

      repeat(count) { var10 ->
         level.addAlwaysVisibleParticle(
            particleOptions,
            true,
            pos.x + (double)(randomPos * randomX),
            pos.y + (double)(randomPos * randomY),
            pos.z + (double)(randomPos * randomZ),
            vec3.x,
            vec3.y,
            vec3.z
         )
      }
   }

   @JvmStatic
   public fun defaultPartDamageEffect(vehicle: VehicleEntity, pos: Vec3) {
      if (vehicle.level().isClientSide) {
         var var10001: ParticleOptions = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
         var10001 = var10001
         var var10004: Level = vehicle.level()
         addRandomParticle(vehicle, var10001, pos, 0.0F, var10004, 0.25F, 1)
         val var3: SimpleParticleType = ParticleTypes.LARGE_SMOKE
         var10001 = var3 as ParticleOptions
         var10004 = vehicle.level()
         addRandomParticle(vehicle, var10001, pos, 0.5F, var10004, 0.001F, 1)
      }
   }

   @JvmStatic
   public fun handlePartDamaged(vehicle: VehicleEntity, obbEntity: OBBEntity) {
      for (obb in obbEntity.getOBBs()) {
         val pos: Vec3 = VectorToolKt.toVec3(obb.center)
         when (VehicleEffectUtils.WhenMappings.$EnumSwitchMapping$0[obb.part.ordinal()]) {
            1 -> {
               if (vehicle.turretDamaged) {
                  vehicle.onTurretDamaged(pos)
               }
               continue
            }
            2 -> {
               if (vehicle.leftWheelDamaged) {
                  vehicle.onLeftWheelDamaged(pos)
               }
               continue
            }
            3 -> {
               if (vehicle.rightWheelDamaged) {
                  vehicle.onRightWheelDamaged(pos)
               }
               continue
            }
            4 -> {
               if (vehicle.mainEngineDamaged) {
                  vehicle.onEngine1Damaged(pos)
               }
               continue
            }
            5 -> {
               if (vehicle.subEngineDamaged) {
                  vehicle.onEngine2Damaged(pos)
               }
            }
            else -> {}
         }
      }
   }

   @JvmStatic
   public fun handlePartHealth(vehicle: VehicleEntity) {
      if (vehicle.hasTurret()
         && (vehicle.vehicleType === VehicleType.AA || vehicle.vehicleType === VehicleType.APC || vehicle.vehicleType === VehicleType.TANK)
         && vehicle.health < 0.05 * vehicle.getMaxHealth()) {
         vehicle.turretHealth = 0.0F
         vehicle.mainEngineHealth = 0.0F
         vehicle.subEngineHealth = 0.0F
      }

      if ((vehicle.vehicleType === VehicleType.HELICOPTER || vehicle.vehicleType === VehicleType.AIRPLANE || vehicle.vehicleType === VehicleType.AIRSHIP)
         && vehicle.health < 0.05 * vehicle.getMaxHealth()) {
         vehicle.mainEngineHealth = 0.0F
         vehicle.subEngineHealth = 0.0F
      }

      if (vehicle.turretHealth <= 0.0F) {
         vehicle.turretDamaged = true
      } else if (vehicle.turretHealth > 0.95 * vehicle.getTurretMaxHealth()) {
         vehicle.turretDamaged = false
      }

      if (vehicle.leftWheelHealth <= 0.0F) {
         vehicle.leftWheelDamaged = true
      } else if (vehicle.leftWheelHealth > 0.95 * vehicle.getLeftWheelMaxHealth()) {
         vehicle.leftWheelDamaged = false
      }

      if (vehicle.rightWheelHealth <= 0.0F) {
         vehicle.rightWheelDamaged = true
      } else if (vehicle.rightWheelHealth > 0.95 * vehicle.getRightWheelMaxHealth()) {
         vehicle.rightWheelDamaged = false
      }

      if (vehicle.mainEngineHealth <= 0.0F) {
         vehicle.mainEngineDamaged = true
      } else if (vehicle.mainEngineHealth > 0.95 * vehicle.getMainEngineMaxHealth()) {
         vehicle.mainEngineDamaged = false
      }

      if (vehicle.subEngineHealth <= 0.0F) {
         vehicle.subEngineDamaged = true
      } else if (vehicle.subEngineHealth > 0.95 * vehicle.getSubEngineMaxHealth()) {
         vehicle.subEngineDamaged = false
      }

      if (!vehicle.isWreck) {
         vehicle.turretHealth = Math.min(vehicle.turretHealth + 0.0025F * vehicle.getTurretMaxHealth(), vehicle.getTurretMaxHealth())
         vehicle.leftWheelHealth = Math.min(vehicle.leftWheelHealth + 0.0025F * vehicle.getLeftWheelMaxHealth(), vehicle.getLeftWheelMaxHealth())
         vehicle.rightWheelHealth = Math.min(vehicle.rightWheelHealth + 0.0025F * vehicle.getRightWheelMaxHealth(), vehicle.getRightWheelMaxHealth())
         vehicle.mainEngineHealth = Math.min(vehicle.mainEngineHealth + 0.0025F * vehicle.getMainEngineMaxHealth(), vehicle.getMainEngineMaxHealth())
         vehicle.subEngineHealth = Math.min(vehicle.subEngineHealth + 0.0025F * vehicle.getSubEngineMaxHealth(), vehicle.getSubEngineMaxHealth())
      }
   }

   @JvmStatic
   public fun playLowHealthParticle(vehicle: VehicleEntity) {
      if (vehicle.level().isClientSide) {
         var var10001: SimpleParticleType = ParticleTypes.LARGE_SMOKE
         val var1: ParticleOptions = var10001 as ParticleOptions
         var var10002: Vec3 = Vec3(vehicle.getX(), vehicle.getY() + 0.7F * vehicle.getBbHeight(), vehicle.getZ())
         var var10003: Float = 0.35F * vehicle.getBbWidth()
         var var10004: Level = vehicle.level()
         addRandomParticle(vehicle, var1, var10002, var10003, var10004, 0.01F, 1)
         var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE
         val var3: ParticleOptions = var10001 as ParticleOptions
         var10002 = Vec3(vehicle.getX(), vehicle.getY() + 0.7F * vehicle.getBbHeight(), vehicle.getZ())
         var10003 = 0.35F * vehicle.getBbWidth()
         var10004 = vehicle.level()
         addRandomParticle(vehicle, var3, var10002, var10003, var10004, 0.01F, 1)
      }
   }

   @JvmStatic
   public fun turretBurnEffectPos(vehicle: VehicleEntity): Vec3? {
      val var10000: Vec3 = vehicle.turretPos
      if (var10000 == null) {
         return null
      } else {
         val worldPosition: Vector4d = VehicleVecUtils.transformPosition(vehicle.getVehicleTransform(1.0F), var10000.x, var10000.y, var10000.z)
         return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
      }
   }

   @JvmStatic
   public fun lowHealthWarning(vehicle: VehicleEntity) {
      if (vehicle.level().isClientSide) {
         VehicleLightingHandler.handleVehicleFireLight(vehicle)
      }

      if (vehicle.data().compute().hasLowHealthWarning) {
         if (vehicle.health <= 0.4 * vehicle.getMaxHealth()) {
            val var10001: SimpleParticleType = ParticleTypes.LARGE_SMOKE
            val var7: ParticleOptions = var10001 as ParticleOptions
            val var10002: Vec3 = Vec3(vehicle.getX(), vehicle.getY() + 0.7F * vehicle.getBbHeight(), vehicle.getZ())
            val var10003: Float = 0.35F * vehicle.getBbWidth()
            val var10004: Level = vehicle.level()
            addRandomParticle(vehicle, var7, var10002, var10003, var10004, 0.01F, 1)
         }

         if (vehicle.health <= 0.25 * vehicle.getMaxHealth()) {
            playLowHealthParticle(vehicle)
         }

         if (vehicle.health <= 0.15 * vehicle.getMaxHealth()) {
            playLowHealthParticle(vehicle)
         }

         if (vehicle.health <= 0.1 * vehicle.getMaxHealth()) {
            val random: Float = 2 * (vehicle.getRandom().nextFloat() - 0.5F)
            if (vehicle.level().isClientSide) {
               var var8: SimpleParticleType = ParticleTypes.LARGE_SMOKE
               val var9: ParticleOptions = var8 as ParticleOptions
               var var18: Vec3 = Vec3(vehicle.getX(), vehicle.getY() + 0.7F * vehicle.getBbHeight(), vehicle.getZ())
               var var26: Float = 0.35F * vehicle.getBbWidth()
               var var33: Level = vehicle.level()
               addRandomParticle(vehicle, var9, var18, var26, var33, 0.01F, 2)
               var8 = ParticleTypes.CAMPFIRE_COSY_SMOKE
               val var11: ParticleOptions = var8 as ParticleOptions
               var18 = Vec3(vehicle.getX(), vehicle.getY() + 0.7F * vehicle.getBbHeight(), vehicle.getZ())
               var26 = 0.35F * vehicle.getBbWidth()
               var33 = vehicle.level()
               addRandomParticle(vehicle, var11, var18, var26, var33, 0.01F, 2)
               val var12: ParticleOptions = CustomCloudOption(1.0F, 0.1F, 0.0F, (int)(240 + 40 * random), 2.5F + 0.5F * random, -0.07F, true, true)
               var18 = Vec3(vehicle.getX(), vehicle.getY() + 0.85F * vehicle.getBbHeight(), vehicle.getZ())
               var26 = 0.35F * vehicle.getBbWidth()
               var33 = vehicle.level()
               addRandomParticle(vehicle, var12, var18, var26, var33, 0.01F, 1)
               val var13: ParticleOptions = CustomCloudOption(1.0F, 0.35F, 0.0F, (int)(80 + 40 * random), 1.5F + 0.5F * random, -0.07F, false, true)
               var18 = Vec3(vehicle.getX(), vehicle.getY() + 0.85F * vehicle.getBbHeight(), vehicle.getZ())
               var26 = 0.3F * vehicle.getBbWidth()
               var33 = vehicle.level()
               addRandomParticle(vehicle, var13, var18, var26, var33, 0.01F, 1)
            }

            if (vehicle.computed().destroyInfo.sympatheticDetonation
               && vehicle.health < 0.05 * vehicle.getMaxHealth()
               && vehicle.hasTurret()
               && (vehicle.vehicleType === VehicleType.AA || vehicle.vehicleType === VehicleType.APC || vehicle.vehicleType === VehicleType.TANK)
               && !vehicle.sympatheticDetonated
               && !vehicle.turretBurned) {
               vehicle.turretBurned = true
               vehicle.turretBurnTimer = 400
            }

            if (vehicle.turretBurnTimer > 0 && !vehicle.sympatheticDetonated && vehicle.health < 0.05 * vehicle.getMaxHealth()) {
               if (vehicle.level().isClientSide) {
                  val pos: Vec3 = turretBurnEffectPos(vehicle)
                  val dir: Vec3 = vehicle.getUpVec(1.0F)
                  var var10000: Int = (int)(12 + 10 * random)
                  var var14: Double = 0.05 * random
                  var var22: Level = vehicle.level()
                  ParticleTool.spawnDirectionalParticles(
                     var10000, var14, var22, CannonMuzzleFlareOption(1.0F, 0.97F, 0.97F, 4, 0.5F, 1, 0.3F), dir, pos, 4.5 + (double)random
                  )
                  var10000 = (int)(4 + 4 * random)
                  var14 = 0.8 * random
                  var22 = vehicle.level()
                  var var30: ParticleOptions = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
                  ParticleTool.spawnDirectionalParticles(var10000, var14, var22, var30, dir, pos, 0.4 + (double)random)
                  var10000 = (int)(4 + 4 * random)
                  var14 = 0.8 * random
                  var22 = vehicle.level()
                  var30 = ParticleTypes.LAVA
                  ParticleTool.spawnDirectionalParticles(var10000, var14, var22, var30, dir, pos, 0.4 + (double)random)
                  var10000 = (int)(4 + 4 * random)
                  var14 = 0.8 * random
                  var22 = vehicle.level()
                  val var32: SimpleParticleType = ParticleTypes.FLAME
                  ParticleTool.spawnDirectionalParticles(var10000, var14, var22, var32 as ParticleOptions, dir, pos, 0.4 + (double)random)
               }

               if (vehicle.turretBurnTimer == 400) {
                  vehicle.level()
                     .playSound(null, vehicle.getOnPos(), ModSounds.TURRET_BURN_START.get() as SoundEvent, SoundSource.BLOCKS, 4.0F, 1.0F + 0.05F * random)
                  }

               if (vehicle.turretBurnTimer % 5 == 0) {
                  vehicle.level()
                     .playSound(null, vehicle.getOnPos(), ModSounds.TURRET_BURN.get() as SoundEvent, SoundSource.BLOCKS, 1.5F, 1.0F + 0.05F * random)
                  }
            }

            if (vehicle.health > 0.05 * vehicle.getMaxHealth()) {
               vehicle.turretBurned = false
               vehicle.turretBurnTimer = 0
            }

            if (vehicle.tickCount % 15 == 0) {
               vehicle.level().playSound(null, vehicle.getOnPos(), SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1.0F, 1.0F)
            }
         }

         if (vehicle.health > 0.0F && vehicle.health < 0.1F * vehicle.getMaxHealth() && vehicle.tickCount % 13 == 0) {
            vehicle.level().playSound(null, vehicle.getOnPos(), ModSounds.NO_HEALTH.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
         } else if (vehicle.health >= 0.1F && vehicle.health < 0.4F * vehicle.getMaxHealth() && vehicle.tickCount % 10 == 0) {
            vehicle.level().playSound(null, vehicle.getOnPos(), ModSounds.LOW_HEALTH.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
         }
      }
   }
}

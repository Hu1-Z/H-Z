package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.AirShip
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Aircraft
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Helicopter
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Ship
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Tom6
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Track
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Wheel
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.WheelChair
import com.atsuishio.superbwarfare.entity.vehicle.Ac130hEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.VectorTool
import java.util.ArrayList
import java.util.Comparator
import java.util.LinkedHashMap
import java.util.Map.Entry
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import org.joml.Math
import org.joml.Quaternionf
import org.joml.Vector4d

@SourceDebugExtension(["SMAP\nVehicleEngineUtils.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleEngineUtils.kt\ncom/atsuishio/superbwarfare/entity/vehicle/utils/VehicleEngineUtils\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,2174:1\n1563#2:2175\n1634#2,3:2176\n*S KotlinDebug\n*F\n+ 1 VehicleEngineUtils.kt\ncom/atsuishio/superbwarfare/entity/vehicle/utils/VehicleEngineUtils\n*L\n2098#1:2175\n2098#1:2176,3\n*E\n"])
public object VehicleEngineUtils {
   private const val OA_SCAN_INTERVAL: Int = 5
   private const val OA_SCAN_RANGE: Double = 360.0
   private const val OA_SCAN_STEP: Double = 20.0
   private const val OA_FAN_HALF_ANGLE: Double = 15.0
   private const val OA_FAN_RAYS: Int = 9
   private const val OA_SAFETY_BASE: Double = 10.0
   private const val OA_SAFETY_SPEED_FACTOR: Double = 0.15
   private const val OA_DANGER_DISTANCE: Double = 300.0
   private const val OA_MAX_CLIMB_PITCH: Float = -25.0F
   private const val OA_SKIP_SPEED: Double = 5.0
   private const val OA_RELEASE_GRACE: Int = 12
   private final val avoidanceCache: MutableMap<Int, com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceCache> =
      LinkedHashMap() as java.util.Map

   @JvmStatic
   public fun VehicleEntity.trackEngine(engineInfo: Track) {
      val buoyancy: Double = engineInfo.getBuoyancy()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$trackEngine`.power))
      val wheelRotSpeed: Double = engineInfo.getWheelRotSpeed()
      val wheelDifferential: Double = engineInfo.getWheelDifferential()
      val trackSpeed: Double = engineInfo.trackRotSpeed
      val trackDifferential: Double = engineInfo.trackDifferential
      val maxForwardSpeedRate: Float = engineInfo.getMaxForwardSpeedRate()
      val maxBackwardSpeedRate: Float = engineInfo.getMaxBackwardSpeedRate()
      var powerAdd: Float = engineInfo.getIncrement()
      var powerReduce: Float = engineInfo.getDecrement()
      val steeringSpeed: Float = engineInfo.getSteeringSpeed()
      if (buoyancy != 0.0) {
         `$this$trackEngine`.setDeltaMovement(
            `$this$trackEngine`.getDeltaMovement().add(0.0, buoyancy * VehicleVecUtils.getSubmergedHeight(`$this$trackEngine`), 0.0)
         )
      }

      val var25: Float = if (`$this$trackEngine`.drift() && `$this$trackEngine`.rightInputDown) 0.0F else 1.0F
      val leftDrift: Float = if (`$this$trackEngine`.drift() && `$this$trackEngine`.leftInputDown) 0.0F else 1.0F
      if (`$this$trackEngine`.onGround()) {
         var passenger0: Float = if (`$this$trackEngine`.drift())
            0.95F
            else
            0.54F + 0.25F * Mth.abs((float)`$this$trackEngine`.getDeltaMovement().normalize().dot(`$this$trackEngine`.getViewVector(1.0F)))
            if (`$this$trackEngine`.isInFluidType()) {
            passenger0 -= 3.0F * (float)VehicleVecUtils.getSubmergedHeight(`$this$trackEngine`) * (float)`$this$trackEngine`.getDeltaMovement().lengthSqr()
         }

         `$this$trackEngine`.setDeltaMovement(
            `$this$trackEngine`.getDeltaMovement()
               .add(
                  `$this$trackEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(
                        (if (`$this$trackEngine`.drift()) 0.001 else 0.05)
                           * `$this$trackEngine`.getDeltaMovement().dot(`$this$trackEngine`.getViewVector(1.0F))
                     )
               )
         )
         `$this$trackEngine`.setDeltaMovement(`$this$trackEngine`.getDeltaMovement().multiply((double)passenger0, 0.99, (double)passenger0))
      } else if (`$this$trackEngine`.isInFluidType()) {
         powerAdd *= 0.1F
         powerReduce *= 0.1F
         val var26: Float = Mth.clamp(
            0.9F
               + 0.09F * Mth.abs((float)`$this$trackEngine`.getDeltaMovement().normalize().dot(`$this$trackEngine`.getViewVector(1.0F)))
               - 4.0F * (float)`$this$trackEngine`.getDeltaMovement().lengthSqr()
               - (float)VehicleVecUtils.getSubmergedHeight(`$this$trackEngine`) * 0.02F,
            0.0F,
            0.99F
         )
         `$this$trackEngine`.setDeltaMovement(
            `$this$trackEngine`.getDeltaMovement()
               .add(
                  `$this$trackEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * `$this$trackEngine`.getDeltaMovement().dot(`$this$trackEngine`.getViewVector(1.0F)))
               )
         )
         `$this$trackEngine`.setDeltaMovement(`$this$trackEngine`.getDeltaMovement().multiply((double)var26, 0.85, (double)var26))
      } else {
         `$this$trackEngine`.setDeltaMovement(`$this$trackEngine`.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      if (`$this$trackEngine`.level().isClientSide
         && `$this$trackEngine`.isInFluidType()
         && `$this$trackEngine`.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
         var var10001: SimpleParticleType = ParticleTypes.CLOUD
         val var33: ParticleOptions = var10001 as ParticleOptions
         var var10002: Vec3 = `$this$trackEngine`.position().add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$trackEngine`) - 0.2, 0.0)
         var var10004: Level = `$this$trackEngine`.level()
         `$this$trackEngine`.addRandomParticle(
            var33, var10002, 1.0F, var10004, 0.0F, (int)((double)2 + (double)4 * `$this$trackEngine`.getDeltaMovement().length())
         )
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP
         val var35: ParticleOptions = var10001 as ParticleOptions
         var10002 = `$this$trackEngine`.position().add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$trackEngine`) - 0.2, 0.0)
         var10004 = `$this$trackEngine`.level()
         `$this$trackEngine`.addRandomParticle(
            var35, var10002, 1.0F, var10004, 0.0F, (int)((double)2 + (double)10 * `$this$trackEngine`.getDeltaMovement().length())
         )
      }

      val var27: Entity = `$this$trackEngine`.getFirstPassenger()
      if (`$this$trackEngine`.energy <= energyCost || `$this$trackEngine`.maxEnergy > 0 && `$this$trackEngine`.energy <= 0) {
         `$this$trackEngine`.forwardInputDown = false
         `$this$trackEngine`.backInputDown = false
         `$this$trackEngine`.leftInputDown = false
         `$this$trackEngine`.rightInputDown = false
         `$this$trackEngine`.power = `$this$trackEngine`.power * 0.95F
      }

      if (var27 == null) {
         `$this$trackEngine`.leftInputDown = false
         `$this$trackEngine`.rightInputDown = false
         `$this$trackEngine`.forwardInputDown = false
         `$this$trackEngine`.backInputDown = false
         `$this$trackEngine`.power = 0.0F
      }

      val maxPower: Float = if (`$this$trackEngine`.sprintInputDown)
         1.25F
         else
         (if (`$this$trackEngine`.power > 1.0F) `$this$trackEngine`.power - 0.002F else 1.0F)
         if (`$this$trackEngine`.forwardInputDown && !`$this$trackEngine`.backInputDown) {
         `$this$trackEngine`.power = Math.min(
            `$this$trackEngine`.power
               + (if (`$this$trackEngine`.power < 0.0F) powerAdd * 2.0F else powerAdd) * (maxPower - Mth.abs(`$this$trackEngine`.power) / 1.02F),
            maxPower
         )
      }

      if (`$this$trackEngine`.backInputDown) {
         `$this$trackEngine`.power = Math.max(
            `$this$trackEngine`.power
               - (if (`$this$trackEngine`.power > 0.0F) powerReduce * 4.0F else powerReduce) * (maxPower - Mth.abs(`$this$trackEngine`.power) / 1.02F),
            -1.0F
         )
         if (`$this$trackEngine`.rightInputDown) {
            `$this$trackEngine`.holdTick = `$this$trackEngine`.holdTick + 1
            `$this$trackEngine`.deltaRot = `$this$trackEngine`.deltaRot + steeringSpeed * 0.12F * (float)Math.min(`$this$trackEngine`.holdTick, 10)
         } else if (`$this$trackEngine`.leftInputDown) {
            `$this$trackEngine`.holdTick = `$this$trackEngine`.holdTick + 1
            `$this$trackEngine`.deltaRot = `$this$trackEngine`.deltaRot - steeringSpeed * 0.12F * (float)Math.min(`$this$trackEngine`.holdTick, 10)
         } else {
            `$this$trackEngine`.holdTick = 0
         }
      } else if (`$this$trackEngine`.rightInputDown) {
         `$this$trackEngine`.holdTick = `$this$trackEngine`.holdTick + 1
         `$this$trackEngine`.deltaRot = `$this$trackEngine`.deltaRot - steeringSpeed * 0.12F * (float)Math.min(`$this$trackEngine`.holdTick, 10)
      } else if (`$this$trackEngine`.leftInputDown) {
         `$this$trackEngine`.holdTick = `$this$trackEngine`.holdTick + 1
         `$this$trackEngine`.deltaRot = `$this$trackEngine`.deltaRot + steeringSpeed * 0.12F * (float)Math.min(`$this$trackEngine`.holdTick, 10)
      } else {
         `$this$trackEngine`.holdTick = 0
      }

      `$this$trackEngine`.targetSpeed = if (`$this$trackEngine`.power > 0.0F)
         (double)(maxForwardSpeedRate * ((float)1 + `$this$trackEngine`.getXRot() / (float)60))
         else
         (double)(maxBackwardSpeedRate * ((float)1 - `$this$trackEngine`.getXRot() / (float)60))
         if (!`$this$trackEngine`.forwardInputDown && !`$this$trackEngine`.backInputDown) {
         `$this$trackEngine`.power = `$this$trackEngine`.power * 0.96F
      }

      if (`$this$trackEngine`.upInputDown) {
         `$this$trackEngine`.power = `$this$trackEngine`.power
            * (if (`$this$trackEngine`.isInFluidType()) 0.97F else (if (`$this$trackEngine`.drift()) 0.96F else 0.6F))
         }

      if (`$this$trackEngine`.rightInputDown || `$this$trackEngine`.leftInputDown) {
         `$this$trackEngine`.power = `$this$trackEngine`.power * 0.995F
      }

      if (`$this$trackEngine`.level() is ServerLevel) {
         `$this$trackEngine`.consumeEnergy(energyCost)
      }

      `$this$trackEngine`.deltaRot = `$this$trackEngine`.deltaRot
         * (float)Math.max((double)0.76F - (double)0.1F * `$this$trackEngine`.getDeltaMovement().horizontalDistance(), 0.3)
         val var31: Double = `$this$trackEngine`.getDeltaMovement().dot(`$this$trackEngine`.getViewVector(1.0F))
      `$this$trackEngine`.leftWheelRot = (float)(
         (double)`$this$trackEngine`.leftWheelRot
            - wheelRotSpeed * var31 * (double)leftDrift
            + Mth.clamp(wheelDifferential * (double)`$this$trackEngine`.deltaRot * (double)leftDrift, -5.0, 5.0)
      )
      `$this$trackEngine`.rightWheelRot = (float)(
         (double)`$this$trackEngine`.rightWheelRot
            - wheelRotSpeed * var31 * (double)var25
            - Mth.clamp(wheelDifferential * (double)`$this$trackEngine`.deltaRot * (double)var25, -5.0, 5.0)
      )
      `$this$trackEngine`.leftTrack = (float)(
         (double)`$this$trackEngine`.leftTrack
            - trackSpeed * java.lang.Math.PI * var31 * (double)leftDrift
            + Mth.clamp(trackDifferential * java.lang.Math.PI * (double)`$this$trackEngine`.deltaRot * (double)leftDrift, -5.0, 5.0)
      )
      `$this$trackEngine`.rightTrack = (float)(
         (double)`$this$trackEngine`.rightTrack
            - trackSpeed * java.lang.Math.PI * var31 * (double)var25
            - Mth.clamp(trackDifferential * java.lang.Math.PI * (double)`$this$trackEngine`.deltaRot * (double)var25, -5.0, 5.0)
      )
      val var32: Byte
      if (`$this$trackEngine`.leftWheelDamaged && `$this$trackEngine`.rightWheelDamaged) {
         `$this$trackEngine`.power = `$this$trackEngine`.power * 0.93F
         var32 = 0
      } else if (`$this$trackEngine`.leftWheelDamaged) {
         `$this$trackEngine`.power = `$this$trackEngine`.power * 0.975F
         var32 = 3
      } else if (`$this$trackEngine`.rightWheelDamaged) {
         `$this$trackEngine`.power = `$this$trackEngine`.power * 0.975F
         var32 = -3
      } else {
         var32 = 0
      }

      if (`$this$trackEngine`.mainEngineDamaged) {
         `$this$trackEngine`.power = `$this$trackEngine`.power * 0.96F
      }

      `$this$trackEngine`.setYRot(
         (float)(
            (double)`$this$trackEngine`.getYRot()
               - (if (`$this$trackEngine`.isInFluidType() && !`$this$trackEngine`.onGround()) 2.5 else 8.0) * (double)`$this$trackEngine`.deltaRot
               - (double)var32 * var31
         )
      )
      if (`$this$trackEngine`.isInFluidType() || `$this$trackEngine`.onGround()) {
         `$this$trackEngine`.setDeltaMovement(
            `$this$trackEngine`.getDeltaMovement()
               .add(
                  `$this$trackEngine`.getViewVector(1.0F)
                     .scale((if (`$this$trackEngine`.drift()) 0.03 else 0.15) * `$this$trackEngine`.targetSpeed * (double)`$this$trackEngine`.power)
               )
         )
      }
   }

   @JvmStatic
   public fun VehicleEntity.wheelEngine(engineInfo: Wheel) {
      val buoyancy: Double = engineInfo.getBuoyancy()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$wheelEngine`.power))
      val wheelRotSpeed: Double = engineInfo.wheelRotSpeed
      val wheelDifferential: Double = engineInfo.wheelDifferential
      val maxForwardSpeedRate: Float = engineInfo.maxForwardSpeedRate
      val maxBackwardSpeedRate: Float = engineInfo.maxBackwardSpeedRate
      var powerAdd: Float = engineInfo.getIncrement()
      var powerReduce: Float = engineInfo.getDecrement()
      var steeringSpeed: Float = engineInfo.steeringSpeed
      val level: Level = `$this$wheelEngine`.level()
      if (buoyancy != 0.0) {
         `$this$wheelEngine`.setDeltaMovement(
            `$this$wheelEngine`.getDeltaMovement().add(0.0, buoyancy * VehicleVecUtils.getSubmergedHeight(`$this$wheelEngine`), 0.0)
         )
      }

      if (`$this$wheelEngine`.onGround()) {
         var var20: Float = if (`$this$wheelEngine`.drift())
            0.96F
            else
            0.54F + 0.25F * Mth.abs((float)`$this$wheelEngine`.getDeltaMovement().normalize().dot(`$this$wheelEngine`.getViewVector(1.0F)))
            if (`$this$wheelEngine`.isInFluidType()) {
            var20 -= 3.0F * (float)VehicleVecUtils.getSubmergedHeight(`$this$wheelEngine`) * (float)`$this$wheelEngine`.getDeltaMovement().lengthSqr()
         }

         `$this$wheelEngine`.setDeltaMovement(
            `$this$wheelEngine`.getDeltaMovement()
               .add(
                  `$this$wheelEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(
                        (if (`$this$wheelEngine`.drift()) 0.001 else 0.05)
                           * `$this$wheelEngine`.getDeltaMovement().dot(`$this$wheelEngine`.getViewVector(1.0F))
                     )
               )
         )
         `$this$wheelEngine`.setDeltaMovement(`$this$wheelEngine`.getDeltaMovement().multiply((double)var20, 0.99, (double)var20))
      } else if (`$this$wheelEngine`.isInFluidType()) {
         powerAdd *= 0.1F
         powerReduce *= 0.1F
         val var21: Float = Mth.clamp(
            0.9F
               + 0.09F * Mth.abs((float)`$this$wheelEngine`.getDeltaMovement().normalize().dot(`$this$wheelEngine`.getViewVector(1.0F)))
               - 4.0F * (float)`$this$wheelEngine`.getDeltaMovement().lengthSqr()
               - (float)VehicleVecUtils.getSubmergedHeight(`$this$wheelEngine`) * 0.02F,
            0.0F,
            0.99F
         )
         `$this$wheelEngine`.setDeltaMovement(
            `$this$wheelEngine`.getDeltaMovement()
               .add(
                  `$this$wheelEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * `$this$wheelEngine`.getDeltaMovement().dot(`$this$wheelEngine`.getViewVector(1.0F)))
               )
         )
         `$this$wheelEngine`.setDeltaMovement(`$this$wheelEngine`.getDeltaMovement().multiply((double)var21, 0.85, (double)var21))
      } else {
         `$this$wheelEngine`.setDeltaMovement(`$this$wheelEngine`.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      if (level.isClientSide) {
         if (`$this$wheelEngine`.isInFluidType() && `$this$wheelEngine`.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
            var var10001: SimpleParticleType = ParticleTypes.CLOUD
            val var30: ParticleOptions = var10001 as ParticleOptions
            var var10002: Vec3 = `$this$wheelEngine`.position().add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$wheelEngine`) - 0.2, 0.0)
            var var10004: Level = `$this$wheelEngine`.level()
            `$this$wheelEngine`.addRandomParticle(
               var30, var10002, 1.0F, var10004, 0.0F, (int)((double)2 + (double)4 * `$this$wheelEngine`.getDeltaMovement().length())
            )
            var10001 = ParticleTypes.BUBBLE_COLUMN_UP
            val var32: ParticleOptions = var10001 as ParticleOptions
            var10002 = `$this$wheelEngine`.position().add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$wheelEngine`) - 0.2, 0.0)
            var10004 = `$this$wheelEngine`.level()
            `$this$wheelEngine`.addRandomParticle(
               var32, var10002, 1.0F, var10004, 0.0F, (int)((double)2 + (double)10 * `$this$wheelEngine`.getDeltaMovement().length())
            )
         }

         if (`$this$wheelEngine`.upInputDown && `$this$wheelEngine`.onGround() && `$this$wheelEngine`.getDeltaMovement().horizontalDistanceSqr() > 0.01) {
            for (maxPower in `$this$wheelEngine`.computed().terrainCompat) {
               val i: Vector4d = `$this$wheelEngine`.transformPosition(`$this$wheelEngine`.getVehicleTransform(1.0F), maxPower.x, maxPower.y, maxPower.z)
               `$this$wheelEngine`.level().addParticle(CustomCloudOption(0, 200, 1.5F, 0.0F, false, false), i.x, i.y, i.z, 0.0, 0.0, 0.0)
            }
         }
      }

      val var23: Entity = `$this$wheelEngine`.getFirstPassenger()
      if (`$this$wheelEngine`.energy <= energyCost || `$this$wheelEngine`.maxEnergy > 0 && `$this$wheelEngine`.energy <= 0) {
         `$this$wheelEngine`.forwardInputDown = false
         `$this$wheelEngine`.backInputDown = false
         `$this$wheelEngine`.leftInputDown = false
         `$this$wheelEngine`.rightInputDown = false
         `$this$wheelEngine`.power = `$this$wheelEngine`.power * 0.95F
         `$this$wheelEngine`.deltaRot = `$this$wheelEngine`.deltaRot * 0.5F
      }

      if (var23 == null) {
         `$this$wheelEngine`.leftInputDown = false
         `$this$wheelEngine`.rightInputDown = false
         `$this$wheelEngine`.forwardInputDown = false
         `$this$wheelEngine`.backInputDown = false
         `$this$wheelEngine`.power = 0.0F
      }

      val var24: Float = if (`$this$wheelEngine`.sprintInputDown)
         1.3F
         else
         (if (`$this$wheelEngine`.power > 1.0F) `$this$wheelEngine`.power - 0.002F else 1.0F)
         if (`$this$wheelEngine`.forwardInputDown && !`$this$wheelEngine`.backInputDown) {
         `$this$wheelEngine`.power = Math.min(
            `$this$wheelEngine`.power
               + (if (`$this$wheelEngine`.power < 0.0F) powerAdd * 2.0F else powerAdd) * (var24 - Mth.abs(`$this$wheelEngine`.power) / 1.02F),
            var24
         )
      }

      if (`$this$wheelEngine`.backInputDown) {
         `$this$wheelEngine`.power = Math.max(
            `$this$wheelEngine`.power
               - (if (`$this$wheelEngine`.power > 0.0F) powerReduce * 4.0F else powerReduce) * (var24 - Mth.abs(`$this$wheelEngine`.power) / 1.02F),
            -1.0F
         )
      }

      `$this$wheelEngine`.targetSpeed = if (`$this$wheelEngine`.power > 0.0F)
         (double)(maxForwardSpeedRate * ((float)1 + `$this$wheelEngine`.getXRot() / (float)60))
         else
         (double)(maxBackwardSpeedRate * ((float)1 - `$this$wheelEngine`.getXRot() / (float)60))
         if (!`$this$wheelEngine`.forwardInputDown && !`$this$wheelEngine`.backInputDown) {
         `$this$wheelEngine`.power = `$this$wheelEngine`.power * 0.97F
      }

      if (`$this$wheelEngine`.upInputDown) {
         `$this$wheelEngine`.power = `$this$wheelEngine`.power
            * (if (`$this$wheelEngine`.isInFluidType()) 0.97F else (if (`$this$wheelEngine`.drift()) 0.93F else 0.6F))
         }

      if (`$this$wheelEngine`.rightInputDown || `$this$wheelEngine`.leftInputDown) {
         `$this$wheelEngine`.power = `$this$wheelEngine`.power * 0.995F
      }

      if (level is ServerLevel) {
         `$this$wheelEngine`.consumeEnergy(energyCost)
      }

      val var26: Byte
      if (`$this$wheelEngine`.leftWheelDamaged && `$this$wheelEngine`.rightWheelDamaged) {
         `$this$wheelEngine`.power = `$this$wheelEngine`.power * 0.93F
         var26 = 0
      } else if (`$this$wheelEngine`.leftWheelDamaged) {
         `$this$wheelEngine`.power = `$this$wheelEngine`.power * 0.975F
         var26 = 3
      } else if (`$this$wheelEngine`.rightWheelDamaged) {
         `$this$wheelEngine`.power = `$this$wheelEngine`.power * 0.975F
         var26 = -3
      } else {
         var26 = 0
      }

      if (`$this$wheelEngine`.mainEngineDamaged) {
         `$this$wheelEngine`.power = `$this$wheelEngine`.power * 0.875F
      }

      if (`$this$wheelEngine`.drift()) {
         steeringSpeed *= 1.5F
      }

      if (`$this$wheelEngine`.rightInputDown) {
         `$this$wheelEngine`.holdTick = `$this$wheelEngine`.holdTick + 1
         `$this$wheelEngine`.deltaRot = `$this$wheelEngine`.deltaRot + steeringSpeed * 0.12F * (float)Math.min(`$this$wheelEngine`.holdTick, 10)
      } else if (`$this$wheelEngine`.leftInputDown) {
         `$this$wheelEngine`.holdTick = `$this$wheelEngine`.holdTick + 1
         `$this$wheelEngine`.deltaRot = `$this$wheelEngine`.deltaRot - steeringSpeed * 0.12F * (float)Math.min(`$this$wheelEngine`.holdTick, 10)
      } else {
         `$this$wheelEngine`.holdTick = 0
      }

      `$this$wheelEngine`.deltaRot = `$this$wheelEngine`.deltaRot
         * (float)Math.max((double)0.78F - (double)0.25F * `$this$wheelEngine`.getDeltaMovement().horizontalDistance(), 0.1)
         val var29: Double = `$this$wheelEngine`.getDeltaMovement().dot(`$this$wheelEngine`.getViewVector(1.0F))
      `$this$wheelEngine`.leftWheelRot = (float)(
         (double)`$this$wheelEngine`.leftWheelRot
            - wheelRotSpeed * var29
            - Mth.clamp(wheelDifferential * (double)`$this$wheelEngine`.deltaRot, -5.0, 5.0) * `$this$wheelEngine`.getDeltaMovement().length()
      )
      `$this$wheelEngine`.rightWheelRot = (float)(
         (double)`$this$wheelEngine`.rightWheelRot
            - wheelRotSpeed * var29
            + Mth.clamp(wheelDifferential * (double)`$this$wheelEngine`.deltaRot, -5.0, 5.0) * `$this$wheelEngine`.getDeltaMovement().length()
      )
      `$this$wheelEngine`.rudderRot = Mth.clamp(`$this$wheelEngine`.rudderRot - `$this$wheelEngine`.deltaRot, -0.8F, 0.8F) * 0.75F
      `$this$wheelEngine`.setYRot(
         (float)(
            (double)`$this$wheelEngine`.getYRot()
               - Math.max(
                     (double)(if (`$this$wheelEngine`.isInFluidType() && !`$this$wheelEngine`.onGround()) 6 else 12)
                        * `$this$wheelEngine`.getDeltaMovement().horizontalDistance(),
                     0.0
                  )
                  * (double)`$this$wheelEngine`.rudderRot
                  * (double)(if (`$this$wheelEngine`.power > 0.0F) 1 else -1)
               - (double)var26 * var29
         )
      )
      if (`$this$wheelEngine`.isInFluidType() || `$this$wheelEngine`.onGround()) {
         `$this$wheelEngine`.setDeltaMovement(
            `$this$wheelEngine`.getDeltaMovement()
               .add(
                  `$this$wheelEngine`.getViewVector(1.0F)
                     .scale((if (`$this$wheelEngine`.drift()) 0.02 else 0.15) * `$this$wheelEngine`.targetSpeed * (double)`$this$wheelEngine`.power)
               )
         )
      }
   }

   @JvmStatic
   public fun VehicleEntity.shipEngine(engineInfo: Ship) {
      val buoyancy: Double = engineInfo.getBuoyancy()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$shipEngine`.power))
      val maxForwardSpeedRate: Float = engineInfo.maxForwardSpeedRate
      val maxBackwardSpeedRate: Float = engineInfo.maxBackwardSpeedRate
      val powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      val steeringSpeed: Float = engineInfo.steeringSpeed
      val bodyPitchRate: Double = engineInfo.bodyPitchRate
      if (buoyancy != 0.0) {
         `$this$shipEngine`.setDeltaMovement(
            `$this$shipEngine`.getDeltaMovement().add(0.0, buoyancy * VehicleVecUtils.getSubmergedHeight(`$this$shipEngine`), 0.0)
         )
      }

      if (`$this$shipEngine`.onGround()) {
         `$this$shipEngine`.setDeltaMovement(`$this$shipEngine`.getDeltaMovement().multiply(0.75, 0.99, 0.75))
      } else if (`$this$shipEngine`.isInFluidType()) {
         val var15: Double = 0.835F
            - 0.04F * java.lang.Math.min(VehicleVecUtils.getSubmergedHeight(`$this$shipEngine`), (double)`$this$shipEngine`.getBbHeight())
            + 0.005F * Mth.abs((float)`$this$shipEngine`.getDeltaMovement().normalize().dot(`$this$shipEngine`.getViewVector(1.0F)))
            `$this$shipEngine`.setDeltaMovement(
            `$this$shipEngine`.getDeltaMovement()
               .add(
                  `$this$shipEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * `$this$shipEngine`.getDeltaMovement().dot(`$this$shipEngine`.getViewVector(1.0F)))
               )
         )
         `$this$shipEngine`.setDeltaMovement(`$this$shipEngine`.getDeltaMovement().multiply(var15, 0.85, var15))
      } else {
         `$this$shipEngine`.setDeltaMovement(`$this$shipEngine`.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      if (`$this$shipEngine`.level().isClientSide
         && `$this$shipEngine`.isInFluidType()
         && `$this$shipEngine`.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
         val var16: Double = `$this$shipEngine`.getY() + VehicleVecUtils.getSubmergedHeight(`$this$shipEngine`) - 0.2
         var var10001: SimpleParticleType = ParticleTypes.CLOUD
         val var20: ParticleOptions = var10001 as ParticleOptions
         var var10002: Vec3 = `$this$shipEngine`.position().add(0.0, var16, 0.0)
         var var10004: Level = `$this$shipEngine`.level()
         `$this$shipEngine`.addRandomParticle(
            var20, var10002, 1.2F, var10004, 0.0F, (int)((double)2 + (double)4 * `$this$shipEngine`.getDeltaMovement().length())
         )
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP
         val var22: ParticleOptions = var10001 as ParticleOptions
         var10002 = `$this$shipEngine`.position().add(0.0, var16, 0.0)
         var10004 = `$this$shipEngine`.level()
         `$this$shipEngine`.addRandomParticle(
            var22, var10002, 1.2F, var10004, 0.0F, (int)((double)2 + (double)10 * `$this$shipEngine`.getDeltaMovement().length())
         )
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP
         val var24: ParticleOptions = var10001 as ParticleOptions
         var10002 = `$this$shipEngine`.position().add(-4.5 * `$this$shipEngine`.getLookAngle().x, var16 - 0.25, -4.5 * `$this$shipEngine`.getLookAngle().z)
         var10004 = `$this$shipEngine`.level()
         `$this$shipEngine`.addRandomParticle(var24, var10002, 0.3F, var10004, 0.0F, (int)((float)40 * Mth.abs(`$this$shipEngine`.power)))
      }

      val var17: Entity = `$this$shipEngine`.getFirstPassenger()
      if (`$this$shipEngine`.energy <= energyCost || `$this$shipEngine`.maxEnergy > 0 && `$this$shipEngine`.energy <= 0) {
         `$this$shipEngine`.forwardInputDown = false
         `$this$shipEngine`.backInputDown = false
         `$this$shipEngine`.power = `$this$shipEngine`.power * 0.95F
      }

      if (var17 == null) {
         `$this$shipEngine`.leftInputDown = false
         `$this$shipEngine`.rightInputDown = false
         `$this$shipEngine`.forwardInputDown = false
         `$this$shipEngine`.backInputDown = false
      }

      val maxPower: Float = if (`$this$shipEngine`.sprintInputDown)
         1.3F
         else
         (if (`$this$shipEngine`.power > 1.0F) `$this$shipEngine`.power - 0.002F else 1.0F)
         if (`$this$shipEngine`.forwardInputDown && !`$this$shipEngine`.backInputDown) {
         `$this$shipEngine`.power = Math.min(
            `$this$shipEngine`.power
               + (if (`$this$shipEngine`.power < 0.0F) powerAdd * 2.0F else powerAdd) * (maxPower - Mth.abs(`$this$shipEngine`.power) / 1.02F),
            maxPower
         )
      }

      if (`$this$shipEngine`.backInputDown) {
         `$this$shipEngine`.power = Math.max(
            `$this$shipEngine`.power
               - (if (`$this$shipEngine`.power > 0.0F) powerReduce * 4.0F else powerReduce) * (maxPower - Mth.abs(`$this$shipEngine`.power) / 1.02F),
            -1.0F
         )
      }

      `$this$shipEngine`.targetSpeed = if (`$this$shipEngine`.power > 0.0F) (double)maxForwardSpeedRate else (double)maxBackwardSpeedRate
      if (!`$this$shipEngine`.forwardInputDown && !`$this$shipEngine`.backInputDown) {
         `$this$shipEngine`.power = `$this$shipEngine`.power * 0.97F
      }

      if (`$this$shipEngine`.rightInputDown || `$this$shipEngine`.leftInputDown) {
         `$this$shipEngine`.power = `$this$shipEngine`.power * 0.98F
      }

      if (`$this$shipEngine`.mainEngineDamaged) {
         `$this$shipEngine`.power = `$this$shipEngine`.power * 0.875F
      }

      if (`$this$shipEngine`.level() is ServerLevel) {
         `$this$shipEngine`.consumeEnergy(energyCost)
      }

      if (`$this$shipEngine`.rightInputDown) {
         `$this$shipEngine`.holdTick = `$this$shipEngine`.holdTick + 1
         `$this$shipEngine`.deltaRot = `$this$shipEngine`.deltaRot - steeringSpeed * 0.03F * (float)Math.min(`$this$shipEngine`.holdTick, 40)
      } else if (`$this$shipEngine`.leftInputDown) {
         `$this$shipEngine`.holdTick = `$this$shipEngine`.holdTick + 1
         `$this$shipEngine`.deltaRot = `$this$shipEngine`.deltaRot + steeringSpeed * 0.03F * (float)Math.min(`$this$shipEngine`.holdTick, 40)
      } else {
         `$this$shipEngine`.holdTick = 0
      }

      `$this$shipEngine`.deltaRot = `$this$shipEngine`.deltaRot
         * (float)Math.max((double)0.78F - (double)0.25F * `$this$shipEngine`.getDeltaMovement().horizontalDistance(), 0.1)
         `$this$shipEngine`.propellerRot = `$this$shipEngine`.propellerRot + (float)2 * `$this$shipEngine`.power
      `$this$shipEngine`.rudderRot = Mth.clamp(`$this$shipEngine`.rudderRot - `$this$shipEngine`.deltaRot, -0.8F, 0.8F) * 0.75F
      if (!`$this$shipEngine`.isInFluidType() && !`$this$shipEngine`.isUnderWater()) {
         `$this$shipEngine`.setXRot(`$this$shipEngine`.getXRot() * 0.99F)
      } else {
         `$this$shipEngine`.setXRot(`$this$shipEngine`.getXRot() * 0.85F)
         val var10000: Float = 90
         val var25: Vec3 = `$this$shipEngine`.getDeltaMovement()
         val var28: Vec3 = `$this$shipEngine`.getViewVector(1.0F)
         `$this$shipEngine`.setXRot(
            (float)(
               (double)`$this$shipEngine`.getXRot()
                  - (double)(
                        (var10000 - (float)VehicleVecUtils.calculateAngle(var25, var28)) / (float)90 * (float)(if (`$this$shipEngine`.onGround()) 0 else 1)
                     )
                     * bodyPitchRate
                     * `$this$shipEngine`.getDeltaMovement().horizontalDistance()
            )
         )
         `$this$shipEngine`.setYRot(
            (float)(
               (double)`$this$shipEngine`.getYRot()
                  - (double)20
                     * `$this$shipEngine`.getDeltaMovement().horizontalDistance()
                     * (double)`$this$shipEngine`.deltaRot
                     * (double)(if (`$this$shipEngine`.power > 0.0F) 1 else -1)
            )
         )
         `$this$shipEngine`.setDeltaMovement(
            `$this$shipEngine`.getDeltaMovement()
               .add(
                  `$this$shipEngine`.getViewVector(1.0F)
                     .scale(
                        0.11
                           * `$this$shipEngine`.targetSpeed
                           * (double)`$this$shipEngine`.power
                           * (double)(if (Mth.abs(`$this$shipEngine`.power) <= 1.0F) Mth.abs(`$this$shipEngine`.power) else 1.0F)
                     )
               )
         )
         `$this$shipEngine`.setDeltaMovement(
            `$this$shipEngine`.getDeltaMovement()
               .add(
                  `$this$shipEngine`.getUpVec(1.0F)
                     .scale(
                        `$this$shipEngine`.getDeltaMovement().length()
                           * 0.005
                           * VehicleVecUtils.getSubmergedHeight(`$this$shipEngine`)
                           * (double)Mth.abs(`$this$shipEngine`.getXRot())
                     )
               )
         )
      }

      `$this$shipEngine`.setZRot(`$this$shipEngine`.roll * 0.95F)
   }

   @JvmStatic
   public fun VehicleEntity.helicopterEngine(engineInfo: Helicopter) {
      val energyCost: Int = (int)engineInfo.getEnergyCostRate()
      val powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      var pitchSpeed: Float = engineInfo.pitchSpeed
      var yawSpeed: Float = engineInfo.yawSpeed
      var rollSpeed: Float = engineInfo.rollSpeed
      val lift: Float = engineInfo.liftSpeed
      val speed: Float = engineInfo.speed
      if (`$this$helicopterEngine`.onGround()) {
         `$this$helicopterEngine`.setDeltaMovement(`$this$helicopterEngine`.getDeltaMovement().multiply(0.85, 1.0, 0.85))
      } else {
         if (!`$this$helicopterEngine`.sympatheticDetonated) {
            `$this$helicopterEngine`.setZRot(`$this$helicopterEngine`.roll * (if (`$this$helicopterEngine`.backInputDown) 0.9F else 0.99F))
         }

         val pilot: Float = (float)Mth.clamp(
            (double)0.93499F
               - 0.01 * `$this$helicopterEngine`.getDeltaMovement().lengthSqr()
               + 0.07 * (double)speed
               + (double)(0.001F * Mth.abs((float)`$this$helicopterEngine`.getDeltaMovement().normalize().dot(`$this$helicopterEngine`.getViewVector(1.0F)))),
            0.01,
            0.99
         )
         `$this$helicopterEngine`.setDeltaMovement(
            `$this$helicopterEngine`.getDeltaMovement()
               .add(
                  `$this$helicopterEngine`.getViewVector(1.0F)
                     .scale(
                        (if (`$this$helicopterEngine`.getXRot() < 0.0F) -0.001 else (if (`$this$helicopterEngine`.getXRot() > 0.0F) 0.001 else 0.0))
                           * `$this$helicopterEngine`.getDeltaMovement().length()
                     )
               )
         )
         `$this$helicopterEngine`.setDeltaMovement(`$this$helicopterEngine`.getDeltaMovement().multiply((double)pilot, 0.95, (double)pilot))
      }

      if (`$this$helicopterEngine`.isInFluidType()
         && `$this$helicopterEngine`.tickCount % 4 == 0
         && VehicleVecUtils.getSubmergedHeight(`$this$helicopterEngine`) > 0.5 * `$this$helicopterEngine`.getBbHeight()) {
         `$this$helicopterEngine`.setDeltaMovement(`$this$helicopterEngine`.getDeltaMovement().multiply(0.6, 0.6, 0.6))
         val var10001: RegistryAccess = `$this$helicopterEngine`.level().registryAccess()
         `$this$helicopterEngine`.hurt(
            ModDamageTypes.causeVehicleStrikeDamage(
               var10001,
               `$this$helicopterEngine`.getVehicle(),
               if (`$this$helicopterEngine`.getFirstPassenger() == null)
                  `$this$helicopterEngine`.getVehicle()
                  else
                  `$this$helicopterEngine`.getFirstPassenger()
            ),
            (float)6 + (float)((double)20 * ((`$this$helicopterEngine`.lastTickSpeed - 0.4) * (`$this$helicopterEngine`.lastTickSpeed - 0.4)))
         )
         `$this$helicopterEngine`.crash = true
      }

      val var17: Entity = `$this$helicopterEngine`.getFirstPassenger()
      val var10000: java.util.List = `$this$helicopterEngine`.getPassengers()
      val hasPassenger: Boolean = !var10000.isEmpty()
      var diffX: Float = 0.0F
      var diffZ: Float = 0.0F
      if (`$this$helicopterEngine`.health > 0.1F * `$this$helicopterEngine`.getMaxHealth()) {
         if (var17 == null) {
            `$this$helicopterEngine`.leftInputDown = false
            `$this$helicopterEngine`.rightInputDown = false
            `$this$helicopterEngine`.forwardInputDown = false
            `$this$helicopterEngine`.backInputDown = false
            `$this$helicopterEngine`.upInputDown = false
            `$this$helicopterEngine`.downInputDown = false
            if (!`$this$helicopterEngine`.isWreck) {
               `$this$helicopterEngine`.roll = `$this$helicopterEngine`.roll * 0.99F
               `$this$helicopterEngine`.setXRot(
                  `$this$helicopterEngine`.getXRot()
                     - 0.5F * (float)`$this$helicopterEngine`.getDeltaMovement().dot(`$this$helicopterEngine`.getViewVector(1.0F))
               )
               `$this$helicopterEngine`.roll = `$this$helicopterEngine`.roll
                  - 0.5F * (float)`$this$helicopterEngine`.getDeltaMovement().dot(`$this$helicopterEngine`.getRightVec(1.0F))
               }

            if (!hasPassenger && `$this$helicopterEngine`.engineStartOver) {
               `$this$helicopterEngine`.power = Math.max(`$this$helicopterEngine`.power * 0.99F, if (`$this$helicopterEngine`.onGround()) 0.0F else 0.048F)
            }
         } else {
            if (`$this$helicopterEngine`.hoverMode) {
               `$this$helicopterEngine`.roll = `$this$helicopterEngine`.roll * 0.97F
               `$this$helicopterEngine`.roll = `$this$helicopterEngine`.roll
                  - 0.5F * (float)`$this$helicopterEngine`.getDeltaMovement().dot(`$this$helicopterEngine`.getRightVec(1.0F))
                  `$this$helicopterEngine`.setXRot(`$this$helicopterEngine`.getXRot() * 0.97F)
               `$this$helicopterEngine`.setXRot(
                  `$this$helicopterEngine`.getXRot()
                     - 0.5F * (float)`$this$helicopterEngine`.getDeltaMovement().dot(`$this$helicopterEngine`.getViewVector(1.0F))
               )
               rollSpeed *= 0.05F
               yawSpeed *= 0.5F
               pitchSpeed *= 0.2F
               `$this$helicopterEngine`.setDeltaMovement(`$this$helicopterEngine`.getDeltaMovement().multiply(0.95, 1.0, 0.95))
            }

            if (`$this$helicopterEngine`.rightInputDown) {
               `$this$helicopterEngine`.holdTick = `$this$helicopterEngine`.holdTick + 1
               `$this$helicopterEngine`.deltaRot = `$this$helicopterEngine`.deltaRot
                  - 1.0F * (float)Math.min(`$this$helicopterEngine`.holdTick, 7) * `$this$helicopterEngine`.power
               } else if (`$this$helicopterEngine`.leftInputDown) {
               `$this$helicopterEngine`.holdTick = `$this$helicopterEngine`.holdTick + 1
               `$this$helicopterEngine`.deltaRot = `$this$helicopterEngine`.deltaRot
                  + 1.0F * (float)Math.min(`$this$helicopterEngine`.holdTick, 7) * `$this$helicopterEngine`.power
               } else {
               `$this$helicopterEngine`.holdTick = 0
            }

            `$this$helicopterEngine`.setXRot(
               `$this$helicopterEngine`.getXRot()
                  + (if (`$this$helicopterEngine`.onGround()) 0.0F else 1.5F)
                     * pitchSpeed
                     * `$this$helicopterEngine`.mouseMoveSpeedY
                     * `$this$helicopterEngine`.synchedPropellerRot
            )
            `$this$helicopterEngine`.setZRot(
               `$this$helicopterEngine`.roll
                  - rollSpeed
                     * (
                        `$this$helicopterEngine`.deltaRot
                           + (if (`$this$helicopterEngine`.onGround()) 0.0F else 0.25F)
                              * `$this$helicopterEngine`.mouseMoveSpeedX
                              * `$this$helicopterEngine`.synchedPropellerRot
                     )
            )
            `$this$helicopterEngine`.setYRot(
               `$this$helicopterEngine`.getYRot()
                  + yawSpeed
                     * Mth.clamp(
                        (if (`$this$helicopterEngine`.onGround()) 0.1F else 2.0F)
                              * `$this$helicopterEngine`.mouseMoveSpeedX
                              * `$this$helicopterEngine`.synchedPropellerRot
                           + (float)(if (`$this$helicopterEngine`.subEngineDamaged) 25 else 0) * `$this$helicopterEngine`.synchedPropellerRot,
                        -10.0F,
                        10.0F
                     )
            )
            if (`$this$helicopterEngine`.onGround()) {
               `$this$helicopterEngine`.hoverMode = false
               `$this$helicopterEngine`.setZRot(`$this$helicopterEngine`.roll * 0.98F)
               `$this$helicopterEngine`.setXRot(`$this$helicopterEngine`.getXRot() * 0.98F)
            }
         }

         if (`$this$helicopterEngine`.energy > energyCost && (`$this$helicopterEngine`.maxEnergy <= 0 || `$this$helicopterEngine`.energy > 0)) {
            val var21: Boolean = `$this$helicopterEngine`.forwardInputDown
            val down: Boolean = `$this$helicopterEngine`.downInputDown
            if (`$this$helicopterEngine`.upInputDown) {
               `$this$helicopterEngine`.upInputDown = false
               `$this$helicopterEngine`.hoverMode = !`$this$helicopterEngine`.hoverMode
            }

            if (!`$this$helicopterEngine`.engineStart && var21) {
               `$this$helicopterEngine`.engineStart = true
               `$this$helicopterEngine`.level()
                  .playSound(null, `$this$helicopterEngine`, engineInfo.engineStartSound, `$this$helicopterEngine`.getSoundSource(), 3.0F, 1.0F)
               }

            if (var21 && `$this$helicopterEngine`.engineStartOver) {
               `$this$helicopterEngine`.holdPowerTick = `$this$helicopterEngine`.holdPowerTick + 1
               `$this$helicopterEngine`.power = Math.min(
                  `$this$helicopterEngine`.power + 7.0E-4F * powerAdd * (float)Math.min(`$this$helicopterEngine`.holdPowerTick, 10), 0.12F
               )
            }

            if (`$this$helicopterEngine`.engineStartOver) {
               if (down) {
                  `$this$helicopterEngine`.holdPowerTick = `$this$helicopterEngine`.holdPowerTick + 1
                  `$this$helicopterEngine`.power = Math.max(
                     `$this$helicopterEngine`.power - 0.001F * powerReduce * (float)Math.min(`$this$helicopterEngine`.holdPowerTick, 5),
                     if (`$this$helicopterEngine`.onGround()) 0.0F else 0.035F / lift
                  )
               } else if (`$this$helicopterEngine`.backInputDown) {
                  `$this$helicopterEngine`.holdPowerTick = `$this$helicopterEngine`.holdPowerTick + 1
                  `$this$helicopterEngine`.power = Math.max(
                     `$this$helicopterEngine`.power - 0.001F * powerReduce * (float)Math.min(`$this$helicopterEngine`.holdPowerTick, 5),
                     if (`$this$helicopterEngine`.onGround()) 0.0F else 0.058F / lift
                  )
               }
            }

            if (`$this$helicopterEngine`.engineStart && !`$this$helicopterEngine`.engineStartOver) {
               `$this$helicopterEngine`.power = Math.min(`$this$helicopterEngine`.power + 0.0012F * powerAdd, 0.045F)
            }

            if (!var21 && !down && !`$this$helicopterEngine`.backInputDown && `$this$helicopterEngine`.engineStartOver) {
               val var24: Float = (if (`$this$helicopterEngine`.hoverMode) 0.01F else 0.002F) * (float)`$this$helicopterEngine`.getDeltaMovement().y()
               `$this$helicopterEngine`.power = if (`$this$helicopterEngine`.getDeltaMovement().y() < 0.0)
                  Math.min(`$this$helicopterEngine`.power - var24, 0.12F)
                  else
                  Math.max(`$this$helicopterEngine`.power - (if (`$this$helicopterEngine`.onGround()) 0.25F * var24 else var24), 0.0F)
                  `$this$helicopterEngine`.holdPowerTick = 0
            }
         } else {
            `$this$helicopterEngine`.power = `$this$helicopterEngine`.power * 0.995F
            `$this$helicopterEngine`.forwardInputDown = false
            `$this$helicopterEngine`.backInputDown = false
            `$this$helicopterEngine`.engineStart = false
            `$this$helicopterEngine`.engineStartOver = false
         }
      } else if (`$this$helicopterEngine`.engineStartOver) {
         `$this$helicopterEngine`.power = Math.max(
            `$this$helicopterEngine`.power - (if (`$this$helicopterEngine`.isWreck) 6.0E-4F else 3.0E-4F),
            if (`$this$helicopterEngine`.onGround()) 0.0F else 0.04F
         )
         if (!`$this$helicopterEngine`.onGround()) {
            `$this$helicopterEngine`.destroyRot = `$this$helicopterEngine`.destroyRot + (if (`$this$helicopterEngine`.isWreck) 0.2F else 0.06F)
         }

         `$this$helicopterEngine`.destroyRot = `$this$helicopterEngine`.destroyRot * (if (`$this$helicopterEngine`.onGround()) 0.99F else 0.994F)
         diffX = -15 - `$this$helicopterEngine`.getXRot()
         diffZ = -35 - `$this$helicopterEngine`.roll
         `$this$helicopterEngine`.setXRot(`$this$helicopterEngine`.getXRot() + diffX * 0.2F * `$this$helicopterEngine`.synchedPropellerRot)
         `$this$helicopterEngine`.setYRot(`$this$helicopterEngine`.getYRot() + `$this$helicopterEngine`.destroyRot)
         `$this$helicopterEngine`.setZRot(`$this$helicopterEngine`.roll + diffZ * 0.75F * `$this$helicopterEngine`.synchedPropellerRot)
         `$this$helicopterEngine`.setDeltaMovement(
            `$this$helicopterEngine`.getDeltaMovement()
               .add(`$this$helicopterEngine`.getViewVector(1.0F).scale((double)-0.006F * (double)`$this$helicopterEngine`.destroyRot))
         )
      }

      if (`$this$helicopterEngine`.mainEngineDamaged) {
         `$this$helicopterEngine`.power = `$this$helicopterEngine`.power * 0.98F
      }

      `$this$helicopterEngine`.deltaRot = `$this$helicopterEngine`.deltaRot * 0.9F
      `$this$helicopterEngine`.synchedPropellerRot = Mth.lerp(0.18F, `$this$helicopterEngine`.synchedPropellerRot, `$this$helicopterEngine`.power)
      `$this$helicopterEngine`.propellerRot = `$this$helicopterEngine`.propellerRot + (float)30 * `$this$helicopterEngine`.synchedPropellerRot
      `$this$helicopterEngine`.synchedPropellerRot = `$this$helicopterEngine`.synchedPropellerRot * 0.9995F
      if (`$this$helicopterEngine`.engineStart) {
         `$this$helicopterEngine`.consumeEnergy((int)((float)energyCost * 8.3333F * Mth.abs(`$this$helicopterEngine`.power)))
      }

      `$this$helicopterEngine`.setDeltaMovement(
         `$this$helicopterEngine`.getDeltaMovement()
            .add(`$this$helicopterEngine`.getUpVec(1.0F).scale((double)(`$this$helicopterEngine`.synchedPropellerRot * lift * 0.66F)))
      )
      if (`$this$helicopterEngine`.power > 0.04F) {
         `$this$helicopterEngine`.engineStart = true
         `$this$helicopterEngine`.engineStartOver = true
      }

      if (`$this$helicopterEngine`.power < 4.0E-4F) {
         `$this$helicopterEngine`.engineStart = false
         `$this$helicopterEngine`.engineStartOver = false
      }
   }

   @JvmStatic
   public fun VehicleEntity.aircraftEngine(engineInfo: Aircraft) {
      var powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      val pitchSpeed: Float = engineInfo.getPitchSpeed()
      val yawSpeed: Float = engineInfo.getYawSpeed()
      val rollSpeed: Float = engineInfo.getRollSpeed()
      val lift: Float = engineInfo.getLiftSpeed()
      val speedRate: Float = engineInfo.speedRate
      val resistance: Double = engineInfo.resistance * (if (`$this$aircraftEngine`.downInputDown) 1.5 else 1.0)
      val gearRotateAngle: Float = engineInfo.gearRotateAngle
      val clampPitch: Float = engineInfo.getClampPitch()
      val clampRoll: Float = engineInfo.getClampRoll()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$aircraftEngine`.power))
      val speedSqr: Double = `$this$aircraftEngine`.getDeltaMovement().lengthSqr()
      val speed: Double = `$this$aircraftEngine`.getDeltaMovement().length()
      val dotViewVector: Double = `$this$aircraftEngine`.getDeltaMovement().dot(`$this$aircraftEngine`.getViewVector(1.0F))
      val normalizeDotViewVector: Double = `$this$aircraftEngine`.getDeltaMovement().normalize().dot(`$this$aircraftEngine`.getViewVector(1.0F))
      var f: Float = (float)Mth.clamp(0.96 - 0.0017 * resistance * speedSqr - 1.0E-5 * (double)((float)1 - Mth.abs((float)normalizeDotViewVector)), 0.01, 0.99)
      if (`$this$aircraftEngine`.onGround()) {
         if (`$this$aircraftEngine`.isWreck) {
            `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.9, 1.0, 0.9))
         }

         f = 0.497F + 0.45F * Mth.abs((float)normalizeDotViewVector)
         `$this$aircraftEngine`.setDeltaMovement(
            `$this$aircraftEngine`.getDeltaMovement().add(`$this$aircraftEngine`.getViewVector(1.0F).normalize().scale(0.05 * dotViewVector))
         )
      } else {
         `$this$aircraftEngine`.setDeltaMovement(
            `$this$aircraftEngine`.getDeltaMovement()
               .add(`$this$aircraftEngine`.getViewVector(1.0F).scale((if (dotViewVector > 0.0) 0.04 else -0.04) * dotViewVector))
         )
      }

      `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply((double)f, (double)f, (double)f))
      if (`$this$aircraftEngine`.isInFluidType() && `$this$aircraftEngine`.tickCount % 4 == 0) {
         `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.6, 0.6, 0.6))
         if (`$this$aircraftEngine`.lastTickSpeed > 0.4) {
            val var10001: RegistryAccess = `$this$aircraftEngine`.level().registryAccess()
            `$this$aircraftEngine`.hurt(
               ModDamageTypes.causeVehicleStrikeDamage(
                  var10001,
                  `$this$aircraftEngine`,
                  if (`$this$aircraftEngine`.getFirstPassenger() == null) `$this$aircraftEngine` else `$this$aircraftEngine`.getFirstPassenger()
               ),
               (float)((double)20 * ((`$this$aircraftEngine`.lastTickSpeed - 0.4) * (`$this$aircraftEngine`.lastTickSpeed - 0.4)))
            )
         }

         `$this$aircraftEngine`.crash = true
      }

      if (`$this$aircraftEngine`.energy > energyCost && (`$this$aircraftEngine`.maxEnergy <= 0 || `$this$aircraftEngine`.energy > 0)) {
         `$this$aircraftEngine`.consumeEnergy(energyCost)
      } else {
         `$this$aircraftEngine`.forwardInputDown = false
         `$this$aircraftEngine`.backInputDown = false
         `$this$aircraftEngine`.engineStart = false
         `$this$aircraftEngine`.engineStartOver = false
         `$this$aircraftEngine`.power = `$this$aircraftEngine`.power * 0.996F
         `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.998, 1.0, 0.998))
      }

      if (`$this$aircraftEngine`.health > 0.1F * `$this$aircraftEngine`.getMaxHealth()) {
         if (`$this$aircraftEngine`.getPassengers().isEmpty() || `$this$aircraftEngine`.isInFluidType()) {
            `$this$aircraftEngine`.leftInputDown = false
            `$this$aircraftEngine`.rightInputDown = false
            `$this$aircraftEngine`.forwardInputDown = false
            `$this$aircraftEngine`.backInputDown = false
            `$this$aircraftEngine`.sprintInputDown = false
            `$this$aircraftEngine`.downInputDown = false
            if (`$this$aircraftEngine`.onGround()) {
               `$this$aircraftEngine`.power = `$this$aircraftEngine`.power * 0.95F
               `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.94, 1.0, 0.94))
            } else {
               `$this$aircraftEngine`.power = `$this$aircraftEngine`.power * 0.995F
               `$this$aircraftEngine`.setXRot(Mth.clamp(`$this$aircraftEngine`.getXRot() + 0.1F, -89.0F, 89.0F))
            }
         }

         if (`$this$aircraftEngine`.getFirstPassenger() != null) {
            if (!`$this$aircraftEngine`.engineStart && `$this$aircraftEngine`.forwardInputDown && `$this$aircraftEngine`.power > 0.01F) {
               `$this$aircraftEngine`.engineStart = true
               `$this$aircraftEngine`.level()
                  .playSound(null, `$this$aircraftEngine`, engineInfo.getEngineStartSound(), `$this$aircraftEngine`.getSoundSource(), 3.0F, 1.0F)
               }

            if (`$this$aircraftEngine`.sprintInputDown || `$this$aircraftEngine`.onGround()) {
               powerAdd *= 1.6F
            }

            if (`$this$aircraftEngine`.energy >= energyCost) {
               val var30: Any = if (!`$this$aircraftEngine`.sprintInputDown && !`$this$aircraftEngine`.onGround())
                  (if (`$this$aircraftEngine`.power > 1.0F) (double)`$this$aircraftEngine`.power - 0.012 else 1)
                  else
                  3
                  if (`$this$aircraftEngine`.forwardInputDown) {
                  `$this$aircraftEngine`.power = (float)Mth.clamp(
                     (double)(`$this$aircraftEngine`.power + 0.006F * powerAdd), -0.1, (var30 as java.lang.Number).doubleValue()
                  )
               }

               if (`$this$aircraftEngine`.backInputDown) {
                  `$this$aircraftEngine`.power = Math.max(
                     `$this$aircraftEngine`.power - 0.006F * powerReduce, if (`$this$aircraftEngine`.onGround()) -0.2F else 0.025F
                  )
               }
            }

            if (!`$this$aircraftEngine`.onGround()) {
               if (`$this$aircraftEngine`.rightInputDown) {
                  `$this$aircraftEngine`.holdTick = `$this$aircraftEngine`.holdTick + 1
                  `$this$aircraftEngine`.deltaRot = `$this$aircraftEngine`.deltaRot - 0.05F * (float)Math.min(`$this$aircraftEngine`.holdTick, 12)
               } else if (`$this$aircraftEngine`.leftInputDown) {
                  `$this$aircraftEngine`.holdTick = `$this$aircraftEngine`.holdTick + 1
                  `$this$aircraftEngine`.deltaRot = `$this$aircraftEngine`.deltaRot + 0.05F * (float)Math.min(`$this$aircraftEngine`.holdTick, 12)
               } else {
                  `$this$aircraftEngine`.holdTick = 0
               }
            } else {
               `$this$aircraftEngine`.holdTick = 0
            }

            if (`$this$aircraftEngine`.downInputDown) {
               if (`$this$aircraftEngine`.onGround()) {
                  `$this$aircraftEngine`.power = `$this$aircraftEngine`.power * 0.92F
                  `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.97, 1.0, 0.97))
               } else {
                  `$this$aircraftEngine`.power = Math.max(`$this$aircraftEngine`.power * 0.97F, if (`$this$aircraftEngine`.onGround()) -0.3F else 0.025F)
               }

               `$this$aircraftEngine`.planeBreak = Math.min(`$this$aircraftEngine`.planeBreak + (float)10, 60.0F)
            }
         } else {
            `$this$aircraftEngine`.leftInputDown = false
            `$this$aircraftEngine`.rightInputDown = false
            `$this$aircraftEngine`.forwardInputDown = false
            `$this$aircraftEngine`.backInputDown = false
            `$this$aircraftEngine`.sprintInputDown = false
            `$this$aircraftEngine`.downInputDown = false
         }

         val var33: Float = 0.3F + 3.2F * Mth.abs(VectorTool.calculateY(`$this$aircraftEngine`.roll))
         var addY: Float = Mth.clamp(Math.max(0.24F * (float)speed, 0.0F) * `$this$aircraftEngine`.mouseMoveSpeedX, -var33, var33)
         if (`$this$aircraftEngine`.onGround()) {
            addY = Mth.clamp(Mth.clamp(0.6F * (float)speed, 0.0F, 0.75F) * `$this$aircraftEngine`.mouseMoveSpeedX, -1.0F, 1.0F)
         }

         val force: Float = Mth.clamp((float)Mth.clamp(dotViewVector - 0.24, 0.1, 0.2) * `$this$aircraftEngine`.mouseMoveSpeedY, -3.5F, 3.5F)
         val addZ: Float = `$this$aircraftEngine`.deltaRot
            - (
                  if (!`$this$aircraftEngine`.onGround() && !(Mth.abs(`$this$aircraftEngine`.roll) > 60.0F))
                     0.02F * (60 - Mth.abs(`$this$aircraftEngine`.roll)) / 60
                     else
                     0.0F
               )
               * `$this$aircraftEngine`.mouseMoveSpeedX
               * (float)dotViewVector
               `$this$aircraftEngine`.setYRot(`$this$aircraftEngine`.getYRot() + yawSpeed * addY)
         if (!`$this$aircraftEngine`.onGround()) {
            `$this$aircraftEngine`.setXRot(Mth.clamp(`$this$aircraftEngine`.getXRot() + pitchSpeed * force, -clampPitch, clampPitch))
            if (`$this$aircraftEngine`.tickCount > 5) {
               INSTANCE.updateRotation(`$this$aircraftEngine`)
            }

            `$this$aircraftEngine`.setZRot(Mth.clamp(`$this$aircraftEngine`.roll - rollSpeed * addZ, -clampRoll, clampRoll))
         }

         if (!`$this$aircraftEngine`.onGround()) {
            val vd: Float = 1 - Mth.clamp((Mth.abs(`$this$aircraftEngine`.getXRot()) - (float)60) / (float)90, 0.0F, 1.0F)
            val flapY: Float = Mth.clamp(Mth.abs(`$this$aircraftEngine`.roll) / (float)90, 0.0F, 1.0F)
            if (`$this$aircraftEngine`.roll > 0.0F) {
               `$this$aircraftEngine`.setZRot(`$this$aircraftEngine`.roll - Math.min(flapY, `$this$aircraftEngine`.roll))
            } else if (`$this$aircraftEngine`.roll < 0.0F) {
               `$this$aircraftEngine`.setZRot(`$this$aircraftEngine`.roll + Math.min(flapY, -`$this$aircraftEngine`.roll))
            }

            `$this$aircraftEngine`.roll = `$this$aircraftEngine`.roll * vd
         }

         if (Mth.abs(`$this$aircraftEngine`.getXRot()) < 20.0F && Mth.abs(`$this$aircraftEngine`.mouseMoveSpeedY) < 0.001) {
            `$this$aircraftEngine`.setXRot(
               `$this$aircraftEngine`.getXRot()
                  + (
                     if (`$this$aircraftEngine`.getDeltaMovement().y() < 0.0)
                        0.2F * (float)`$this$aircraftEngine`.getDeltaMovement().y
                        else
                        0.2F * (float)`$this$aircraftEngine`.getDeltaMovement().y
                  )
            )
            `$this$aircraftEngine`.setXRot(`$this$aircraftEngine`.getXRot() * 0.98F)
         }

         `$this$aircraftEngine`.propellerRot = `$this$aircraftEngine`.propellerRot + (float)30 * `$this$aircraftEngine`.power
         if (engineInfo.hasGear) {
            if (`$this$aircraftEngine`.upInputDown) {
               `$this$aircraftEngine`.upInputDown = false
               if (`$this$aircraftEngine`.synchedGearRot == 0.0F && !`$this$aircraftEngine`.onGround()) {
                  `$this$aircraftEngine`.gearUp = true
               } else if (`$this$aircraftEngine`.synchedGearRot == 1.0F) {
                  `$this$aircraftEngine`.gearUp = false
               }
            }

            if (`$this$aircraftEngine`.onGround()) {
               `$this$aircraftEngine`.gearUp = false
            }

            `$this$aircraftEngine`.synchedGearRot = if (`$this$aircraftEngine`.gearUp)
               Math.min(`$this$aircraftEngine`.synchedGearRot + 0.05F, 1.0F)
               else
               Math.max(`$this$aircraftEngine`.synchedGearRot - 0.05F, 0.0F)
               `$this$aircraftEngine`.gearRot = `$this$aircraftEngine`.synchedGearRot * gearRotateAngle
         }

         val var37: Float = (1 - Mth.abs(`$this$aircraftEngine`.roll) / 90) * Mth.clamp(`$this$aircraftEngine`.mouseMoveSpeedY * (float)3, -15.0F, 15.0F)
            - VectorTool.calculateY(`$this$aircraftEngine`.roll) * Mth.clamp(`$this$aircraftEngine`.mouseMoveSpeedX * (float)3, -15.0F, 15.0F)
            `$this$aircraftEngine`.flap1LRot = Mth.clamp(-var37 - (float)15 * addZ - `$this$aircraftEngine`.planeBreak, -15.0F, 15.0F)
         `$this$aircraftEngine`.flap1RRot = Mth.clamp(-var37 + (float)15 * addZ - `$this$aircraftEngine`.planeBreak, -15.0F, 15.0F)
         `$this$aircraftEngine`.flap1L2Rot = Mth.clamp(-var37 - (float)15 * addZ + `$this$aircraftEngine`.planeBreak, -15.0F, 15.0F)
         `$this$aircraftEngine`.flap1R2Rot = Mth.clamp(-var37 + (float)15 * addZ + `$this$aircraftEngine`.planeBreak, -15.0F, 15.0F)
         `$this$aircraftEngine`.flap2LRot = Mth.clamp(var37 - (float)15 * addZ, -15.0F, 15.0F)
         `$this$aircraftEngine`.flap2RRot = Mth.clamp(var37 + (float)15 * addZ, -15.0F, 15.0F)
         `$this$aircraftEngine`.flap3Rot = (
               ((float)1 - Mth.abs(`$this$aircraftEngine`.roll) / (float)90) * Mth.clamp(`$this$aircraftEngine`.mouseMoveSpeedX * (float)3, -15.0F, 15.0F)
                  + VectorTool.calculateY(`$this$aircraftEngine`.roll) * Mth.clamp(`$this$aircraftEngine`.mouseMoveSpeedY * (float)3, -15.0F, 15.0F)
            )
            * (float)5
         } else {
         `$this$aircraftEngine`.power = Math.max(
            `$this$aircraftEngine`.power - (if (`$this$aircraftEngine`.onGround()) 0.03F else 3.0E-4F), if (`$this$aircraftEngine`.onGround()) 0.0F else 0.02F
         )
         if (`$this$aircraftEngine`.onGround()) {
            `$this$aircraftEngine`.destroyRot = `$this$aircraftEngine`.destroyRot * 0.95F
         } else {
            `$this$aircraftEngine`.destroyRot = `$this$aircraftEngine`.destroyRot + (if (`$this$aircraftEngine`.getVehicle() is Ac130hEntity) 0.02F else 0.1F)
         }

         `$this$aircraftEngine`.setXRot(
            `$this$aircraftEngine`.getXRot() + ((float)90 - `$this$aircraftEngine`.getXRot()) * 0.001F * `$this$aircraftEngine`.destroyRot
         )
         `$this$aircraftEngine`.setZRot(`$this$aircraftEngine`.roll - `$this$aircraftEngine`.destroyRot)
         `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().add(0.0, -0.03, 0.0))
         `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().add(0.0, (double)(-`$this$aircraftEngine`.destroyRot) * 0.005, 0.0))
      }

      `$this$aircraftEngine`.deltaRot = `$this$aircraftEngine`.deltaRot * 0.9F
      `$this$aircraftEngine`.planeBreak = `$this$aircraftEngine`.planeBreak * 0.8F
      if (`$this$aircraftEngine`.onGround()) {
         `$this$aircraftEngine`.power = `$this$aircraftEngine`.power * 0.995F
      }

      if (`$this$aircraftEngine`.mainEngineDamaged) {
         `$this$aircraftEngine`.power = `$this$aircraftEngine`.power * 0.96F
      }

      if (`$this$aircraftEngine`.subEngineDamaged) {
         `$this$aircraftEngine`.power = `$this$aircraftEngine`.power * 0.96F
      }

      val var35: Double = (
            `$this$aircraftEngine`.flap1LRot + `$this$aircraftEngine`.flap1RRot + `$this$aircraftEngine`.flap1L2Rot + `$this$aircraftEngine`.flap1R2Rot
         )
         / 50
         if (`$this$aircraftEngine`.getXRot() > 0.0F && `$this$aircraftEngine`.getDeltaMovement().y() > 0.0) {
         `$this$aircraftEngine`.liftOffset = `$this$aircraftEngine`.liftOffset - 5.0E-4F
      } else {
         `$this$aircraftEngine`.liftOffset = `$this$aircraftEngine`.liftOffset * 0.95F
      }

      `$this$aircraftEngine`.setDeltaMovement(
         `$this$aircraftEngine`.getDeltaMovement()
            .add(
               `$this$aircraftEngine`.getUpVec(1.0F)
                  .scale(
                     (double)((float)1 - Mth.abs((float)`$this$aircraftEngine`.getDeltaMovement().normalize().dot(`$this$aircraftEngine`.getUpVec(1.0F))))
                        * speed
                        * (0.008 + (double)`$this$aircraftEngine`.liftOffset)
                        * (double)lift
                        * (var35 + Mth.clamp((double)4 - 0.25 * (double)Mth.abs((float)dotViewVector), 1.0, 4.0))
                  )
            )
      )
      `$this$aircraftEngine`.setDeltaMovement(
         `$this$aircraftEngine`.getDeltaMovement()
            .add(`$this$aircraftEngine`.getViewVector(1.0F).scale(0.047 * (double)`$this$aircraftEngine`.power * (double)speedRate))
      )
      val var38: Double = 0.05 * `$this$aircraftEngine`.getDeltaMovement().dot(`$this$aircraftEngine`.getUpVec(1.0F).scale(-1.0))
      if (!`$this$aircraftEngine`.onGround() && `$this$aircraftEngine`.tickCount > 10 && var38 > 0.05 && Mth.abs(`$this$aircraftEngine`.getXRot()) < 25.0F) {
         `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().add(`$this$aircraftEngine`.getViewVector(1.0F).scale(var38)))
      }

      if (`$this$aircraftEngine`.power > 0.2F) {
         `$this$aircraftEngine`.engineStart = true
         `$this$aircraftEngine`.engineStartOver = true
      }

      if (`$this$aircraftEngine`.power < 4.0E-4F) {
         `$this$aircraftEngine`.engineStart = false
         `$this$aircraftEngine`.engineStartOver = false
      }
   }

   private fun updateRotation(entity: VehicleEntity) {
      val d0: Vec3 = entity.getDeltaMovement().add(0.0, -0.06, 0.0)
      if (Mth.abs(entity.getXRot()) < 60.0F) {
         entity.setYRot(entity.getYRot() + 0.002F * (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(d0) - (double)entity.getYRot()))
      }

      if (Mth.abs(entity.getXRot()) < 90.0F) {
         entity.setXRot(entity.getXRot() + 0.01F * (float)Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(d0) - (double)entity.getXRot()))
      }
   }

   @JvmStatic
   public fun VehicleEntity.tomEngine(engineInfo: Tom6) {
      val powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      val pitchSpeed: Float = engineInfo.getPitchSpeed()
      val yawSpeed: Float = engineInfo.getYawSpeed()
      val rollSpeed: Float = engineInfo.getRollSpeed()
      val lift: Float = engineInfo.getLiftSpeed()
      val speedRate: Float = engineInfo.getSpeedRate()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$tomEngine`.power))
      val f: Float = (float)Mth.clamp(
         Math.max((double)(if (`$this$tomEngine`.onGround()) 0.96F else 1.0F) - 0.015 * `$this$tomEngine`.getDeltaMovement().lengthSqr(), 0.5)
            + (double)(1.0E-4F * Mth.abs((float)`$this$tomEngine`.getDeltaMovement().normalize().dot(`$this$tomEngine`.getViewVector(1.0F)))),
         0.01,
         0.99
      )
      `$this$tomEngine`.setDeltaMovement(
         `$this$tomEngine`.getDeltaMovement()
            .add(
               `$this$tomEngine`.getDeltaMovement()
                  .normalize()
                  .vectorTo(`$this$tomEngine`.getViewVector(1.0F))
                  .normalize()
                  .scale(`$this$tomEngine`.getDeltaMovement().length() * 0.05)
            )
      )
      `$this$tomEngine`.setDeltaMovement(`$this$tomEngine`.getDeltaMovement().multiply((double)f, (double)f, (double)f))
      if (`$this$tomEngine`.isInFluidType() && `$this$tomEngine`.tickCount % 4 == 0) {
         `$this$tomEngine`.setDeltaMovement(`$this$tomEngine`.getDeltaMovement().multiply(0.6, 0.6, 0.6))
         if (`$this$tomEngine`.lastTickSpeed > 0.4) {
            val var10001: RegistryAccess = `$this$tomEngine`.level().registryAccess()
            `$this$tomEngine`.hurt(
               ModDamageTypes.causeVehicleStrikeDamage(
                  var10001, `$this$tomEngine`, if (`$this$tomEngine`.getFirstPassenger() == null) `$this$tomEngine` else `$this$tomEngine`.getFirstPassenger()
               ),
               (float)((double)20 * ((`$this$tomEngine`.lastTickSpeed - 0.4) * (`$this$tomEngine`.lastTickSpeed - 0.4)))
            )
         }
      }

      val passenger: Entity = `$this$tomEngine`.getFirstPassenger()
      if (`$this$tomEngine`.energy > energyCost && (`$this$tomEngine`.maxEnergy <= 0 || `$this$tomEngine`.energy > 0)) {
         `$this$tomEngine`.consumeEnergy(energyCost)
      } else {
         `$this$tomEngine`.forwardInputDown = false
         `$this$tomEngine`.backInputDown = false
         `$this$tomEngine`.engineStart = false
         `$this$tomEngine`.engineStartOver = false
         `$this$tomEngine`.power = `$this$tomEngine`.power * 0.996F
      }

      if (passenger == null || `$this$tomEngine`.isInFluidType()) {
         `$this$tomEngine`.leftInputDown = false
         `$this$tomEngine`.rightInputDown = false
         `$this$tomEngine`.forwardInputDown = false
         `$this$tomEngine`.backInputDown = false
         `$this$tomEngine`.power = `$this$tomEngine`.power * 0.95F
         if (`$this$tomEngine`.onGround()) {
            `$this$tomEngine`.setDeltaMovement(`$this$tomEngine`.getDeltaMovement().multiply(0.94, 1.0, 0.94))
         } else {
            `$this$tomEngine`.setXRot(Mth.clamp(`$this$tomEngine`.getXRot() + 0.1F, -89.0F, 89.0F))
         }
      } else if (passenger is Player) {
         val xSpeed: Float = if (!`$this$tomEngine`.sprintInputDown && !`$this$tomEngine`.onGround())
            (if (`$this$tomEngine`.power > 1.0F) `$this$tomEngine`.power - 0.012F else 1.0F)
            else
            2.2F
            if (`$this$tomEngine`.forwardInputDown) {
            `$this$tomEngine`.power = Mth.clamp(`$this$tomEngine`.power + 0.02F * powerAdd, -0.1F, xSpeed)
         }

         if (`$this$tomEngine`.backInputDown) {
            if (`$this$tomEngine`.onGround()) {
               `$this$tomEngine`.setDeltaMovement(`$this$tomEngine`.getDeltaMovement().scale(0.97))
            }

            `$this$tomEngine`.power = Math.max(`$this$tomEngine`.power - 0.01F * powerReduce, if (`$this$tomEngine`.onGround()) -0.1F else 0.05F)
         }

         val speed: Float = Math.clamp(-90.0F, 90.0F, Mth.wrapDegrees((passenger as Player).getYHeadRot() - `$this$tomEngine`.getYRot()))
         val diffX: Float = Math.clamp(-60.0F, 60.0F, Mth.wrapDegrees((passenger as Player).getXRot() - `$this$tomEngine`.getXRot()))
         val deltaRoll: Float = Mth.abs(Mth.clamp(`$this$tomEngine`.roll / (float)60, -1.5F, 1.5F))
         val addY: Float = Mth.clamp(
            Math.min((if (`$this$tomEngine`.onGround()) 1.5F else 0.9F) * (float)Math.max(`$this$tomEngine`.getDeltaMovement().length() - 0.06, 0.1), 0.9F)
                  * speed
               - 0.5F * `$this$tomEngine`.deltaRot,
            (float)-3 * (deltaRoll + (float)1),
            (float)3 * (deltaRoll + (float)1)
         )
         val addX: Float = Mth.clamp(Math.min((float)Math.max(`$this$tomEngine`.getDeltaMovement().length() - 0.1, 0.01), 0.9F) * diffX, -4.0F, 4.0F)
         val addZ: Float = `$this$tomEngine`.deltaRot
            - (if (`$this$tomEngine`.onGround()) 0.0F else 0.01F) * speed * (float)`$this$tomEngine`.getDeltaMovement().length()
            val i: Float = `$this$tomEngine`.getXRot() / 90
         `$this$tomEngine`.setYRot(`$this$tomEngine`.getYRot() + (addY * ((float)1 - Mth.abs(i)) + addZ * i) * yawSpeed)
         `$this$tomEngine`.setXRot(
            Mth.clamp(
               `$this$tomEngine`.getXRot() + addX * pitchSpeed,
               (float)(if (`$this$tomEngine`.onGround()) -12 else -120),
               (float)(if (`$this$tomEngine`.onGround()) 3 else 120)
            )
         )
         `$this$tomEngine`.setZRot(`$this$tomEngine`.roll - addZ * ((float)1 - Mth.abs(i)) * rollSpeed)
         if (!`$this$tomEngine`.forwardInputDown && !`$this$tomEngine`.backInputDown) {
            `$this$tomEngine`.power = `$this$tomEngine`.power * 0.995F
         }

         if (!`$this$tomEngine`.onGround()) {
            if (`$this$tomEngine`.rightInputDown) {
               `$this$tomEngine`.holdTick = `$this$tomEngine`.holdTick + 1
               `$this$tomEngine`.deltaRot = `$this$tomEngine`.deltaRot - 0.04F * (float)Math.min(`$this$tomEngine`.holdTick, 20)
            } else if (`$this$tomEngine`.leftInputDown) {
               `$this$tomEngine`.deltaRot = `$this$tomEngine`.deltaRot + 0.04F * (float)Math.min(`$this$tomEngine`.holdTick, 20)
            }
         }
      }

      `$this$tomEngine`.consumeEnergy(energyCost)
      if (!`$this$tomEngine`.onGround()) {
         val var24: Float = Mth.clamp(
            Mth.abs(`$this$tomEngine`.roll) / ((float)90 / ((float)1 + (float)20 * Mth.abs(`$this$tomEngine`.getXRot() / (float)180))), 0.0F, 1.0F
         )
         if (`$this$tomEngine`.roll > 0.0F) {
            `$this$tomEngine`.setZRot(`$this$tomEngine`.roll - Math.min(var24, `$this$tomEngine`.roll))
         } else if (`$this$tomEngine`.roll < 0.0F) {
            `$this$tomEngine`.setZRot(`$this$tomEngine`.roll + Math.min(var24, -`$this$tomEngine`.roll))
         }
      }

      `$this$tomEngine`.deltaRot = `$this$tomEngine`.deltaRot * 0.85F
      if (`$this$tomEngine`.onGround()) {
         `$this$tomEngine`.power = `$this$tomEngine`.power * 0.995F
      }

      `$this$tomEngine`.setDeltaMovement(
         `$this$tomEngine`.getDeltaMovement()
            .add(
               `$this$tomEngine`.getUpVec(1.0F)
                  .scale(
                     `$this$tomEngine`.getDeltaMovement().dot(`$this$tomEngine`.getViewVector(1.0F))
                        * 0.022
                        * (double)lift
                        * (double)((float)1 + Math.sin((float)(if (`$this$tomEngine`.onGround()) 25 else 30) * (float) (java.lang.Math.PI / 180.0)))
                  )
            )
      )
      `$this$tomEngine`.setDeltaMovement(
         `$this$tomEngine`.getDeltaMovement().add(`$this$tomEngine`.getViewVector(1.0F).scale(0.061 * (double)speedRate * (double)`$this$tomEngine`.power))
      )
   }

   @JvmStatic
   public fun VehicleEntity.wheelChairEngine(engineInfo: WheelChair) {
      val buoyancy: Double = engineInfo.getBuoyancy()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$wheelChairEngine`.power))
      val wheelRotSpeed: Double = engineInfo.getWheelRotSpeed()
      val wheelDifferential: Float = (float)engineInfo.getWheelDifferential()
      val maxForwardSpeedRate: Float = engineInfo.getMaxForwardSpeedRate()
      val maxBackwardSpeedRate: Float = engineInfo.getMaxBackwardSpeedRate()
      val powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      val steeringSpeed: Float = engineInfo.getSteeringSpeed()
      val jumpEnergyCost: Int = engineInfo.jumpEnergyCost
      if (buoyancy != 0.0) {
         `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement().add(0.0, buoyancy * VehicleVecUtils.getSubmergedHeight(`$this$wheelChairEngine`), 0.0)
         )
      }

      if (`$this$wheelChairEngine`.onGround()) {
         val var20: Float = 0.63F
            + 0.25F * Mth.abs((float)`$this$wheelChairEngine`.getDeltaMovement().normalize().dot(`$this$wheelChairEngine`.getViewVector(1.0F)))
            `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement()
               .add(
                  `$this$wheelChairEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.05 * `$this$wheelChairEngine`.getDeltaMovement().dot(`$this$wheelChairEngine`.getViewVector(1.0F)))
               )
         )
         `$this$wheelChairEngine`.setDeltaMovement(`$this$wheelChairEngine`.getDeltaMovement().multiply((double)var20, 0.99, (double)var20))
      } else if (`$this$wheelChairEngine`.isInFluidType()) {
         val var21: Float = 0.74F
            + 0.09F * Mth.abs((float)`$this$wheelChairEngine`.getDeltaMovement().normalize().dot(`$this$wheelChairEngine`.getViewVector(1.0F)))
            `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement()
               .add(
                  `$this$wheelChairEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * `$this$wheelChairEngine`.getDeltaMovement().dot(`$this$wheelChairEngine`.getViewVector(1.0F)))
               )
         )
         `$this$wheelChairEngine`.setDeltaMovement(`$this$wheelChairEngine`.getDeltaMovement().multiply((double)var21, 0.85, (double)var21))
      } else {
         `$this$wheelChairEngine`.setDeltaMovement(`$this$wheelChairEngine`.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      `$this$wheelChairEngine`.setSprinting(`$this$wheelChairEngine`.getDeltaMovement().horizontalDistance() > 0.15)
      val var22: Entity = `$this$wheelChairEngine`.getFirstPassenger()
      var diffY: Float = 0.0F
      if (var22 == null) {
         `$this$wheelChairEngine`.leftInputDown = false
         `$this$wheelChairEngine`.rightInputDown = false
         `$this$wheelChairEngine`.forwardInputDown = false
         `$this$wheelChairEngine`.backInputDown = false
         `$this$wheelChairEngine`.power = 0.0F
      } else {
         diffY = Math.clamp(-90.0F, 90.0F, Mth.wrapDegrees(var22.getYHeadRot() - `$this$wheelChairEngine`.getYRot()))
         `$this$wheelChairEngine`.setYRot(`$this$wheelChairEngine`.getYRot() + Mth.clamp(0.4F * diffY, -5.0F * steeringSpeed, 5.0F * steeringSpeed))
      }

      if (`$this$wheelChairEngine`.forwardInputDown) {
         if ((`$this$wheelChairEngine`.energy <= energyCost || `$this$wheelChairEngine`.maxEnergy > 0 && `$this$wheelChairEngine`.energy <= 0)
            && var22 is Player) {
            moveWithOutPower(`$this$wheelChairEngine`, var22 as Player, true)
         } else {
            `$this$wheelChairEngine`.power = Math.min(
               `$this$wheelChairEngine`.power
                  + (if (`$this$wheelChairEngine`.power < 0.0F) powerAdd * 2.0F else powerAdd) * ((float)1 - `$this$wheelChairEngine`.power / 1.02F),
               if (`$this$wheelChairEngine`.sprintInputDown) 2.0F else 1.0F
            )
         }
      }

      if (`$this$wheelChairEngine`.backInputDown) {
         if (`$this$wheelChairEngine`.energy <= 0 && var22 is Player) {
            moveWithOutPower(`$this$wheelChairEngine`, var22 as Player, false)
         } else {
            `$this$wheelChairEngine`.power = Math.max(
               `$this$wheelChairEngine`.power
                  - (if (`$this$wheelChairEngine`.power > 0.0F) powerReduce * 2.0F else powerReduce) * ((float)1 - `$this$wheelChairEngine`.power / 1.02F),
               -1.0F
            )
         }
      }

      `$this$wheelChairEngine`.targetSpeed = if (`$this$wheelChairEngine`.power > 0.0F)
         (double)(maxForwardSpeedRate * ((float)1 + `$this$wheelChairEngine`.getXRot() / (float)60))
         else
         (double)(maxBackwardSpeedRate * ((float)1 - `$this$wheelChairEngine`.getXRot() / (float)60))
         `$this$wheelChairEngine`.power = `$this$wheelChairEngine`.power
         * (
            if (`$this$wheelChairEngine`.power > 0.0F)
               (float)1 + `$this$wheelChairEngine`.getXRot() / (float)514
               else
               (float)1 - `$this$wheelChairEngine`.getXRot() / (float)514
         )
         if (!`$this$wheelChairEngine`.forwardInputDown && !`$this$wheelChairEngine`.backInputDown) {
         `$this$wheelChairEngine`.power = `$this$wheelChairEngine`.power * 0.96F
      }

      if (`$this$wheelChairEngine`.upInputDown
         && `$this$wheelChairEngine`.onGround()
         && `$this$wheelChairEngine`.energy > jumpEnergyCost
         && `$this$wheelChairEngine`.jumpCoolDown == 0
         && engineInfo.canJump) {
         if (var22 is ServerPlayer) {
            (var22 as ServerPlayer)
               .level()
               .playSound(null, (var22 as ServerPlayer).getOnPos(), ModSounds.WHEEL_CHAIR_JUMP.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
            }

         `$this$wheelChairEngine`.consumeEnergy(jumpEnergyCost)
         `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement().add(`$this$wheelChairEngine`.getUpVec(1.0F).scale(engineInfo.jumpForce))
         )
         `$this$wheelChairEngine`.jumpCoolDown = engineInfo.jumpCoolDown
      }

      if (`$this$wheelChairEngine`.level() is ServerLevel) {
         `$this$wheelChairEngine`.consumeEnergy(energyCost)
      }

      val s0: Double = `$this$wheelChairEngine`.getDeltaMovement().dot(`$this$wheelChairEngine`.getViewVector(1.0F))
      `$this$wheelChairEngine`.leftWheelRot = (float)((double)`$this$wheelChairEngine`.leftWheelRot - 1.25 * wheelRotSpeed * s0)
         - 0.015F * wheelDifferential * Mth.clamp(0.4F * diffY, -5.0F, 5.0F)
         `$this$wheelChairEngine`.rightWheelRot = (float)((double)`$this$wheelChairEngine`.rightWheelRot - 1.25 * wheelRotSpeed * s0)
         + 0.015F * wheelDifferential * Mth.clamp(0.4F * diffY, -5.0F, 5.0F)
         if (`$this$wheelChairEngine`.isInFluidType() || `$this$wheelChairEngine`.onGround()) {
         `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement()
               .add(
                  `$this$wheelChairEngine`.getViewVector(1.0F)
                     .scale(
                        0.15
                           * (double)(
                              if (!`$this$wheelChairEngine`.isInFluidType() && !`$this$wheelChairEngine`.onGround())
                                 0.05F
                                 else
                                 (if (`$this$wheelChairEngine`.isInFluidType() && !`$this$wheelChairEngine`.onGround()) 0.3F else 1.0F)
                           )
                           * `$this$wheelChairEngine`.targetSpeed
                           * (double)`$this$wheelChairEngine`.power
                     )
               )
         )
      }
   }

   @JvmStatic
   public fun VehicleEntity.airShipEngine(engineInfo: AirShip) {
      val buoyancy: Double = engineInfo.getBuoyancy()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$airShipEngine`.power))
      val maxForwardSpeedRate: Float = engineInfo.maxForwardSpeedRate
      val maxBackwardSpeedRate: Float = engineInfo.maxBackwardSpeedRate
      val maxUpSpeedRate: Float = engineInfo.maxUpSpeedRate
      val maxDownSpeedRate: Float = engineInfo.maxDownSpeedRate
      val powerAdd: Float = engineInfo.getIncrement() * 0.05F
      val powerReduce: Float = engineInfo.getDecrement() * 0.05F
      val steeringSpeed: Float = engineInfo.steeringSpeed * 0.05F
      val floatHeight: Double = engineInfo.floatHeight
      val sprintMultiply: Double = engineInfo.getSprintMultiply()
      if (buoyancy != 0.0) {
         `$this$airShipEngine`.setDeltaMovement(
            `$this$airShipEngine`.getDeltaMovement().add(0.0, buoyancy * VehicleVecUtils.getSubmergedHeight(`$this$airShipEngine`), 0.0)
         )
      }

      val var10000: java.util.List = `$this$airShipEngine`.getPassengers()
      val var27: Boolean = !var10000.isEmpty()
      if (`$this$airShipEngine`.onGround()) {
         `$this$airShipEngine`.setDeltaMovement(`$this$airShipEngine`.getDeltaMovement().multiply(0.8, 1.0, 0.8))
      } else {
         val passenger0: Float = (float)Mth.clamp(
            (double)0.91499F
               - 0.01 * `$this$airShipEngine`.getDeltaMovement().lengthSqr()
               + 0.07
               + (double)(0.031F * Mth.abs((float)`$this$airShipEngine`.getDeltaMovement().normalize().dot(`$this$airShipEngine`.getViewVector(1.0F)))),
            0.01,
            0.99
         )
         `$this$airShipEngine`.setDeltaMovement(
            `$this$airShipEngine`.getDeltaMovement()
               .add(
                  `$this$airShipEngine`.getViewVector(1.0F)
                     .scale(
                        (if (`$this$airShipEngine`.getXRot() < 0.0F) -0.001 else (if (`$this$airShipEngine`.getXRot() > 0.0F) 0.001 else 0.0))
                           * `$this$airShipEngine`.getDeltaMovement().length()
                     )
               )
         )
         `$this$airShipEngine`.setDeltaMovement(`$this$airShipEngine`.getDeltaMovement().multiply((double)passenger0, 0.9, (double)passenger0))
      }

      if (`$this$airShipEngine`.isInFluidType()
         && `$this$airShipEngine`.tickCount % 4 == 0
         && VehicleVecUtils.getSubmergedHeight(`$this$airShipEngine`) > 0.5 * `$this$airShipEngine`.getBbHeight()) {
         `$this$airShipEngine`.setDeltaMovement(`$this$airShipEngine`.getDeltaMovement().multiply(0.6, 0.6, 0.6))
      }

      if (`$this$airShipEngine`.level().isClientSide
         && `$this$airShipEngine`.isInFluidType()
         && `$this$airShipEngine`.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
         var var10001: SimpleParticleType = ParticleTypes.CLOUD
         val var31: ParticleOptions = var10001 as ParticleOptions
         var var10002: Vec3 = `$this$airShipEngine`.position().add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$airShipEngine`) - 0.2, 0.0)
         var var10004: Level = `$this$airShipEngine`.level()
         `$this$airShipEngine`.addRandomParticle(
            var31, var10002, 1.0F, var10004, 0.0F, (int)((double)2 + (double)4 * `$this$airShipEngine`.getDeltaMovement().length())
         )
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP
         val var33: ParticleOptions = var10001 as ParticleOptions
         var10002 = `$this$airShipEngine`.position().add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$airShipEngine`) - 0.2, 0.0)
         var10004 = `$this$airShipEngine`.level()
         `$this$airShipEngine`.addRandomParticle(
            var33, var10002, 1.0F, var10004, 0.0F, (int)((double)2 + (double)10 * `$this$airShipEngine`.getDeltaMovement().length())
         )
      }

      val var28: Entity = `$this$airShipEngine`.getFirstPassenger()
      if (`$this$airShipEngine`.energy <= energyCost || `$this$airShipEngine`.maxEnergy > 0 && `$this$airShipEngine`.energy <= 0) {
         `$this$airShipEngine`.forwardInputDown = false
         `$this$airShipEngine`.backInputDown = false
         `$this$airShipEngine`.leftInputDown = false
         `$this$airShipEngine`.rightInputDown = false
         `$this$airShipEngine`.upInputDown = false
         `$this$airShipEngine`.downInputDown = false
         `$this$airShipEngine`.power = `$this$airShipEngine`.power * 0.95F
      }

      if (var28 == null) {
         `$this$airShipEngine`.leftInputDown = false
         `$this$airShipEngine`.rightInputDown = false
         `$this$airShipEngine`.forwardInputDown = false
         `$this$airShipEngine`.backInputDown = false
         `$this$airShipEngine`.upInputDown = false
         `$this$airShipEngine`.downInputDown = false
         `$this$airShipEngine`.power = 0.0F
      }

      val maxPower: Float = if (`$this$airShipEngine`.sprintInputDown)
         1.25F
         else
         (if (`$this$airShipEngine`.power > 1.0F) `$this$airShipEngine`.power - 0.002F else 1.0F)
         if (`$this$airShipEngine`.forwardInputDown && !`$this$airShipEngine`.backInputDown) {
         `$this$airShipEngine`.power = Math.min(
            `$this$airShipEngine`.power
               + (if (`$this$airShipEngine`.power < 0.0F) powerAdd * 2.0F else powerAdd) * (maxPower - Mth.abs(`$this$airShipEngine`.power) / 1.02F),
            maxPower
         )
      }

      if (`$this$airShipEngine`.backInputDown) {
         `$this$airShipEngine`.power = Math.max(
            `$this$airShipEngine`.power
               - (if (`$this$airShipEngine`.power > 0.0F) powerReduce * 4.0F else powerReduce) * (maxPower - Mth.abs(`$this$airShipEngine`.power) / 1.02F),
            -1.0F
         )
      }

      if (`$this$airShipEngine`.rightInputDown) {
         `$this$airShipEngine`.holdTick = `$this$airShipEngine`.holdTick + 1
         `$this$airShipEngine`.deltaRot = `$this$airShipEngine`.deltaRot - steeringSpeed * 0.1125F * (float)Math.min(`$this$airShipEngine`.holdTick, 40)
      } else if (`$this$airShipEngine`.leftInputDown) {
         `$this$airShipEngine`.holdTick = `$this$airShipEngine`.holdTick + 1
         `$this$airShipEngine`.deltaRot = `$this$airShipEngine`.deltaRot + steeringSpeed * 0.1125F * (float)Math.min(`$this$airShipEngine`.holdTick, 40)
      } else {
         `$this$airShipEngine`.holdTick = 0
      }

      if (!`$this$airShipEngine`.forwardInputDown && !`$this$airShipEngine`.backInputDown) {
         `$this$airShipEngine`.power = `$this$airShipEngine`.power * 0.96F
      }

      `$this$airShipEngine`.targetSpeed = if (`$this$airShipEngine`.power > 0.0F)
         (double)maxForwardSpeedRate * (if (`$this$airShipEngine`.sprintInputDown) sprintMultiply else 1.0)
         else
         (double)maxBackwardSpeedRate
         if (`$this$airShipEngine`.upInputDown) {
         `$this$airShipEngine`.liftSpeed = Mth.clamp(`$this$airShipEngine`.liftSpeed + 0.05F, -1.0F, 1.0F)
      }

      if (`$this$airShipEngine`.downInputDown) {
         `$this$airShipEngine`.liftSpeed = Mth.clamp(`$this$airShipEngine`.liftSpeed - 0.05F, -1.0F, 1.0F)
      }

      if (`$this$airShipEngine`.health > 0.0F) {
         `$this$airShipEngine`.setXRot(`$this$airShipEngine`.getXRot() * 0.97F)
         `$this$airShipEngine`.roll = `$this$airShipEngine`.roll * 0.97F
      }

      if (`$this$airShipEngine`.health > 0.0F) {
         if (!`$this$airShipEngine`.upInputDown && !`$this$airShipEngine`.downInputDown) {
            `$this$airShipEngine`.liftSpeed = `$this$airShipEngine`.liftSpeed * 0.8F
         }

         `$this$airShipEngine`.liftSpeed = `$this$airShipEngine`.liftSpeed - 0.01F * (float)`$this$airShipEngine`.getDeltaMovement().y
         if (!var27) {
            val var30: Vec3 = `$this$airShipEngine`.position()
            val rayHit: BlockHitResult = `$this$airShipEngine`.level()
               .clip(ClipContext(var30, var30.add(0.0, -floatHeight, 0.0), Block.COLLIDER, Fluid.ANY, `$this$airShipEngine`))
               val groundY: Double = if (rayHit.getType() === Type.BLOCK) rayHit.getLocation().y else `$this$airShipEngine`.level().getMinBuildHeight() - 1.0
            `$this$airShipEngine`.liftSpeed = if (groundY > (double)`$this$airShipEngine`.level().getMinBuildHeight())
               Math.clamp(`$this$airShipEngine`.liftSpeed - (float)((`$this$airShipEngine`.getY() - groundY - floatHeight) * (double)0.05F), -0.25F, 0.25F)
               else
               Math.max(`$this$airShipEngine`.liftSpeed - 0.025F, -0.25F)
            }
      } else {
         `$this$airShipEngine`.liftSpeed = Math.max(`$this$airShipEngine`.liftSpeed - 0.01F, -3.0F)
      }

      if (`$this$airShipEngine`.level() is ServerLevel) {
         `$this$airShipEngine`.consumeEnergy(energyCost)
      }

      `$this$airShipEngine`.deltaRot = `$this$airShipEngine`.deltaRot
         * (float)Math.max((double)0.8F - (double)0.01F * `$this$airShipEngine`.getDeltaMovement().horizontalDistance(), 0.3)
         `$this$airShipEngine`.rudderRot = Mth.clamp(`$this$airShipEngine`.rudderRot + `$this$airShipEngine`.deltaRot, -1.0F, 1.0F) * 0.85F
      `$this$airShipEngine`.setYRot(
         (float)((double)`$this$airShipEngine`.getYRot() - (if (`$this$airShipEngine`.isInFluidType()) 0.5 else 1.0) * (double)`$this$airShipEngine`.deltaRot)
      )
      `$this$airShipEngine`.setDeltaMovement(
         `$this$airShipEngine`.getDeltaMovement()
            .add(`$this$airShipEngine`.getViewVector(1.0F).scale((double)`$this$airShipEngine`.power * `$this$airShipEngine`.targetSpeed * 0.01))
      )
      `$this$airShipEngine`.setDeltaMovement(
         if (`$this$airShipEngine`.liftSpeed >= 0.0F)
            `$this$airShipEngine`.getDeltaMovement().add(0.0, (double)maxUpSpeedRate * 0.06 * (double)`$this$airShipEngine`.liftSpeed, 0.0)
            else
            `$this$airShipEngine`.getDeltaMovement().add(0.0, (double)maxDownSpeedRate * 0.06 * (double)`$this$airShipEngine`.liftSpeed, 0.0)
      )
   }

   @JvmStatic
   public fun VehicleEntity.moveWithOutPower(player: Player, forward: Boolean) {
      `$this$moveWithOutPower`.setDeltaMovement(
         `$this$moveWithOutPower`.getDeltaMovement().add(`$this$moveWithOutPower`.getViewVector(1.0F).scale((double)(if (forward) 0.1F else -0.1F)))
      )
      if (player is ServerPlayer) {
         player.level().playSound(null, (player as ServerPlayer).getOnPos(), SoundEvents.BOAT_PADDLE_LAND, SoundSource.PLAYERS, 1.0F, 1.0F)
      }

      player.causeFoodExhaustion(0.03F)
      `$this$moveWithOutPower`.forwardInputDown = false
      `$this$moveWithOutPower`.backInputDown = false
   }

   @JvmStatic
   public fun VehicleEntity.findNearestLandingPos(radius: Int): Vec3? {
      val world: Level = `$this$findNearestLandingPos`.level()
      val entityPos: BlockPos = `$this$findNearestLandingPos`.blockPosition()
      val landingBlocks: ArrayList = ArrayList()
      var x: Int = -radius
      if (-radius <= radius) {
         while (true) {
            var z: Int = -radius
            if (-radius <= radius) {
               while (true) {
                  for (y in -radius..0) {
                     if (x * x + y * y + z * z <= radius * radius) {
                        val checkPos: BlockPos = entityPos.offset(x, y, z)
                        if (world.getBlockState(checkPos).is(ModTags.Blocks.AUTO_LANDING)) {
                           landingBlocks.add(checkPos)
                        }
                     }
                  }

                  if (z == radius) {
                     break
                  }

                  z++
               }
            }

            if (x == radius) {
               break
            }

            x++
         }
      }

      if (landingBlocks.isEmpty()) {
         return null
      } else {
         val var10000: java.util.List = landingBlocks
         val var10001: Comparator = Comparator.comparingDouble({ p0: Any ->
            (`$tmp0`(p0) as java.lang.Number).doubleValue()
         })
         CollectionsKt.sortWith(var10000, var10001)
         val var9: BlockPos = landingBlocks.get(0) as BlockPos
         return if (var9 != null) var9.getCenter() else null
      }
   }

   @JvmStatic
   public fun VehicleEntity.updateAutoLanding(landingTarget: Vec3) {
      val currentPos: Vec3 = `$this$updateAutoLanding`.position()
      val horizontalOffset: Vec3 = Vec3(landingTarget.x - currentPos.x, 0.0, landingTarget.z - currentPos.z)
      `$this$updateAutoLanding`.setDeltaMovement(`$this$updateAutoLanding`.getDeltaMovement().multiply(0.975, 0.99, 0.975))
      val horizontalDistance: Double = horizontalOffset.length()
      val horizontalDirection: Vec3 = if (horizontalDistance > 0.0) horizontalOffset.normalize() else Vec3.ZERO
      val targetTilt: Float = (float)Math.min(
         (double)15.0F, (horizontalDistance - (double)5 * `$this$updateAutoLanding`.getDeltaMovement().horizontalDistance()) * (double)2
      )
      val yawRad: Float = Math.toRadians(-`$this$updateAutoLanding`.getYRot())
      val localDirection: Vec3 = Vec3(
         horizontalDirection.x * Math.cos(yawRad) - horizontalDirection.z * Math.sin(yawRad),
         0.0,
         horizontalDirection.x * Math.sin(yawRad) + horizontalDirection.z * Math.cos(yawRad)
      )
      val targetXRot: Float = (float)(-localDirection.z * targetTilt)
      val targetZRot: Float = (float)(localDirection.x * targetTilt)
      `$this$updateAutoLanding`.setXRot(lerpAngle(`$this$updateAutoLanding`.getXRot(), -targetXRot, 0.1F))
      `$this$updateAutoLanding`.setZRot(lerpAngle(`$this$updateAutoLanding`.roll, -targetZRot, 0.1F))
   }

   @JvmStatic
   public fun lerpAngle(current: Float, target: Float, factor: Float): Float {
      var diff: Float = target - current

      while (diff < -180.0F) {
         diff += 360.0F
      }

      while (diff > 180.0F) {
         diff -= 360.0F
      }

      return current + diff * factor
   }

   @JvmStatic
   public fun VehicleEntity.aircraftLoiter() {
      val lp: Quaternionf = `$this$aircraftLoiter`.loiterParams
      val centerX: Double = lp.x()
      val altitude: Double = lp.y()
      val centerZ: Double = lp.z()
      val radius: Double = lp.w()
      val dx: Double = `$this$aircraftLoiter`.getX() - centerX
      val dz: Double = `$this$aircraftLoiter`.getZ() - centerZ
      val radialError: Double = java.lang.Math.sqrt(dx * dx + dz * dz) - radius
      val errorTangent: Double = Mth.wrapDegrees(Math.toDegrees(java.lang.Math.atan2(-dz, -dx)) - (double)`$this$aircraftLoiter`.getYRot())
      val toCenterYaw: Double = Math.toDegrees(java.lang.Math.atan2(dx, -dz))
      val radialYaw: Double = if (radialError < 0.0)
         Mth.wrapDegrees(toCenterYaw + 180.0 - (double)`$this$aircraftLoiter`.getYRot())
         else
         Mth.wrapDegrees(toCenterYaw - (double)`$this$aircraftLoiter`.getYRot())
         val distFromOrbit: Double = java.lang.Math.abs(radialError)
      val effectiveRadial: Double = (1.0 - Mth.clamp(1.0 - distFromOrbit / radius, 0.0, 0.8)) * Mth.clamp((distFromOrbit - 20.0) / 20.0, 0.0, 1.0)
      val var49: Float = (float)(errorTangent * (1.0 - effectiveRadial) + radialYaw * effectiveRadial) + Mth.clamp((float)radialError * 0.12F, -35.0F, 35.0F)
      `$this$aircraftLoiter`.mouseMoveSpeedX = Mth.clamp(var49, -20.0F, 20.0F)
      `$this$aircraftLoiter`.deltaRot = `$this$aircraftLoiter`.deltaRot
         + var49 * -0.01F * Mth.clamp((float)1 - Mth.abs(`$this$aircraftLoiter`.roll) / (float)30, 0.0F, 1.0F)
         val altError: Double = altitude - `$this$aircraftLoiter`.getY()
      `$this$aircraftLoiter`.setXRot(Mth.lerp(0.01F, `$this$aircraftLoiter`.getXRot(), Mth.clamp((float)altError * -0.15F, -10.0F, 10.0F)))
      `$this$aircraftLoiter`.mouseMoveSpeedY = Mth.clamp((float)altError * -0.02F, -1.0F, 1.0F)
      `$this$aircraftLoiter`.power = Mth.lerp(
         0.05F,
         `$this$aircraftLoiter`.power,
         if (altError > 0.0) Mth.clamp(0.9F + (float)altError * 0.002F, 0.9F, 2.0F) else Mth.clamp(0.9F + (float)altError * 5.0E-4F, 0.5F, 0.9F)
      )
      val var10000: VehicleEngineUtils.AvoidanceOutput = INSTANCE.obstacleAvoidanceOverride(`$this$aircraftLoiter`)
      if (var10000 != null) {
         if (var10000.mouseYBlendFactor > 0.0F) {
            `$this$aircraftLoiter`.mouseMoveSpeedY = Mth.lerp(var10000.mouseYBlendFactor, `$this$aircraftLoiter`.mouseMoveSpeedY, var10000.mouseYOverride)
            val minPower: Float = Mth.lerp(Mth.clamp(-var10000.mouseYOverride / 22.0F, 0.0F, 1.0F), 1.1F, 1.8F)
            if (`$this$aircraftLoiter`.power < minPower) {
               `$this$aircraftLoiter`.power = Mth.lerp(0.02F, `$this$aircraftLoiter`.power, minPower)
            }
         }
      }
   }

   private fun cleanupAvoidanceCache(currentTick: Int) {
      if (currentTick % 200 == 0) {
         CollectionsKt.removeAll(avoidanceCache.entrySet(), { var1: Entry ->
            (var1.getValue() as VehicleEngineUtils.AvoidanceCache).lastScanTick < `$threshold`
         })
      }
   }

   private fun VehicleEntity.obstacleAvoidanceOverride(): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceOutput? {
      if (`$this$obstacleAvoidanceOverride`.getY() > `$this$obstacleAvoidanceOverride`.level().getMaxBuildHeight()) {
         avoidanceCache.remove(`$this$obstacleAvoidanceOverride`.getId())
         return null
      } else {
         this.cleanupAvoidanceCache(`$this$obstacleAvoidanceOverride`.tickCount)
         val cache: VehicleEngineUtils.AvoidanceCache = avoidanceCache.get(`$this$obstacleAvoidanceOverride`.getId())
         if (`$this$obstacleAvoidanceOverride`.tickCount % 5 != 0) {
            if (cache == null) {
               return null
            } else if (!cache.threatActive) {
               if (cache.releaseGrace > 1) {
                  avoidanceCache.put(
                     `$this$obstacleAvoidanceOverride`.getId(),
                     VehicleEngineUtils.AvoidanceCache.copy$default(cache, null, false, null, 0, cache.releaseGrace - 1, 15, null)
                  )
                  val var12: Float = (float)cache.releaseGrace / 12
                  val output: VehicleEngineUtils.AvoidanceOutput = this.computeAvoidance(cache.strategy, cache.scan.closestDist)
                  return output.copy(output.mouseYOverride * var12, output.mouseYBlendFactor * var12)
               } else {
                  avoidanceCache.remove(`$this$obstacleAvoidanceOverride`.getId())
                  return null
               }
            } else {
               val var11: Double = `$this$obstacleAvoidanceOverride`.getX() - cache.scan.impactX
               val var13: Double = `$this$obstacleAvoidanceOverride`.getZ() - cache.scan.impactZ
               val var15: Double = java.lang.Math.sqrt(var11 * var11 + var13 * var13)
               if (!(var15 > cache.scan.closestDist * 1.5) && !(var15 < 0.0)) {
                  val var18: VehicleEngineUtils.AvoidanceOutput = this.computeAvoidance(cache.strategy, var15)
                  if (var18.mouseYBlendFactor <= 0.0F) {
                     avoidanceCache.put(
                        `$this$obstacleAvoidanceOverride`.getId(), VehicleEngineUtils.AvoidanceCache.copy$default(cache, null, false, null, 0, 12, 13, null)
                     )
                     return var18
                  } else {
                     return var18
                  }
               } else {
                  avoidanceCache.put(
                     `$this$obstacleAvoidanceOverride`.getId(), VehicleEngineUtils.AvoidanceCache.copy$default(cache, null, false, null, 0, 12, 13, null)
                  )
                  return this.computeAvoidance(cache.strategy, var15)
               }
            }
         } else {
            val speedMs: Double = `$this$obstacleAvoidanceOverride`.getDeltaMovement().length() * 20.0
            if (speedMs < 5.0) {
               avoidanceCache.remove(`$this$obstacleAvoidanceOverride`.getId())
               return null
            } else {
               val scan: VehicleEngineUtils.ObstacleScan = this.scanTerrainAhead(`$this$obstacleAvoidanceOverride`, speedMs)
               if (!scan.hasThreat) {
                  if (cache != null && cache.threatActive) {
                     avoidanceCache.put(
                        `$this$obstacleAvoidanceOverride`.getId(), VehicleEngineUtils.AvoidanceCache.copy$default(cache, null, false, null, 0, 12, 13, null)
                     )
                     val var16: VehicleEngineUtils.AvoidanceOutput = this.computeAvoidance(cache.strategy, cache.scan.closestDist)
                     return var16.copy(var16.mouseYOverride * 0.5F, var16.mouseYBlendFactor * 0.5F)
                  } else {
                     avoidanceCache.remove(`$this$obstacleAvoidanceOverride`.getId())
                     return null
                  }
               } else {
                  val strategy: VehicleEngineUtils.AvoidanceStrategy = this.decideStrategy(
                     `$this$obstacleAvoidanceOverride`, scan.obstacleRelHeight, scan.closestDist
                  )
                  val output: VehicleEngineUtils.AvoidanceOutput = this.computeAvoidance(strategy, scan.closestDist)
                  avoidanceCache.put(
                     `$this$obstacleAvoidanceOverride`.getId(),
                     VehicleEngineUtils.AvoidanceCache(scan, true, strategy, `$this$obstacleAvoidanceOverride`.tickCount, 0, 16, null)
                  )
                  return output
               }
            }
         }
      }
   }

   private fun VehicleEntity.scanTerrainAhead(speed: Double): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.ObstacleScan {
      val vel: Vec3 = `$this$scanTerrainAhead`.getDeltaMovement()
      val forward: Vec3 = Vec3(vel.x, 0.0, vel.z).normalize()
      val level: Level = `$this$scanTerrainAhead`.level()
      val maxSteps: Int = 18
      val angles: java.util.List = this.computeFanAngles()
      val rays: java.util.List = ArrayList()
      var closestDist: Double = java.lang.Double.MAX_VALUE
      var impactX: Double = 0.0
      var impactZ: Double = 0.0
      var obstacleRelHeight: Double = 0.0
      val safetyMargin: Double = 10.0 + speed * 0.15
      val t: java.util.Iterator = angles.iterator()

      while (t.hasNext()) {
         val angleRad: Double = (t.next() as java.lang.Number).doubleValue()
         val rayDir: Vec3 = forward.yRot((float)angleRad)
         var firstHit: Double = -1.0
         var firstHeight: Double = 0.0
         var rayBlocked: Boolean = false
         var dist: Int = 1

         while (true) {
            val distx: Double = dist * 20.0
            val sx: Double = `$this$scanTerrainAhead`.getX() + rayDir.x * (dist * 20.0)
            val sz: Double = `$this$scanTerrainAhead`.getZ() + rayDir.z * (dist * 20.0)
            if (!level.hasChunk((int)sx shr 4, (int)sz shr 4)) {
               rayBlocked = true
               break
            }

            val terrainY: Double = level.getHeight(Types.MOTION_BLOCKING, (int)sx, (int)sz)
            if (`$this$scanTerrainAhead`.getY() < terrainY + safetyMargin) {
               firstHit = distx
               firstHeight = terrainY
               rayBlocked = true
               break
            }

            if (dist == maxSteps) {
               break
            }

            dist++
         }

         if (!rayBlocked) {
            rays.add(VehicleEngineUtils.RayScan(angleRad, -1.0, 0.0))
         } else {
            rays.add(VehicleEngineUtils.RayScan(angleRad, firstHit, firstHeight))
            if (firstHit < closestDist) {
               closestDist = firstHit
               impactX = `$this$scanTerrainAhead`.getX() + rayDir.x * firstHit
               impactZ = `$this$scanTerrainAhead`.getZ() + rayDir.z * firstHit
               obstacleRelHeight = firstHeight + safetyMargin - `$this$scanTerrainAhead`.getY()
            }
         }
      }

      if (closestDist >= 360.0) {
         return VehicleEngineUtils.ObstacleScan.Companion.CLEAR
      } else {
         val var42: Double = Mth.clamp(1.0 - closestDist / 360.0, 0.0, 1.0)
         return VehicleEngineUtils.ObstacleScan(true, (float)(var42 * var42), closestDist, impactX, impactZ, obstacleRelHeight, rays)
      }
   }

   private fun computeFanAngles(): List<Double> {
      val halfDeg: Double = 15.0
      val stepDeg: Double = 2.0 * 15.0 / (9 - 1)
      val `$this$map$iv`: java.lang.Iterable = RangesKt.until(0, 9) as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))
      val var11: java.util.Iterator = `$this$map$iv`.iterator()

      while (var11.hasNext()) {
         `destination$iv$iv`.add(Math.toRadians(-halfDeg + (double)(var11 as IntIterator).nextInt() * stepDeg))
      }

      return `destination$iv$iv` as MutableList<java.lang.Double>
   }

   private fun VehicleEntity.estimateMaxClimb(distance: Double): Double {
      val speedMs: Double = `$this$estimateMaxClimb`.getDeltaMovement().length() * 20.0
      if (speedMs < 1.0) {
         return 10.0
      } else {
         val var10: EngineInfo = `$this$estimateMaxClimb`.engineInfo
         return distance
            * java.lang.Math.min(
               java.lang.Math.tan(Math.toRadians(25.0)),
               speedMs * 0.008 * (double)(if ((var10 as? EngineInfo.Aircraft) != null) (var10 as? EngineInfo.Aircraft).getLiftSpeed() else 1.0F) * 4.0
            )
         }
   }

   private fun VehicleEntity.decideStrategy(obstacleRelHeight: Double, distance: Double): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceStrategy {
      if (obstacleRelHeight <= 0.0) {
         return VehicleEngineUtils.AvoidanceStrategy.NONE
      } else {
         return if (obstacleRelHeight < this.estimateMaxClimb(`$this$decideStrategy`, distance))
            VehicleEngineUtils.AvoidanceStrategy.CLIMB
            else
            VehicleEngineUtils.AvoidanceStrategy.EMERGENCY_CLIMB
         }
   }

   private fun computeAvoidance(strategy: com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceStrategy, currentDist: Double): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceOutput {
      if (strategy === VehicleEngineUtils.AvoidanceStrategy.NONE) {
         return VehicleEngineUtils.AvoidanceOutput.Companion.NONE
      } else {
         val distClamped: Double = Mth.clamp(currentDist, 0.0, 360.0)
         val liveThreat: Float = (float)Math.sqrt(Mth.clamp(1.0 - distClamped / 360.0, 0.0, 1.0))
         if (liveThreat <= 0.02F) {
            return VehicleEngineUtils.AvoidanceOutput.Companion.NONE
         } else {
            val effectiveFactor: Float = liveThreat * (float)(300.0 / (300.0 + distClamped))
var var10000: VehicleEngineUtils.AvoidanceOutput
            when (VehicleEngineUtils.WhenMappings.$EnumSwitchMapping$0[strategy.ordinal()]) {
               1 -> var10000 = VehicleEngineUtils.AvoidanceOutput(
                     Mth.clamp(-30.0F * effectiveFactor, -22.0F, -5.0F), Mth.clamp(effectiveFactor * 2.5F, 0.0F, 1.0F)
                  )
               2 -> var10000 = VehicleEngineUtils.AvoidanceOutput(-22.0F, 1.0F)
               else -> var10000 = VehicleEngineUtils.AvoidanceOutput.Companion.NONE
            }

            return var10000
         }
      }
   }

   private data class AvoidanceCache(scan: com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.ObstacleScan = VehicleEngineUtils.ObstacleScan.Companion.CLEAR,
      threatActive: Boolean = false,
      strategy: com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceStrategy = VehicleEngineUtils.AvoidanceStrategy.NONE,
      lastScanTick: Int = -1,
      releaseGrace: Int = 0
   ) {
      public final val scan: com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.ObstacleScan
      public final val threatActive: Boolean
      public final val strategy: com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceStrategy
      public final val lastScanTick: Int
      public final val releaseGrace: Int

      init {
         this.scan = scan
         this.threatActive = threatActive
         this.strategy = strategy
         this.lastScanTick = lastScanTick
         this.releaseGrace = releaseGrace
      }

      public operator fun component1(): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.ObstacleScan {
         return this.scan
      }

      public operator fun component2(): Boolean {
         return this.threatActive
      }

      public operator fun component3(): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceStrategy {
         return this.strategy
      }

      public operator fun component4(): Int {
         return this.lastScanTick
      }

      public operator fun component5(): Int {
         return this.releaseGrace
      }

      public fun copy(
         scan: com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.ObstacleScan = this.scan,
         threatActive: Boolean = this.threatActive,
         strategy: com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceStrategy = this.strategy,
         lastScanTick: Int = this.lastScanTick,
         releaseGrace: Int = this.releaseGrace
      ): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceCache {
         return VehicleEngineUtils.AvoidanceCache(scan, threatActive, strategy, lastScanTick, releaseGrace)
      }

      public override fun toString(): String {
         return "AvoidanceCache(scan=${this.scan}, threatActive=${this.threatActive}, strategy=${this.strategy}, lastScanTick=${this.lastScanTick}, releaseGrace=${this.releaseGrace})"
      }

      public override fun hashCode(): Int {
         return (
                  ((this.scan.hashCode() * 31 + java.lang.Boolean.hashCode(this.threatActive)) * 31 + this.strategy.hashCode()) * 31
                     + Integer.hashCode(this.lastScanTick)
               )
               * 31
            + Integer.hashCode(this.releaseGrace)
         }

      public override operator fun equals(other: Any?): Boolean {
         label46@
         if (this === other) {
            return true
         } else {
            return other is VehicleEngineUtils.AvoidanceCache
               && this.scan == (other as VehicleEngineUtils.AvoidanceCache).scan
               && this.threatActive == (other as VehicleEngineUtils.AvoidanceCache).threatActive
               && this.strategy === (other as VehicleEngineUtils.AvoidanceCache).strategy
               && this.lastScanTick == (other as VehicleEngineUtils.AvoidanceCache).lastScanTick
               && this.releaseGrace == (other as VehicleEngineUtils.AvoidanceCache).releaseGrace
            }
      }

      fun AvoidanceCache() {
         this(null, false, null, 0, 0, 31, null)
      }
   }

   private data class AvoidanceOutput(mouseYOverride: Float, mouseYBlendFactor: Float) {
      public final val mouseYOverride: Float
      public final val mouseYBlendFactor: Float

      init {
         this.mouseYOverride = mouseYOverride
         this.mouseYBlendFactor = mouseYBlendFactor
      }

      public operator fun component1(): Float {
         return this.mouseYOverride
      }

      public operator fun component2(): Float {
         return this.mouseYBlendFactor
      }

      public fun copy(mouseYOverride: Float = this.mouseYOverride, mouseYBlendFactor: Float = this.mouseYBlendFactor): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceOutput {
         return VehicleEngineUtils.AvoidanceOutput(mouseYOverride, mouseYBlendFactor)
      }

      public override fun toString(): String {
         return "AvoidanceOutput(mouseYOverride=${this.mouseYOverride}, mouseYBlendFactor=${this.mouseYBlendFactor})"
      }

      public override fun hashCode(): Int {
         return java.lang.Float.hashCode(this.mouseYOverride) * 31 + java.lang.Float.hashCode(this.mouseYBlendFactor)
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is VehicleEngineUtils.AvoidanceOutput
               && java.lang.Float.compare(this.mouseYOverride, (other as VehicleEngineUtils.AvoidanceOutput).mouseYOverride) == 0
               && java.lang.Float.compare(this.mouseYBlendFactor, (other as VehicleEngineUtils.AvoidanceOutput).mouseYBlendFactor) == 0
            }
      }

      public companion object {
         public final val NONE: com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.AvoidanceOutput
      }
   }

   private enum class AvoidanceStrategy {
      NONE,
      CLIMB,
      EMERGENCY_CLIMB;

      @JvmStatic
      fun getEntries(): EnumEntries<VehicleEngineUtils.AvoidanceStrategy> {
         $ENTRIES
      }
   }

   private data class ObstacleScan(hasThreat: Boolean,
      threatLevel: Float,
      closestDist: Double,
      impactX: Double,
      impactZ: Double,
      obstacleRelHeight: Double,
      rays: List<com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.RayScan>
   ) {
      public final val hasThreat: Boolean
      public final val threatLevel: Float
      public final val closestDist: Double
      public final val impactX: Double
      public final val impactZ: Double
      public final val obstacleRelHeight: Double
      public final val rays: List<com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.RayScan>

      init {
         this.hasThreat = hasThreat
         this.threatLevel = threatLevel
         this.closestDist = closestDist
         this.impactX = impactX
         this.impactZ = impactZ
         this.obstacleRelHeight = obstacleRelHeight
         this.rays = rays
      }

      public operator fun component1(): Boolean {
         return this.hasThreat
      }

      public operator fun component2(): Float {
         return this.threatLevel
      }

      public operator fun component3(): Double {
         return this.closestDist
      }

      public operator fun component4(): Double {
         return this.impactX
      }

      public operator fun component5(): Double {
         return this.impactZ
      }

      public operator fun component6(): Double {
         return this.obstacleRelHeight
      }

      public operator fun component7(): List<com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.RayScan> {
         return this.rays
      }

      public fun copy(
         hasThreat: Boolean = this.hasThreat,
         threatLevel: Float = this.threatLevel,
         closestDist: Double = this.closestDist,
         impactX: Double = this.impactX,
         impactZ: Double = this.impactZ,
         obstacleRelHeight: Double = this.obstacleRelHeight,
         rays: List<com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.RayScan> = this.rays
      ): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.ObstacleScan {
         return VehicleEngineUtils.ObstacleScan(hasThreat, threatLevel, closestDist, impactX, impactZ, obstacleRelHeight, rays)
      }

      public override fun toString(): String {
         return "ObstacleScan(hasThreat=${this.hasThreat}, threatLevel=${this.threatLevel}, closestDist=${this.closestDist}, impactX=${this.impactX}, impactZ=${this.impactZ}, obstacleRelHeight=${this.obstacleRelHeight}, rays=${this.rays})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (java.lang.Boolean.hashCode(this.hasThreat) * 31 + java.lang.Float.hashCode(this.threatLevel)) * 31
                                                + java.lang.Double.hashCode(this.closestDist)
                                          )
                                          * 31
                                       + java.lang.Double.hashCode(this.impactX)
                                 )
                                 * 31
                              + java.lang.Double.hashCode(this.impactZ)
                        )
                        * 31
                     + java.lang.Double.hashCode(this.obstacleRelHeight)
               )
               * 31
            + this.rays.hashCode()
         }

      public override operator fun equals(other: Any?): Boolean {
         label58@
         if (this === other) {
            return true
         } else {
            return other is VehicleEngineUtils.ObstacleScan
               && this.hasThreat == (other as VehicleEngineUtils.ObstacleScan).hasThreat
               && java.lang.Float.compare(this.threatLevel, (other as VehicleEngineUtils.ObstacleScan).threatLevel) == 0
               && java.lang.Double.compare(this.closestDist, (other as VehicleEngineUtils.ObstacleScan).closestDist) == 0
               && java.lang.Double.compare(this.impactX, (other as VehicleEngineUtils.ObstacleScan).impactX) == 0
               && java.lang.Double.compare(this.impactZ, (other as VehicleEngineUtils.ObstacleScan).impactZ) == 0
               && java.lang.Double.compare(this.obstacleRelHeight, (other as VehicleEngineUtils.ObstacleScan).obstacleRelHeight) == 0
               && this.rays == (other as VehicleEngineUtils.ObstacleScan).rays
            }
      }

      public companion object {
         public final val CLEAR: com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.ObstacleScan
      }
   }

   private data class RayScan(angleOffset: Double, firstImpactDist: Double, firstImpactHeight: Double) {
      public final val angleOffset: Double
      public final val firstImpactDist: Double
      public final val firstImpactHeight: Double

      init {
         this.angleOffset = angleOffset
         this.firstImpactDist = firstImpactDist
         this.firstImpactHeight = firstImpactHeight
      }

      public operator fun component1(): Double {
         return this.angleOffset
      }

      public operator fun component2(): Double {
         return this.firstImpactDist
      }

      public operator fun component3(): Double {
         return this.firstImpactHeight
      }

      public fun copy(
         angleOffset: Double = this.angleOffset,
         firstImpactDist: Double = this.firstImpactDist,
         firstImpactHeight: Double = this.firstImpactHeight
      ): com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils.RayScan {
         return VehicleEngineUtils.RayScan(angleOffset, firstImpactDist, firstImpactHeight)
      }

      public override fun toString(): String {
         return "RayScan(angleOffset=${this.angleOffset}, firstImpactDist=${this.firstImpactDist}, firstImpactHeight=${this.firstImpactHeight})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Double.hashCode(this.angleOffset) * 31 + java.lang.Double.hashCode(this.firstImpactDist)) * 31
            + java.lang.Double.hashCode(this.firstImpactHeight)
         }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is VehicleEngineUtils.RayScan
               && java.lang.Double.compare(this.angleOffset, (other as VehicleEngineUtils.RayScan).angleOffset) == 0
               && java.lang.Double.compare(this.firstImpactDist, (other as VehicleEngineUtils.RayScan).firstImpactDist) == 0
               && java.lang.Double.compare(this.firstImpactHeight, (other as VehicleEngineUtils.RayScan).firstImpactHeight) == 0
            }
      }
   }
}

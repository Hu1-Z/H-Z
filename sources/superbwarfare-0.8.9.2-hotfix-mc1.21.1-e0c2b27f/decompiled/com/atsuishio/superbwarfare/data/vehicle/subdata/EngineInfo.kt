package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.sounds.SoundEvent

@Serializable
public abstract class EngineInfo {
   @SerialName("EnergyCostRate")
   public final var energyCostRate: Double

   @SerialName("Buoyancy")
   public final var buoyancy: Double

   @SerialName("Increment")
   public final var increment: Float

   @SerialName("Decrement")
   public final var decrement: Float

   @SerialName("EngineSoundVolume")
   public final var engineSoundVolume: Float

   @SerialName("SprintMultiply")
   public final var sprintMultiply: Double

   @JvmStatic
   private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/subdata/EngineInfo##Lambda_0_161()
   );

   open fun EngineInfo() {
      this.energyCostRate = 1.0
      this.increment = 0.001F
      this.decrement = 0.001F
      this.engineSoundVolume = 0.4F
      this.sprintMultiply = 1.0
   }

   public abstract fun work(vehicle: VehicleEntity) {
   }

   @Serializable
   public open class AirShip : EngineInfo {
      @SerialName("SteeringSpeed")
      public final var steeringSpeed: Float = 1.0F

      @SerialName("MaxForwardSpeedRate")
      public final var maxForwardSpeedRate: Float = 1.0F

      @SerialName("MaxBackwardSpeedRate")
      public final var maxBackwardSpeedRate: Float = 1.0F

      @SerialName("MaxUpSpeedRate")
      public final var maxUpSpeedRate: Float = 1.0F

      @SerialName("MaxDownSpeedRate")
      public final var maxDownSpeedRate: Float = 1.0F

      @SerialName("FloatHeight")
      public final var floatHeight: Double = 3.0

      public override fun work(vehicle: VehicleEntity) {
         VehicleEngineUtils.airShipEngine(vehicle, this)
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.AirShip> {
            return EngineInfo.AirShip.$serializer.INSTANCE as KSerializer<EngineInfo.AirShip>
         }
      }
   }

   @Serializable
   public open class Aircraft : EngineInfo.Helicopter {
      @SerialName("SpeedRate")
      public final var speedRate: Float = 1.0F

      @SerialName("GearRotateAngle")
      public final var gearRotateAngle: Float = 85.0F

      @SerialName("HasGear")
      public final var hasGear: Boolean = true

      @SerialName("HasStukaSound")
      public final var hasStukaSound: Boolean

      @SerialName("Resistance")
      public final var resistance: Float = 1.0F

      public override fun work(vehicle: VehicleEntity) {
         VehicleEngineUtils.aircraftEngine(vehicle, this)
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Aircraft> {
            return EngineInfo.Aircraft.$serializer.INSTANCE as KSerializer<EngineInfo.Aircraft>
         }
      }
   }

   public companion object {
      public fun serializer(): KSerializer<EngineInfo> {
         return this.get$cachedSerializer()
      }
   }

   @Serializable
   public open class Helicopter : EngineInfo {
      @SerialName("PitchSpeed")
      public final var pitchSpeed: Float = 1.0F

      @SerialName("YawSpeed")
      public final var yawSpeed: Float = 1.0F

      @SerialName("RollSpeed")
      public final var rollSpeed: Float = 1.0F

      @SerialName("LiftSpeed")
      public final var liftSpeed: Float = 1.0F

      @SerialName("Speed")
      public final var speed: Float = 1.0F

      @SerialName("ClampPitch")
      public final var clampPitch: Float = 514.0F

      @SerialName("ClampRoll")
      public final var clampRoll: Float = 514.0F

      @SerialName("EngineStartSound")
      public final var engineStartSound: SoundEvent

      public override fun work(vehicle: VehicleEntity) {
         VehicleEngineUtils.helicopterEngine(vehicle, this)
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Helicopter> {
            return EngineInfo.Helicopter.$serializer.INSTANCE as KSerializer<EngineInfo.Helicopter>
         }
      }
   }

   @Serializable
   public class Ship : EngineInfo {
      @SerialName("BodyPitchRate")
      public final var bodyPitchRate: Double = 1.0

      @SerialName("SteeringSpeed")
      public final var steeringSpeed: Float = 0.1F

      @SerialName("MaxForwardSpeedRate")
      public final var maxForwardSpeedRate: Float = 0.2F

      @SerialName("MaxBackwardSpeedRate")
      public final var maxBackwardSpeedRate: Float = -0.1F

      public override fun work(vehicle: VehicleEntity) {
         VehicleEngineUtils.shipEngine(vehicle, this)
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Ship> {
            return EngineInfo.Ship.$serializer.INSTANCE as KSerializer<EngineInfo.Ship>
         }
      }
   }

   @Serializable
   public class Tom6 : EngineInfo.Aircraft {
      public override fun work(vehicle: VehicleEntity) {
         VehicleEngineUtils.tomEngine(vehicle, this)
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Tom6> {
            return EngineInfo.Tom6.$serializer.INSTANCE as KSerializer<EngineInfo.Tom6>
         }
      }
   }

   @Serializable
   public class Track : EngineInfo.Wheel {
      @SerialName("TrackRotSpeed")
      public final var trackRotSpeed: Double

      @SerialName("TrackDifferential")
      public final var trackDifferential: Double

      public override fun work(vehicle: VehicleEntity) {
         VehicleEngineUtils.trackEngine(vehicle, this)
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Track> {
            return EngineInfo.Track.$serializer.INSTANCE as KSerializer<EngineInfo.Track>
         }
      }
   }

   @Serializable
   public open class Wheel : EngineInfo {
      @SerialName("WheelRotSpeed")
      public final var wheelRotSpeed: Double

      @SerialName("WheelDifferential")
      public final var wheelDifferential: Double

      @SerialName("SteeringSpeed")
      public final var steeringSpeed: Float = 0.1F

      @SerialName("MaxForwardSpeedRate")
      public final var maxForwardSpeedRate: Float = 0.2F

      @SerialName("MaxBackwardSpeedRate")
      public final var maxBackwardSpeedRate: Float = -0.1F

      public override fun work(vehicle: VehicleEntity) {
         VehicleEngineUtils.wheelEngine(vehicle, this)
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Wheel> {
            return EngineInfo.Wheel.$serializer.INSTANCE as KSerializer<EngineInfo.Wheel>
         }
      }
   }

   @Serializable
   public class WheelChair : EngineInfo.Wheel {
      @SerialName("CanJump")
      public final var canJump: Boolean

      @SerialName("JumpEnergyCost")
      public final var jumpEnergyCost: Int = 400

      @SerialName("JumpCoolDown")
      public final var jumpCoolDown: Int = 3

      @SerialName("JumpForce")
      public final var jumpForce: Double = 0.6

      public override fun work(vehicle: VehicleEntity) {
         VehicleEngineUtils.wheelChairEngine(vehicle, this)
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.WheelChair> {
            return EngineInfo.WheelChair.$serializer.INSTANCE as KSerializer<EngineInfo.WheelChair>
         }
      }
   }
}

package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.data.ObjectToList
import java.util.ArrayList
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.world.phys.Vec3

@Serializable
public class SeatInfo {
   @SerialName("HidePassenger")
   public final var hidePassenger: Boolean

   @SerialName("IsEnclosed")
   public final var isEnclosed: Boolean?

   @SerialName("Transform")
   public final var transform: String = "Default"
      private set

   @SerialName("Pose")
   public final var pose: String = "Default"
      private set

   @SerialName("Position")
   public final var position: Vec3

   @SerialName("Orientation")
   public final var orientation: Float

   @SerialName("CanRotateBody")
   public final var canRotateBody: Boolean

   @SerialName("CanRotateHead")
   public final var canRotateHead: Boolean

   @SerialName("RotateWithVehicle")
   public final var rotateWithVehicle: Boolean

   @SerialName("HasThermalImaging")
   public final var hasThermalImaging: Boolean
      private set

   @SerialName("MinPitch")
   public final var minPitch: Float

   @SerialName("MaxPitch")
   public final var maxPitch: Float

   @SerialName("MinYaw")
   public final var minYaw: Float

   @SerialName("MaxYaw")
   public final var maxYaw: Float

   @SerialName("Weapons")
   private final var weapons: ObjectToList<String>?

   @SerialName("CameraPos")
   public final var cameraPos: CameraPos?

   @SerialName("BanHand")
   public final var banHand: Boolean

   @SerialName("Sensitivity")
   public final var sensitivity: Vec3

   @SerialName("DismountInfo")
   public final var dismountInfo: DismountInfo?

   @SerialName("DamageAbsorbRate")
   public final var damageAbsorbRate: Float

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/subdata/SeatInfo##Lambda_0_371()),
      null,
      null,
      null,
      null,
      null
   );

   public fun weapons(): MutableList<String> {
      return if (this.weapons != null && this.weapons.list != null) this.weapons.list else ArrayList<>()
   }

   public companion object {
      public fun serializer(): KSerializer<SeatInfo> {
         return SeatInfo.$serializer.INSTANCE as KSerializer<SeatInfo>
      }
   }
}

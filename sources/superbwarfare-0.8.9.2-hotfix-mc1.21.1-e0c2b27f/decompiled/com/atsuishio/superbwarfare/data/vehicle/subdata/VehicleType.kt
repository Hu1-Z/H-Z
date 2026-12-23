package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class VehicleType {
   @SerialName("Empty")
   EMPTY,
   @SerialName("Tank")
   TANK,
   @SerialName("APC")
   APC,
   @SerialName("AA")
   AA,
   @SerialName("Airplane")
   AIRPLANE,
   @SerialName("Helicopter")
   HELICOPTER,
   @SerialName("Car")
   CAR,
   @SerialName("Artillery")
   ARTILLERY,
   @SerialName("Defense")
   DEFENSE,
   @SerialName("Boat")
   BOAT,
   @SerialName("Drone")
   DRONE,
   @SerialName("Special")
   SPECIAL,
   @SerialName("AirShip")
   AIRSHIP;

   @JvmStatic
   private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/subdata/VehicleType##Lambda_0_182()
   );

   @JvmStatic
   fun getEntries(): EnumEntries<VehicleType> {
      $ENTRIES
   }

   public companion object {
      public fun serializer(): KSerializer<VehicleType> {
         return this.get$cachedSerializer()
      }
   }
}

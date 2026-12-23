package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class EngineType {
   @SerialName("Empty")
   EMPTY,
   @SerialName("Fixed")
   FIXED,
   @SerialName("Wheel")
   WHEEL,
   @SerialName("Track")
   TRACK,
   @SerialName("Helicopter")
   HELICOPTER,
   @SerialName("Ship")
   SHIP,
   @SerialName("Aircraft")
   AIRCRAFT,
   @SerialName("WheelChair")
   WHEELCHAIR,
   @SerialName("Tom6")
   TOM6,
   @SerialName("AirShip")
   AIRSHIP;

   @JvmStatic
   private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/subdata/EngineType##Lambda_0_168()
   );

   @JvmStatic
   fun getEntries(): EnumEntries<EngineType> {
      $ENTRIES
   }

   public companion object {
      public fun serializer(): KSerializer<EngineType> {
         return this.get$cachedSerializer()
      }
   }
}

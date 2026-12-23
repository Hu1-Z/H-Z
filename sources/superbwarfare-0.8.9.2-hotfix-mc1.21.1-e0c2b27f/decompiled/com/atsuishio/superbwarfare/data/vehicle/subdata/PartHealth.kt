package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public class PartHealth {
   @SerialName("Turret")
   public final var turret: Float = 50.0F

   @SerialName("LeftWheel")
   public final var leftWheel: Float = 50.0F

   @SerialName("RightWheel")
   public final var rightWheel: Float = 50.0F

   @SerialName("MainEngine")
   public final var mainEngine: Float = 50.0F

   @SerialName("SubEngine")
   public final var subEngine: Float = 50.0F

   public companion object {
      public fun serializer(): KSerializer<PartHealth> {
         return PartHealth.$serializer.INSTANCE as KSerializer<PartHealth>
      }
   }
}

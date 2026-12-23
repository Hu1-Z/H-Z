package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public class SeekInfo {
   @SerialName("MaxSeekRange")
   public final var maxSeekRange: Double = 64.0

   @SerialName("MinSeekRange")
   public final var minSeekRange: Double = 1.0

   @SerialName("ChangeTargetTime")
   public final var changeTargetTime: Int = 60

   @SerialName("SeekIterative")
   public final var seekIterative: Int = 20

   @SerialName("MinTargetSize")
   public final var minTargetSize: Double = 0.25

   @SerialName("SeekEnergyCost")
   public final var seekEnergyCost: Int = 1000

   public companion object {
      public fun serializer(): KSerializer<SeekInfo> {
         return SeekInfo.$serializer.INSTANCE as KSerializer<SeekInfo>
      }
   }
}

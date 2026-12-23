package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.data.StringOrVec3
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public class RadarInfo {
   @SerialName("Direction")
   public final var direction: StringOrVec3?

   @SerialName("Range")
   public final var range: Float = 128.0F

   @SerialName("Angle")
   public final var angle: Float = 60.0F

   @SerialName("RotateSpeed")
   public final var rotateSpeed: Float = 1.0F

   @SerialName("ShareWithTeammates")
   public final var shareWithTeammates: Boolean

   @SerialName("MaxTargetHeight")
   public final var maxTargetHeight: Double = 114514.0

   @SerialName("MinTargetHeight")
   public final var minTargetHeight: Double = -64.0

   @SerialName("AffectedByStealthTarget")
   public final var affectedByStealthTarget: Boolean = true

   public companion object {
      public fun serializer(): KSerializer<RadarInfo> {
         return RadarInfo.$serializer.INSTANCE as KSerializer<RadarInfo>
      }
   }
}

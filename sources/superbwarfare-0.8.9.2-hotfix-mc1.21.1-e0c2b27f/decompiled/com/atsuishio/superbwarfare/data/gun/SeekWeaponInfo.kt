package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.data.StringOrVec3
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public class SeekWeaponInfo {
   @SerialName("SeekDirection")
   public final var seekDirection: StringOrVec3 = StringOrVec3("Default")

   @SerialName("SeekRange")
   public final var seekRange: Double = 384.0

   @SerialName("SeekAngle")
   public final var seekAngle: Double = 20.0

   @SerialName("MinTargetHeight")
   public final var minTargetHeight: Double

   @SerialName("MaxTargetHeight")
   public final var maxTargetHeight: Double = 114514.0

   @SerialName("SeekTime")
   public final var seekTime: Int = 10

   @SerialName("MinTargetSize")
   public final var minTargetSize: Double

   @SerialName("CalculateTrajectory")
   public final var calculateTrajectory: Boolean

   @SerialName("OnlyLockBlock")
   public final var onlyLockBlock: Boolean

   @SerialName("OnlyLockEntity")
   public final var onlyLockEntity: Boolean

   @SerialName("InputBlockPos")
   public final var inputBlockPos: Boolean

   @SerialName("MaxGuidedRange")
   public final var maxGuidedRange: Double = 2048.0

   @SerialName("CanGuidedByRadar")
   public final var canGuidedByRadar: Boolean = true

   @SerialName("AffectedByStealthTarget")
   public final var affectedByStealthTarget: Boolean = true

   public companion object {
      public fun serializer(): KSerializer<SeekWeaponInfo> {
         return SeekWeaponInfo.$serializer.INSTANCE as KSerializer<SeekWeaponInfo>
      }
   }
}

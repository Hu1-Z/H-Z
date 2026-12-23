package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.data.StringOrVec3
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3

@Serializable
public class CameraPos {
   @SerialName("Transform")
   public final var transform: String = "Default"

   @SerialName("Position")
   public final var position: Vec3

   @SerialName("Direction")
   public final var direction: StringOrVec3

   @SerialName("ZoomPosition")
   public final var zoomPosition: Vec3?

   @SerialName("ZoomDirection")
   public final var zoomDirection: StringOrVec3?

   @SerialName("UseFixedCameraPos")
   public final var useFixedCameraPos: Boolean

   @SerialName("UseSimulate3P")
   public final var useSimulate3P: Boolean

   @SerialName("Simulate3PPos")
   public final var simulate3PPos: Vec2

   @SerialName("UseAircraftCamera")
   public final var useAircraftCamera: Boolean

   @SerialName("AircraftCameraPos")
   public final var aircraftCameraPos: Vec3

   public companion object {
      public fun serializer(): KSerializer<CameraPos> {
         return CameraPos.$serializer.INSTANCE as KSerializer<CameraPos>
      }
   }
}

package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.data.StringOrVec3
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.world.phys.Vec3

@Serializable
public class DismountInfo {
   @SerialName("Transform")
   public final var transform: String = "Default"

   @SerialName("Position")
   public final var position: Vec3?

   @SerialName("CanEject")
   public final var canEject: Boolean

   @SerialName("EjectPosition")
   public final var ejectPosition: Vec3?

   @SerialName("EjectDirection")
   public final var ejectDirection: StringOrVec3? = StringOrVec3("Up")

   @SerialName("EjectForce")
   public final var ejectForce: Double = 2.0

   public companion object {
      public fun serializer(): KSerializer<DismountInfo> {
         return DismountInfo.$serializer.INSTANCE as KSerializer<DismountInfo>
      }
   }
}

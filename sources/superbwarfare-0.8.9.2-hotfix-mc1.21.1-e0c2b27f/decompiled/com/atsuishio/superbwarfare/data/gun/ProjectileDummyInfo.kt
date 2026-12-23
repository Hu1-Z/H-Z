package com.atsuishio.superbwarfare.data.gun

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.world.phys.Vec3

@Serializable
public class ProjectileDummyInfo {
   @SerialName("Offset")
   public final var offset: Vec3

   @SerialName("Rotate")
   public final var rotate: Vec3

   @SerialName("Scale")
   public final var scale: Vec3

   @SerialName("HideDummyWhileZooming")
   public final var hideDummyWhileZooming: Boolean

   public companion object {
      public fun serializer(): KSerializer<ProjectileDummyInfo> {
         return ProjectileDummyInfo.$serializer.INSTANCE as KSerializer<ProjectileDummyInfo>
      }
   }
}

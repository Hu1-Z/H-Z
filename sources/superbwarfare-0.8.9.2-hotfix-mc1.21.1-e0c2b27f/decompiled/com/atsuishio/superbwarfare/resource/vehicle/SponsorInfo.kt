package com.atsuishio.superbwarfare.resource.vehicle

import com.atsuishio.superbwarfare.data.ModColor
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public class SponsorInfo {
   @SerialName("Name")
   public final val name: String?

   @SerialName("Color")
   public final val color: ModColor = ModColor(8252025)

   public companion object {
      public fun serializer(): KSerializer<SponsorInfo> {
         return SponsorInfo.$serializer.INSTANCE as KSerializer<SponsorInfo>
      }
   }
}

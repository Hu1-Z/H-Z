package com.atsuishio.superbwarfare.resource.vehicle

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.resources.ResourceLocation

@Serializable
public class VehicleModelPojo {
   @SerialName("Model")
   public final var model: ResourceLocation?
      private set

   @SerialName("Texture")
   public final var texture: ResourceLocation?
      private set

   @SerialName("EmissiveTexture")
   public final var emissiveTexture: ResourceLocation?
      private set

   @SerialName("LODDistance")
   public final var distance: Int
      private set

   public fun isLOD(): Boolean {
      return this.distance > 0
   }

   public companion object {
      public fun serializer(): KSerializer<VehicleModelPojo> {
         return VehicleModelPojo.$serializer.INSTANCE as KSerializer<VehicleModelPojo>
      }
   }
}

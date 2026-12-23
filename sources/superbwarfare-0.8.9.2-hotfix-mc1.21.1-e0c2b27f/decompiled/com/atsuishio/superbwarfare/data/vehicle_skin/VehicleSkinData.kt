package com.atsuishio.superbwarfare.data.vehicle_skin

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class VehicleSkinData(skins: List<SkinInfo> = CollectionsKt.emptyList()) {
   @SerialName("Skins")
   public final val skins: List<SkinInfo>

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle_skin/VehicleSkinData##Lambda_1_179())
   );

   init {
      this.skins = skins
   }

   public operator fun component1(): List<SkinInfo> {
      return this.skins
   }

   public fun copy(skins: List<SkinInfo> = this.skins): VehicleSkinData {
      return VehicleSkinData(skins)
   }

   public override fun toString(): String {
      return "VehicleSkinData(skins=${this.skins})"
   }

   public override fun hashCode(): Int {
      return this.skins.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is VehicleSkinData && this.skins == (other as VehicleSkinData).skins
      }
   }

   fun VehicleSkinData() {
      this(null, 1, null)
   }

   public companion object {
      public fun serializer(): KSerializer<VehicleSkinData> {
         return VehicleSkinData.$serializer.INSTANCE as KSerializer<VehicleSkinData>
      }
   }
}

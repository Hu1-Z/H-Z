package com.atsuishio.superbwarfare.data.gun

import com.google.gson.annotations.SerializedName
import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class SeekType {
   @SerializedName("None")
   @SerialName("None")
   NONE,
   @SerializedName("HoldFire")
   @SerialName("HoldFire")
   HOLD_FIRE,
   @SerializedName("HoldZoom")
   @SerialName("HoldZoom")
   HOLD_ZOOM;

   @JvmStatic
   private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/SeekType##Lambda_0_126()
   );

   @JvmStatic
   fun getEntries(): EnumEntries<SeekType> {
      $ENTRIES
   }

   public companion object {
      public fun serializer(): KSerializer<SeekType> {
         return this.get$cachedSerializer()
      }
   }
}

package com.atsuishio.superbwarfare.data.gun

import com.google.gson.annotations.SerializedName
import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class ReloadType {
   @SerializedName("Magazine")
   @SerialName("Magazine")
   MAGAZINE,
   @SerializedName("Clip")
   @SerialName("Clip")
   CLIP,
   @SerializedName("Iterative")
   @SerialName("Iterative")
   ITERATIVE;

   @JvmStatic
   private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/ReloadType##Lambda_0_126()
   );

   @JvmStatic
   fun getEntries(): EnumEntries<ReloadType> {
      $ENTRIES
   }

   public companion object {
      public fun serializer(): KSerializer<ReloadType> {
         return this.get$cachedSerializer()
      }
   }
}

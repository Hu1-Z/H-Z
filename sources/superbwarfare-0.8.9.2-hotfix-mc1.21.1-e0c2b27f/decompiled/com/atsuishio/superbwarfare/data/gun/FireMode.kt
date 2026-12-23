package com.atsuishio.superbwarfare.data.gun

import com.google.gson.annotations.SerializedName
import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class FireMode(name: String) {
   @SerializedName("Semi")
   @SerialName("Semi")
   SEMI("Semi"),
   @SerializedName("Burst")
   @SerialName("Burst")
   BURST("Burst"),
   @SerializedName("Auto")
   @SerialName("Auto")
   AUTO("Auto");

   public final val typeName: String
   @JvmStatic
   private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/FireMode##Lambda_0_136()
   );

   init {
      this.typeName = name
   }

   public override fun toString(): String {
      return this.typeName
   }

   @JvmStatic
   fun getEntries(): EnumEntries<FireMode> {
      $ENTRIES
   }

   public companion object {
      public fun tryParse(value: String?): FireMode {
         for (enumConstant in FireMode.getEntries()) {
            if (enumConstant.toString() == value) {
               return enumConstant
            }
         }

         return FireMode.SEMI
      }

      public fun serializer(): KSerializer<FireMode> {
         return this.get$cachedSerializer()
      }
   }
}

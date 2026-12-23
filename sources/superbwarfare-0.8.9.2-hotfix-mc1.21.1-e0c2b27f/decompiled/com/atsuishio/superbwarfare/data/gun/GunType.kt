package com.atsuishio.superbwarfare.data.gun

import com.google.gson.annotations.SerializedName
import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class GunType {
   @SerializedName("Rifle")
   @SerialName("Rifle")
   RIFLE,
   @SerializedName("Shotgun")
   @SerialName("Shotgun")
   SHOTGUN,
   @SerializedName("Sniper")
   @SerialName("Sniper")
   SNIPER,
   @SerializedName("MachineGun")
   @SerialName("MachineGun")
   MACHINE_GUN,
   @SerializedName("Handgun")
   @SerialName("Handgun")
   HANDGUN,
   @SerializedName("Smg")
   @SerialName("Smg")
   SMG,
   @SerializedName("DirectLauncher")
   @SerialName("DirectLauncher")
   DIRECT_LAUNCHER,
   @SerializedName("CurvedLauncher")
   @SerialName("CurvedLauncher")
   CURVED_LAUNCHER,
   @SerializedName("Special")
   @SerialName("Special")
   SPECIAL;

   @JvmStatic
   private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/GunType##Lambda_0_162()
   );

   @JvmStatic
   fun getEntries(): EnumEntries<GunType> {
      $ENTRIES
   }

   public companion object {
      public fun serializer(): KSerializer<GunType> {
         return this.get$cachedSerializer()
      }
   }
}

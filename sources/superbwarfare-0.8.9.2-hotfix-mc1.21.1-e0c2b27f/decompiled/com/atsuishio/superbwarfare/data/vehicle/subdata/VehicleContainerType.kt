package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class VehicleContainerType(row: Int, col: Int, hasMenu: Boolean) {
   @SerialName("Empty")
   EMPTY(0, 0, false),
   @SerialName("One")
   ONE(1, 1, false),
   @SerialName("Mini")
   MINI(1, 9, true),
   @SerialName("Small")
   SMALL(3, 9, true),
   @SerialName("Medium")
   MEDIUM(6, 9, true),
   @SerialName("Large")
   LARGE(6, 13, true),
   @SerialName("Huge")
   HUGE(6, 17, true),
   @SerialName("Special")
   SPECIAL(3, 4, false);

   public final val row: Int
   public final val col: Int
   private final val hasMenu: Boolean
   @JvmStatic
   private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/subdata/VehicleContainerType##Lambda_0_174()
   );

   init {
      this.row = row
      this.col = col
      this.hasMenu = hasMenu
   }

   public fun hasMenu(): Boolean {
      return this.hasMenu
   }

   public final val size: Int
      public final get() {
         return this.row * this.col
      }


   @JvmStatic
   fun getEntries(): EnumEntries<VehicleContainerType> {
      $ENTRIES
   }

   public companion object {
      public fun serializer(): KSerializer<VehicleContainerType> {
         return this.get$cachedSerializer()
      }
   }
}

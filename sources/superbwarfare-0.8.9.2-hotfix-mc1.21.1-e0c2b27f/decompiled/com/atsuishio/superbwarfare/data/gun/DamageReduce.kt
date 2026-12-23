package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.data.gun.DamageReduce.ReduceType##Lambda_0_193
import com.google.gson.annotations.SerializedName
import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public class DamageReduce {
   @SerialName("Type")
   public final var type: com.atsuishio.superbwarfare.data.gun.DamageReduce.ReduceType?

   @SerialName("Rate")
   public final var rate: Double

   @SerialName("MinDistance")
   public final var minDistance: Double

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DamageReduce##Lambda_0_177()),
      null,
      null
   );

   @JvmOverloads
   public constructor(type: com.atsuishio.superbwarfare.data.gun.DamageReduce.ReduceType = DamageReduce.ReduceType.EMPTY)  {
      this.type = type
      this.rate = type.rate
      this.minDistance = type.minDistance
   }

   public constructor(rate: Double, minDistance: Double) : super() {
      this.rate = rate
      this.minDistance = minDistance
   }

   public fun getDamageRate(): Double {
      val var10000: Double
      if (this.type == null) {
         var10000 = this.rate
      } else {
         val var1: DamageReduce.ReduceType = this.type
         var10000 = var1.rate
      }

      return var10000
   }

   @JvmOverloads
   fun DamageReduce() {
      this(null, 1, null)
   }

   public companion object {
      public fun serializer(): KSerializer<DamageReduce> {
         return DamageReduce.$serializer.INSTANCE as KSerializer<DamageReduce>
      }
   }

   @Serializable
   public enum class ReduceType(typeName: String, rate: Double, minDistance: Double) {
      @SerializedName("Shotgun")
      @SerialName("Shotgun")
      SHOTGUN("Shotgun", 0.05, 15.0),
      @SerializedName("Sniper")
      @SerialName("Sniper")
      SNIPER("Sniper", 0.001, 150.0),
      @SerializedName("Heavy")
      @SerialName("Heavy")
      HEAVY("Heavy", 7.0E-4, 250.0),
      @SerializedName("Handgun")
      @SerialName("Handgun")
      HANDGUN("Handgun", 0.03, 40.0),
      @SerializedName("Rifle")
      @SerialName("Rifle")
      RIFLE("Rifle", 0.007, 100.0),
      @SerializedName("Smg")
      @SerialName("Smg")
      SMG("Smg", 0.02, 50.0),
      @SerializedName("Empty")
      @SerialName("Empty")
      EMPTY("Empty", 0.0, 0.0);

      public final val typeName: String
      public final val rate: Double
      public final val minDistance: Double
      @JvmStatic
      private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ReduceType##Lambda_0_193());

      init {
         this.typeName = typeName
         this.rate = rate
         this.minDistance = minDistance
      }

      public override fun toString(): String {
         return this.typeName
      }

      @JvmStatic
      fun getEntries(): EnumEntries<DamageReduce.ReduceType> {
         $ENTRIES
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.gun.DamageReduce.ReduceType> {
            return this.get$cachedSerializer()
         }
      }
   }
}

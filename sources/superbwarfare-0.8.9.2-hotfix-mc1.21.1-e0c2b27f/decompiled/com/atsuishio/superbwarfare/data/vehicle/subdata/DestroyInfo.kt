package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public class DestroyInfo {
   @SerialName("CrashPassengers")
   public final var crashPassengers: Boolean

   @SerialName("ExplodePassengers")
   public final var explodePassengers: Boolean = true

   @SerialName("ExplodeBlocks")
   public final var explodeBlocks: Boolean = true

   @SerialName("ExplosionDamage")
   public final var explosionDamage: Float

   @SerialName("ExplosionRadius")
   public final var explosionRadius: Float

   @SerialName("SympatheticDetonation")
   public final var sympatheticDetonation: Boolean

   @SerialName("SympatheticDetonationForce")
   public final var sympatheticDetonationForce: Float = 1.5F

   @SerialName("SympatheticDetonationChance")
   public final var sympatheticDetonationChance: Float = 0.5F

   @SerialName("NoWreck")
   public final var noWreck: Boolean

   public constructor(crashPassengers: Boolean, explodePassengers: Boolean, explodeBlocks: Boolean, explosionDamage: Float, explosionRadius: Float)  {
      this.crashPassengers = crashPassengers
      this.explodePassengers = explodePassengers
      this.explodeBlocks = explodeBlocks
      this.explosionDamage = explosionDamage
      this.explosionRadius = explosionRadius
   }


   public companion object {
      public fun serializer(): KSerializer<DestroyInfo> {
         return DestroyInfo.$serializer.INSTANCE as KSerializer<DestroyInfo>
      }
   }
}

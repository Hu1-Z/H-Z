package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.data.StringOrVec3
import java.util.ArrayList
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.world.phys.Vec3

@Serializable
public class ShootPos {
   @SerialName("Transform")
   public final var transform: String = "Default"

   @SerialName("Positions")
   public final var positions: ArrayList<Vec3> = CollectionsKt.arrayListOf(arrayOf(Vec3.ZERO))

   @SerialName("Directions")
   public final var directions: ArrayList<StringOrVec3> = CollectionsKt.arrayListOf(arrayOf(StringOrVec3("Default")))

   @SerialName("ShootPositionForHud")
   public final var shootPositionForHud: Vec3?

   @SerialName("ShootDirectionForHud")
   public final var shootDirectionForHud: StringOrVec3?

   @SerialName("BoundUpWithAmmoAmount")
   public final var boundUpWithAmmoAmount: Boolean

   @SerialName("ViewPosition")
   public final var viewPosition: Vec3?

   @SerialName("ViewDirection")
   public final var viewDirection: StringOrVec3?

   @SerialName("DefaultBarrelDirection")
   public final var defaultBarrelDirection: StringOrVec3?

   @SerialName("DefaultTransform")
   public final var defaultTransform: String = "Default"

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/ShootPos##Lambda_0_260()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/ShootPos##Lambda_1_260()),
      null,
      null,
      null,
      null,
      null,
      null,
      null
   );

   public companion object {
      public fun serializer(): KSerializer<ShootPos> {
         return ShootPos.$serializer.INSTANCE as KSerializer<ShootPos>
      }
   }
}

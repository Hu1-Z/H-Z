package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.OBB.Part
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond

@Serializable
public class OBBInfo {
   @SerialName("Size")
   public final var size: Vec3

   @SerialName("Position")
   public final var position: Vec3

   @SerialName("Transform")
   public final var transform: String?

   @SerialName("Rotation")
   public final var rotation: String

   @SerialName("CustomRotate")
   public final var customRotate: Vec3

   @SerialName("Part")
   public final var part: Part

   @Transient
   private final var obb: OBB?

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/subdata/OBBInfo##Lambda_0_249())
   );

   public fun getOBB(): OBB {
      if (this.obb == null) {
         val var10003: OBB.Companion = OBB.Companion
         val var10004: Vec3 = Vec3.ZERO
         this.obb = OBB(var10003.vec3ToVector3d(var10004), OBB.Companion.vec3ToVector3d(this.size), Quaterniond(), this.part)
      }

      val var10000: OBB = this.obb
      return var10000
   }

   public fun limit() {
      if (this.transform != null) {
         val var10000: java.lang.String = this.transform
         if (!StringsKt.isBlank(var10000)) {
            return
         }
      }

      this.transform = "Vehicle"
   }

   public companion object {
      public fun serializer(): KSerializer<OBBInfo> {
         return OBBInfo.$serializer.INSTANCE as KSerializer<OBBInfo>
      }
   }
}

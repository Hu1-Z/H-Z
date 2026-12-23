package com.atsuishio.superbwarfare.client.map.context

import java.util.UUID
import net.minecraft.nbt.CompoundTag

public data class MapMarker(id: UUID = UUID.randomUUID(), name: String, x: Int, y: Int, z: Int, colorIndex: Int) {
   public final val id: UUID

   public final var name: String
      internal set

   public final var x: Int
      internal set

   public final var y: Int
      internal set

   public final var z: Int
      internal set

   public final var colorIndex: Int
      internal set

   init {
      this.id = id
      this.name = name
      this.x = x
      this.y = y
      this.z = z
      this.colorIndex = colorIndex
   }

   public fun toNBT(): CompoundTag {
      val var1: CompoundTag = CompoundTag()
      var1.putString("id", java.lang.String.valueOf(var1.getId()))
      var1.putString("name", this.name)
      var1.putInt("x", this.x)
      var1.putInt("y", this.y)
      var1.putInt("z", this.z)
      var1.putInt("colorIndex", this.colorIndex)
      return var1
   }

   public operator fun component1(): UUID {
      return this.id
   }

   public operator fun component2(): String {
      return this.name
   }

   public operator fun component3(): Int {
      return this.x
   }

   public operator fun component4(): Int {
      return this.y
   }

   public operator fun component5(): Int {
      return this.z
   }

   public operator fun component6(): Int {
      return this.colorIndex
   }

   public fun copy(id: UUID = this.id, name: String = this.name, x: Int = this.x, y: Int = this.y, z: Int = this.z, colorIndex: Int = this.colorIndex): MapMarker {
      return MapMarker(id, name, x, y, z, colorIndex)
   }

   public override fun toString(): String {
      return "MapMarker(id=${this.id}, name=${this.name}, x=${this.x}, y=${this.y}, z=${this.z}, colorIndex=${this.colorIndex})"
   }

   public override fun hashCode(): Int {
      return (
               (((this.id.hashCode() * 31 + this.name.hashCode()) * 31 + Integer.hashCode(this.x)) * 31 + Integer.hashCode(this.y)) * 31
                  + Integer.hashCode(this.z)
            )
            * 31
         + Integer.hashCode(this.colorIndex)
      }

   public override operator fun equals(other: Any?): Boolean {
      label52@
      if (this === other) {
         return true
      } else {
         return other is MapMarker
            && this.id == (other as MapMarker).id
            && this.name == (other as MapMarker).name
            && this.x == (other as MapMarker).x
            && this.y == (other as MapMarker).y
            && this.z == (other as MapMarker).z
            && this.colorIndex == (other as MapMarker).colorIndex
         }
   }

   public companion object {
      public final val COLORS: IntArray

      public fun getColorRGB(colorIndex: Int): Int {
         return this.COLORS[RangesKt.coerceIn(colorIndex, 0, 15)]
      }

      public fun rgbToFloat3(rgb: Int): Triple<Float, Float, Float> {
         return Triple((float)(rgb shr 16 and 255) / 255.0F, (float)(rgb shr 8 and 255) / 255.0F, (float)(rgb and 255) / 255.0F)
      }

      public fun fromNBT(tag: CompoundTag): MapMarker? {
         val idStr: java.lang.String = tag.getString("id")
         if (idStr.length() == 0) {
            return null
         } else {
            var var3: MapMarker
            try {
               val var10002: UUID = UUID.fromString(idStr)
               val var10003: java.lang.String = tag.getString("name")
               var3 = MapMarker(var10002, var10003, tag.getInt("x"), tag.getInt("y"), tag.getInt("z"), tag.getInt("colorIndex"))
            } catch (var5: IllegalArgumentException) {
               var3 = null
            }

            return var3
         }
      }
   }
}

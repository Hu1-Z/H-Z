package com.atsuishio.superbwarfare.item.ammo

import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import kotlin.jvm.functions.Function1

@JvmRecord
public data class AmmoBoxInfo(type: String, isDrop: Boolean) : Record {
   public final val type: String
   public final val isDrop: Boolean

   init {
      this.type = type
      this.isDrop = isDrop
   }

   public operator fun component1(): String {
      return this.type
   }

   public operator fun component2(): Boolean {
      return this.isDrop
   }

   public fun copy(type: String = this.type, isDrop: Boolean = this.isDrop): AmmoBoxInfo {
      return AmmoBoxInfo(type, isDrop)
   }

   public override fun toString(): String {
      return "AmmoBoxInfo(type=${this.type}, isDrop=${this.isDrop})"
   }

   public override fun hashCode(): Int {
      return this.type.hashCode() * 31 + java.lang.Boolean.hashCode(this.isDrop)
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is AmmoBoxInfo && this.type == (other as AmmoBoxInfo).type && this.isDrop == (other as AmmoBoxInfo).isDrop
      }
   }

   @JvmStatic
   fun {
      val var10000: Codec = RecordCodecBuilder.create({ it: Instance ->
         it.group(Codec.STRING.fieldOf("type").forGetter({ p0: AmmoBoxInfo ->
            (`$tmp0` as Function1)(p0) as java.lang.String
         }) as App, Codec.BOOL.fieldOf("is_drop").forGetter({ p0: AmmoBoxInfo ->
            (`$tmp0` as Function1)(p0) as java.lang.Boolean
         }) as App).apply(it as Applicative, com/atsuishio/superbwarfare/item/ammo/AmmoBoxInfo##Lambda_3_165())
      })
      CODEC = var10000
   }

   public companion object {
      public final val CODEC: Codec<AmmoBoxInfo>
   }
}

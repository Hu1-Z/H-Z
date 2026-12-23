package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class WeaponZoomingMessage(zooming: Boolean) : ServerPacketPayload {
   public final val zooming: Boolean

   init {
      this.zooming = zooming
   }

   public override fun IPayloadContext.handler() {
      val stack: ItemStack = this.sender(`$this$handler`).getMainHandItem()
      if (stack.getItem() is GunItem) {
         val var10000: GunData.Companion = GunData.Companion
         GunData.Companion.from$default(var10000, stack, null, 2, null).zooming.set(this.zooming)
      }
   }

   public operator fun component1(): Boolean {
      return this.zooming
   }

   public fun copy(zooming: Boolean = this.zooming): WeaponZoomingMessage {
      return WeaponZoomingMessage(zooming)
   }

   public override fun toString(): String {
      return "WeaponZoomingMessage(zooming=${this.zooming})"
   }

   public override fun hashCode(): Int {
      return java.lang.Boolean.hashCode(this.zooming)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is WeaponZoomingMessage && this.zooming == (other as WeaponZoomingMessage).zooming
      }
   }

   public companion object {
      public fun serializer(): KSerializer<WeaponZoomingMessage> {
         return WeaponZoomingMessage.$serializer.INSTANCE as KSerializer<WeaponZoomingMessage>
      }
   }
}

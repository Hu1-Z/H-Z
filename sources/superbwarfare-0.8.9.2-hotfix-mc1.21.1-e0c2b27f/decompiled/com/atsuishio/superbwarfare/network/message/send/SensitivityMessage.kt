package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class SensitivityMessage(isAdd: Boolean) : ServerPacketPayload {
   public final val isAdd: Boolean

   init {
      this.isAdd = isAdd
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = player.getMainHandItem()
      if (stack.getItem() is GunItem) {
         val var10000: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
         if (this.isAdd) {
            data.sensitivity.set(Math.min(10, data.sensitivity.get() + 1))
         } else {
            data.sensitivity.set(Math.max(-10, data.sensitivity.get() - 1))
         }

         data.save()
         player.displayClientMessage(Component.translatable("tips.superbwarfare.sensitivity", arrayOf(data.sensitivity.get())) as Component, true)
      }
   }

   public operator fun component1(): Boolean {
      return this.isAdd
   }

   public fun copy(isAdd: Boolean = this.isAdd): SensitivityMessage {
      return SensitivityMessage(isAdd)
   }

   public override fun toString(): String {
      return "SensitivityMessage(isAdd=${this.isAdd})"
   }

   public override fun hashCode(): Int {
      return java.lang.Boolean.hashCode(this.isAdd)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is SensitivityMessage && this.isAdd == (other as SensitivityMessage).isAdd
      }
   }

   public companion object {
      public fun serializer(): KSerializer<SensitivityMessage> {
         return SensitivityMessage.$serializer.INSTANCE as KSerializer<SensitivityMessage>
      }
   }
}

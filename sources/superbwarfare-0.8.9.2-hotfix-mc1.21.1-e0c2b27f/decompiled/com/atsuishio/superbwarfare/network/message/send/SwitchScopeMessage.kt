package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class SwitchScopeMessage(scroll: Double) : ServerPacketPayload {
   public final val scroll: Double

   init {
      this.scroll = scroll
   }

   public override fun IPayloadContext.handler() {
      val stack: ItemStack = this.sender(`$this$handler`).getMainHandItem()
      if (stack.getItem() is GunItem) {
         val var10000: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
         val tag: CompoundTag = data.tag()
         tag.putBoolean("ScopeAlt", !tag.getBoolean("ScopeAlt"))
         data.save()
      }
   }

   public operator fun component1(): Double {
      return this.scroll
   }

   public fun copy(scroll: Double = this.scroll): SwitchScopeMessage {
      return SwitchScopeMessage(scroll)
   }

   public override fun toString(): String {
      return "SwitchScopeMessage(scroll=${this.scroll})"
   }

   public override fun hashCode(): Int {
      return java.lang.Double.hashCode(this.scroll)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is SwitchScopeMessage && java.lang.Double.compare(this.scroll, (other as SwitchScopeMessage).scroll) == 0
      }
   }

   public companion object {
      public fun serializer(): KSerializer<SwitchScopeMessage> {
         return SwitchScopeMessage.$serializer.INSTANCE as KSerializer<SwitchScopeMessage>
      }
   }
}

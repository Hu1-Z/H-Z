package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class RadarChangeModeMessage(mode: Byte) : ServerPacketPayload {
   public final val mode: Byte

   init {
      this.mode = mode
   }

   public override fun IPayloadContext.handler() {
      if (1 <= this.mode && this.mode < 5) {
         val var5: ServerPlayer = this.sender(`$this$handler`)
         val var4: AbstractContainerMenu = var5.containerMenu
         val var10000: FuMO25Menu = var5.containerMenu as? FuMO25Menu
         if ((var5.containerMenu as? FuMO25Menu) != null) {
            if (var5.containerMenu.stillValid(var5 as Player)) {
               var10000.funcType = (long)this.mode
            }
         }
      }
   }

   public operator fun component1(): Byte {
      return this.mode
   }

   public fun copy(mode: Byte = this.mode): RadarChangeModeMessage {
      return RadarChangeModeMessage(mode)
   }

   public override fun toString(): String {
      return "RadarChangeModeMessage(mode=${this.mode})"
   }

   public override fun hashCode(): Int {
      return java.lang.Byte.hashCode(this.mode)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is RadarChangeModeMessage && this.mode == (other as RadarChangeModeMessage).mode
      }
   }

   public companion object {
      public fun serializer(): KSerializer<RadarChangeModeMessage> {
         return RadarChangeModeMessage.$serializer.INSTANCE as KSerializer<RadarChangeModeMessage>
      }
   }
}

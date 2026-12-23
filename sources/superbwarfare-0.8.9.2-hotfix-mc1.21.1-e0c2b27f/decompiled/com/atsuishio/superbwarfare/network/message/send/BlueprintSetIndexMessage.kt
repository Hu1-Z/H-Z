package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.inventory.menu.BlueprintResearchTableMenu
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class BlueprintSetIndexMessage(index: Int) : ServerPacketPayload {
   public final val index: Int

   init {
      this.index = index
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var4: AbstractContainerMenu = player.containerMenu
      val var10000: BlueprintResearchTableMenu = player.containerMenu as? BlueprintResearchTableMenu
      if ((player.containerMenu as? BlueprintResearchTableMenu) != null) {
         if (var10000.stillValid(player as Player)) {
            var10000.setLastSelectedIndex(this.index)
         }
      }
   }

   public operator fun component1(): Int {
      return this.index
   }

   public fun copy(index: Int = this.index): BlueprintSetIndexMessage {
      return BlueprintSetIndexMessage(index)
   }

   public override fun toString(): String {
      return "BlueprintSetIndexMessage(index=${this.index})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.index)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is BlueprintSetIndexMessage && this.index == (other as BlueprintSetIndexMessage).index
      }
   }

   public companion object {
      public fun serializer(): KSerializer<BlueprintSetIndexMessage> {
         return BlueprintSetIndexMessage.$serializer.INSTANCE as KSerializer<BlueprintSetIndexMessage>
      }
   }
}

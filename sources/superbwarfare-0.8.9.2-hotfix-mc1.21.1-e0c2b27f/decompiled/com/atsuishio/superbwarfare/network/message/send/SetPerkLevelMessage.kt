package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.inventory.menu.ReforgingTableMenu
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.perk.Perk
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class SetPerkLevelMessage(msgType: Int, add: Boolean) : ServerPacketPayload {
   public final val msgType: Int
   public final val add: Boolean

   init {
      this.msgType = msgType
      this.add = add
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var4: AbstractContainerMenu = player.containerMenu
      val var10000: ReforgingTableMenu = player.containerMenu as? ReforgingTableMenu
      if ((player.containerMenu as? ReforgingTableMenu) != null) {
         if (var10000.stillValid(player as Player)) {
            var10000.setPerkLevel(Perk.Type.getEntries().get(this.msgType) as Perk.Type, this.add, player.getAbilities().instabuild)
         }
      }
   }

   public operator fun component1(): Int {
      return this.msgType
   }

   public operator fun component2(): Boolean {
      return this.add
   }

   public fun copy(msgType: Int = this.msgType, add: Boolean = this.add): SetPerkLevelMessage {
      return SetPerkLevelMessage(msgType, add)
   }

   public override fun toString(): String {
      return "SetPerkLevelMessage(msgType=${this.msgType}, add=${this.add})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.msgType) * 31 + java.lang.Boolean.hashCode(this.add)
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is SetPerkLevelMessage && this.msgType == (other as SetPerkLevelMessage).msgType && this.add == (other as SetPerkLevelMessage).add
      }
   }

   public companion object {
      public fun serializer(): KSerializer<SetPerkLevelMessage> {
         return SetPerkLevelMessage.$serializer.INSTANCE as KSerializer<SetPerkLevelMessage>
      }
   }
}

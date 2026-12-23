package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.screens.FuMO25ScreenHelper
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.BlockPos
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class RadarMenuOpenMessage(pos: BlockPos) : ClientPacketPayload {
   public final var pos: BlockPos
      internal set

   init {
      this.pos = pos
   }

   public override fun IPayloadContext.handler() {
      FuMO25ScreenHelper.resetEntities()
      pos = this.pos
   }

   public operator fun component1(): BlockPos {
      return this.pos
   }

   public fun copy(pos: BlockPos = this.pos): RadarMenuOpenMessage {
      return RadarMenuOpenMessage(pos)
   }

   public override fun toString(): String {
      return "RadarMenuOpenMessage(pos=${this.pos})"
   }

   public override fun hashCode(): Int {
      return this.pos.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is RadarMenuOpenMessage && this.pos == (other as RadarMenuOpenMessage).pos
      }
   }

   public companion object {
      public fun serializer(): KSerializer<RadarMenuOpenMessage> {
         return RadarMenuOpenMessage.$serializer.INSTANCE as KSerializer<RadarMenuOpenMessage>
      }
   }
}

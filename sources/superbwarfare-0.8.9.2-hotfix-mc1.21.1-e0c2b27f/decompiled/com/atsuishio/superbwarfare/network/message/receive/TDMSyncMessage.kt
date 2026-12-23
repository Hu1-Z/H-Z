package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.jetbrains.annotations.NotNull

@Serializable
public data class TDMSyncMessage(data: Set<String>) : ClientPacketPayload {
   @JvmField
   @NotNull
   public final val data: Set<String>

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/TDMSyncMessage##Lambda_2_198())
   );

   init {
      this.data = data
   }

   public override fun IPayloadContext.handler() {
      `$this$handler`.enqueueWork({ 
         ClientEventHandler.tdmSavedData = TDMSavedData(`this$0`.data)
      })
   }

   public operator fun component1(): Set<String> {
      return this.data
   }

   public fun copy(data: Set<String> = this.data): TDMSyncMessage {
      return TDMSyncMessage(data)
   }

   public override fun toString(): String {
      return "TDMSyncMessage(data=${this.data})"
   }

   public override fun hashCode(): Int {
      return this.data.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is TDMSyncMessage && this.data == (other as TDMSyncMessage).data
      }
   }

   public companion object {
      public fun serializer(): KSerializer<TDMSyncMessage> {
         return TDMSyncMessage.$serializer.INSTANCE as KSerializer<TDMSyncMessage>
      }
   }
}

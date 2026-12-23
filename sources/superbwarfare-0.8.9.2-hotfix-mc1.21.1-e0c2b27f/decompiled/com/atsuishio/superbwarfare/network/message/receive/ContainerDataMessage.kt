package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.inventory.menu.EnergyMenu
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.inventory.AbstractContainerMenu
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nContainerDataMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ContainerDataMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/ContainerDataMessage\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,50:1\n1869#2,2:51\n*S KotlinDebug\n*F\n+ 1 ContainerDataMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/ContainerDataMessage\n*L\n28#1:51,2\n*E\n"])
public data class ContainerDataMessage(containerId: Int, data: List<com.atsuishio.superbwarfare.network.message.receive.ContainerDataMessage.Pair>)
   : ClientPacketPayload {
   public final val containerId: Int
   public final val data: List<com.atsuishio.superbwarfare.network.message.receive.ContainerDataMessage.Pair>
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/ContainerDataMessage##Lambda_1_241())
   );

   init {
      this.containerId = containerId
      this.data = data
   }

   public override fun IPayloadContext.handler() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val localPlayer: LocalPlayer = var10000
         if (var10000.containerMenu.containerId == this.containerId) {
            for (`element$iv` in this.data) {
               val p: ContainerDataMessage.Pair = `element$iv` as ContainerDataMessage.Pair
               val var9: AbstractContainerMenu = localPlayer.containerMenu
               (var9 as EnergyMenu).setData(p.id, (int)p.data)
            }
         }
      }
   }

   public operator fun component1(): Int {
      return this.containerId
   }

   public operator fun component2(): List<com.atsuishio.superbwarfare.network.message.receive.ContainerDataMessage.Pair> {
      return this.data
   }

   public fun copy(containerId: Int = this.containerId, data: List<com.atsuishio.superbwarfare.network.message.receive.ContainerDataMessage.Pair> = this.data): ContainerDataMessage {
      return ContainerDataMessage(containerId, data)
   }

   public override fun toString(): String {
      return "ContainerDataMessage(containerId=${this.containerId}, data=${this.data})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.containerId) * 31 + this.data.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is ContainerDataMessage
            && this.containerId == (other as ContainerDataMessage).containerId
            && this.data == (other as ContainerDataMessage).data
         }
   }

   public companion object {
      public fun serializer(): KSerializer<ContainerDataMessage> {
         return ContainerDataMessage.$serializer.INSTANCE as KSerializer<ContainerDataMessage>
      }
   }

   public class Pair(id: Int, data: Long) {
      public final val id: Int
      public final val data: Long

      init {
         this.id = id
         this.data = data
      }
   }
}

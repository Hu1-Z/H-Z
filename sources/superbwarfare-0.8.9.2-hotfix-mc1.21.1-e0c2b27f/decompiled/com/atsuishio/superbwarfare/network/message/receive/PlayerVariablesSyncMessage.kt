package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.init.ModAttachments
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nPlayerVariablesSyncMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PlayerVariablesSyncMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/PlayerVariablesSyncMessage\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,35:1\n37#2,2:36\n*S KotlinDebug\n*F\n+ 1 PlayerVariablesSyncMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/PlayerVariablesSyncMessage\n*L\n25#1:36,2\n*E\n"])
public data class PlayerVariablesSyncMessage(target: Int, data: Map<Byte, Int>) : ClientPacketPayload {
   public final val target: Int
   public final val data: Map<Byte, Int>
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/PlayerVariablesSyncMessage##Lambda_1_289())
   );

   init {
      this.target = target
      this.data = data
   }

   public override fun IPayloadContext.handler() {
      val var10000: ClientLevel = clientLevel
      if (var10000 != null) {
         val var12: Entity = var10000.getEntity(this.target)
         if (var12 != null) {
            val variables: PlayerVariable = var12.getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable

            for (var5 in this.data.entrySet()) {
               val type: Byte = (var5.getKey() as java.lang.Number).byteValue()
               val value: Int = (var5.getValue() as java.lang.Number).intValue()
               if (type == -1) {
                  variables.activeThermalImaging = value == 1
               } else {
                  val types: Array<Ammo> = (PlayerVariablesSyncMessage.EntriesMappings.entries$0 as java.util.Collection).toArray(arrayOfNulls(0))
                  if (type < types.length) {
                     types[type].set(variables, value)
                  }
               }
            }

            var12.setData(ModAttachments.PLAYER_VARIABLE, variables)
            return
         }
      }
   }

   public operator fun component1(): Int {
      return this.target
   }

   public operator fun component2(): Map<Byte, Int> {
      return this.data
   }

   public fun copy(target: Int = this.target, data: Map<Byte, Int> = this.data): PlayerVariablesSyncMessage {
      return PlayerVariablesSyncMessage(target, data)
   }

   public override fun toString(): String {
      return "PlayerVariablesSyncMessage(target=${this.target}, data=${this.data})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.target) * 31 + this.data.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is PlayerVariablesSyncMessage
            && this.target == (other as PlayerVariablesSyncMessage).target
            && this.data == (other as PlayerVariablesSyncMessage).data
         }
   }

   public companion object {
      public fun serializer(): KSerializer<PlayerVariablesSyncMessage> {
         return PlayerVariablesSyncMessage.$serializer.INSTANCE as KSerializer<PlayerVariablesSyncMessage>
      }
   }
}

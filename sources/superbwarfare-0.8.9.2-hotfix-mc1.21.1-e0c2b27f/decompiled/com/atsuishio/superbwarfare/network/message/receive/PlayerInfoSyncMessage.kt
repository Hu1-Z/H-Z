package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class PlayerInfoSyncMessage(dim: ResourceLocation,
      list: List<com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage.SyncedPlayerInfo>
   )
   : ClientPacketPayload {
   public final val dim: ResourceLocation
   public final val list: List<com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage.SyncedPlayerInfo>
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/PlayerInfoSyncMessage##Lambda_1_188())
   );

   init {
      this.dim = dim
      this.list = list
   }

   public override fun IPayloadContext.handler() {
      ClientSyncedEntityHandler.syncPlayerInfo(this.dim, this.list)
   }

   public operator fun component1(): ResourceLocation {
      return this.dim
   }

   public operator fun component2(): List<com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage.SyncedPlayerInfo> {
      return this.list
   }

   public fun copy(
      dim: ResourceLocation = this.dim,
      list: List<com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage.SyncedPlayerInfo> = this.list
   ): PlayerInfoSyncMessage {
      return PlayerInfoSyncMessage(dim, list)
   }

   public override fun toString(): String {
      return "PlayerInfoSyncMessage(dim=${this.dim}, list=${this.list})"
   }

   public override fun hashCode(): Int {
      return this.dim.hashCode() * 31 + this.list.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is PlayerInfoSyncMessage && this.dim == (other as PlayerInfoSyncMessage).dim && this.list == (other as PlayerInfoSyncMessage).list
      }
   }

   public companion object {
      public fun serializer(): KSerializer<PlayerInfoSyncMessage> {
         return PlayerInfoSyncMessage.$serializer.INSTANCE as KSerializer<PlayerInfoSyncMessage>
      }
   }

   @Serializable
   public data class SyncedPlayerInfo(uuid: UUID,
      pos: Vec3,
      name: String,
      onVehicle: Boolean,
      isDriver: Boolean,
      relation: String = "friendly",
      entityId: Int = -1
   ) {
      public final val uuid: UUID
      public final val pos: Vec3
      public final val name: String
      public final val onVehicle: Boolean
      public final val isDriver: Boolean
      public final val relation: String
      public final val entityId: Int

      init {
         this.uuid = uuid
         this.pos = pos
         this.name = name
         this.onVehicle = onVehicle
         this.isDriver = isDriver
         this.relation = relation
         this.entityId = entityId
      }

      public operator fun component1(): UUID {
         return this.uuid
      }

      public operator fun component2(): Vec3 {
         return this.pos
      }

      public operator fun component3(): String {
         return this.name
      }

      public operator fun component4(): Boolean {
         return this.onVehicle
      }

      public operator fun component5(): Boolean {
         return this.isDriver
      }

      public operator fun component6(): String {
         return this.relation
      }

      public operator fun component7(): Int {
         return this.entityId
      }

      public fun copy(
         uuid: UUID = this.uuid,
         pos: Vec3 = this.pos,
         name: String = this.name,
         onVehicle: Boolean = this.onVehicle,
         isDriver: Boolean = this.isDriver,
         relation: String = this.relation,
         entityId: Int = this.entityId
      ): com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage.SyncedPlayerInfo {
         return PlayerInfoSyncMessage.SyncedPlayerInfo(uuid, pos, name, onVehicle, isDriver, relation, entityId)
      }

      public override fun toString(): String {
         return "SyncedPlayerInfo(uuid=${this.uuid}, pos=${this.pos}, name=${this.name}, onVehicle=${this.onVehicle}, isDriver=${this.isDriver}, relation=${this.relation}, entityId=${this.entityId})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (((this.uuid.hashCode() * 31 + this.pos.hashCode()) * 31 + this.name.hashCode()) * 31 + java.lang.Boolean.hashCode(this.onVehicle))
                                 * 31
                              + java.lang.Boolean.hashCode(this.isDriver)
                        )
                        * 31
                     + this.relation.hashCode()
               )
               * 31
            + Integer.hashCode(this.entityId)
         }

      public override operator fun equals(other: Any?): Boolean {
         label58@
         if (this === other) {
            return true
         } else {
            return other is PlayerInfoSyncMessage.SyncedPlayerInfo
               && this.uuid == (other as PlayerInfoSyncMessage.SyncedPlayerInfo).uuid
               && this.pos == (other as PlayerInfoSyncMessage.SyncedPlayerInfo).pos
               && this.name == (other as PlayerInfoSyncMessage.SyncedPlayerInfo).name
               && this.onVehicle == (other as PlayerInfoSyncMessage.SyncedPlayerInfo).onVehicle
               && this.isDriver == (other as PlayerInfoSyncMessage.SyncedPlayerInfo).isDriver
               && this.relation == (other as PlayerInfoSyncMessage.SyncedPlayerInfo).relation
               && this.entityId == (other as PlayerInfoSyncMessage.SyncedPlayerInfo).entityId
            }
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage.SyncedPlayerInfo> {
            return PlayerInfoSyncMessage.SyncedPlayerInfo.$serializer.INSTANCE as KSerializer<PlayerInfoSyncMessage.SyncedPlayerInfo>
         }
      }
   }
}

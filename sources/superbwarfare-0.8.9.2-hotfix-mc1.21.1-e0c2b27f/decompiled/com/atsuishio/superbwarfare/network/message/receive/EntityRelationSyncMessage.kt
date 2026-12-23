package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class EntityRelationSyncMessage(dim: ResourceLocation,
      friendlyIds: List<Int> = CollectionsKt.emptyList(),
      hostileIds: List<Int> = CollectionsKt.emptyList(),
      neutralIds: List<Int> = CollectionsKt.emptyList()
   )
   : ClientPacketPayload {
   public final val dim: ResourceLocation
   public final val friendlyIds: List<Int>
   public final val hostileIds: List<Int>
   public final val neutralIds: List<Int>
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/EntityRelationSyncMessage##Lambda_1_217()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/EntityRelationSyncMessage##Lambda_2_217()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/EntityRelationSyncMessage##Lambda_3_217())
   );

   init {
      this.dim = dim
      this.friendlyIds = friendlyIds
      this.hostileIds = hostileIds
      this.neutralIds = neutralIds
   }

   public override fun IPayloadContext.handler() {
      ClientSyncedEntityHandler.syncEntityRelations(this.dim, this.friendlyIds, this.hostileIds, this.neutralIds)
   }

   public operator fun component1(): ResourceLocation {
      return this.dim
   }

   public operator fun component2(): List<Int> {
      return this.friendlyIds
   }

   public operator fun component3(): List<Int> {
      return this.hostileIds
   }

   public operator fun component4(): List<Int> {
      return this.neutralIds
   }

   public fun copy(
      dim: ResourceLocation = this.dim,
      friendlyIds: List<Int> = this.friendlyIds,
      hostileIds: List<Int> = this.hostileIds,
      neutralIds: List<Int> = this.neutralIds
   ): EntityRelationSyncMessage {
      return EntityRelationSyncMessage(dim, friendlyIds, hostileIds, neutralIds)
   }

   public override fun toString(): String {
      return "EntityRelationSyncMessage(dim=${this.dim}, friendlyIds=${this.friendlyIds}, hostileIds=${this.hostileIds}, neutralIds=${this.neutralIds})"
   }

   public override fun hashCode(): Int {
      return ((this.dim.hashCode() * 31 + this.friendlyIds.hashCode()) * 31 + this.hostileIds.hashCode()) * 31 + this.neutralIds.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is EntityRelationSyncMessage
            && this.dim == (other as EntityRelationSyncMessage).dim
            && this.friendlyIds == (other as EntityRelationSyncMessage).friendlyIds
            && this.hostileIds == (other as EntityRelationSyncMessage).hostileIds
            && this.neutralIds == (other as EntityRelationSyncMessage).neutralIds
         }
   }

   public companion object {
      public fun serializer(): KSerializer<EntityRelationSyncMessage> {
         return EntityRelationSyncMessage.$serializer.INSTANCE as KSerializer<EntityRelationSyncMessage>
      }
   }
}

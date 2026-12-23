package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class BeyondVisualEntitySyncMessage(dim: ResourceLocation,
      list: List<com.atsuishio.superbwarfare.network.message.receive.BeyondVisualEntitySyncMessage.SyncedEntity>
   )
   : ClientPacketPayload {
   public final val dim: ResourceLocation
   public final val list: List<com.atsuishio.superbwarfare.network.message.receive.BeyondVisualEntitySyncMessage.SyncedEntity>
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/BeyondVisualEntitySyncMessage##Lambda_1_188())
   );

   init {
      this.dim = dim
      this.list = list
   }

   public override fun IPayloadContext.handler() {
      ClientSyncedEntityHandler.syncWorldRender(this.dim, this.list)
   }

   public operator fun component1(): ResourceLocation {
      return this.dim
   }

   public operator fun component2(): List<com.atsuishio.superbwarfare.network.message.receive.BeyondVisualEntitySyncMessage.SyncedEntity> {
      return this.list
   }

   public fun copy(
      dim: ResourceLocation = this.dim,
      list: List<com.atsuishio.superbwarfare.network.message.receive.BeyondVisualEntitySyncMessage.SyncedEntity> = this.list
   ): BeyondVisualEntitySyncMessage {
      return BeyondVisualEntitySyncMessage(dim, list)
   }

   public override fun toString(): String {
      return "BeyondVisualEntitySyncMessage(dim=${this.dim}, list=${this.list})"
   }

   public override fun hashCode(): Int {
      return this.dim.hashCode() * 31 + this.list.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is BeyondVisualEntitySyncMessage
            && this.dim == (other as BeyondVisualEntitySyncMessage).dim
            && this.list == (other as BeyondVisualEntitySyncMessage).list
         }
   }

   public companion object {
      public fun serializer(): KSerializer<BeyondVisualEntitySyncMessage> {
         return BeyondVisualEntitySyncMessage.$serializer.INSTANCE as KSerializer<BeyondVisualEntitySyncMessage>
      }
   }

   @Serializable
   public data class SyncedEntity(id: Int,
      type: ResourceLocation,
      pos: Vec3,
      targetPos: Vec3?,
      tag: Tag,
      yRot: Float = 0.0F,
      xRot: Float = 0.0F,
      heightAboveGround: Double = -1.0,
      removed: Boolean = false
   ) {
      public final val id: Int
      public final val type: ResourceLocation
      public final val pos: Vec3
      public final val targetPos: Vec3?
      public final val tag: Tag
      public final val yRot: Float
      public final val xRot: Float
      public final val heightAboveGround: Double
      public final val removed: Boolean

      init {
         this.id = id
         this.type = type
         this.pos = pos
         this.targetPos = targetPos
         this.tag = tag
         this.yRot = yRot
         this.xRot = xRot
         this.heightAboveGround = heightAboveGround
         this.removed = removed
      }

      public operator fun component1(): Int {
         return this.id
      }

      public operator fun component2(): ResourceLocation {
         return this.type
      }

      public operator fun component3(): Vec3 {
         return this.pos
      }

      public operator fun component4(): Vec3? {
         return this.targetPos
      }

      public operator fun component5(): Tag {
         return this.tag
      }

      public operator fun component6(): Float {
         return this.yRot
      }

      public operator fun component7(): Float {
         return this.xRot
      }

      public operator fun component8(): Double {
         return this.heightAboveGround
      }

      public operator fun component9(): Boolean {
         return this.removed
      }

      public fun copy(
         id: Int = this.id,
         type: ResourceLocation = this.type,
         pos: Vec3 = this.pos,
         targetPos: Vec3? = this.targetPos,
         tag: Tag = this.tag,
         yRot: Float = this.yRot,
         xRot: Float = this.xRot,
         heightAboveGround: Double = this.heightAboveGround,
         removed: Boolean = this.removed
      ): com.atsuishio.superbwarfare.network.message.receive.BeyondVisualEntitySyncMessage.SyncedEntity {
         return BeyondVisualEntitySyncMessage.SyncedEntity(id, type, pos, targetPos, tag, yRot, xRot, heightAboveGround, removed)
      }

      public override fun toString(): String {
         return "SyncedEntity(id=${this.id}, type=${this.type}, pos=${this.pos}, targetPos=${this.targetPos}, tag=${this.tag}, yRot=${this.yRot}, xRot=${this.xRot}, heightAboveGround=${this.heightAboveGround}, removed=${this.removed})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      ((Integer.hashCode(this.id) * 31 + this.type.hashCode()) * 31 + this.pos.hashCode()) * 31
                                                         + (if (this.targetPos == null) 0 else this.targetPos.hashCode())
                                                   )
                                                   * 31
                                                + this.tag.hashCode()
                                          )
                                          * 31
                                       + java.lang.Float.hashCode(this.yRot)
                                 )
                                 * 31
                              + java.lang.Float.hashCode(this.xRot)
                        )
                        * 31
                     + java.lang.Double.hashCode(this.heightAboveGround)
               )
               * 31
            + java.lang.Boolean.hashCode(this.removed)
         }

      public override operator fun equals(other: Any?): Boolean {
         label70@
         if (this === other) {
            return true
         } else {
            return other is BeyondVisualEntitySyncMessage.SyncedEntity
               && this.id == (other as BeyondVisualEntitySyncMessage.SyncedEntity).id
               && this.type == (other as BeyondVisualEntitySyncMessage.SyncedEntity).type
               && this.pos == (other as BeyondVisualEntitySyncMessage.SyncedEntity).pos
               && this.targetPos == (other as BeyondVisualEntitySyncMessage.SyncedEntity).targetPos
               && this.tag == (other as BeyondVisualEntitySyncMessage.SyncedEntity).tag
               && java.lang.Float.compare(this.yRot, (other as BeyondVisualEntitySyncMessage.SyncedEntity).yRot) == 0
               && java.lang.Float.compare(this.xRot, (other as BeyondVisualEntitySyncMessage.SyncedEntity).xRot) == 0
               && java.lang.Double.compare(this.heightAboveGround, (other as BeyondVisualEntitySyncMessage.SyncedEntity).heightAboveGround) == 0
               && this.removed == (other as BeyondVisualEntitySyncMessage.SyncedEntity).removed
            }
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.network.message.receive.BeyondVisualEntitySyncMessage.SyncedEntity> {
            return BeyondVisualEntitySyncMessage.SyncedEntity.$serializer.INSTANCE as KSerializer<BeyondVisualEntitySyncMessage.SyncedEntity>
         }
      }
   }
}

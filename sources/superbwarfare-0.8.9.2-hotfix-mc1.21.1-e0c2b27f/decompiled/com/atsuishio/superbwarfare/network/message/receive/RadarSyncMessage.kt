package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class RadarSyncMessage(dim: ResourceLocation, radars: List<com.atsuishio.superbwarfare.network.message.receive.RadarSyncMessage.SyncedRadar>)
   : ClientPacketPayload {
   public final val dim: ResourceLocation
   public final val radars: List<com.atsuishio.superbwarfare.network.message.receive.RadarSyncMessage.SyncedRadar>
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/RadarSyncMessage##Lambda_1_188())
   );

   init {
      this.dim = dim
      this.radars = radars
   }

   public override fun IPayloadContext.handler() {
      ClientSyncedEntityHandler.syncRadars(this.dim, this.radars)
   }

   public operator fun component1(): ResourceLocation {
      return this.dim
   }

   public operator fun component2(): List<com.atsuishio.superbwarfare.network.message.receive.RadarSyncMessage.SyncedRadar> {
      return this.radars
   }

   public fun copy(
      dim: ResourceLocation = this.dim,
      radars: List<com.atsuishio.superbwarfare.network.message.receive.RadarSyncMessage.SyncedRadar> = this.radars
   ): RadarSyncMessage {
      return RadarSyncMessage(dim, radars)
   }

   public override fun toString(): String {
      return "RadarSyncMessage(dim=${this.dim}, radars=${this.radars})"
   }

   public override fun hashCode(): Int {
      return this.dim.hashCode() * 31 + this.radars.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is RadarSyncMessage && this.dim == (other as RadarSyncMessage).dim && this.radars == (other as RadarSyncMessage).radars
      }
   }

   public companion object {
      public fun serializer(): KSerializer<RadarSyncMessage> {
         return RadarSyncMessage.$serializer.INSTANCE as KSerializer<RadarSyncMessage>
      }
   }

   @Serializable
   public data class SyncedRadar(pos: Vec3,
      radius: Double,
      sweepAngle: Double,
      yRot: Double,
      ownerName: String,
      showIcon: Boolean = true,
      sourceId: String = ""
   ) {
      public final val pos: Vec3
      public final val radius: Double
      public final val sweepAngle: Double
      public final val yRot: Double
      public final val ownerName: String
      public final val showIcon: Boolean
      public final val sourceId: String

      init {
         this.pos = pos
         this.radius = radius
         this.sweepAngle = sweepAngle
         this.yRot = yRot
         this.ownerName = ownerName
         this.showIcon = showIcon
         this.sourceId = sourceId
      }

      public operator fun component1(): Vec3 {
         return this.pos
      }

      public operator fun component2(): Double {
         return this.radius
      }

      public operator fun component3(): Double {
         return this.sweepAngle
      }

      public operator fun component4(): Double {
         return this.yRot
      }

      public operator fun component5(): String {
         return this.ownerName
      }

      public operator fun component6(): Boolean {
         return this.showIcon
      }

      public operator fun component7(): String {
         return this.sourceId
      }

      public fun copy(
         pos: Vec3 = this.pos,
         radius: Double = this.radius,
         sweepAngle: Double = this.sweepAngle,
         yRot: Double = this.yRot,
         ownerName: String = this.ownerName,
         showIcon: Boolean = this.showIcon,
         sourceId: String = this.sourceId
      ): com.atsuishio.superbwarfare.network.message.receive.RadarSyncMessage.SyncedRadar {
         return RadarSyncMessage.SyncedRadar(pos, radius, sweepAngle, yRot, ownerName, showIcon, sourceId)
      }

      public override fun toString(): String {
         return "SyncedRadar(pos=${this.pos}, radius=${this.radius}, sweepAngle=${this.sweepAngle}, yRot=${this.yRot}, ownerName=${this.ownerName}, showIcon=${this.showIcon}, sourceId=${this.sourceId})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    ((this.pos.hashCode() * 31 + java.lang.Double.hashCode(this.radius)) * 31 + java.lang.Double.hashCode(this.sweepAngle))
                                          * 31
                                       + java.lang.Double.hashCode(this.yRot)
                                 )
                                 * 31
                              + this.ownerName.hashCode()
                        )
                        * 31
                     + java.lang.Boolean.hashCode(this.showIcon)
               )
               * 31
            + this.sourceId.hashCode()
         }

      public override operator fun equals(other: Any?): Boolean {
         label58@
         if (this === other) {
            return true
         } else {
            return other is RadarSyncMessage.SyncedRadar
               && this.pos == (other as RadarSyncMessage.SyncedRadar).pos
               && java.lang.Double.compare(this.radius, (other as RadarSyncMessage.SyncedRadar).radius) == 0
               && java.lang.Double.compare(this.sweepAngle, (other as RadarSyncMessage.SyncedRadar).sweepAngle) == 0
               && java.lang.Double.compare(this.yRot, (other as RadarSyncMessage.SyncedRadar).yRot) == 0
               && this.ownerName == (other as RadarSyncMessage.SyncedRadar).ownerName
               && this.showIcon == (other as RadarSyncMessage.SyncedRadar).showIcon
               && this.sourceId == (other as RadarSyncMessage.SyncedRadar).sourceId
            }
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.network.message.receive.RadarSyncMessage.SyncedRadar> {
            return RadarSyncMessage.SyncedRadar.$serializer.INSTANCE as KSerializer<RadarSyncMessage.SyncedRadar>
         }
      }
   }
}

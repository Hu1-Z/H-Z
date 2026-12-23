package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.item.weapon.BeastItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class EntityAreaClearMessage(minX: Double, minY: Double, minZ: Double, maxX: Double, maxY: Double, maxZ: Double) : ServerPacketPayload {
   public final val minX: Double
   public final val minY: Double
   public final val minZ: Double
   public final val maxX: Double
   public final val maxY: Double
   public final val maxZ: Double

   init {
      this.minX = minX
      this.minY = minY
      this.minZ = minZ
      this.maxX = maxX
      this.maxY = maxY
      this.maxZ = maxZ
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      if (player.hasPermissions(2)) {
         player.server
            .execute(
               { 
                  for (target in `$player`.level()
                     .getEntities(null, AABB(`this$0`.minX, `this$0`.minY, `this$0`.minZ, `this$0`.maxX, `this$0`.maxY, `this$0`.maxZ))) {
                     if (!(target == `$player`)) {
                        val var10000: BeastItem.Companion = BeastItem.Companion
                        val var10001: Entity = `$player` as Entity
                        var10000.beastKill(var10001, target)
                     }
                  }
               }
            )
         }
   }

   public operator fun component1(): Double {
      return this.minX
   }

   public operator fun component2(): Double {
      return this.minY
   }

   public operator fun component3(): Double {
      return this.minZ
   }

   public operator fun component4(): Double {
      return this.maxX
   }

   public operator fun component5(): Double {
      return this.maxY
   }

   public operator fun component6(): Double {
      return this.maxZ
   }

   public fun copy(
      minX: Double = this.minX,
      minY: Double = this.minY,
      minZ: Double = this.minZ,
      maxX: Double = this.maxX,
      maxY: Double = this.maxY,
      maxZ: Double = this.maxZ
   ): EntityAreaClearMessage {
      return EntityAreaClearMessage(minX, minY, minZ, maxX, maxY, maxZ)
   }

   public override fun toString(): String {
      return "EntityAreaClearMessage(minX=${this.minX}, minY=${this.minY}, minZ=${this.minZ}, maxX=${this.maxX}, maxY=${this.maxY}, maxZ=${this.maxZ})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        ((java.lang.Double.hashCode(this.minX) * 31 + java.lang.Double.hashCode(this.minY)) * 31 + java.lang.Double.hashCode(this.minZ)) * 31
                           + java.lang.Double.hashCode(this.maxX)
                     )
                     * 31
                  + java.lang.Double.hashCode(this.maxY)
            )
            * 31
         + java.lang.Double.hashCode(this.maxZ)
      }

   public override operator fun equals(other: Any?): Boolean {
      label52@
      if (this === other) {
         return true
      } else {
         return other is EntityAreaClearMessage
            && java.lang.Double.compare(this.minX, (other as EntityAreaClearMessage).minX) == 0
            && java.lang.Double.compare(this.minY, (other as EntityAreaClearMessage).minY) == 0
            && java.lang.Double.compare(this.minZ, (other as EntityAreaClearMessage).minZ) == 0
            && java.lang.Double.compare(this.maxX, (other as EntityAreaClearMessage).maxX) == 0
            && java.lang.Double.compare(this.maxY, (other as EntityAreaClearMessage).maxY) == 0
            && java.lang.Double.compare(this.maxZ, (other as EntityAreaClearMessage).maxZ) == 0
         }
   }

   public companion object {
      public fun serializer(): KSerializer<EntityAreaClearMessage> {
         return EntityAreaClearMessage.$serializer.INSTANCE as KSerializer<EntityAreaClearMessage>
      }
   }
}

package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.joml.Vector3f

@Serializable
public data class ShootMessage(spread: Double, zoom: Boolean, uuid: UUID?, targetPos: Vector3f?) : ServerPacketPayload {
   public final val spread: Double
   public final val zoom: Boolean
   public final val uuid: UUID?
   public final val targetPos: Vector3f?

   init {
      this.spread = spread
      this.zoom = zoom
      this.uuid = uuid
      this.targetPos = targetPos
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = player.getMainHandItem()
      if (stack.getItem() is GunItem) {
         if (this.targetPos == null) {
            val var10000: GunData.Companion = GunData.Companion
            GunData.Companion.from$default(var10000, stack, null, 2, null).shoot(player as Entity, this.spread, this.zoom, this.uuid)
         } else {
            val var4: GunData.Companion = GunData.Companion
            GunData.Companion.from$default(var4, stack, null, 2, null)
               .shoot(player as Entity, this.spread, this.zoom, this.uuid, VectorToolKt.toVec3(this.targetPos))
            }
      }
   }

   public operator fun component1(): Double {
      return this.spread
   }

   public operator fun component2(): Boolean {
      return this.zoom
   }

   public operator fun component3(): UUID? {
      return this.uuid
   }

   public operator fun component4(): Vector3f? {
      return this.targetPos
   }

   public fun copy(spread: Double = this.spread, zoom: Boolean = this.zoom, uuid: UUID? = this.uuid, targetPos: Vector3f? = this.targetPos): ShootMessage {
      return ShootMessage(spread, zoom, uuid, targetPos)
   }

   public override fun toString(): String {
      return "ShootMessage(spread=${this.spread}, zoom=${this.zoom}, uuid=${this.uuid}, targetPos=${this.targetPos})"
   }

   public override fun hashCode(): Int {
      return ((java.lang.Double.hashCode(this.spread) * 31 + java.lang.Boolean.hashCode(this.zoom)) * 31 + (if (this.uuid == null) 0 else this.uuid.hashCode()))
            * 31
         + (if (this.targetPos == null) 0 else this.targetPos.hashCode())
      }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is ShootMessage
            && java.lang.Double.compare(this.spread, (other as ShootMessage).spread) == 0
            && this.zoom == (other as ShootMessage).zoom
            && this.uuid == (other as ShootMessage).uuid
            && this.targetPos == (other as ShootMessage).targetPos
         }
   }

   public companion object {
      public fun serializer(): KSerializer<ShootMessage> {
         return ShootMessage.$serializer.INSTANCE as KSerializer<ShootMessage>
      }
   }
}

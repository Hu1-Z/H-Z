package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class ClientMotionSyncMessage(id: Int, x: Float, y: Float, z: Float) : ClientPacketPayload {
   public final val id: Int
   public final val x: Float
   public final val y: Float
   public final val z: Float

   init {
      this.id = id
      this.x = x
      this.y = y
      this.z = z
   }

   public constructor(id: Int, motion: Vec3) : this(id, (float)motion.x, (float)motion.y, (float)motion.z)
   public constructor(entity: Entity)  {
      val var10001: Int = entity.getId()
      val var10002: Vec3 = entity.getDeltaMovement()
      this(var10001, var10002)
   }

   public override fun IPayloadContext.handler() {
      val var10000: ClientLevel = clientLevel
      if (var10000 != null) {
         val var3: Entity = var10000.getEntity(this.id)
         if (var3 != null) {
            var3.lerpMotion((double)this.x, (double)this.y, (double)this.z)
            return
         }
      }
   }

   public operator fun component1(): Int {
      return this.id
   }

   public operator fun component2(): Float {
      return this.x
   }

   public operator fun component3(): Float {
      return this.y
   }

   public operator fun component4(): Float {
      return this.z
   }

   public fun copy(id: Int = this.id, x: Float = this.x, y: Float = this.y, z: Float = this.z): ClientMotionSyncMessage {
      return ClientMotionSyncMessage(id, x, y, z)
   }

   public override fun toString(): String {
      return "ClientMotionSyncMessage(id=${this.id}, x=${this.x}, y=${this.y}, z=${this.z})"
   }

   public override fun hashCode(): Int {
      return ((Integer.hashCode(this.id) * 31 + java.lang.Float.hashCode(this.x)) * 31 + java.lang.Float.hashCode(this.y)) * 31
         + java.lang.Float.hashCode(this.z)
      }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is ClientMotionSyncMessage
            && this.id == (other as ClientMotionSyncMessage).id
            && java.lang.Float.compare(this.x, (other as ClientMotionSyncMessage).x) == 0
            && java.lang.Float.compare(this.y, (other as ClientMotionSyncMessage).y) == 0
            && java.lang.Float.compare(this.z, (other as ClientMotionSyncMessage).z) == 0
         }
   }

   public companion object {
      public fun serializer(): KSerializer<ClientMotionSyncMessage> {
         return ClientMotionSyncMessage.$serializer.INSTANCE as KSerializer<ClientMotionSyncMessage>
      }
   }
}

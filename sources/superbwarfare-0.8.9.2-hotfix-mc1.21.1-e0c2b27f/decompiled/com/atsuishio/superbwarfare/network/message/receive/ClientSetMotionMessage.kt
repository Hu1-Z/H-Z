package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.tools.VectorToolKt
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.player.LocalPlayer
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.joml.Vector3f

@Serializable
public data class ClientSetMotionMessage(motion: Vector3f, position: Vector3f) : ClientPacketPayload {
   public final val motion: Vector3f
   public final val position: Vector3f

   init {
      this.motion = motion
      this.position = position
   }

   public override fun IPayloadContext.handler() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         var10000.setPos(VectorToolKt.toVec3(this.position))
         var10000.setDeltaMovement(VectorToolKt.toVec3(this.motion))
      }
   }

   public operator fun component1(): Vector3f {
      return this.motion
   }

   public operator fun component2(): Vector3f {
      return this.position
   }

   public fun copy(motion: Vector3f = this.motion, position: Vector3f = this.position): ClientSetMotionMessage {
      return ClientSetMotionMessage(motion, position)
   }

   public override fun toString(): String {
      return "ClientSetMotionMessage(motion=${this.motion}, position=${this.position})"
   }

   public override fun hashCode(): Int {
      return this.motion.hashCode() * 31 + this.position.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is ClientSetMotionMessage
            && this.motion == (other as ClientSetMotionMessage).motion
            && this.position == (other as ClientSetMotionMessage).position
         }
   }

   public companion object {
      public fun serializer(): KSerializer<ClientSetMotionMessage> {
         return ClientSetMotionMessage.$serializer.INSTANCE as KSerializer<ClientSetMotionMessage>
      }
   }
}

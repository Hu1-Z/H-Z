package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.CameraType
import net.minecraft.client.player.LocalPlayer
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nSoundClientMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SoundClientMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/SoundClientMessage\n+ 2 MinecraftUtil.kt\ncom/atsuishio/superbwarfare/tools/MinecraftUtil\n*L\n1#1,40:1\n136#2,6:41\n*S KotlinDebug\n*F\n+ 1 SoundClientMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/SoundClientMessage\n*L\n35#1:41,6\n*E\n"])
public data class SoundClientMessage(location: ResourceLocation, x: Double, y: Double, z: Double, radius: Float, pitch: Float, sender: UUID)
   : ClientPacketPayload {
   public final val location: ResourceLocation
   public final val x: Double
   public final val y: Double
   public final val z: Double
   public final val radius: Float
   public final val pitch: Float
   public final val sender: UUID

   init {
      this.location = location
      this.x = x
      this.y = y
      this.z = z
      this.radius = radius
      this.pitch = pitch
      this.sender = sender
   }

   public override fun IPayloadContext.handler() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         if (!(var10000.getUUID() == this.sender) || options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
            val sound: SoundEvent = SoundEvent.createVariableRangeEvent(this.location)
            val `delay$iv`: Int = (int)(var10000.position().distanceTo(Vec3(this.x, this.y, this.z)) / 17)
            if (`delay$iv` > 0) {
               Mod.Companion.queueClientWork(`delay$iv`, SoundClientMessage$handler$$inlined$queueClientWorkIfDelayed$1(var10000, this, sound))
            } else {
               var10000.level().playSound(var10000 as Player, this.x, this.y, this.z, sound, SoundSource.BLOCKS, this.radius, this.pitch)
            }
         }
      }
   }

   public operator fun component1(): ResourceLocation {
      return this.location
   }

   public operator fun component2(): Double {
      return this.x
   }

   public operator fun component3(): Double {
      return this.y
   }

   public operator fun component4(): Double {
      return this.z
   }

   public operator fun component5(): Float {
      return this.radius
   }

   public operator fun component6(): Float {
      return this.pitch
   }

   public operator fun component7(): UUID {
      return this.sender
   }

   public fun copy(
      location: ResourceLocation = this.location,
      x: Double = this.x,
      y: Double = this.y,
      z: Double = this.z,
      radius: Float = this.radius,
      pitch: Float = this.pitch,
      sender: UUID = this.sender
   ): SoundClientMessage {
      return SoundClientMessage(location, x, y, z, radius, pitch, sender)
   }

   public override fun toString(): String {
      return "SoundClientMessage(location=${this.location}, x=${this.x}, y=${this.y}, z=${this.z}, radius=${this.radius}, pitch=${this.pitch}, sender=${this.sender})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 ((this.location.hashCode() * 31 + java.lang.Double.hashCode(this.x)) * 31 + java.lang.Double.hashCode(this.y)) * 31
                                    + java.lang.Double.hashCode(this.z)
                              )
                              * 31
                           + java.lang.Float.hashCode(this.radius)
                     )
                     * 31
                  + java.lang.Float.hashCode(this.pitch)
            )
            * 31
         + this.sender.hashCode()
      }

   public override operator fun equals(other: Any?): Boolean {
      label58@
      if (this === other) {
         return true
      } else {
         return other is SoundClientMessage
            && this.location == (other as SoundClientMessage).location
            && java.lang.Double.compare(this.x, (other as SoundClientMessage).x) == 0
            && java.lang.Double.compare(this.y, (other as SoundClientMessage).y) == 0
            && java.lang.Double.compare(this.z, (other as SoundClientMessage).z) == 0
            && java.lang.Float.compare(this.radius, (other as SoundClientMessage).radius) == 0
            && java.lang.Float.compare(this.pitch, (other as SoundClientMessage).pitch) == 0
            && this.sender == (other as SoundClientMessage).sender
         }
   }

   public companion object {
      public fun serializer(): KSerializer<SoundClientMessage> {
         return SoundClientMessage.$serializer.INSTANCE as KSerializer<SoundClientMessage>
      }
   }
}

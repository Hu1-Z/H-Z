package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.player.LocalPlayer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.LevelEntityGetter
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nShakeClientMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ShakeClientMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/ShakeClientMessage\n+ 2 MinecraftUtil.kt\ncom/atsuishio/superbwarfare/tools/MinecraftUtil\n*L\n1#1,88:1\n136#2,6:89\n*S KotlinDebug\n*F\n+ 1 ShakeClientMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/ShakeClientMessage\n*L\n41#1:89,6\n*E\n"])
public data class ShakeClientMessage(time: Double, radius: Double, amplitude: Double, x: Double, y: Double, z: Double) : ClientPacketPayload {
   public final var time: Double
      internal set

   public final var radius: Double
      internal set

   public final var amplitude: Double
      internal set

   public final var x: Double
      internal set

   public final var y: Double
      internal set

   public final var z: Double
      internal set

   private final val shakeStrength: Float
      private final get() {
         return (this.shakeStrength$delegate.getValue() as java.lang.Number).floatValue()
      }


   init {
      this.time = time
      this.radius = radius
      this.amplitude = amplitude
      this.x = x
      this.y = y
      this.z = z
      this.shakeStrength$delegate = LazyKt.lazy({ 
         (DisplayConfig.EXPLOSION_SCREEN_SHAKE.get() as java.lang.Number).intValue() / 100.0F
      })
   }

   public override fun IPayloadContext.handler() {
      val player: LocalPlayer = localPlayer
      if (!MinecraftUtil.isNullOrSpector(player as Player)) {
         if (!(this.shakeStrength <= 0.0F)) {
            val `delay$iv`: Int = (int)(player.position().distanceTo(Vec3(this.x, this.y, this.z)) / 17)
            if (`delay$iv` > 0) {
               Mod.Companion.queueClientWork(`delay$iv`, ShakeClientMessage$handler$$inlined$queueClientWorkIfDelayed$1(this))
            } else {
               ClientEventHandler.shakeTime = this.time
               ClientEventHandler.shakeRadius = this.radius
               ClientEventHandler.shakeAmplitude = this.amplitude * (float) (Math.PI / 180.0) * access$getShakeStrength(this)
               ClientEventHandler.shakePos[0] = this.x * access$getShakeStrength(this)
               ClientEventHandler.shakePos[1] = this.y * access$getShakeStrength(this)
               ClientEventHandler.shakePos[2] = this.z * access$getShakeStrength(this)
               ClientEventHandler.shakeType = 2 * (Math.random() - 0.5)
            }
         }
      }
   }

   public operator fun component1(): Double {
      return this.time
   }

   public operator fun component2(): Double {
      return this.radius
   }

   public operator fun component3(): Double {
      return this.amplitude
   }

   public operator fun component4(): Double {
      return this.x
   }

   public operator fun component5(): Double {
      return this.y
   }

   public operator fun component6(): Double {
      return this.z
   }

   public fun copy(
      time: Double = this.time,
      radius: Double = this.radius,
      amplitude: Double = this.amplitude,
      x: Double = this.x,
      y: Double = this.y,
      z: Double = this.z
   ): ShakeClientMessage {
      return ShakeClientMessage(time, radius, amplitude, x, y, z)
   }

   public override fun toString(): String {
      return "ShakeClientMessage(time=${this.time}, radius=${this.radius}, amplitude=${this.amplitude}, x=${this.x}, y=${this.y}, z=${this.z})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        ((java.lang.Double.hashCode(this.time) * 31 + java.lang.Double.hashCode(this.radius)) * 31 + java.lang.Double.hashCode(this.amplitude))
                              * 31
                           + java.lang.Double.hashCode(this.x)
                     )
                     * 31
                  + java.lang.Double.hashCode(this.y)
            )
            * 31
         + java.lang.Double.hashCode(this.z)
      }

   public override operator fun equals(other: Any?): Boolean {
      label52@
      if (this === other) {
         return true
      } else {
         return other is ShakeClientMessage
            && java.lang.Double.compare(this.time, (other as ShakeClientMessage).time) == 0
            && java.lang.Double.compare(this.radius, (other as ShakeClientMessage).radius) == 0
            && java.lang.Double.compare(this.amplitude, (other as ShakeClientMessage).amplitude) == 0
            && java.lang.Double.compare(this.x, (other as ShakeClientMessage).x) == 0
            && java.lang.Double.compare(this.y, (other as ShakeClientMessage).y) == 0
            && java.lang.Double.compare(this.z, (other as ShakeClientMessage).z) == 0
         }
   }

   @SourceDebugExtension(["SMAP\nShakeClientMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ShakeClientMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/ShakeClientMessage$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,88:1\n1869#2,2:89\n*S KotlinDebug\n*F\n+ 1 ShakeClientMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/ShakeClientMessage$Companion\n*L\n69#1:89,2\n*E\n"])
   public companion object {
      public fun sendToNearbyPlayers(level: Level, x: Double, y: Double, z: Double, sendRadius: Double, time: Double, amplitude: Double) {
         val center: Vec3 = Vec3(x, y, z)
         val entitiesInRange: java.util.List = ArrayList()
         val var10000: LevelEntityGetter = EntityFindUtil.getEntities(level)
         if (var10000 != null) {
            var10000.get(AABB(center, center).inflate(sendRadius), { it: Entity ->
               if (it is ServerPlayer) {
                  `$entitiesInRange`.add(it)
               }
            })
         }

         for (`element$iv` in entitiesInRange) {
            MinecraftUtil.sendPacket((`element$iv` as ServerPlayer) as Player, ShakeClientMessage(time, sendRadius, amplitude, x, y, z))
         }
      }

      public fun sendToNearbyPlayers(source: Entity, sendRadius: Double, time: Double, amplitude: Double) {
         if (!(sendRadius <= 0.0) && !(time <= 0.0) && !(amplitude <= 0.0)) {
            val var10001: Level = source.level()
            this.sendToNearbyPlayers(var10001, source.getX(), source.getY(), source.getZ(), sendRadius, time, amplitude)
         }
      }

      public fun serializer(): KSerializer<ShakeClientMessage> {
         return ShakeClientMessage.$serializer.INSTANCE as KSerializer<ShakeClientMessage>
      }
   }
}

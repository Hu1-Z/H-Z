package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.lighting.ProjectileLightHelper
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType
import java.util.concurrent.ThreadLocalRandom
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.player.LocalPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class ExplosionParticleMessage(type: ParticleType, x: Double, y: Double, z: Double) : ClientPacketPayload {
   public final val type: ParticleType
   public final val x: Double
   public final val y: Double
   public final val z: Double
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/receive/ExplosionParticleMessage##Lambda_1_276()),
      null,
      null,
      null
   );

   init {
      this.type = type
      this.x = x
      this.y = y
      this.z = z
   }

   public override fun IPayloadContext.handler() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val level: Level = var10000.level()
val pos: Vec3 = Vec3(this.x, this.y, this.z)
val random: ThreadLocalRandom = ThreadLocalRandom.current()
var var8: Float
         when (ExplosionParticleMessage.WhenMappings.$EnumSwitchMapping$0[this.type.ordinal()]) {
            1 -> var8 = 2.5F
            2 -> var8 = 4.0F
            3 -> var8 = 6.0F
            4 -> var8 = 8.0F
            5 -> var8 = 12.0F
            6 -> var8 = 16.0F
            7 -> var8 = 24.0F
            else -> throw NoWhenBranchMatchedException()
         }

         val randomizedRadius: Float = RangesKt.coerceAtLeast(var8 * (0.75F + random.nextFloat() * 0.5F), 1.5F)
         ProjectileLightHelper.emitExplosionFlashDirect(level, pos, randomizedRadius)
         ParticleTool.spawnExplosionParticlesClient(this.type, level, pos)
      }
   }

   public operator fun component1(): ParticleType {
      return this.type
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

   public fun copy(type: ParticleType = this.type, x: Double = this.x, y: Double = this.y, z: Double = this.z): ExplosionParticleMessage {
      return ExplosionParticleMessage(type, x, y, z)
   }

   public override fun toString(): String {
      return "ExplosionParticleMessage(type=${this.type}, x=${this.x}, y=${this.y}, z=${this.z})"
   }

   public override fun hashCode(): Int {
      return ((this.type.hashCode() * 31 + java.lang.Double.hashCode(this.x)) * 31 + java.lang.Double.hashCode(this.y)) * 31
         + java.lang.Double.hashCode(this.z)
      }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is ExplosionParticleMessage
            && this.type === (other as ExplosionParticleMessage).type
            && java.lang.Double.compare(this.x, (other as ExplosionParticleMessage).x) == 0
            && java.lang.Double.compare(this.y, (other as ExplosionParticleMessage).y) == 0
            && java.lang.Double.compare(this.z, (other as ExplosionParticleMessage).z) == 0
         }
   }

   public companion object {
      public fun sendToNearbyPlayers(level: ServerLevel, type: ParticleType, pos: Vec3) {
         for (player in level.players()) {
            if (player.position().distanceToSqr(pos) < 1.6777216E7) {
               MinecraftUtil.sendPacket(player as Player, ExplosionParticleMessage(type, pos.x, pos.y, pos.z))
            }
         }
      }

      public fun serializer(): KSerializer<ExplosionParticleMessage> {
         return ExplosionParticleMessage.$serializer.INSTANCE as KSerializer<ExplosionParticleMessage>
      }
   }
}

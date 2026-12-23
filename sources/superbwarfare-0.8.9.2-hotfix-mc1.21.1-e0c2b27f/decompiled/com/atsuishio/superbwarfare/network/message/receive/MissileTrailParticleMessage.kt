package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.particle.CustomFlareOption
import com.atsuishio.superbwarfare.config.server.SyncConfig
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.player.LocalPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class MissileTrailParticleMessage(xo: Double, yo: Double, zo: Double, bbHeight: Double, motionX: Double, motionY: Double, motionZ: Double)
   : ClientPacketPayload {
   public final val xo: Double
   public final val yo: Double
   public final val zo: Double
   public final val bbHeight: Double
   public final val motionX: Double
   public final val motionY: Double
   public final val motionZ: Double

   init {
      this.xo = xo
      this.yo = yo
      this.zo = zo
      this.bbHeight = bbHeight
      this.motionX = motionX
      this.motionY = motionY
      this.motionZ = motionZ
   }

   public override fun IPayloadContext.handler() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val level: Level = var10000.level()
         val deltaMovement: Vec3 = Vec3(this.motionX, this.motionY, this.motionZ)
         val l: Double = deltaMovement.length()
         val startPos: Vec3 = Vec3(this.xo, this.yo + this.bbHeight / 2, this.zo)

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var i: Double = 0.0
         while (true) {
            if (i < l) break
            val pos: Vec3 = startPos.add(deltaMovement.normalize().scale(-i))
            val random: Float = 2 * (level.random.nextFloat() - 0.5F)
            level.addParticle(
               CustomFlareOption(0.5F, 0.43F, 0.36F, 160, 0.93F, (int)((float)10 + (float)8 * random), 0.03F, 0.0F, 128, null),
               true,
               pos.x + (double)random * 0.25,
               pos.y + (double)random * 0.25,
               pos.z + (double)random * 0.25,
               0.0,
               0.0,
               0.0
            )

            i += 2.0
         }
      }
   }

   public operator fun component1(): Double {
      return this.xo
   }

   public operator fun component2(): Double {
      return this.yo
   }

   public operator fun component3(): Double {
      return this.zo
   }

   public operator fun component4(): Double {
      return this.bbHeight
   }

   public operator fun component5(): Double {
      return this.motionX
   }

   public operator fun component6(): Double {
      return this.motionY
   }

   public operator fun component7(): Double {
      return this.motionZ
   }

   public fun copy(
      xo: Double = this.xo,
      yo: Double = this.yo,
      zo: Double = this.zo,
      bbHeight: Double = this.bbHeight,
      motionX: Double = this.motionX,
      motionY: Double = this.motionY,
      motionZ: Double = this.motionZ
   ): MissileTrailParticleMessage {
      return MissileTrailParticleMessage(xo, yo, zo, bbHeight, motionX, motionY, motionZ)
   }

   public override fun toString(): String {
      return "MissileTrailParticleMessage(xo=${this.xo}, yo=${this.yo}, zo=${this.zo}, bbHeight=${this.bbHeight}, motionX=${this.motionX}, motionY=${this.motionY}, motionZ=${this.motionZ})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 ((java.lang.Double.hashCode(this.xo) * 31 + java.lang.Double.hashCode(this.yo)) * 31 + java.lang.Double.hashCode(this.zo))
                                       * 31
                                    + java.lang.Double.hashCode(this.bbHeight)
                              )
                              * 31
                           + java.lang.Double.hashCode(this.motionX)
                     )
                     * 31
                  + java.lang.Double.hashCode(this.motionY)
            )
            * 31
         + java.lang.Double.hashCode(this.motionZ)
      }

   public override operator fun equals(other: Any?): Boolean {
      label58@
      if (this === other) {
         return true
      } else {
         return other is MissileTrailParticleMessage
            && java.lang.Double.compare(this.xo, (other as MissileTrailParticleMessage).xo) == 0
            && java.lang.Double.compare(this.yo, (other as MissileTrailParticleMessage).yo) == 0
            && java.lang.Double.compare(this.zo, (other as MissileTrailParticleMessage).zo) == 0
            && java.lang.Double.compare(this.bbHeight, (other as MissileTrailParticleMessage).bbHeight) == 0
            && java.lang.Double.compare(this.motionX, (other as MissileTrailParticleMessage).motionX) == 0
            && java.lang.Double.compare(this.motionY, (other as MissileTrailParticleMessage).motionY) == 0
            && java.lang.Double.compare(this.motionZ, (other as MissileTrailParticleMessage).motionZ) == 0
         }
   }

   public companion object {
      public fun sendToNearbyPlayers(
         level: ServerLevel,
         xo: Double,
         yo: Double,
         zo: Double,
         bbHeight: Double,
         motionX: Double,
         motionY: Double,
         motionZ: Double
      ) {
         for (player in level.players()) {
            var var19: Int
            try {
               var19 = SyncConfig.MAX_RENDER_DISTANCE.get() as Int
            } catch (var21: Exception) {
               var19 = 2048
            }

            val var10000: Double = player.position().distanceToSqr(Vec3(xo, yo, zo))
            val var10001: Int = var19
            if (var10000 < var10001 * var19) {
               MinecraftUtil.sendPacket(player as Player, MissileTrailParticleMessage(xo, yo, zo, bbHeight, motionX, motionY, motionZ))
            }
         }
      }

      public fun serializer(): KSerializer<MissileTrailParticleMessage> {
         return MissileTrailParticleMessage.$serializer.INSTANCE as KSerializer<MissileTrailParticleMessage>
      }
   }
}

package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.network.message.receive.ClientSetMotionMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.joml.Vector3f

@Serializable
public data class PlayerStopRidingMessage(ejection: Boolean) : ServerPacketPayload {
   public final val ejection: Boolean

   init {
      this.ejection = ejection
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val pos: Entity = player.getVehicle()
      val var10000: VehicleEntity = pos as? VehicleEntity
      if ((pos as? VehicleEntity) != null) {
         if (this.ejection) {
            val vec: Vec3 = var10000.getEjectionMovement(player as LivingEntity, var10000.getTagSeatIndex(player as Entity))
            val var9: Vec3 = var10000.getEjectionPosition(player as LivingEntity, var10000.getTagSeatIndex(player as Entity))
            val level: Level = player.level()
            level.playSound(
               null, player.getX(), player.getY(), player.getZ(), ModSounds.MEDIUM_ROCKET_FIRE.get() as SoundEvent, SoundSource.PLAYERS, 4.0F, 1.0F
            )
            if (level is ServerLevel) {
               repeat(7) { p ->
                  val pPos: Vec3 = player.position().add(vec.scale((double)p * 0.5))
                  val var10: ServerLevel = level as ServerLevel
                  var var10001: SimpleParticleType = ParticleTypes.CLOUD
                  ParticleTool.sendParticle(var10, var10001 as ParticleOptions, pPos.x, pPos.y, pPos.z, 10, 0.5, 0.5, 0.5, 0.05, true)
                  val var11: ServerLevel = level as ServerLevel
                  var10001 = ParticleTypes.FLAME
                  ParticleTool.sendParticle(var11, var10001 as ParticleOptions, pPos.x, pPos.y, pPos.z, 20, 0.5, 0.5, 0.5, 0.05, true)
                  val var12: ServerLevel = level as ServerLevel
                  var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE
                  ParticleTool.sendParticle(var12, var10001 as ParticleOptions, pPos.x, pPos.y, pPos.z, 15, 0.5, 0.5, 0.5, 0.05, true)
               }
            }

            Mod.Companion.queueServerWork(1, { 
               val var10000: Player = `$player` as Player
               val var10003: Vector3f = `$vec`.toVector3f()
               val var10004: Vector3f = `$pos`.toVector3f()
               MinecraftUtil.sendPacket(var10000, ClientSetMotionMessage(var10003, var10004))
            })
         }

         player.stopRiding()
         player.setJumping(false)
         player.addEffect(MobEffectInstance(ModMobEffects.STRIKE_PROTECTION, 10, 0, false, false), player as Entity)
      }
   }

   public operator fun component1(): Boolean {
      return this.ejection
   }

   public fun copy(ejection: Boolean = this.ejection): PlayerStopRidingMessage {
      return PlayerStopRidingMessage(ejection)
   }

   public override fun toString(): String {
      return "PlayerStopRidingMessage(ejection=${this.ejection})"
   }

   public override fun hashCode(): Int {
      return java.lang.Boolean.hashCode(this.ejection)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is PlayerStopRidingMessage && this.ejection == (other as PlayerStopRidingMessage).ejection
      }
   }

   public companion object {
      public fun serializer(): KSerializer<PlayerStopRidingMessage> {
         return PlayerStopRidingMessage.$serializer.INSTANCE as KSerializer<PlayerStopRidingMessage>
      }
   }
}

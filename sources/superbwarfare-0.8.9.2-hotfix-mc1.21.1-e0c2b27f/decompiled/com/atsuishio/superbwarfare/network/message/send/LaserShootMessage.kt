package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.RegistryAccess
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class LaserShootMessage(damage: Double, uuid: UUID, headshot: Boolean) : ServerPacketPayload {
   public final val damage: Double
   public final val uuid: UUID
   public final val headshot: Boolean

   init {
      this.damage = damage
      this.uuid = uuid
      this.headshot = headshot
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val level: Level = player.level()
      val var10000: Entity = EntityFindUtil.findEntity(level, this.uuid.toString())
      if (var10000 != null) {
         if (this.headshot) {
            val var10001: RegistryAccess = level.registryAccess()
            DamageHandlerKt.forceHurt(
               var10000, ModDamageTypes.causeLaserHeadshotDamage(var10001, player as Entity, player as Entity), (float)((double)2 * this.damage)
            )
            player.level().playSound(null, player.blockPosition(), ModSounds.HEADSHOT.get() as SoundEvent, SoundSource.VOICE, 0.1F, 1.0F)
            MinecraftUtil.sendPacketTo(player as Player, ClientIndicatorMessage(1, 5))
         } else {
            val var5: RegistryAccess = level.registryAccess()
            DamageHandlerKt.forceHurt(var10000, ModDamageTypes.causeLaserDamage(var5, player as Entity, player as Entity), (float)this.damage)
            player.level().playSound(null, player.blockPosition(), ModSounds.INDICATION.get() as SoundEvent, SoundSource.VOICE, 0.1F, 1.0F)
            MinecraftUtil.sendPacketTo(player as Player, ClientIndicatorMessage(0, 5))
         }

         var10000.invulnerableTime = 0
      }
   }

   public operator fun component1(): Double {
      return this.damage
   }

   public operator fun component2(): UUID {
      return this.uuid
   }

   public operator fun component3(): Boolean {
      return this.headshot
   }

   public fun copy(damage: Double = this.damage, uuid: UUID = this.uuid, headshot: Boolean = this.headshot): LaserShootMessage {
      return LaserShootMessage(damage, uuid, headshot)
   }

   public override fun toString(): String {
      return "LaserShootMessage(damage=${this.damage}, uuid=${this.uuid}, headshot=${this.headshot})"
   }

   public override fun hashCode(): Int {
      return (java.lang.Double.hashCode(this.damage) * 31 + this.uuid.hashCode()) * 31 + java.lang.Boolean.hashCode(this.headshot)
   }

   public override operator fun equals(other: Any?): Boolean {
      label34@
      if (this === other) {
         return true
      } else {
         return other is LaserShootMessage
            && java.lang.Double.compare(this.damage, (other as LaserShootMessage).damage) == 0
            && this.uuid == (other as LaserShootMessage).uuid
            && this.headshot == (other as LaserShootMessage).headshot
         }
   }

   public companion object {
      public fun serializer(): KSerializer<LaserShootMessage> {
         return LaserShootMessage.$serializer.INSTANCE as KSerializer<LaserShootMessage>
      }
   }
}

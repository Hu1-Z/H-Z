package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.config.client.KillMessageConfig
import com.atsuishio.superbwarfare.event.KillMessageHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.tools.LivingKillRecord
import java.util.Queue
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class LivingGunKillMessage(attackerId: Int, targetId: Int, headshot: Boolean, damageType: ResourceKey<DamageType>) : ClientPacketPayload {
   public final val attackerId: Int
   public final val targetId: Int
   public final val headshot: Boolean

   @Serializable(with = DamageTypeResourceKeySerializer.class)
   public final val damageType: ResourceKey<DamageType>

   init {
      this.attackerId = attackerId
      this.targetId = targetId
      this.headshot = headshot
      this.damageType = damageType
   }

   public override fun IPayloadContext.handler() {
      val var10000: ClientLevel = clientLevel
      if (var10000 != null) {
         val target: Entity = var10000.getEntity(this.attackerId)
         val var10: LivingEntity = target as? LivingEntity
         if ((target as? LivingEntity) != null) {
            val var11: LivingEntity = if (var10 is Player || var10 is OwnableEntity && (var10 as OwnableEntity).getOwner() is Player) var10 else null
            if (var11 != null) {
               val var12: Entity = var10000.getEntity(this.targetId)
               if (var12 != null) {
                  if (KillMessageHandler.INSTANCE.QUEUE.size() >= (KillMessageConfig.KILL_MESSAGE_COUNT.get() as java.lang.Number).intValue()) {
                     KillMessageHandler.INSTANCE.QUEUE.poll()
                  }

                  val var13: Queue = KillMessageHandler.INSTANCE.QUEUE
                  val var10005: ItemStack = var11.getMainHandItem()
                  var13.offer(LivingKillRecord(var11, var12, var10005, this.headshot, this.damageType))
               }
            }
         }
      }
   }

   public operator fun component1(): Int {
      return this.attackerId
   }

   public operator fun component2(): Int {
      return this.targetId
   }

   public operator fun component3(): Boolean {
      return this.headshot
   }

   public operator fun component4(): ResourceKey<DamageType> {
      return this.damageType
   }

   public fun copy(
      attackerId: Int = this.attackerId,
      targetId: Int = this.targetId,
      headshot: Boolean = this.headshot,
      damageType: ResourceKey<DamageType> = this.damageType
   ): LivingGunKillMessage {
      return LivingGunKillMessage(attackerId, targetId, headshot, damageType)
   }

   public override fun toString(): String {
      return "LivingGunKillMessage(attackerId=${this.attackerId}, targetId=${this.targetId}, headshot=${this.headshot}, damageType=${this.damageType})"
   }

   public override fun hashCode(): Int {
      return ((Integer.hashCode(this.attackerId) * 31 + Integer.hashCode(this.targetId)) * 31 + java.lang.Boolean.hashCode(this.headshot)) * 31
         + this.damageType.hashCode()
      }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is LivingGunKillMessage
            && this.attackerId == (other as LivingGunKillMessage).attackerId
            && this.targetId == (other as LivingGunKillMessage).targetId
            && this.headshot == (other as LivingGunKillMessage).headshot
            && this.damageType == (other as LivingGunKillMessage).damageType
         }
   }

   public companion object {
      public fun serializer(): KSerializer<LivingGunKillMessage> {
         return LivingGunKillMessage.$serializer.INSTANCE as KSerializer<LivingGunKillMessage>
      }
   }
}

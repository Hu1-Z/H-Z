package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.RegistryAccess
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class LungeMineAttackMessage(type: Int, uuid: UUID, pos: Vec3) : ServerPacketPayload {
   public final val type: Int
   public final val uuid: UUID
   public final val pos: Vec3

   init {
      this.type = type
      this.uuid = uuid
      this.pos = pos
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = player.getMainHandItem()
      if (stack.is(ModItems.LUNGE_MINE.get() as Item)) {
         if (this.type == 0) {
            if (!player.isCreative()) {
               stack.shrink(1)
            }

            val var10000: Level = player.level()
            val lookingEntity: Entity = EntityFindUtil.findEntity(var10000, this.uuid.toString())
            if (lookingEntity != null) {
               val damage: Float = (ExplosionConfig.LUNGE_MINE_ATTACK_DAMAGE.get() as java.lang.Number).intValue()
               val var10001: RegistryAccess = player.level().registryAccess()
               DamageHandlerKt.forceHurt(
                  lookingEntity,
                  ModDamageTypes.causeLungeMineDamage(var10001, player as Entity, player as Entity),
                  if (lookingEntity is VehicleEntity) damage else damage / 4.0F
               )
               this.causeLungeMineExplode(player as Entity, lookingEntity)
            }
         } else if (this.type == 1) {
            if (!player.isCreative()) {
               stack.shrink(1)
            }

            CustomExplosion.Builder(player as Entity)
               .damage((float)(ExplosionConfig.LUNGE_MINE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
               .radius((float)(ExplosionConfig.LUNGE_MINE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
               .position(this.pos)
               .explode()
            }

         player.swing(InteractionHand.MAIN_HAND)
      }
   }

   public fun causeLungeMineExplode(attacker: Entity, target: Entity) {
      CustomExplosion.Builder(target)
         .damage((float)(ExplosionConfig.LUNGE_MINE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
         .radius((float)(ExplosionConfig.LUNGE_MINE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
         .attacker(attacker)
         .explode()
      }

   public operator fun component1(): Int {
      return this.type
   }

   public operator fun component2(): UUID {
      return this.uuid
   }

   public operator fun component3(): Vec3 {
      return this.pos
   }

   public fun copy(type: Int = this.type, uuid: UUID = this.uuid, pos: Vec3 = this.pos): LungeMineAttackMessage {
      return LungeMineAttackMessage(type, uuid, pos)
   }

   public override fun toString(): String {
      return "LungeMineAttackMessage(type=${this.type}, uuid=${this.uuid}, pos=${this.pos})"
   }

   public override fun hashCode(): Int {
      return (Integer.hashCode(this.type) * 31 + this.uuid.hashCode()) * 31 + this.pos.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label34@
      if (this === other) {
         return true
      } else {
         return other is LungeMineAttackMessage
            && this.type == (other as LungeMineAttackMessage).type
            && this.uuid == (other as LungeMineAttackMessage).uuid
            && this.pos == (other as LungeMineAttackMessage).pos
         }
   }

   public companion object {
      public fun serializer(): KSerializer<LungeMineAttackMessage> {
         return LungeMineAttackMessage.$serializer.INSTANCE as KSerializer<LungeMineAttackMessage>
      }
   }
}

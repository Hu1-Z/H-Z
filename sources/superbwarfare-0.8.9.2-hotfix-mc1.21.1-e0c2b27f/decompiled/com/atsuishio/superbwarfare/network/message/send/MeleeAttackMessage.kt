package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.ArrayList
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.math.MathKt
import kotlin.random.Random
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.common.CommonHooks
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nMeleeAttackMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MeleeAttackMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/MeleeAttackMessage\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,148:1\n1617#2,9:149\n1869#2:158\n1870#2:160\n1626#2:161\n1869#2,2:162\n1878#2,3:164\n1#3:159\n*S KotlinDebug\n*F\n+ 1 MeleeAttackMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/MeleeAttackMessage\n*L\n35#1:149,9\n35#1:158\n35#1:160\n35#1:161\n42#1:162,2\n54#1:164,3\n35#1:159\n*E\n"])
public data class MeleeAttackMessage(uuidList: List<UUID>) : ServerPacketPayload {
   public final val uuidList: List<UUID>
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/send/MeleeAttackMessage##Lambda_1_582())
   );

   init {
      this.uuidList = uuidList
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      if (!player.isSpectator()) {
         val `$this$mapNotNullTo$iv$iv`: java.lang.Iterable = this.uuidList
         val type: java.util.Collection = ArrayList()

         for (`element$iv` in `$this$mapNotNullTo$iv$iv`) {
            val it: UUID = `element$iv` as UUID
            val var10000: Level = player.level()
            val var30: Any = EntityFindUtil.findEntity(var10000, it.toString())
            if (var30 != null) {
               type.add(var30)
            }
         }

         val entities: java.util.List = type as java.util.List
         val var19: ItemStack = player.getMainHandItem()
         if (var19.getItem() is GunItem) {
            val var31: GunData.Companion = GunData.Companion
            val var20: GunData = GunData.Companion.from$default(var31, var19, null, 2, null)

            for (var22 in Perk.Type.getEntries()) {
               for (var27 in var20.perk.getInstances(var22)) {
                  (var27 as PerkInstance).perk.onMeleeSwing(var20, var27 as PerkInstance, player as Entity)
               }
            }
         }

         if (!entities.isEmpty()) {
            this.attack(player as Player, entities)
         }

         player.swing(InteractionHand.MAIN_HAND)
      }
   }

   public fun attack(attacker: Player, targets: List<Entity>) {
      var hurtCount: Int = 0
      val `$this$forEachIndexed$iv`: java.lang.Iterable = targets
      var `index$iv`: Int = 0

      for (`item$iv` in `$this$forEachIndexed$iv`) {
         val var9: Int = `index$iv`++
         if (var9 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         val target: Entity = `item$iv` as Entity
         if (CommonHooks.onPlayerAttackTarget(attacker, `item$iv` as Entity)
            && (`item$iv` as Entity).isAttackable()
            && !(`item$iv` as Entity).skipAttackInteraction(attacker as Entity)) {
            val damage: Double = attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) * Math.max((10.0 - (double)var9) / 10.0, 0.1)
            if (!(damage <= 0.0)) {
               var knockback: Double = attacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK)
               attacker.level()
                  .playSound(
                     null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, attacker.getSoundSource(), 1.0F, 1.0F
                  )
                  val currentHealth: Float = if ((target as? LivingEntity) != null) (target as? LivingEntity).getHealth() else 0.0F
               val source: DamageSource = attacker.damageSources().playerAttack(attacker)
               if (!target.hurt(source, (float)damage)) {
                  attacker.level()
                     .playSound(
                        null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, attacker.getSoundSource(), 1.0F, 1.0F
                     )
                  } else {
                  hurtCount++
                  val vec: Vec3 = attacker.getDeltaMovement()
                  if (attacker.isSprinting()) {
                     knockback++
                  }

                  if (knockback > 0.0) {
                     if (target is LivingEntity) {
                        (target as LivingEntity)
                           .knockback(
                              knockback * 0.5, Math.sin((double)attacker.getYRot() * Math.PI / 180.0), -Math.cos((double)attacker.getYRot() * Math.PI / 180.0)
                           )
                        } else {
                        target.push(
                           -Math.sin((double)attacker.getYRot() * Math.PI / 180.0) * knockback / 2.0,
                           0.1,
                           Math.cos((double)attacker.getYRot() * Math.PI / 180.0) * knockback / 2.0
                        )
                     }

                     attacker.setDeltaMovement(vec.multiply(0.6, 1.0, 0.6))
                     attacker.setSprinting(false)
                  }

                  if (target is ServerPlayer && target.hurtMarked) {
                     MinecraftUtil.sendPacketTo(target as Player, ClientboundSetEntityMotionPacket(target) as Packet<*>)
                     target.hurtMarked = false
                     (target as ServerPlayer).setDeltaMovement(vec)
                  }

                  if (var9 == 0) {
                     attacker.level()
                        .playSound(
                           null,
                           target,
                           ModSounds.MELEE_HIT.get() as SoundEvent,
                           SoundSource.PLAYERS,
                           1.0F,
                           (float)(((double)2 * Random.Default.nextDouble() - (double)1) * (double)0.1F + (double)1.0F)
                        )
                        attacker.crit(target)
                  }

                  attacker.setLastHurtMob(target)
                  val level: Level = attacker.level()
                  if (target is LivingEntity && level is ServerLevel) {
                     EnchantmentHelper.doPostAttackEffects(level as ServerLevel, target, source)
                  }

                  if (target is LivingEntity) {
                     attacker.awardStat(Stats.DAMAGE_DEALT, MathKt.roundToInt((currentHealth - (target as LivingEntity).getHealth()) * 10.0F))
                  }
               }

               if (hurtCount > 0) {
                  attacker.sweepAttack()
               }
            }
         }
      }
   }

   public operator fun component1(): List<UUID> {
      return this.uuidList
   }

   public fun copy(uuidList: List<UUID> = this.uuidList): MeleeAttackMessage {
      return MeleeAttackMessage(uuidList)
   }

   public override fun toString(): String {
      return "MeleeAttackMessage(uuidList=${this.uuidList})"
   }

   public override fun hashCode(): Int {
      return this.uuidList.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is MeleeAttackMessage && this.uuidList == (other as MeleeAttackMessage).uuidList
      }
   }

   public companion object {
      public fun serializer(): KSerializer<MeleeAttackMessage> {
         return MeleeAttackMessage.$serializer.INSTANCE as KSerializer<MeleeAttackMessage>
      }
   }
}

package com.atsuishio.superbwarfare.item.weapon

import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.mixin.BeastEntityKiller
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModRarities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.CustomDamageProperty
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.network.message.receive.LivingGunKillMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.TraceTool
import javax.annotation.ParametersAreNonnullByDefault
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.Tier
import net.minecraft.world.item.Tiers
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.AABB

public open class BeastItem : SwordItem(Tiers.NETHERITE as Tier, CustomDamageProperty(false).stacksTo(1).rarity(ModRarities.LEGENDARY).setNoRepair()) {
   public open fun isDamageable(stack: ItemStack): Boolean {
      return false
   }

   public open fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity): Boolean {
      Companion.beastKill(attacker as Entity, target as Entity)
      return true
   }

   public open fun getSweepHitBox(stack: ItemStack, player: Player, target: Entity): AABB {
      val var10000: AABB = super.getSweepHitBox(stack, player, target).inflate(3.0)
      return var10000
   }

   public open fun canBeHurtBy(stack: ItemStack, source: DamageSource): Boolean {
      return false
   }

   public open fun isEnchantable(stack: ItemStack): Boolean {
      return false
   }

   @ParametersAreNonnullByDefault
   public open fun onEntitySwing(stack: ItemStack, entity: LivingEntity, hand: InteractionHand): Boolean {
      val target: Entity = TraceTool.findMeleeEntity(entity as Entity, 51.4)
      if (target != null) {
         Companion.beastKill(entity as Entity, target)
      }

      return super.onEntitySwing(stack, entity, hand)
   }

   public open fun onLeftClickEntity(stack: ItemStack, player: Player, entity: Entity): Boolean {
      Companion.beastKill(player as Entity, entity)
      return super.onLeftClickEntity(stack, player, entity)
   }

   public open fun canDisableShield(stack: ItemStack, shield: ItemStack, entity: LivingEntity, attacker: LivingEntity): Boolean {
      return true
   }

   @ParametersAreNonnullByDefault
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.beast").withColor(10840149)
      tooltipComponents.add(var10001)
   }

   @SourceDebugExtension(["SMAP\nBeastItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BeastItem.kt\ncom/atsuishio/superbwarfare/item/weapon/BeastItem$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,195:1\n1869#2,2:196\n*S KotlinDebug\n*F\n+ 1 BeastItem.kt\ncom/atsuishio/superbwarfare/item/weapon/BeastItem$Companion\n*L\n160#1:196,2\n*E\n"])
   public companion object {
      public fun beastKill(attacker: Entity?, target: Entity) {
         if (!target.level().isClientSide) {
            if (target is TargetEntity) {
               val var14: TargetEntity = target as TargetEntity
               val var15: RegistryAccess = target.level().registryAccess()
               var14.hurt(ModDamageTypes.causeBeastDamage(var15, attacker, attacker), 114514.0F)
            } else if (target is DPSGeneratorEntity) {
               val var13: DPSGeneratorEntity = target as DPSGeneratorEntity
               val var10001: RegistryAccess = target.level().registryAccess()
               var13.hurt(ModDamageTypes.causeBeastDamage(var10001, attacker, attacker), 114514.0F)
               (target as DPSGeneratorEntity).beastCharge()
            } else {
               if (attacker is ServerPlayer) {
                  MinecraftUtil.sendPacket(attacker as Player, ClientIndicatorMessage(0, 5))
                  (attacker as ServerPlayer)
                     .connection
                     .send(
                        ClientboundSoundPacket(
                           Holder.direct(ModSounds.INDICATION.get()),
                           SoundSource.PLAYERS,
                           (attacker as ServerPlayer).getX(),
                           (attacker as ServerPlayer).getY(),
                           (attacker as ServerPlayer).getZ(),
                           1.0F,
                           1.0F,
                           (attacker as ServerPlayer).level().random.nextLong()
                        ) as Packet
                     )
                     val `$i$f$forEach`: AABB = target.getBoundingBox()
                  val var10000: Level = (attacker as ServerPlayer).level()
                  (var10000 as ServerLevel)
                     .sendParticles(
                        ParticleTypes.DAMAGE_INDICATOR as ParticleOptions,
                        target.getX(),
                        target.getY() + 0.5,
                        target.getZ(),
                        1000,
                        `$i$f$forEach`.getXsize() / 2.5,
                        `$i$f$forEach`.getYsize() / (double)3,
                        `$i$f$forEach`.getZsize() / 2.5,
                        0.0
                     )
                     if (MiscConfig.SEND_KILL_FEEDBACK.get() as java.lang.Boolean) {
                     MinecraftUtil.sendPacketToAll(LivingGunKillMessage((attacker as ServerPlayer).getId(), target.getId(), false, ModDamageTypes.BEAST))
                  }
               }

               if (target is ServerPlayer) {
                  (target as ServerPlayer).setHealth(0.0F)
                  val var12: java.util.List = target.level().players()

                  for (`element$iv` in var12) {
                     val p: Player = `element$iv` as Player
                     p.sendSystemMessage(
                        Component.translatable(
                           "death.attack.beast_gun",
                           arrayOf((target as ServerPlayer).getDisplayName(), if (attacker != null) attacker.getDisplayName() else "")
                        ) as Component
                     )
                  }
               } else {
                  if (target is LivingEntity) {
                     BeastEntityKiller.Companion.getInstance(target as LivingEntity).sbw$kill()
                     (target as LivingEntity).setHealth(0.0F)
                  }

                  target.level().broadcastEntityEvent(target, (byte)60)
                  target.removalReason = RemovalReason.KILLED
                  target.getPassengers().forEach({ obj: Entity ->
                     obj.stopRiding()
                  })
                  target.stopRiding()
                  target.levelCallback.onRemove(RemovalReason.KILLED)
                  target.gameEvent(GameEvent.ENTITY_DIE as Holder)
               }

               target.level()
                  .playSound(
                     target,
                     BlockPos((int)target.getX(), (int)target.getY(), (int)target.getZ()),
                     ModSounds.OUCH.get() as SoundEvent,
                     SoundSource.PLAYERS,
                     2.0F,
                     1.0F
                  )
               }
         }
      }
   }
}

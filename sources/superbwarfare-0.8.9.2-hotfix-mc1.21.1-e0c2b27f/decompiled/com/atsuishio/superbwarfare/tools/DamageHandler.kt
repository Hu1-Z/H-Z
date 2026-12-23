package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.entity.mixin.DamageAccess
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier.ModifyResult
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair
import java.util.Stack
import net.minecraft.ChatFormatting
import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.HoverEvent.Action
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.DamageTypeTags
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3
import net.minecraft.world.scores.PlayerTeam
import net.neoforged.neoforge.common.CommonHooks
import net.neoforged.neoforge.common.damagesource.DamageContainer

public object DamageHandler {
   @JvmStatic
   public fun doDamage(entity: Entity, source: DamageSource, damage: Float): Boolean {
      if (entity.hurt(source, damage)) {
         return true
      } else if (entity is LivingEntity) {
         if (!MiscConfig.FORCE_DAMAGE_MODE.get() as java.lang.Boolean) {
            return false
         } else if ((entity as LivingEntity).isInvulnerableTo(source)) {
            return false
         } else if (entity.level().isClientSide) {
            return false
         } else if ((entity as LivingEntity).isDeadOrDying()) {
            return false
         } else if (source.is(DamageTypeTags.IS_FIRE) && (entity as LivingEntity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
            return false
         } else if (entity !is Player || !(entity as Player).isCreative() && !(entity as Player).isSpectator()) {
            val sourceEntity: Entity = source.getEntity()
            if (sourceEntity != null && entity.isAlliedTo(sourceEntity)) {
               val var10000: PlayerTeam = (entity as LivingEntity).getTeam()
               if (var10000 != null && !var10000.isAllowFriendlyFire()) {
                  return false
               }
            }

            val damageAccess: DamageAccess = DamageAccess.Companion.of(entity as LivingEntity)
            val var20: Stack = damageAccess.superbwarfare$getDamageContainers()
            if (var20 == null) {
               return false
            } else {
               var20.push(DamageContainer(source, damage))
               if (CommonHooks.onEntityIncomingDamage(entity as LivingEntity, var20.peek() as DamageContainer)) {
                  return false
               } else {
                  if ((entity as LivingEntity).isSleeping() && !entity.level().isClientSide) {
                     (entity as LivingEntity).stopSleeping()
                  }

                  (entity as LivingEntity).setNoActionTime(0)
                  var var16: Float = (var20.peek() as DamageContainer).getNewDamage()
                  val f: Float = var16
                  if (source.is(DamageTypeTags.IS_FREEZING) && (entity as LivingEntity).getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
                     var16 *= 5.0F
                  }

                  if (source.is(DamageTypeTags.DAMAGES_HELMET) && !(entity as LivingEntity).getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                     damageAccess.superbWarfare$hurtHelmet(source, var16)
                     var16 *= 0.75F
                  }

                  (var20.peek() as DamageContainer).setNewDamage(var16)
                  (entity as LivingEntity).walkAnimation.setSpeed(1.5F)
                  var flag1: Boolean = true
                  if (entity.invulnerableTime > 10.0F && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
                     if (var16 <= (entity as LivingEntity).lastHurt) {
                        var20.pop()
                        return false
                     }

                     damageAccess.superbWarfare$actuallyHurt(source, var16 - (entity as LivingEntity).lastHurt)
                     (entity as LivingEntity).lastHurt = var16
                     flag1 = false
                  } else {
                     (entity as LivingEntity).lastHurt = var16
                     entity.invulnerableTime = (var20.peek() as DamageContainer).getPostAttackInvulnerabilityTicks()
                     damageAccess.superbWarfare$actuallyHurt(source, var16)
                     (entity as LivingEntity).hurtDuration = 10
                     (entity as LivingEntity).hurtTime = (entity as LivingEntity).hurtDuration
                  }

                  var16 = (var20.peek() as DamageContainer).getNewDamage()
                  if (sourceEntity != null) {
                     if (sourceEntity is LivingEntity
                        && !source.is(DamageTypeTags.NO_ANGER)
                        && (!source.is(DamageTypes.WIND_CHARGE) || !(entity as LivingEntity).getType().is(EntityTypeTags.NO_ANGER_FROM_WIND_CHARGE))) {
                        (entity as LivingEntity).setLastHurtByMob(sourceEntity as LivingEntity)
                     }

                     if (sourceEntity is Player) {
                        (entity as LivingEntity).lastHurtByPlayerTime = 100
                        (entity as LivingEntity).setLastHurtByPlayer(sourceEntity as Player)
                     } else if (sourceEntity is TamableAnimal && (sourceEntity as TamableAnimal).isTame()) {
                        (entity as LivingEntity).lastHurtByPlayerTime = 100
                        val d0: LivingEntity = (sourceEntity as TamableAnimal).getOwner()
                        (entity as LivingEntity).setLastHurtByPlayer(d0 as? Player)
                     }
                  }

                  if (flag1) {
                     entity.level().broadcastDamageEvent(entity, source)
                     if (!source.is(DamageTypeTags.NO_IMPACT)) {
                        entity.hurtMarked = true
                     }

                     if (!source.is(DamageTypeTags.NO_KNOCKBACK)) {
                        var var18: Double = 0.0
                        var d1: Double = 0.0
                        val directEntity: Entity = source.getDirectEntity()
                        if (directEntity is Projectile) {
                           val pair: DoubleDoubleImmutablePair = (directEntity as Projectile)
                              .calculateHorizontalHurtKnockbackDirection(entity as LivingEntity, source)
                              var18 = -pair.leftDouble()
                           d1 = -pair.rightDouble()
                        } else if (source.getSourcePosition() != null) {
                           val var21: Vec3 = source.getSourcePosition()
                           var18 = var21.x() - (entity as LivingEntity).getX()
                           val var22: Vec3 = source.getSourcePosition()
                           d1 = var22.z() - (entity as LivingEntity).getZ()
                        }

                        (entity as LivingEntity).knockback(0.4F, var18, d1)
                        (entity as LivingEntity).indicateDamage(var18, d1)
                     }
                  }

                  if ((entity as LivingEntity).isDeadOrDying()) {
                     if (!damageAccess.superbWarfare$checkTotemDeathProtection(source)) {
                        if (flag1) {
                           (entity as LivingEntity).makeSound(damageAccess.superbWarfare$getDeathSound())
                        }

                        (entity as LivingEntity).die(source)
                     }
                  } else if (flag1) {
                     damageAccess.superbWarfare$playHurtSound(source)
                  }

                  (entity as LivingEntity).lastDamageSource = source
                  (entity as LivingEntity).lastDamageStamp = entity.level().getGameTime()

                  for (instance in (entity as LivingEntity).getActiveEffects()) {
                     instance.onMobHurt(entity as LivingEntity, source, var16)
                  }

                  if (entity is ServerPlayer) {
                     CriteriaTriggers.ENTITY_HURT_PLAYER.trigger(entity as ServerPlayer, source, f, var16, false)
                  }

                  if (sourceEntity is ServerPlayer) {
                     CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(sourceEntity as ServerPlayer, entity, source, f, var16, false)
                  }

                  var20.pop()
                  return true
               }
            }
         } else {
            return false
         }
      } else {
         return false
      }
   }

   public fun getDamageInfo(vehicle: VehicleEntity, source: DamageSource, amount: Float): MutableComponent {
      val detailedDamageResult: java.util.List = vehicle.getDamageModifier().matchResult(vehicle, source, amount)
      val finalDamage: Float = if (detailedDamageResult.isEmpty())
         amount
         else
         (detailedDamageResult.get(detailedDamageResult.size() - 1) as DamageModifier.ModifyResult).damage
         val details: MutableComponent = Component.empty()
         .append(
            Component.translatable(
                  "des.superbwarfare.vehicle_damage_analyzer.info.raw", arrayOf("${FormatTool.format2D$default((double)amount, null, 2, null)}\n")
               )
               .withStyle(ChatFormatting.YELLOW)
               .withStyle(ChatFormatting.UNDERLINE) as Component
         )
         .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
         .append(this.integrateInfo(detailedDamageResult) as Component)
         .append(
            Component.translatable(
                  "des.superbwarfare.vehicle_damage_analyzer.info.final", arrayOf(FormatTool.format2D$default((double)finalDamage, null, 2, null))
               )
               .withStyle(ChatFormatting.GREEN) as Component
         )
         var var12: MutableComponent = Component.literal("[")
      var var10001: Component = vehicle.getDisplayName()
      if (var10001 == null) {
         var10001 = Component.empty() as Component
      }

      var12 = var12.append(var10001)
         .append(Component.literal("] ").withStyle(ChatFormatting.WHITE) as Component)
         .append(
            Component.translatable("des.superbwarfare.vehicle_damage_analyzer.info.raw", arrayOf(FormatTool.format2D$default((double)amount, null, 2, null)))
               .withStyle(ChatFormatting.YELLOW) as Component
         )
         .append(Component.literal(" => ").withStyle(ChatFormatting.WHITE) as Component)
         .append(
            Component.translatable(
                  "des.superbwarfare.vehicle_damage_analyzer.info.final", arrayOf(FormatTool.format2D$default((double)finalDamage, null, 2, null))
               )
               .withStyle(ChatFormatting.GREEN) as Component
         )
         .withStyle({ it: Style ->
            it.withHoverEvent(HoverEvent(Action.SHOW_TEXT, `$details`))
         })
         return var12
   }

   private fun integrateInfo(results: MutableList<ModifyResult>): MutableComponent {
      var info: MutableComponent = Component.empty()

      for (result in results) {
         info = info.append(result.getDamageInfo() as Component).append(Component.literal("\n").withStyle(ChatFormatting.RESET) as Component)
      }

      return info
   }
}
